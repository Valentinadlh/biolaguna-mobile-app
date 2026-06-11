package com.biolagoon.monitor.ui.screens.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biolagoon.monitor.navigation.Destination
import com.biolagoon.monitor.ui.components.BioBottomBar
import com.biolagoon.monitor.ui.components.SearchField
import com.biolagoon.monitor.ui.screens.map.components.BuoyInfoSheet
import com.biolagoon.monitor.ui.screens.map.components.OsmMapView
import com.biolagoon.monitor.ui.theme.*

@Composable
fun MapScreen(
    viewModel: MapViewModel,
    onNavigate: (Destination) -> Unit,
    currentDestination: Destination = Destination.Map
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {

        OsmMapView(
            buoys         = uiState.filteredBuoys,
            onBuoyClick   = viewModel::selectBuoy,
            focusLocation = uiState.focusLocation,
            modifier      = Modifier.fillMaxSize()
        )

        // ── Header flotante con gradiente glass ───────────────────────────────
        val headerGradient = remember {
            Brush.verticalGradient(
                0.00f to Color(0xFF001E35).copy(alpha = 0.97f),
                0.38f to Color(0xFF003D52).copy(alpha = 0.91f),
                0.68f to Color(0xFF00677F).copy(alpha = 0.52f),
                1.00f to Color.Transparent
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(headerGradient)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 48.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text  = "Vista de Mapa",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnPrimary
                )
                SearchField(
                    value            = uiState.searchQuery,
                    onValueChange    = viewModel::onSearchChange,
                    placeholder      = "Buscar boya…",
                    containerColor   = Color.White.copy(alpha = 0.14f),
                    contentColor     = OnPrimary,
                    placeholderColor = OnPrimary.copy(alpha = 0.55f),
                    modifier         = Modifier.fillMaxWidth()
                )
            }
        }

        // ── Bottom navigation ─────────────────────────────────────────────────
        BioBottomBar(
            currentDestination = currentDestination,
            onNavigate         = onNavigate,
            modifier           = Modifier.align(Alignment.BottomCenter)
        )
    }

    // ── Bottom Sheet — info de boya ───────────────────────────────────────────
    uiState.selectedBuoy?.let { buoy ->
        BuoyInfoSheet(
            buoy             = buoy,
            onDismiss        = { viewModel.selectBuoy(null) },
            onToggleFavorite = { viewModel.toggleFavorite(buoy.id) }
        )
    }
}
