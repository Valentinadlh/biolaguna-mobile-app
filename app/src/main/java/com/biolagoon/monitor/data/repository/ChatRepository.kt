package com.biolagoon.monitor.data.repository

import com.biolagoon.monitor.data.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun messages(): Flow<List<ChatMessage>>
    suspend fun sendMessage(text: String, selectedBuoyIds: List<String>)
    fun clearHistory()
}
