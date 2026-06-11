package com.biolagoon.monitor.ui.screens.mybuoys

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biolagoon.monitor.data.model.Buoy
import com.biolagoon.monitor.navigation.Destination
import com.biolagoon.monitor.ui.components.*
import com.biolagoon.monitor.ui.theme.*

@Composable
fun MyBuoysScreen(
    viewModel: MyBuoysViewModel,
    onNavigate: (Destination) -> Unit,
    currentDestination: Destination =
        Destination.MyBuoys,
    onViewOnMap: (
        buoyId: String
    ) -> Unit = {}
) {

    val owned by
    viewModel.ownedBuoys
        .collectAsStateWithLifecycle()

    val favorites by
    viewModel.favoriteBuoys
        .collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshOwnedBuoys()
    }

    var buoyToDelete by remember {
        mutableStateOf<String?>(null)
    }

    // CONFIRM DIALOG
    buoyToDelete?.let { buoyId ->

        AlertDialog(
            onDismissRequest = {
                buoyToDelete = null
            },

            title = {
                Text("Eliminar boya")
            },

            text = {
                Text(
                    "¿Seguro que deseas eliminar esta boya? Esta acción no se puede deshacer."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.deleteBuoy(
                            buoyId
                        )

                        buoyToDelete =
                            null
                    }
                ) {

                    Text(
                        "Eliminar",
                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        buoyToDelete =
                            null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        containerColor =
            SurfaceContainerLow,

        contentWindowInsets =
            WindowInsets(0),

        bottomBar = {

            BioBottomBar(
                currentDestination =
                    currentDestination,

                onNavigate =
                    onNavigate
            )
        },

        floatingActionButton = {

            ExtendedFloatingActionButton(
                onClick = {

                    onNavigate(
                        Destination.AddBuoy
                    )
                },

                icon = {

                    Icon(
                        Icons.Filled.AddCircle,
                        null
                    )
                },

                text = {
                    Text("Nueva Boya")
                },

                containerColor =
                    Primary,

                contentColor =
                    OnPrimary
            )
        },

        floatingActionButtonPosition =
            FabPosition.End

    ) { padding ->

        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),

            contentPadding =
                PaddingValues(
                    bottom = 24.dp
                )
        ) {

            // HEADER
            item {

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(
                                Surface
                            )
                            .windowInsetsPadding(
                                WindowInsets.statusBars
                            )
                            .padding(
                                start = 24.dp,
                                end = 24.dp,
                                top = 16.dp,
                                bottom = 24.dp
                            )
                ) {

                    Text(
                        text =
                            "Mis Boyas",

                        style =
                            MaterialTheme
                                .typography
                                .displaySmall,

                        color =
                            Primary
                    )

                    Text(
                        text =
                            "Boyas registradas y favoritos",

                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium,

                        color =
                            Outline
                    )
                }
            }

            // OWNED
            item {

                SectionHeader(
                    title =
                        "Mis Boyas Registradas",

                    modifier =
                        Modifier.padding(
                            top = 24.dp,
                            bottom = 12.dp
                        )
                )
            }

            if (owned.isEmpty()) {

                item {

                    EmptyState(
                        icon =
                            Icons.Filled.Anchor,

                        message =
                            "Aún no tienes boyas registradas.\nPresiona el botón para agregar una."
                    )
                }

            } else {

                items(
                    owned,
                    key = { it.id }
                ) { buoy ->

                    BuoyCard(
                        buoy = buoy,

                        onToggleFavorite = {

                            viewModel
                                .toggleFavorite(
                                    buoy.id
                                )
                        },

                        onDelete = {

                            buoyToDelete =
                                buoy.id
                        },

                        onViewOnMap =
                            onViewOnMap,

                        modifier =
                            Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            )
                    )
                }
            }

            // FAVORITES
            item {

                SectionHeader(
                    title =
                        "Boyas Favoritas",

                    modifier =
                        Modifier.padding(
                            top = 32.dp,
                            bottom = 12.dp
                        )
                )
            }

            if (favorites.isEmpty()) {

                item {

                    EmptyState(
                        icon =
                            Icons.Outlined
                                .FavoriteBorder,

                        message =
                            "Marca boyas como favoritas desde el mapa para verlas aquí."
                    )
                }

            } else {

                items(
                    favorites,
                    key = {
                        "fav_${it.id}"
                    }
                ) { buoy ->

                    FavoriteBuoyRow(
                        buoy = buoy,

                        onRemoveFavorite = {

                            viewModel
                                .toggleFavorite(
                                    buoy.id
                                )
                        },

                        modifier =
                            Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 4.dp
                            )
                    )
                }
            }

            item {

                Spacer(
                    Modifier.height(
                        80.dp
                    )
                )
            }
        }
    }
}

@Composable
private fun FavoriteBuoyRow(
    buoy: Buoy,
    onRemoveFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier =
            modifier.fillMaxWidth(),

        shape =
            MaterialTheme.shapes.medium,

        color =
            SurfaceContainerLowest
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column(
                modifier =
                    Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(2.dp)
            ) {

                Text(
                    buoy.name,

                    style =
                        MaterialTheme
                            .typography
                            .titleSmall,

                    color =
                        Primary
                )

                Text(
                    buoy.environment,

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        Outline
                )

                if (
                    buoy.location.lat != 0.0 ||
                    buoy.location.lon != 0.0
                ) {

                    Text(
                        buoy.location
                            .formatted(),

                        style =
                            MaterialTheme
                                .typography
                                .labelSmall,

                        color =
                            OutlineVariant
                    )
                }
            }

            Spacer(
                Modifier.width(8.dp)
            )

            StatusBadge(
                buoy.status
            )

            Spacer(
                Modifier.width(8.dp)
            )

            IconButton(
                onClick =
                    onRemoveFavorite
            ) {

                Icon(
                    Icons.Filled.Favorite,
                    contentDescription =
                        "Quitar favorito",
                    tint = Error
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    icon:
    androidx.compose.ui.graphics
    .vector.ImageVector,

    message: String
) {

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(32.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Icon(
            icon,
            contentDescription =
                null,

            tint =
                OutlineVariant,

            modifier =
                Modifier.size(48.dp)
        )

        Text(
            message,

            style =
                MaterialTheme
                    .typography
                    .bodyMedium,

            color =
                Outline,

            textAlign =
                TextAlign.Center
        )
    }
}