package com.biolagoon.monitor.ui.screens.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biolagoon.monitor.data.model.Buoy
import com.biolagoon.monitor.data.model.LatLon
import com.biolagoon.monitor.data.repository.BuoyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MapUiState(
    val buoys: List<Buoy> = emptyList(),
    val filteredBuoys: List<Buoy> = emptyList(),
    val selectedBuoy: Buoy? = null,
    val searchQuery: String = "",
    val focusLocation: LatLon? = null
)

class MapViewModel(
    private val repo: BuoyRepository
) : ViewModel() {

    private val _searchQuery =
        MutableStateFlow("")

    private val _selectedBuoy =
        MutableStateFlow<Buoy?>(null)

    private val _focusBuoyId =
        MutableStateFlow<String?>(null)

    private var pollingJob:
            Job? = null

    val uiState: StateFlow<MapUiState> =
        combine(
            repo.allBuoys(),
            _searchQuery.debounce(300L),
            _selectedBuoy,
            _focusBuoyId
        ) { buoys, query, selected, focusId ->

            val filtered =
                if (query.isBlank()) {
                    buoys
                } else {
                    buoys.filter {

                        it.name.contains(
                            query,
                            ignoreCase = true
                        ) ||

                                it.id.contains(
                                    query,
                                    ignoreCase = true
                                )
                    }
                }

            val focusLocation =
                focusId?.let { id ->
                    buoys.find {
                        it.id == id
                    }?.location
                }

            MapUiState(
                buoys = buoys,
                filteredBuoys = filtered,
                selectedBuoy = selected,
                searchQuery = query,
                focusLocation = focusLocation
            )
        }
            .distinctUntilChanged()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                MapUiState()
            )

    fun onSearchChange(
        query: String
    ) {
        _searchQuery.value = query
    }

    fun selectBuoy(
        buoy: Buoy?
    ) {

        pollingJob?.cancel()

        _selectedBuoy.value =
            buoy?.copy(
                isLoading = true,
                error = null
            )

        if (buoy == null) return

        pollingJob =
            viewModelScope.launch {

                while (true) {

                    try {

                        val updated =
                            repo.getLatestReading(
                                buoy.id
                            )

                        if (updated != null) {

                            _selectedBuoy.value =
                                updated.copy(
                                    isLoading = false
                                )
                        }

                    } catch (e: Exception) {

                        _selectedBuoy.update {

                            it?.copy(
                                isLoading = false,
                                error =
                                    "Error consultando IA"
                            )
                        }
                    }

                    delay(
                        15_000
                    )
                }
            }
    }

    fun focusOnBuoy(
        buoyId: String
    ) {
        _focusBuoyId.value =
            buoyId
    }

    fun clearFocus() {
        _focusBuoyId.value =
            null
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

    override fun onCleared() {
        pollingJob?.cancel()
        super.onCleared()
    }
}