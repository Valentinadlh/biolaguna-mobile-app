package com.biolagoon.monitor.ui.screens.chat.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.data.model.Buoy
import com.biolagoon.monitor.ui.theme.*

@Composable
fun BuoyMultiSelector(
    buoys: List<Buoy>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text  = "Boyas:",
            style = MaterialTheme.typography.labelMedium,
            color = Outline
        )
        buoys.forEach { buoy ->
            val selected = buoy.id in selectedIds
            Surface(
                onClick = { onToggle(buoy.id) },
                shape   = RoundedCornerShape(40.dp),
                color   = if (selected) SecondaryFixed else SurfaceVariant
            ) {
                Text(
                    text     = buoy.name,
                    style    = MaterialTheme.typography.labelMedium,
                    color    = if (selected) OnSecondaryFixed else OnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}
