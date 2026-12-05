package com.nebulatech.halo.domain

import com.nebulatech.halo.domain.model.Alarm
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmClustererTest {

    private fun alarm(id: Long, lat: Double, lng: Double) = Alarm(
        id = id,
        latitude = lat,
        longitude = lng,
        radius = 500.0,
        name = "Alarm $id"
    )

    @Test
    fun `nearby alarms cluster at low zoom and split at high zoom`() {
        val alarms = listOf(
            alarm(1L, 6.9271, 79.8612),
            alarm(2L, 6.9280, 79.8620),
            alarm(3L, 7.2906, 80.6337),
        )

        val lowZoomClusters = AlarmClusterer.cluster(alarms, zoom = 9f)
        assertEquals(2, lowZoomClusters.size)
        assertEquals(2, lowZoomClusters.first().alarms.size)
        assertEquals(1, lowZoomClusters.last().alarms.size)

        val highZoomClusters = AlarmClusterer.cluster(alarms, zoom = 16f)
        assertEquals(3, highZoomClusters.size)
    }

    @Test
    fun `empty alarm list returns empty clusters`() {
        assertEquals(0, AlarmClusterer.cluster(emptyList(), zoom = 10f).size)
    }
}
