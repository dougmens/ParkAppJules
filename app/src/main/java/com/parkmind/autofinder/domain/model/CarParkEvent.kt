package com.parkmind.autofinder.domain.model

data class CarParkEvent(
    val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val address: String? = null,
    val notes: String? = null
)
