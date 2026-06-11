package com.biolagoon.monitor.data.repository

import android.util.Log
import com.biolagoon.monitor.data.model.ChatMessage
import com.biolagoon.monitor.data.model.MessageRole
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class VercelChatRepository : ChatRepository {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val _messages =
        MutableStateFlow(
            listOf(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = MessageRole.ASSISTANT,
                    text = "¡Hola! ¿En qué te puedo asesorar frente al monitoreo de agua de hoy?",
                    timestamp = Clock.System.now()
                )
            )
        )

    override fun messages():
            Flow<List<ChatMessage>> = _messages

    private val client =
        HttpClient(OkHttp) {

            install(HttpTimeout) {

                requestTimeoutMillis =
                    120_000

                connectTimeoutMillis =
                    60_000

                socketTimeoutMillis =
                    120_000
            }
        }

    override suspend fun sendMessage(
        text: String,
        selectedBuoyIds: List<String>
    ) {

        val userMessage =
            ChatMessage(
                id = UUID.randomUUID().toString(),
                role = MessageRole.USER,
                text = text,
                timestamp = Clock.System.now(),
                referencedBuoyIds =
                    selectedBuoyIds
            )

        _messages.update {
            it + userMessage
        }

        val assistantId =
            UUID.randomUUID().toString()

        // Placeholder message
        _messages.update {
            it + ChatMessage(
                id = assistantId,
                role = MessageRole.ASSISTANT,
                text = "",
                timestamp = Clock.System.now(),
                referencedBuoyIds =
                    selectedBuoyIds
            )
        }

        try {

            val payloadMessages =
                _messages.value.map {

                    mapOf(
                        "role" to
                                if (
                                    it.role ==
                                    MessageRole.USER
                                ) {
                                    "user"
                                } else {
                                    "assistant"
                                },

                        "content" to
                                it.text
                    )
                }

            val requestBody =
                json.encodeToString(
                    mapOf(
                        "messages" to
                                payloadMessages
                    )
                )

            val response =
                client.post(
                    "https://bio-laguna-web.vercel.app/api/chat"
                ) {

                    contentType(
                        ContentType.Application.Json
                    )

                    setBody(
                        requestBody
                    )
                }

            if (
                !response.status.isSuccess()
            ) {

                throw Exception(
                    "HTTP ${response.status.value}"
                )
            }

            val channel:
                    ByteReadChannel =
                response.bodyAsChannel()

            while (
                !channel.isClosedForRead
            ) {

                val line =
                    channel.readUTF8Line()
                        ?: continue

                Log.d(
                    "CHAT_STREAM",
                    line
                )

                when {

                    line.startsWith(
                        "0:"
                    ) -> {

                        try {

                            val textChunk =
                                json.decodeFromString<String>(
                                    line.substring(
                                        2
                                    )
                                )

                            _messages.update {
                                it.map { msg ->

                                    if (
                                        msg.id ==
                                        assistantId
                                    ) {

                                        msg.copy(
                                            text =
                                                msg.text +
                                                        textChunk
                                        )

                                    } else msg
                                }
                            }

                        } catch (
                            e: Exception
                        ) {

                            Log.e(
                                "CHAT_PARSE",
                                e.stackTraceToString()
                            )
                        }
                    }

                    line.startsWith(
                        "3:"
                    ) -> {

                        _messages.update {
                            it.map { msg ->

                                if (
                                    msg.id ==
                                    assistantId
                                ) {

                                    msg.copy(
                                        text =
                                            "Error del sistema."
                                    )

                                } else msg
                            }
                        }
                    }
                }
            }

        } catch (
            e: Exception
        ) {

            Log.e(
                "CHAT_ERROR",
                e.stackTraceToString()
            )

            _messages.update {
                it.map { msg ->

                    if (
                        msg.id ==
                        assistantId
                    ) {

                        msg.copy(
                            text =
                                "Error de red al conectar con el servidor."
                        )

                    } else msg
                }
            }
        }
    }

    override fun clearHistory() {

        _messages.value =
            emptyList()
    }
}