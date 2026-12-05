package com.nebulatech.halo.domain

import com.nebulatech.halo.domain.model.Alarm
import kotlin.math.abs
import kotlin.math.pow

data class AlarmCluster(
    val centerLat: Double,
    val centerLng: Double,
    val alarms: List<Alarm>,
)

object AlarmClusterer {
    fun cluster(alarms: List<Alarm>, zoom: Float): List<AlarmCluster> {
        if (alarms.isEmpty()) return emptyList()
        if (zoom >= 15f) {
            return alarms.map { AlarmCluster(it.latitude, it.longitude, listOf(it)) }
        }

        val thresholdDegrees = 0.35 / 2.0.pow((zoom - 8.0).coerceAtLeast(0.0))
        val visited = BooleanArray(alarms.size)
        val clusters = mutableListOf<AlarmCluster>()

        for (i in alarms.indices) {
            if (visited[i]) continue
            visited[i] = true
            val anchor = alarms[i]
            val group = mutableListOf(anchor)

            for (j in i + 1 until alarms.size) {
                if (visited[j]) continue
                val candidate = alarms[j]
                if (abs(anchor.latitude - candidate.latitude) <= thresholdDegrees &&
                    abs(anchor.longitude - candidate.longitude) <= thresholdDegrees
                ) {
                    visited[j] = true
                    group.add(candidate)
                }
            }

            val avgLat = group.sumOf { it.latitude } / group.size
            val avgLng = group.sumOf { it.longitude } / group.size
            clusters.add(AlarmCluster(avgLat, avgLng, group))
        }

        return clusters
    }
}
