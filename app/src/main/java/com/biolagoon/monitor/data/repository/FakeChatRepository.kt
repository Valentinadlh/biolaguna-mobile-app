package com.biolagoon.monitor.data.repository

import com.biolagoon.monitor.data.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.datetime.Clock
import java.util.UUID

class FakeChatRepository(
    private val buoyRepo: BuoyRepository
) : ChatRepository {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())

    override fun messages(): Flow<List<ChatMessage>> = _messages

    override suspend fun sendMessage(text: String, selectedBuoyIds: List<String>) {
        val userMsg = ChatMessage(
            id                = UUID.randomUUID().toString(),
            role              = MessageRole.USER,
            text              = text,
            timestamp         = Clock.System.now(),
            referencedBuoyIds = selectedBuoyIds
        )
        _messages.update { it + userMsg }

        delay(900L) // simula latencia del modelo

        val buoys = buoyRepo.allBuoys()
            .first()
            .filter { it.id in selectedBuoyIds }

        val response = buildResponse(text.lowercase(), buoys)

        _messages.update {
            it + ChatMessage(
                id        = UUID.randomUUID().toString(),
                role      = MessageRole.ASSISTANT,
                text      = response,
                timestamp = Clock.System.now(),
                referencedBuoyIds = selectedBuoyIds
            )
        }
    }

    override fun clearHistory() { _messages.value = emptyList() }

    private fun buildResponse(query: String, buoys: List<Buoy>): String {
        if (buoys.isEmpty()) {
            return "Por favor selecciona al menos una boya para que pueda analizar los datos."
        }

        val buoyLines = buoys.joinToString("\n") { b ->
            val r = b.latest
            val o2Status = when (b.status) {
                BuoyStatus.STABLE         -> "óptimo (${r.inferredOxygenMgL.fmt()} mg/L)"
                BuoyStatus.WARNING_LOW_O2 -> "⚠️ bajo (${r.inferredOxygenMgL.fmt()} mg/L) — requiere atención"
                BuoyStatus.CRITICAL       -> "🚨 CRÍTICO (${r.inferredOxygenMgL.fmt()} mg/L) — riesgo de mortandad"
                BuoyStatus.OFFLINE        -> "sin datos"
            }
            "• **${b.name}** (${b.id}): Temp ${r.temperatureC.fmt()}°C | pH ${r.pH.fmt()} | Turbidez ${r.turbidityNtu.fmt()} NTU | O₂ inferido $o2Status"
        }

        return when {
            "oxígeno" in query || "oxygen" in query || "o2" in query ->
                "Estado del oxígeno disuelto (inferido) en las boyas seleccionadas:\n\n$buoyLines\n\n" +
                "El O₂ se infiere a partir de la temperatura, el pH y la turbidez mediante el modelo de Bio-Laguna. " +
                "Un valor por encima de 6 mg/L es seguro para la mayoría de las especies de peces."

            "temperatura" in query || "temp" in query ->
                "Lecturas de temperatura actuales:\n\n$buoyLines\n\n" +
                "Temperaturas superiores a 30°C aceleran el consumo de oxígeno y pueden estresar a los peces."

            "ph" in query || "acidez" in query ->
                "Valores de pH registrados:\n\n$buoyLines\n\n" +
                "El rango saludable para la mayoría de especies acuáticas es 6.5–8.5."

            "turbid" in query || "turbulencia" in query ->
                "Lecturas de turbidez:\n\n$buoyLines\n\n" +
                "La turbidez alta (>15 NTU) puede reducir la fotosíntesis del fitoplancton y, a largo plazo, disminuir el O₂ disuelto."

            "alerta" in query || "riesgo" in query || "peligro" in query -> {
                val alertas = buoys.filter { it.status != BuoyStatus.STABLE }
                if (alertas.isEmpty()) "Todas las boyas seleccionadas reportan condiciones estables. No hay alertas activas."
                else "Se detectaron alertas en las siguientes boyas:\n\n" +
                     alertas.joinToString("\n") { "• **${it.name}**: ${it.status.label()}" }
            }

            "comparar" in query || "compare" in query ->
                if (buoys.size < 2) "Selecciona al menos dos boyas para compararlas."
                else {
                    val sorted = buoys.sortedBy { it.latest.inferredOxygenMgL }
                    "Comparativa de boyas (menor a mayor O₂ inferido):\n\n$buoyLines\n\n" +
                    "La boya con menor O₂ es **${sorted.first().name}** (${sorted.first().latest.inferredOxygenMgL.fmt()} mg/L)."
                }

            else ->
                "Resumen general de las boyas seleccionadas:\n\n$buoyLines\n\n" +
                "Puedo responder preguntas sobre oxígeno, temperatura, pH, turbidez, alertas o comparativas entre boyas."
        }
    }

    private fun Double.fmt() = "%.2f".format(this)
}
