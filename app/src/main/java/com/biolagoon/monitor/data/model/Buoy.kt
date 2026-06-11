package com.biolagoon.monitor.data.model

data class Buoy(
    val id: String,
    val name: String,
    val environment: String,
    val location: LatLon,
    val owned: Boolean,
    val favorite: Boolean,
    val latest: SensorReading,
    val status: BuoyStatus,

    // NEW
    val riskProbability: Double? = null,
    val trafficLight: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)