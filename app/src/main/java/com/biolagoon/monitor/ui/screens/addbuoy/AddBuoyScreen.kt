package com.biolagoon.monitor.ui.screens.addbuoy

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ExperimentalGetImage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biolagoon.monitor.navigation.Destination
import com.biolagoon.monitor.ui.components.*
import com.biolagoon.monitor.ui.screens.addbuoy.components.QrScannerPreview
import com.biolagoon.monitor.ui.theme.*

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalGetImage::class
)
@Composable
fun AddBuoyScreen(
    viewModel: AddBuoyViewModel,
    onNavigate: (Destination) -> Unit,
    currentDestination: Destination =
        Destination.AddBuoy
) {

    val uiState by
    viewModel.uiState
        .collectAsStateWithLifecycle()

    val snackbarHost =
        remember {
            SnackbarHostState()
        }

    var showQrSheet by remember {
        mutableStateOf(false)
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts
                .RequestPermission()
        ) { granted ->

            if (granted) {
                showQrSheet = true
            }
        }

    LaunchedEffect(
        uiState.successMessage
    ) {
        uiState.successMessage?.let {

            snackbarHost.showSnackbar(
                it,
                duration =
                    SnackbarDuration.Short
            )

            viewModel.clearMessages()
        }
    }

    LaunchedEffect(
        uiState.errorMessage
    ) {
        uiState.errorMessage?.let {

            snackbarHost.showSnackbar(
                it,
                duration =
                    SnackbarDuration.Short
            )

            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHost)
        },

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
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(
                    rememberScrollState()
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            // ── Header ────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                    )
                    .padding(
                        start = 24.dp,
                        end = 24.dp,
                        top = 16.dp,
                        bottom = 32.dp
                    ),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector =
                        Icons.Filled.WaterDrop,

                    contentDescription =
                        null,

                    tint =
                        Secondary,

                    modifier =
                        Modifier.size(40.dp)
                )

                Spacer(
                    Modifier.height(12.dp)
                )

                Text(
                    text =
                        "Registrar Boya",

                    style =
                        MaterialTheme
                            .typography
                            .displaySmall,

                    color =
                        Primary
                )
            }

            // ── Card ──────────────────────────────
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 16.dp
                    ),

                shape =
                    MaterialTheme
                        .shapes
                        .large,

                color =
                    SurfaceContainerLowest
            ) {

                Column(
                    modifier =
                        Modifier.padding(28.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(
                            20.dp
                        )
                ) {

                    Column(
                        verticalArrangement =
                            Arrangement
                                .spacedBy(4.dp)
                    ) {

                        Text(
                            text =
                                "Nueva Conexión",

                            style =
                                MaterialTheme
                                    .typography
                                    .headlineSmall,

                            color =
                                Primary
                        )

                        Text(
                            text =
                                "Ingresa el código y nombre de tu boya",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium,

                            color =
                                Outline
                        )
                    }

                    // Código
                    OutlinedTextField(
                        value =
                            uiState.code,

                        onValueChange =
                            viewModel::onCodeChange,

                        placeholder = {
                            Text(
                                "Código (ej: main_buoy)",
                                color =
                                    OutlineVariant
                            )
                        },

                        singleLine =
                            true,

                        shape =
                            RoundedCornerShape(
                                40.dp
                            ),

                        isError =
                            uiState.errorMessage
                                    != null,

                        colors =
                            OutlinedTextFieldDefaults
                                .colors(
                                    focusedBorderColor =
                                        Secondary,

                                    unfocusedBorderColor =
                                        OutlineVariant,

                                    errorBorderColor =
                                        Error
                                ),

                        modifier =
                            Modifier.fillMaxWidth()
                    )

                    // Nombre
                    OutlinedTextField(
                        value =
                            uiState.name,

                        onValueChange =
                            viewModel::onNameChange,

                        placeholder = {
                            Text(
                                "Nombre de la boya",
                                color =
                                    OutlineVariant
                            )
                        },

                        singleLine =
                            true,

                        shape =
                            RoundedCornerShape(
                                40.dp
                            ),

                        colors =
                            OutlinedTextFieldDefaults
                                .colors(
                                    focusedBorderColor =
                                        Secondary,

                                    unfocusedBorderColor =
                                        OutlineVariant
                                ),

                        modifier =
                            Modifier.fillMaxWidth()
                    )

                    PillButton(
                        text =
                            "Registrar Boya",

                        onClick =
                            viewModel
                            ::registerBuoy,

                        enabled =
                            !uiState.isLoading,

                        icon =
                            Icons.Filled
                                .ArrowForward,

                        modifier =
                            Modifier.fillMaxWidth()
                    )
                }
            }

            // ── Separador ─────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 40.dp,
                        vertical = 8.dp
                    ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                HorizontalDivider(
                    modifier =
                        Modifier.weight(1f),

                    color =
                        OutlineVariant
                            .copy(alpha = 0.3f)
                )

                Text(
                    "  o  ",

                    style =
                        MaterialTheme
                            .typography
                            .labelMedium,

                    color =
                        Outline
                )

                HorizontalDivider(
                    modifier =
                        Modifier.weight(1f),

                    color =
                        OutlineVariant
                            .copy(alpha = 0.3f)
                )
            }

            // ── QR ────────────────────────────────
            PillButton(
                text =
                    "Escanear Código QR",

                onClick = {
                    permissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                },

                style =
                    PillButtonStyle.SECONDARY,

                icon =
                    Icons.Filled
                        .QrCodeScanner,

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 24.dp
                        )
            )

            Spacer(
                Modifier.height(80.dp)
            )
        }
    }

    if (showQrSheet) {

        ModalBottomSheet(
            onDismissRequest = {
                showQrSheet = false
            },

            sheetState =
                rememberModalBottomSheetState(
                    skipPartiallyExpanded =
                        true
                ),

            containerColor =
                Primary
        ) {

            QrScannerPreview(
                onQrDetected = { code ->

                    showQrSheet =
                        false

                    viewModel
                        .onQrScanned(code)
                },

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(480.dp)
            )
        }
    }
}