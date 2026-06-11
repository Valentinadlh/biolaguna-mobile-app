package com.biolagoon.monitor.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.data.model.BuoyStatus
import com.biolagoon.monitor.ui.theme.*

@Composable
fun StatusBadge(status: BuoyStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        BuoyStatus.STABLE         -> SurfaceContainerLow to Secondary
        BuoyStatus.WARNING_LOW_O2 -> WarningContainer to Warning
        BuoyStatus.CRITICAL       -> ErrorContainer to Error
        BuoyStatus.OFFLINE        -> SurfaceContainerHighest to Outline
    }

    Surface(
        shape    = RoundedCornerShape(40.dp),
        color    = bg,
        modifier = modifier
    ) {
        Text(
            text     = status.label(),
            style    = MaterialTheme.typography.labelSmall,
            color    = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
