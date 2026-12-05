package com.nebulatech.halo.services

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.nebulatech.halo.R
import com.nebulatech.halo.data.repository.UserPreferencesRepository
import com.nebulatech.halo.domain.GeofenceManager
import com.nebulatech.halo.domain.repository.AlarmRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HaloPauseTileService : TileService() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface TileEntryPoint {
        fun userPreferencesRepository(): UserPreferencesRepository
        fun alarmRepository(): AlarmRepository
        fun geofenceManager(): GeofenceManager
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun entryPoint(): TileEntryPoint =
        EntryPointAccessors.fromApplication(applicationContext, TileEntryPoint::class.java)

    override fun onStartListening() {
        super.onStartListening()
        scope.launch {
            val paused = entryPoint().userPreferencesRepository().isAllPaused.first()
            updateTileState(paused)
        }
    }

    override fun onClick() {
        super.onClick()
        scope.launch {
            val ep = entryPoint()
            val prefs = ep.userPreferencesRepository()
            val repo = ep.alarmRepository()
            val geofenceManager = ep.geofenceManager()

            val newPaused = !prefs.isAllPaused.first()
            prefs.setAllPaused(newPaused)
            val activeAlarms = repo.getActiveAlarms().first()
            if (newPaused) {
                geofenceManager.pauseAllGeofences(activeAlarms)
            } else {
                geofenceManager.resumeAllGeofences(activeAlarms)
            }
            updateTileState(newPaused)
        }
    }

    private fun updateTileState(isPaused: Boolean) {
        val tile = qsTile ?: return
        tile.state = if (isPaused) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
        tile.label = getString(R.string.qs_tile_label)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(
                if (isPaused) R.string.qs_tile_paused else R.string.qs_tile_monitoring
            )
        }
        tile.updateTile()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
