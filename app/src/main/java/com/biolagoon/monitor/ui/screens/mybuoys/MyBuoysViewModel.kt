package com.biolagoon.monitor.ui.screens.mybuoys

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biolagoon.monitor.data.repository.BuoyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MyBuoysViewModel(
    private val repo: BuoyRepository
) : ViewModel() {

    private val _ownedBuoys =
        MutableStateFlow(
            emptyList<com.biolagoon.monitor.data.model.Buoy>()
        )

    private val _favoriteBuoys =
        MutableStateFlow(
            emptyList<com.biolagoon.monitor.data.model.Buoy>()
        )

    val ownedBuoys =
        _ownedBuoys.asStateFlow()

    val favoriteBuoys =
        _favoriteBuoys.asStateFlow()

    private var pollingJob:
            Job? = null

    init {

        viewModelScope.launch {

            repo.ownedBuoys()
                .collect { buoys ->

                    _ownedBuoys.value =
                        buoys

                    refreshBuoys()
                }
        }

        viewModelScope.launch {

            repo.favoriteBuoys()
                .collect { buoys ->

                    _favoriteBuoys.value =
                        buoys
                }
        }

        startPolling()
    }

    private fun startPolling() {

        pollingJob?.cancel()

        pollingJob =
            viewModelScope.launch {

                while (true) {

                    refreshBuoys()

                    delay(15_000)
                }
            }
    }

    private suspend fun refreshBuoys() {

        val current =
            _ownedBuoys.value

        _ownedBuoys.value =
            current.map {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

        val updated =
            current.map { buoy ->

                try {

                    val latest =
                        repo.getLatestReading(
                            buoy.id
                        )

                    if (latest == null) {

                        buoy.copy(
                            isLoading = false,
                            error = null
                        )

                    } else {

                        buoy.copy(
                            latest =
                                latest.latest,

                            status =
                                latest.status,

                            riskProbability =
                                latest.riskProbability,

                            trafficLight =
                                latest.trafficLight,

                            isLoading = false,
                            error = null
                        )
                    }

                } catch (e: Exception) {

                    buoy.copy(
                        isLoading = false,
                        error =
                            "Error consultando IA"
                    )
                }
            }

        _ownedBuoys.value =
            updated
    }

    fun deleteBuoy(
        buoyId: String
    ) {

        viewModelScope.launch {

            try {

                repo.deleteBuoy(
                    buoyId
                )

                // Update inmediato UI
                _ownedBuoys.update {
                    it.filterNot { b ->
                        b.id == buoyId
                    }
                }

            } catch (_: Exception) {}
        }
    }

    fun toggleFavorite(
        buoyId: String
    ) {

        viewModelScope.launch {

            repo.toggleFavorite(
                buoyId
            )
        }
    }

    fun refreshOwnedBuoys() {

        viewModelScope.launch {

            repo.ownedBuoys()
                .first()
                .let { buoys ->

                    _ownedBuoys.value =
                        buoys
                }

            refreshBuoys()
        }
    }

    override fun onCleared() {

        pollingJob?.cancel()

        super.onCleared()
    }
}