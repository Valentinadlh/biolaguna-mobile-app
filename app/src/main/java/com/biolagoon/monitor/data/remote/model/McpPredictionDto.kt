package com.biolagoon.monitor.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class McpRequest(
    val method: String = "tools/call",
    val params: McpParams
)

@Serializable
data class McpParams(

    @SerialName("_meta")
    val meta: McpMeta =
        McpMeta(),

    val arguments:
    McpArguments,

    val name: String =
        "predict_hypoxia_risk"
)

@Serializable
data class McpMeta(
    val progressToken: Int = 1
)

@Serializable
data class McpArguments(
    val device_id: String
)

@Serializable
data class McpResponse(
    val content:
    List<McpContent>
)

@Serializable
data class McpContent(
    val text: String
)

@Serializable
data class PredictionPayload(

    val device_id: String,

    val sensor_data:
    SensorDataDto,

    val ai_prediction:
    AiPredictionDto
)

@Serializable
data class SensorDataDto(
    val temperature: Double,
    val ph: Double,
    val turbidity: Double,
    val timestamp: String? = null
)

@Serializable
data class AiPredictionDto(
    val oxigeno_disuelto_mg_l: Double,
    val probabilidad_riesgo: Double,
    val estado_semaforo: String
)