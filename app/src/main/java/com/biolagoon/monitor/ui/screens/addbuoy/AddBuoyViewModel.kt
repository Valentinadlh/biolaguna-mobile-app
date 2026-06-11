package com.biolagoon.monitor.ui.screens.addbuoy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biolagoon.monitor.data.repository.BuoyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddBuoyUiState(
    val code: String = "",
    val name: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class AddBuoyViewModel(
    private val repo: BuoyRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            AddBuoyUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    fun onCodeChange(
        value: String
    ) {
        _uiState.update {
            it.copy(
                code = value.trim(),
                errorMessage = null
            )
        }
    }

    fun onNameChange(
        value: String
    ) {
        _uiState.update {
            it.copy(
                name = value.trim(),
                errorMessage = null
            )
        }
    }

    fun onQrScanned(
        raw: String
    ) {
        _uiState.update {
            it.copy(
                code = raw.trim()
            )
        }
    }

    fun registerBuoy() {

        val code =
            _uiState.value.code.trim()

        val name =
            _uiState.value.name.trim()

        if (code.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage =
                        "Ingresa un código"
                )
            }
            return
        }

        if (name.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage =
                        "Ingresa un nombre"
                )
            }
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            repo.addBuoy(
                "$code|||$name"
            ).fold(

                onSuccess = { buoy ->

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            code = "",
                            name = "",
                            successMessage =
                                "✓ Boya \"${buoy.name}\" registrada"
                        )
                    }
                },

                onFailure = { error ->

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage =
                                error.message
                                    ?: "Error desconocido"
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                successMessage = null,
                errorMessage = null
            )
        }
    }
}