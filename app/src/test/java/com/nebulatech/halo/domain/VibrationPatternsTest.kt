package com.nebulatech.halo.domain

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class VibrationPatternsTest {

    @Test
    fun `allPatterns contains expected four options`() {
        assertEquals(
            listOf(
                VibrationPatterns.DEFAULT,
                VibrationPatterns.GENTLE,
                VibrationPatterns.URGENT,
                VibrationPatterns.HEARTBEAT
            ),
            VibrationPatterns.allPatterns
        )
    }

    @Test
    fun `getWaveform returns distinct pattern for each mode and defaults gracefully`() {
        assertArrayEquals(longArrayOf(0, 500, 1000), VibrationPatterns.getWaveform(VibrationPatterns.DEFAULT))
        assertArrayEquals(longArrayOf(0, 250, 1200), VibrationPatterns.getWaveform(VibrationPatterns.GENTLE))
        assertArrayEquals(longArrayOf(0, 300, 150, 300, 150, 500, 400), VibrationPatterns.getWaveform(VibrationPatterns.URGENT))
        assertArrayEquals(longArrayOf(0, 150, 120, 250, 900), VibrationPatterns.getWaveform(VibrationPatterns.HEARTBEAT))
        assertArrayEquals(longArrayOf(0, 500, 1000), VibrationPatterns.getWaveform("UNKNOWN"))
    }
}
