package com.biolagoon.monitor.data.model

import kotlinx.datetime.Instant

data class SensorReading(
    val temperatureC: Double,      // °C
    val pH: Double,                // 0–14
    val turbidityNtu: Double,      // NTU
    val inferredOxygenMgL: Double, // salida del modelo, usado solo para status y alertas
    val timestamp: Instant
)
