package com.biolagoon.monitor.ui.screens.chat

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biolagoon.monitor.navigation.Destination
import com.biolagoon.monitor.ui.components.BioBottomBar
import com.biolagoon.monitor.ui.screens.chat.components.BuoyMultiSelector
import com.biolagoon.monitor.ui.screens.chat.components.MessageBubble
import com.biolagoon.monitor.ui.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onNavigate: (Destination) -> Unit,
    currentDestination: Destination = Destination.Chat
) {
    val uiState   by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Scaffold(
        modifier            = Modifier.imePadding(),
        containerColor      = SurfaceContainerLow,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Column {
                // ── Composer ─────────────────────────────────────────────────
                Surface(color = Surface, tonalElevation = 0.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment      = Alignment.CenterVertically,
                        horizontalArrangement  = Arrangement.spacedBy(8.dp)
                    ) {
                        TextField(
                            value         = uiState.inputText,
                            onValueChange = viewModel::onInputChange,
                            placeholder   = {
                                Text(
                                    "Haz una pregunta sobre las boyas…",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            singleLine = false,
                            maxLines   = 4,
                            shape      = RoundedCornerShape(24.dp),
                            colors     = TextFieldDefaults.colors(
                                focusedContainerColor      = SurfaceContainerLowest,
                                unfocusedContainerColor    = SurfaceContainerLowest,
                                focusedIndicatorColor      = androidx.compose.ui.graphics.Color.Transparent,
                                unfocusedIndicatorColor    = androidx.compose.ui.graphics.Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        FloatingActionButton(
                            onClick        = viewModel::sendMessage,
                            containerColor = Secondary,
                            contentColor   = OnSecondary,
                            modifier       = Modifier.size(48.dp),
                            elevation      = FloatingActionButtonDefaults.elevation(0.dp, 0.dp)
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    color       = OnSecondary,
                                    modifier    = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.Send, "Enviar")
                            }
                        }
                    }
                }
                BioBottomBar(currentDestination = currentDestination, onNavigate = onNavigate)
            }
        }
    ) { padding ->
        LazyColumn(
            state          = listState,
            modifier       = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // ── Header ────────────────────────────────────────────────────────
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 16.dp)
                ) {
                    Text(
                        text  = "Asistente de Chat",
                        style = MaterialTheme.typography.displaySmall,
                        color = Primary
                    )
                    Text(
                        text  = "Bio-Laguna IA",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Outline
                    )
                }
            }

            // ── Selector de boyas ─────────────────────────────────────────────
            stickyHeader {
                Surface(color = SurfaceContainerLow, tonalElevation = 0.dp) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text     = "Selecciona las boyas a consultar",
                            style    = MaterialTheme.typography.labelSmall,
                            color    = Outline,
                            modifier = Modifier.padding(start = 20.dp, top = 8.dp)
                        )
                        BuoyMultiSelector(
                            buoys       = uiState.allBuoys,
                            selectedIds = uiState.selectedBuoyIds,
                            onToggle    = viewModel::toggleBuoy,
                            modifier    = Modifier.padding(vertical = 8.dp)
                        )
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.3f))
                    }
                }
            }

            // ── Placeholder vacío ─────────────────────────────────────────────
            if (uiState.messages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Selecciona una o más boyas y haz tu primera pregunta.",
                            style     = MaterialTheme.typography.bodyMedium,
                            color     = Outline,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // ── Mensajes ──────────────────────────────────────────────────────
            items(uiState.messages, key = { it.id }) { msg ->
                MessageBubble(
                    message  = msg,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}
