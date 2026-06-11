package com.biolagoon.monitor.ui.screens.chat.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.data.model.ChatMessage
import com.biolagoon.monitor.data.model.MessageRole
import com.biolagoon.monitor.ui.theme.*

@Composable
fun MessageBubble(message: ChatMessage, modifier: Modifier = Modifier) {
    val isUser = message.role == MessageRole.USER

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = if (isUser)
                RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomStart = 32.dp, bottomEnd = 4.dp)
            else
                RoundedCornerShape(topStart = 4.dp, topEnd = 32.dp, bottomStart = 32.dp, bottomEnd = 32.dp),
            color = if (isUser) PrimaryContainer else SurfaceContainerLowest,
            tonalElevation = 0.dp,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text     = message.text,
                style    = MaterialTheme.typography.bodyMedium,
                color    = if (isUser) PrimaryFixed else OnSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}
