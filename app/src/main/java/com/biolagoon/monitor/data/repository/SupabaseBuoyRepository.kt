package com.biolagoon.monitor.data.repository

import android.util.Log
import com.biolagoon.monitor.data.model.*
import com.biolagoon.monitor.data.remote.SupabaseProvider
import com.biolagoon.monitor.data.remote.model.DeviceLocationDto
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock
import kotlinx.serialization.json.*

class SupabaseBuoyRepository : BuoyRepository {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val httpClient = HttpClient(OkHttp) {

        install(ContentNegotiation) {
            json(json)
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 60_000
            connectTimeoutMillis = 60_000
            socketTimeoutMillis = 60_000
        }
    }

    override fun allBuoys(): Flow<List<Buoy>> = flow {

        val devices =
            SupabaseProvider.client
                .postgrest
                .rpc("get_devices_latest_location")
                .decodeList<DeviceLocationDto>()

        emit(
            devices.map { dto ->

                Buoy(
                    id = dto.device_id,

                    name = dto.device_id
                        .replace("_", " ")
                        .replaceFirstChar {
                            it.uppercase()
                        },

                    environment = "Bio-Laguna",

                    location = LatLon(
                        dto.lat,
                        dto.lon
                    ),

                    owned = true,
                    favorite = false,

                    latest = SensorReading(
                        temperatureC = Double.NaN,
                        pH = Double.NaN,
                        turbidityNtu = Double.NaN,
                        inferredOxygenMgL = Double.NaN,
                        timestamp = Clock.System.now()
                    ),

                    status = BuoyStatus.STABLE,

                    riskProbability = null,
                    trafficLight = null,
                    isLoading = false,
                    error = null
                )
            }
        )
    }

    override fun ownedBuoys(): Flow<List<Buoy>> = flow {

        // 1. Obtener devices registradas
        val devices =
            SupabaseProvider.client
                .postgrest["devices"]
                .select()
                .decodeList<JsonObject>()

        // 2. Obtener últimas ubicaciones válidas
        val locations =
            SupabaseProvider.client
                .postgrest
                .rpc("get_devices_latest_location")
                .decodeList<DeviceLocationDto>()

        // 3. Map rápido por device_id
        val locationMap =
            locations.associateBy {
                it.device_id
            }

        emit(
            devices.map { device ->

                val deviceId =
                    device["device_id"]
                        ?.jsonPrimitive
                        ?.content ?: ""

                val name =
                    device["name"]
                        ?.jsonPrimitive
                        ?.content ?: deviceId

                // Buscar GPS si existe
                val gps =
                    locationMap[deviceId]

                Buoy(
                    id = deviceId,

                    name = name,

                    environment =
                        "Bio-Laguna",

                    location =
                        if (gps != null)
                            LatLon(
                                gps.lat,
                                gps.lon
                            )
                        else
                            LatLon(
                                0.0,
                                0.0
                            ),

                    owned = true,
                    favorite = false,

                    latest = SensorReading(
                        temperatureC =
                            Double.NaN,

                        pH =
                            Double.NaN,

                        turbidityNtu =
                            Double.NaN,

                        inferredOxygenMgL =
                            Double.NaN,

                        timestamp =
                            Clock.System.now()
                    ),

                    status =
                        if (gps != null)
                            BuoyStatus.STABLE
                        else
                            BuoyStatus.OFFLINE,

                    riskProbability =
                        null,

                    trafficLight =
                        null,

                    isLoading =
                        false,

                    error =
                        null
                )
            }
        )
    }

    override suspend fun getLatestReading(
        deviceId: String
    ): Buoy? {

        val baseBuoy =
            ownedBuoys().let { flow ->

                var buoy: Buoy? = null

                flow.collect {
                    buoy = it.find { b ->
                        b.id == deviceId
                    }
                }

                buoy
            } ?: return null

        return try {

            // ==========================
            // 1. Verificar si hay datos
            // ==========================
            val hasMeasurements =
                SupabaseProvider.client
                    .postgrest["live_measurements"]
                    .select(
                        Columns.list("device_id")
                    ) {
                        filter {
                            eq(
                                "device_id",
                                deviceId
                            )
                        }

                        limit(1)
                    }
                    .decodeList<JsonObject>()

            // Boya nueva sin datos
            if (hasMeasurements.isEmpty()) {

                return baseBuoy.copy(

                    latest = SensorReading(
                        temperatureC = Double.NaN,
                        pH = Double.NaN,
                        turbidityNtu = Double.NaN,
                        inferredOxygenMgL = Double.NaN,
                        timestamp =
                            Clock.System.now()
                    ),

                    status =
                        BuoyStatus.OFFLINE,

                    trafficLight =
                        null,

                    riskProbability =
                        null,

                    isLoading =
                        false,

                    error =
                        null
                )
            }

            // ==========================
            // 2. Consultar MCP
            // ==========================
            val requestBody = """
            {
              "jsonrpc":"2.0",
              "id":1,
              "method":"tools/call",
              "params":{
                "_meta":{
                  "progressToken":1
                },
                "arguments":{
                  "device_id":"$deviceId"
                },
                "name":"predict_hypoxia_risk"
              }
            }
            """.trimIndent()

            val response =
                httpClient.post(
                    "https://hndrgczzvwuwarxgafra.supabase.co/functions/v1/mcp-server/mcp"
                ) {

                    contentType(
                        ContentType.Application.Json
                    )

                    accept(
                        ContentType.Application.Json
                    )

                    setBody(requestBody)
                }

            val rawResponse =
                response.bodyAsText()

            Log.d(
                "MCP_RESPONSE",
                rawResponse
            )

            val root =
                json.parseToJsonElement(
                    rawResponse
                ).jsonObject

            val textValue =
                root["result"]
                    ?.jsonObject
                    ?.get("content")
                    ?.jsonArray
                    ?.firstOrNull()
                    ?.jsonObject
                    ?.get("text")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?: return baseBuoy.copy(
                        isLoading = false,
                        error = "Respuesta MCP inválida"
                    )

            val payload =
                json.parseToJsonElement(
                    textValue
                ).jsonObject

            val sensor =
                payload["sensor_data"]
                    ?.jsonObject
                    ?: return baseBuoy

            val prediction =
                payload["ai_prediction"]
                    ?.jsonObject
                    ?: return baseBuoy

            val temperature =
                sensor["temperature"]
                    ?.jsonPrimitive
                    ?.double ?: Double.NaN

            val ph =
                sensor["ph"]
                    ?.jsonPrimitive
                    ?.double ?: Double.NaN

            val turbidity =
                sensor["turbidity"]
                    ?.jsonPrimitive
                    ?.double ?: Double.NaN

            val oxygen =
                prediction["oxigeno_disuelto_mg_l"]
                    ?.jsonPrimitive
                    ?.double ?: Double.NaN

            val riskProbability =
                prediction["probabilidad_riesgo"]
                    ?.jsonPrimitive
                    ?.double

            val semaphore =
                prediction["estado_semaforo"]
                    ?.jsonPrimitive
                    ?.contentOrNull ?: ""

            val status = when {

                "VERDE" in semaphore ->
                    BuoyStatus.STABLE

                "AMARILLO" in semaphore ->
                    BuoyStatus.WARNING_LOW_O2

                "ROJO" in semaphore ->
                    BuoyStatus.CRITICAL

                else ->
                    BuoyStatus.OFFLINE
            }

            baseBuoy.copy(

                latest = SensorReading(
                    temperatureC = temperature,
                    pH = ph,
                    turbidityNtu = turbidity,
                    inferredOxygenMgL = oxygen,
                    timestamp =
                        Clock.System.now()
                ),

                status = status,

                riskProbability =
                    riskProbability,

                trafficLight =
                    semaphore,

                isLoading =
                    false,

                error =
                    null
            )

        } catch (e: Exception) {

            Log.e(
                "MCP_ERROR",
                e.stackTraceToString()
            )

            baseBuoy.copy(
                status =
                    BuoyStatus.OFFLINE,

                isLoading =
                    false,

                error =
                    "Sin conexión"
            )
        }
    }

    override fun favoriteBuoys():
            Flow<List<Buoy>> =
        flow {
            emit(emptyList())
        }

    override suspend fun addBuoy(
        code: String
    ): Result<Buoy> {

        return try {

            val parts =
                code.split("|||")

            val deviceId =
                parts.getOrNull(0)
                    ?.trim()
                    ?: ""

            val name =
                parts.getOrNull(1)
                    ?.trim()
                    ?: ""

            if (deviceId.isBlank()) {
                return Result.failure(
                    Exception("Ingresa un código")
                )
            }

            if (name.isBlank()) {
                return Result.failure(
                    Exception("Ingresa un nombre")
                )
            }

            if (deviceId.length > 15) {
                return Result.failure(
                    Exception(
                        "Máximo 15 caracteres"
                    )
                )
            }

            SupabaseProvider.client
                .postgrest["devices"]
                .insert(
                    mapOf(
                        "device_id" to deviceId,
                        "name" to name
                    )
                )

            Result.success(
                Buoy(
                    id = deviceId,
                    name = name,
                    environment = "Bio-Laguna",
                    location = LatLon(0.0, 0.0),

                    owned = true,
                    favorite = false,

                    latest = SensorReading(
                        temperatureC = Double.NaN,
                        pH = Double.NaN,
                        turbidityNtu = Double.NaN,
                        inferredOxygenMgL = Double.NaN,
                        timestamp =
                            Clock.System.now()
                    ),

                    status =
                        BuoyStatus.OFFLINE,

                    riskProbability =
                        null,

                    trafficLight =
                        null,

                    isLoading =
                        false,

                    error =
                        null
                )
            )

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message
                        ?: "Error registrando boya"
                )
            )
        }
    }

    override suspend fun deleteBuoy(
        buoyId: String
    ) {

        SupabaseProvider.client
            .postgrest["devices"]
            .delete {
                filter {
                    eq(
                        "device_id",
                        buoyId
                    )
                }
            }
    }

    override suspend fun toggleFavorite(
        buoyId: String
    ) {}
}