package com.biolagoon.monitor.data.model

import kotlinx.datetime.Instant

enum class MessageRole { USER, ASSISTANT }

data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val text: String,
    val timestamp: Instant,
    val referencedBuoyIds: List<String> = emptyList()
)
