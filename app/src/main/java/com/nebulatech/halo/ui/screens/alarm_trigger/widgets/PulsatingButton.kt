package com.nebulatech.halo.ui.screens.alarm_trigger.widgets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebulatech.halo.R
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PulsatingRadarEmblem(
    icon: ImageVector = Icons.Default.LocationOn,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .background(primaryColor, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(144.dp)
                .graphicsLayer {
                    val innerScale = 1f + (scale - 1f) * 0.7f
                    scaleX = innerScale
                    scaleY = innerScale
                    this.alpha = (alpha * 1.4f).coerceAtMost(0.6f)
                }
                .background(primaryColor, CircleShape)
        )

        Surface(
            modifier = Modifier.size(116.dp),
            shape = CircleShape,
            color = primaryColor,
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
fun SlideToStopControl(
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }

    val thumbSize = 56.dp
    val trackPadding = 4.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(trackPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            val thumbPx = with(density) { thumbSize.toPx() }
            val maxDragPx = (constraints.maxWidth.toFloat() - thumbPx).coerceAtLeast(1f)
            val progress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)

            Text(
                text = stringResource(R.string.trigger_slide_to_stop),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .graphicsLayer { alpha = (1f - progress * 1.5f).coerceIn(0f, 1f) }
            )

            Surface(
                modifier = Modifier
                    .offset { IntOffset(dragOffset.value.roundToInt(), 0) }
                    .size(thumbSize)
                    .pointerInput(maxDragPx) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    if (dragOffset.value >= maxDragPx * 0.8f) {
                                        dragOffset.animateTo(maxDragPx)
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onStop()
                                    } else {
                                        dragOffset.animateTo(0f, animationSpec = spring())
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffset.animateTo(0f, animationSpec = spring())
                                }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch {
                                    val newValue = (dragOffset.value + dragAmount).coerceIn(0f, maxDragPx)
                                    dragOffset.snapTo(newValue)
                                }
                            }
                        )
                    },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.error,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.NotificationsOff,
                        contentDescription = stringResource(R.string.trigger_slide_to_stop),
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
