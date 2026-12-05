package com.nebulatech.halo

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nebulatech.halo.ui.viewmodel.MainViewModel
import com.nebulatech.halo.ui.navigation.HaloNavHost
import com.nebulatech.halo.ui.navigation.Screen
import com.nebulatech.halo.ui.theme.HaloTheme
import com.nebulatech.halo.data.repository.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val _latestIntent = MutableStateFlow<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        com.google.android.gms.maps.MapsInitializer.initialize(applicationContext, com.google.android.gms.maps.MapsInitializer.Renderer.LATEST, null)

        showOnLockScreen()
        _latestIntent.value = intent

        setContent {
            val viewModel = hiltViewModel<MainViewModel>()
            val appTheme by viewModel.appTheme.collectAsState()
            val dynamicColor by viewModel.dynamicColor.collectAsState()
            
            // Use system default if null
            val darkTheme = when (appTheme) {
                 AppTheme.LIGHT -> false
                 AppTheme.DARK -> true
                 AppTheme.SYSTEM -> isSystemInDarkTheme()
            }

            HaloTheme(darkTheme = darkTheme, dynamicColor = dynamicColor) {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val networkStatus by viewModel.networkStatus.collectAsState()
                    val currentIntent by _latestIntent.collectAsState()

                    LaunchedEffect(currentIntent) {
                        currentIntent?.let { incoming ->
                            handleIntent(incoming, navController)
                            _latestIntent.value = null
                        }
                    }
                    
                    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
                        HaloNavHost(navController = navController)

                        // Network Banner
                        val showOfflineBanner =
                            networkStatus == com.nebulatech.halo.data.network.ConnectivityObserver.Status.Lost ||
                                networkStatus == com.nebulatech.halo.data.network.ConnectivityObserver.Status.Unavailable ||
                                networkStatus == com.nebulatech.halo.data.network.ConnectivityObserver.Status.Losing

                        AnimatedVisibility(
                            visible = showOfflineBanner,
                            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(16.dp)
                        ) {
                            com.nebulatech.halo.ui.components.OfflineBanner(
                                onRetry = {
                                    // Checks are automatic via NetworkConnectivityObserver
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        _latestIntent.value = intent
    }

    private fun handleIntent(intent: Intent, navController: NavHostController) {
        // Handle alarm trigger deep link
        if (intent.getStringExtra("navigate_to") == "trigger_screen") {
            val alarmId = intent.getStringExtra("alarm_id") ?: return
            intent.removeExtra("navigate_to")
            navController.navigate(Screen.AlarmTrigger.createRoute(alarmId)) {
                launchSingleTop = true
            }
            return
        }

        // Handle shared alarm URI deep link (halo://alarm?...)
        val data = intent.data

        if (data != null && data.scheme == "halo" && data.host == "alarm_shortcut") {
            if (navController.currentDestination?.route == Screen.Splash.route) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            }
            navController.navigate(Screen.AddAlarm.BASE_ROUTE) {
                launchSingleTop = true
            }
            intent.data = null
            return
        }

        val isSharedAlarmDeepLink = data != null && (
            (data.scheme == "halo" && data.host == "alarm") ||
                (data.scheme == "https" && data.host == "aselahemantha.github.io" && data.path?.startsWith("/Halo/alarm") == true)
            )

        if (isSharedAlarmDeepLink && data != null) {
            val name = data.getQueryParameter("name") ?: ""
            val lat = data.getQueryParameter("lat")?.toDoubleOrNull()
            val lng = data.getQueryParameter("lng")?.toDoubleOrNull()
            val radius = data.getQueryParameter("radius")?.toDoubleOrNull()
            val category = data.getQueryParameter("category") ?: "General"

            if (lat != null && lng != null && lat in -90.0..90.0 && lng in -180.0..180.0) {
                if (navController.currentDestination?.route == Screen.Splash.route) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
                navController.navigate(
                    Screen.AddAlarm.createRoute(
                        name = name,
                        lat = lat,
                        lng = lng,
                        radius = radius,
                        category = category
                    )
                ) {
                    launchSingleTop = true
                }
            }
            // Clear the intent data so it doesn't trigger again on rotation
            intent.data = null
        }
    }

    private fun showOnLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            keyguardManager.requestDismissKeyguard(this, null)
        }
    }
}