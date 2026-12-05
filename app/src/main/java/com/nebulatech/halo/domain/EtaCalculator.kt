package com.nebulatech.halo.domain

import com.nebulatech.halo.data.repository.TravelMode
import java.util.Locale
import kotlin.math.roundToInt

object EtaCalculator {
    fun estimateMinutes(distanceMeters: Float, mode: TravelMode): Int {
        if (distanceMeters <= 0f) return 0
        return (distanceMeters / mode.metersPerMinute).roundToInt()
    }

    fun formatDistance(distanceMeters: Float): String {
        val safeMeters = distanceMeters.coerceAtLeast(0f)
        return if (safeMeters >= 1000f) {
            String.format(Locale.US, "%.1f km", safeMeters / 1000f)
        } else {
            "${safeMeters.toInt()} m"
        }
    }
}
