package com.biolagoon.monitor.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class LiveMeasurementDto(
    val temperature: Double,
    val ph: Double,
    val turbidity: Double,
    val dissolved_oxygen: Double
)