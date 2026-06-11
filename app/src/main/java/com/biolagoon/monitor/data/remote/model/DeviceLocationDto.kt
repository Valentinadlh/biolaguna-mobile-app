package com.biolagoon.monitor.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class DeviceLocationDto(
    val device_id: String,
    val lat: Double,
    val lon: Double
)