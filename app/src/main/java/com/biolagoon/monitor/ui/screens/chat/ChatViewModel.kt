package com.biolagoon.monitor.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biolagoon.monitor.data.model.Buoy
import com.biolagoon.monitor.data.model.ChatMessage
import com.biolagoon.monitor.data.repository.BuoyRepository
import com.biolagoon.monitor.data.repository.ChatRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val allBuoys: List<Buoy> = emptyList(),
    val selectedBuoyIds: Set<String> = emptySet(),
    val inputText: String = "",
    val isLoading: Boolean = false
)

class ChatViewModel(
    private val chatRepo: ChatRepository,
    private val buoyRepo: BuoyRepository
) : ViewModel() {

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    private val _inputText   = MutableStateFlow("")
    private val _isLoading   = MutableStateFlow(false)

    val uiState: StateFlow<ChatUiState> = combine(
        chatRepo.messages(),
        // Only re-emit when buoys are added/removed/renamed — ignore sensor oscillations
        buoyRepo.allBuoys().distinctUntilChanged { old, new ->
            old.size == new.size && old.zip(new).all { (a, b) -> a.id == b.id && a.name == b.name }
        },
        _selectedIds,
        _inputText,
        _isLoading
    ) { messages, buoys, selected, input, loading ->
        ChatUiState(messages, buoys, selected, input, loading)
    }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChatUiState())

    fun onInputChange(text: String) { _inputText.value = text }

    fun toggleBuoy(buoyId: String) {
        _selectedIds.update { ids ->
            if (buoyId in ids) ids - buoyId else ids + buoyId
        }
    }

    fun sendMessage() {
        val text = _inputText.value.trim()
        if (text.isBlank()) return
        _inputText.value = ""
        _isLoading.value = true
        viewModelScope.launch {
            chatRepo.sendMessage(text, _selectedIds.value.toList())
            _isLoading.value = false
        }
    }
}
