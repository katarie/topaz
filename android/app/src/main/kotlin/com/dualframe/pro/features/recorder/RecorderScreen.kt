package com.dualframe.pro.features.recorder

import android.content.Context
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dualframe.pro.core.camera.DualCameraState
import com.dualframe.pro.core.recorder.RecorderState
import com.dualframe.pro.domain.model.DisplayMode
import com.dualframe.pro.features.recorder.components.*
import com.dualframe.pro.ui.theme.*

@Composable
fun RecorderScreen(
    onNavigateToGallery: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    viewModel: RecorderViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val recorderState by viewModel.recorderState.collectAsState()
    val cameraState by viewModel.cameraState.collectAsState()
    val audioLevel by viewModel.audioLevel.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val displayMode by viewModel.displayMode.collectAsState()
    val durationMs by viewModel.recordingDurationMs.collectAsState()
    val storageBytes by viewModel.storageAvailableBytes.collectAsState()
    val preferences by viewModel.preferences.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    val backPreviewView = remember { PreviewView(context) }
    val frontPreviewView = remember { PreviewView(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(lifecycleOwner) {
        viewModel.cameraController.initialize(
            lifecycleOwner = lifecycleOwner,
            backPreviewView = backPreviewView,
            frontPreviewView = frontPreviewView,
            config = com.dualframe.pro.core.camera.CameraConfig(),
        )
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    var showModeSelector by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Background,
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Background),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top bar
                TopBar(
                    isPro = isPro,
                    onGallery = onNavigateToGallery,
                    onSettings = onNavigateToSettings,
                    onPaywall = onNavigateToPaywall,
                )

                // Camera preview area
                Box(modifier = Modifier.weight(1f)) {
                    DualPreview(
                        displayMode = displayMode,
                        backPreviewView = backPreviewView,
                        frontPreviewView = frontPreviewView,
                        pipShape = preferences?.pipShape ?: com.dualframe.pro.domain.model.PipShape.RECTANGLE,
                        pipSize = preferences?.pipSize ?: com.dualframe.pro.domain.model.PipSize.MEDIUM,
                    )

                    OverlayLayer(
                        showTimecode = isPro && recorderState is RecorderState.Recording,
                        watermarkText = if (recorderState is RecorderState.Recording && !isPro) "DualFrame Pro" else null,
                        durationMs = durationMs,
                    )

                    // Dual camera not supported banner
                    if (cameraState is DualCameraState.Ready && !(cameraState as DualCameraState.Ready).isDual) {
                        Card(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 8.dp, start = 16.dp, end = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
                        ) {
                            Text(
                                text = "Single camera mode — dual camera not supported on this device",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(8.dp),
                            )
                        }
                    }
                }

                // Info bar
                InfoBar(
                    audioLevel = audioLevel,
                    storageBytes = storageBytes,
                    resolution = preferences?.videoResolution ?: "1080p",
                    fps = preferences?.videoFps ?: 30,
                )

                // Control bar
                ControlBar(
                    recorderState = recorderState,
                    onStartRecording = { viewModel.startRecording() },
                    onStopRecording = { viewModel.stopRecording() },
                    onPauseRecording = { viewModel.pauseRecording() },
                    onResumeRecording = { viewModel.resumeRecording() },
                    onFlipCamera = {},
                    onSwitchMode = { showModeSelector = true },
                )

                // Timer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    RecordingTimer(durationMs = durationMs)
                }
            }

            // Mode selector sheet
            if (showModeSelector) {
                DisplayModeSelectorSheet(
                    currentMode = displayMode,
                    isPro = isPro,
                    onModeSelected = {
                        viewModel.setDisplayMode(it)
                        showModeSelector = false
                    },
                    onDismiss = { showModeSelector = false },
                    onPaywall = { showModeSelector = false; onNavigateToPaywall() },
                )
            }
        }
    }
}

@Composable
private fun TopBar(
    isPro: Boolean,
    onGallery: () -> Unit,
    onSettings: () -> Unit,
    onPaywall: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "DualFrame Pro",
            color = Primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        if (!isPro) {
            TextButton(onClick = onPaywall) {
                Text(text = "PRO", color = Secondary, fontWeight = FontWeight.Bold)
            }
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = TextPrimary)
        }
        IconButton(onClick = onGallery) {
            Icon(Icons.Outlined.PhotoLibrary, contentDescription = "Gallery", tint = TextPrimary)
        }
    }
}

@Composable
private fun InfoBar(
    audioLevel: Float,
    storageBytes: Long,
    resolution: String,
    fps: Int,
) {
    val storageMb = storageBytes / 1_048_576
    val storageText = when {
        storageMb > 1024 -> "%.1f GB".format(storageMb / 1024f)
        else -> "${storageMb} MB"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceVariant)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.Mic,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        AudioMeter(
            levelDb = audioLevel,
            modifier = Modifier.width(60.dp),
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(text = resolution, color = TextSecondary, fontSize = 12.sp)
        Text(text = "  •  ", color = Border, fontSize = 12.sp)
        Text(text = "${fps}fps", color = TextSecondary, fontSize = 12.sp)
        Text(text = "  •  ", color = Border, fontSize = 12.sp)
        Icon(
            Icons.Outlined.Storage,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(text = storageText, color = TextSecondary, fontSize = 12.sp)
    }
}

@Composable
private fun DisplayModeSelectorSheet(
    currentMode: DisplayMode,
    isPro: Boolean,
    onModeSelected: (DisplayMode) -> Unit,
    onDismiss: () -> Unit,
    onPaywall: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface,
        title = {
            Text(text = "Display Mode", color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeOption("Picture in Picture", DisplayMode.PIP, currentMode, true, onModeSelected)
                ModeOption("Split 50/50", DisplayMode.SPLIT, currentMode, true, onModeSelected)
                ModeOption("Custom Split (PRO)", DisplayMode.SPLIT_CUSTOM, currentMode, isPro) {
                    if (isPro) onModeSelected(it) else onPaywall()
                }
                ModeOption("Solo Camera", DisplayMode.SOLO, currentMode, true, onModeSelected)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Primary)
            }
        },
    )
}

@Composable
private fun ModeOption(
    label: String,
    mode: DisplayMode,
    currentMode: DisplayMode,
    enabled: Boolean,
    onSelect: (DisplayMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = currentMode == mode,
            onClick = { if (enabled) onSelect(mode) },
            colors = RadioButtonDefaults.colors(selectedColor = Primary),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = if (enabled) TextPrimary else TextSecondary,
            fontSize = 14.sp,
        )
    }
}
