package com.biolagoon.monitor.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.data.model.Buoy
import com.biolagoon.monitor.data.model.BuoyStatus
import com.biolagoon.monitor.ui.theme.*
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Composable
fun BuoyCard(
    buoy: Buoy,
    onToggleFavorite: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onViewOnMap: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {

    val hasRealData =
        buoy.status != BuoyStatus.OFFLINE &&
                buoy.latest.temperatureC.isFinite() &&
                buoy.latest.pH.isFinite() &&
                buoy.latest.turbidityNtu.isFinite()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SurfaceContainerLowest,
        tonalElevation = 0.dp
    ) {

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp),
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Icon(
                        imageVector =
                            Icons.Filled.Anchor,
                        contentDescription =
                            null,
                        tint = Primary,
                        modifier =
                            Modifier.size(20.dp)
                    )

                    Column {

                        Text(
                            text = buoy.name,
                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,
                            color = Primary
                        )

                        Text(
                            text = buoy.id,
                            style =
                                MaterialTheme
                                    .typography
                                    .labelSmall,
                            color = Outline
                        )
                    }
                }

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    StatusBadge(
                        status = buoy.status
                    )

                    if (onDelete != null) {

                        IconButton(
                            onClick = onDelete
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Filled.DeleteOutline,
                                contentDescription =
                                    "Eliminar boya",
                                tint =
                                    MaterialTheme
                                        .colorScheme
                                        .error
                                        .copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // LOADING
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

            // ERROR
            buoy.error?.let {

                Card(
                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme
                                    .colorScheme
                                    .errorContainer
                        )
                ) {

                    Text(
                        text = it,
                        modifier =
                            Modifier.padding(16.dp)
                    )
                }
            }

            // ALERTA O2
            if (
                hasRealData &&
                buoy.status !=
                BuoyStatus.STABLE
            ) {

                OxygenAlertBanner(
                    status =
                        buoy.status,
                    oxygenMgL =
                        buoy.latest
                            .inferredOxygenMgL
                )
            }

            // LOCATION
            if (
                buoy.location.lat != 0.0 ||
                buoy.location.lon != 0.0
            ) {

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
                        text =
                            buoy.location
                                .formatted(),
                        style =
                            MaterialTheme
                                .typography
                                .bodySmall,
                        color = Outline
                    )
                }
            }

            // PHYSICAL SENSORS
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
                            .safe1(),
                    unit = "°C",
                    icon =
                        Icons.Filled
                            .Thermostat,
                    modifier =
                        Modifier.weight(1f)
                )

                MetricCard(
                    label = "pH",
                    value =
                        buoy.latest.pH
                            .safe1(),
                    unit = "pH",
                    icon =
                        Icons.Filled
                            .WaterDrop,
                    modifier =
                        Modifier.weight(1f)
                )

                MetricCard(
                    label = "Turbidez",
                    value =
                        buoy.latest
                            .turbidityNtu
                            .safe1(),
                    unit = "NTU",
                    icon =
                        Icons.Filled
                            .Opacity,
                    modifier =
                        Modifier.weight(1f)
                )
            }

            // AI METRICS
            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                MetricCard(
                    label =
                        "O₂ Disuelto",
                    value =
                        buoy.latest
                            .inferredOxygenMgL
                            .safe2(),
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
                            ?.takeIf {
                                it.isFinite()
                            }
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

            buoy.trafficLight?.let {

                AssistChip(
                    onClick = {},
                    label = {
                        Text(it)
                    }
                )
            }

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                val timeLabel =
                    remember(
                        buoy.latest.timestamp
                    ) {
                        buoy.latest
                            .timestamp
                            .relativeLabel()
                    }

                Text(
                    text =
                        "Actualizado $timeLabel",
                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,
                    color = Outline
                )

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    if (
                        onViewOnMap != null &&
                        (
                                buoy.location.lat != 0.0 ||
                                        buoy.location.lon != 0.0
                                )
                    ) {

                        PillButton(
                            text =
                                "Ver en mapa",
                            onClick = {
                                onViewOnMap(
                                    buoy.id
                                )
                            },
                            style =
                                PillButtonStyle.GHOST,
                            icon =
                                Icons.Filled.Map
                        )
                    }

                    IconButton(
                        onClick =
                            onToggleFavorite
                    ) {

                        Icon(
                            imageVector =
                                if (
                                    buoy.favorite
                                )
                                    Icons.Filled.Favorite
                                else
                                    Icons.Outlined
                                        .FavoriteBorder,

                            contentDescription =
                                "Favorito",

                            tint =
                                if (
                                    buoy.favorite
                                )
                                    Error
                                else
                                    Outline
                        )
                    }
                }
            }
        }
    }
}

private fun Double.safe1(): String =
    if (this.isFinite())
        "%.1f".format(this)
    else
        "N/A"

private fun Double.safe2(): String =
    if (this.isFinite())
        "%.2f".format(this)
    else
        "N/A"

private fun Instant.relativeLabel(): String {

    val diff =
        Clock.System.now() - this

    return when {

        diff < 60.seconds ->
            "ahora"

        diff < 60.minutes ->
            "${diff.inWholeMinutes}m"

        diff < 24.hours ->
            "${diff.inWholeHours}h"

        else ->
            "${diff.inWholeDays}d"
    }
}