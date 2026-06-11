package com.biolagoon.monitor.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.ui.theme.*

@Composable
fun MetricCard(
    label: String,
    value: String,
    unit: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier  = modifier,
        shape     = MaterialTheme.shapes.large,
        color     = SurfaceContainerLowest,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Secondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text  = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text     = value,
                    style    = MaterialTheme.typography.headlineSmall,
                    color    = Primary,
                    modifier = Modifier.alignByBaseline()
                )
                Text(
                    text     = unit,
                    style    = MaterialTheme.typography.labelMedium,
                    color    = Outline,
                    modifier = Modifier.alignByBaseline()
                )
            }
        }
    }
}
