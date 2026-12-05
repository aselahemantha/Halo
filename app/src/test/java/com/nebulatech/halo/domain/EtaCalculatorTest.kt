package com.nebulatech.halo.domain

import com.nebulatech.halo.data.repository.TravelMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EtaCalculatorTest {

    @Test
    fun `estimateMinutes scales across walk transit and drive`() {
        val distanceMeters = 5000f
        val walkMins = EtaCalculator.estimateMinutes(distanceMeters, TravelMode.WALK)
        val transitMins = EtaCalculator.estimateMinutes(distanceMeters, TravelMode.TRANSIT)
        val driveMins = EtaCalculator.estimateMinutes(distanceMeters, TravelMode.DRIVE)

        assertEquals(60, walkMins)
        assertEquals(12, transitMins)
        assertEquals(7, driveMins)
        assertTrue(walkMins > transitMins && transitMins > driveMins)
    }

    @Test
    fun `estimateMinutes handles zero and negative distance`() {
        assertEquals(0, EtaCalculator.estimateMinutes(0f, TravelMode.WALK))
        assertEquals(0, EtaCalculator.estimateMinutes(-50f, TravelMode.DRIVE))
    }

    @Test
    fun `formatDistance formats meters below 1km and km at or above 1km`() {
        assertEquals("450 m", EtaCalculator.formatDistance(450f))
        assertEquals("1.0 km", EtaCalculator.formatDistance(1000f))
        assertEquals("2.5 km", EtaCalculator.formatDistance(2500f))
    }
}
