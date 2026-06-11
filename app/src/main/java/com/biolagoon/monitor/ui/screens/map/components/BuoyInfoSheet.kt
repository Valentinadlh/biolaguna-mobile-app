package com.biolagoon.monitor.ui.screens.map.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.data.model.Buoy
import com.biolagoon.monitor.data.model.BuoyStatus
import com.biolagoon.monitor.ui.components.*
import com.biolagoon.monitor.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuoyInfoSheet(
    buoy: Buoy,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit
) {

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState =
            rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            ),

        containerColor =
            SurfaceContainerLow,

        dragHandle = {
            BottomSheetDefaults.DragHandle()
        }
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    bottom = 32.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        buoy.name,
                        style =
                            MaterialTheme.typography.titleLarge,
                        color = Primary
                    )

                    Text(
                        buoy.id,
                        style =
                            MaterialTheme.typography.labelSmall,
                        color = Outline
                    )
                }

                StatusBadge(
                    buoy.status
                )
            }

            // ─────────────────────────────────────
            // LOADING
            // ─────────────────────────────────────
            if (buoy.isLoading) {

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    CircularProgressIndicator()

                    Text(
                        "Consultando modelo IA..."
                    )
                }
            }

            // ─────────────────────────────────────
            // ERROR
            // ─────────────────────────────────────
            buoy.error?.let {

                Card(
                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.errorContainer
                        )
                ) {

                    Text(
                        text = it,
                        modifier =
                            Modifier.padding(16.dp)
                    )
                }
            }

            // ─────────────────────────────────────
            // ALERTA O2
            // No mostrar si OFFLINE
            // ─────────────────────────────────────
            if (
                buoy.latest
                    .inferredOxygenMgL
                    .isFinite() &&

                buoy.status !=
                BuoyStatus.STABLE &&

                buoy.status !=
                BuoyStatus.OFFLINE
            ) {

                OxygenAlertBanner(
                    status =
                        buoy.status,

                    oxygenMgL =
                        buoy.latest
                            .inferredOxygenMgL
                )
            }

            // ─────────────────────────────────────
            // COORDENADAS
            // ─────────────────────────────────────
            Row(
                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Icon(
                    Icons.Filled.LocationOn,
                    null,
                    tint = Outline,
                    modifier =
                        Modifier.size(14.dp)
                )

                Text(
                    buoy.location.formatted(),

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color = Outline
                )
            }

            // ─────────────────────────────────────
            // SENSOR METRICS
            // ─────────────────────────────────────
            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                MetricCard(
                    label = "Temperatura",

                    value =
                        buoy.latest
                            .temperatureC
                            .toDisplay(1),

                    unit = "°C",

                    icon =
                        Icons.Filled.Thermostat,

                    modifier =
                        Modifier.weight(1f)
                )

                MetricCard(
                    label = "pH",

                    value =
                        buoy.latest
                            .pH
                            .toDisplay(1),

                    unit = "pH",

                    icon =
                        Icons.Filled.WaterDrop,

                    modifier =
                        Modifier.weight(1f)
                )

                MetricCard(
                    label = "Turbidez",

                    value =
                        buoy.latest
                            .turbidityNtu
                            .toDisplay(1),

                    unit = "NTU",

                    icon =
                        Icons.Filled.Opacity,

                    modifier =
                        Modifier.weight(1f)
                )
            }

            // ─────────────────────────────────────
            // IA METRICS
            // ─────────────────────────────────────
            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                MetricCard(
                    label = "O₂ Disuelto",

                    value =
                        buoy.latest
                            .inferredOxygenMgL
                            .toDisplay(2),

                    unit = "mg/L",

                    icon =
                        Icons.Filled.Air,

                    modifier =
                        Modifier.weight(1f)
                )

                MetricCard(
                    label = "Riesgo",

                    value =
                        buoy.riskProbability
                            ?.let {
                                "%.2f%%"
                                    .format(
                                        it * 100
                                    )
                            }
                            ?: "N/A",

                    unit = "",

                    icon =
                        Icons.Filled.Warning,

                    modifier =
                        Modifier.weight(1f)
                )
            }

            // ─────────────────────────────────────
            // CHIP SEMAFORO
            // Solo si hay datos reales
            // ─────────────────────────────────────
            if (
                buoy.status !=
                BuoyStatus.OFFLINE
            ) {

                buoy.trafficLight?.let {

                    AssistChip(
                        onClick = {},
                        label = {
                            Text(it)
                        }
                    )
                }
            }

            // ─────────────────────────────────────
            // FAVORITOS
            // ─────────────────────────────────────
            PillButton(
                text =
                    if (buoy.favorite)
                        "Quitar de favoritos"
                    else
                        "Agregar a favoritos",

                onClick = {
                    onToggleFavorite()
                    onDismiss()
                },

                icon =
                    if (buoy.favorite)
                        Icons.Filled.Favorite
                    else
                        Icons.Outlined.FavoriteBorder,

                style =
                    if (buoy.favorite)
                        PillButtonStyle.SECONDARY
                    else
                        PillButtonStyle.PRIMARY,

                modifier =
                    Modifier.fillMaxWidth()
            )
        }
    }
}

private fun Double.toDisplay(
    decimals: Int
): String {

    return if (
        this.isNaN()
    ) {
        "N/A"
    } else {

        "%.${decimals}f"
            .format(this)
    }
}