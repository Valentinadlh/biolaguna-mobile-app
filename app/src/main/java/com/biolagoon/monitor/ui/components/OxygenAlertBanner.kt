package com.biolagoon.monitor.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.data.model.BuoyStatus
import com.biolagoon.monitor.ui.theme.*

@Composable
fun OxygenAlertBanner(
    status: BuoyStatus,
    oxygenMgL: Double,
    modifier: Modifier = Modifier
) {
    if (status == BuoyStatus.STABLE) return

    val (bg, fg, icon, message) = when (status) {
        BuoyStatus.CRITICAL -> Quadruple(ErrorContainer, Error, Icons.Filled.Warning,
            "O₂ CRÍTICO: ${"%.1f".format(oxygenMgL)} mg/L — Riesgo de mortandad masiva")
        else -> Quadruple(WarningContainer, Warning, Icons.Filled.Warning,
            "O₂ bajo: ${"%.1f".format(oxygenMgL)} mg/L — Se recomienda intervención")
    }

    Surface(
        shape    = RoundedCornerShape(16.dp),
        color    = bg,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Text(
                text  = message,
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
