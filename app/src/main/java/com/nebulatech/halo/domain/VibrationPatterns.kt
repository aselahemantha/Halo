package com.nebulatech.halo.domain

object VibrationPatterns {
    const val DEFAULT = "DEFAULT"
    const val GENTLE = "GENTLE"
    const val URGENT = "URGENT"
    const val HEARTBEAT = "HEARTBEAT"

    val allPatterns: List<String> = listOf(DEFAULT, GENTLE, URGENT, HEARTBEAT)

    fun getWaveform(pattern: String): LongArray {
        return when (pattern) {
            GENTLE -> longArrayOf(0, 250, 1200)
            URGENT -> longArrayOf(0, 300, 150, 300, 150, 500, 400)
            HEARTBEAT -> longArrayOf(0, 150, 120, 250, 900)
            else -> longArrayOf(0, 500, 1000)
        }
    }
}
