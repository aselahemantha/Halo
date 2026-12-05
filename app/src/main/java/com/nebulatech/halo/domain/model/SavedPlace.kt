package com.nebulatech.halo.domain.model

data class SavedPlace(
    val id: Long = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val category: String = "General",
    val createdDate: Long = System.currentTimeMillis()
)
