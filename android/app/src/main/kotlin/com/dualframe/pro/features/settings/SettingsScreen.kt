package com.dualframe.pro.features.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dualframe.pro.domain.model.UserPreferences
import com.dualframe.pro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val preferences by viewModel.preferences.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background),
            )
        },
    ) { paddingValues ->
        preferences?.let { prefs ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { SettingsSectionHeader("Video") }
                item {
                    SettingsDropdownItem(
                        icon = Icons.Outlined.HighQuality,
                        title = "Resolution",
                        value = prefs.videoResolution,
                        options = listOf("480p", "720p", "1080p (PRO)", "4K (PRO)"),
                        isPro = isPro,
                        proOptions = listOf("1080p (PRO)", "4K (PRO)"),
                        onValueChange = { value ->
                            val resolution = value.replace(" (PRO)", "")
                            viewModel.updatePreferences(prefs.copy(videoResolution = resolution))
                        },
                        onProRequired = onNavigateToPaywall,
                    )
                }
                item {
                    SettingsDropdownItem(
                        icon = Icons.Outlined.Speed,
                        title = "Frame Rate",
                        value = "${prefs.videoFps} fps",
                        options = listOf("24 fps", "30 fps", "60 fps"),
                        isPro = isPro,
                        proOptions = emptyList(),
                        onValueChange = { value ->
                            val fps = value.replace(" fps", "").toIntOrNull() ?: 30
                            viewModel.updatePreferences(prefs.copy(videoFps = fps))
                        },
                        onProRequired = onNavigateToPaywall,
                    )
                }
                item {
                    SettingsSwitchItem(
                        icon = Icons.Outlined.Videocam,
                        title = "Stabilization",
                        checked = true,
                        onCheckedChange = {},
                    )
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
                item { SettingsSectionHeader("Audio") }
                item {
                    SettingsSwitchItem(
                        icon = Icons.Outlined.MicOff,
                        title = "Noise Reduction",
                        checked = prefs.noiseReduction,
                        onCheckedChange = {
                            viewModel.updatePreferences(prefs.copy(noiseReduction = it))
                        },
                    )
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
                item { SettingsSectionHeader("Interface") }
                item {
                    SettingsSwitchItem(
                        icon = Icons.Outlined.Brightness7,
                        title = "Keep Screen On",
                        checked = prefs.keepScreenOn,
                        onCheckedChange = {
                            viewModel.updatePreferences(prefs.copy(keepScreenOn = it))
                        },
                    )
                }
                item {
                    SettingsSwitchItem(
                        icon = Icons.Outlined.VolumeUp,
                        title = "Volume Button Triggers Record",
                        checked = prefs.volumeTriggerRecord,
                        onCheckedChange = {
                            viewModel.updatePreferences(prefs.copy(volumeTriggerRecord = it))
                        },
                    )
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
                item { SettingsSectionHeader("Account") }
                if (!isPro) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToPaywall() },
                            colors = CardDefaults.cardColors(containerColor = Surface),
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Outlined.Star, contentDescription = null, tint = Secondary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Upgrade to PRO", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    Text("Unlock all features — 5.99€ one-time", color = TextSecondary, fontSize = 12.sp)
                                }
                                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = TextSecondary)
                            }
                        }
                    }
                } else {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Surface),
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("PRO — Unlocked", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
                item {
                    TextButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Reset All Settings", color = RecordingRed)
                    }
                }
                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = Surface,
            title = { Text("Reset Settings", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Reset all settings to defaults?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { viewModel.resetToDefaults(); showResetDialog = false }) {
                    Text("Reset", color = RecordingRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        color = Primary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = title, color = TextPrimary, modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Background, checkedTrackColor = Primary),
            )
        }
    }
}

@Composable
private fun SettingsDropdownItem(
    icon: ImageVector,
    title: String,
    value: String,
    options: List<String>,
    isPro: Boolean,
    proOptions: List<String>,
    onValueChange: (String) -> Unit,
    onProRequired: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = true },
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = title, color = TextPrimary, modifier = Modifier.weight(1f))
            Text(text = value, color = TextSecondary, fontSize = 13.sp)
            Icon(Icons.Outlined.ExpandMore, contentDescription = null, tint = TextSecondary)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                val requiresPro = option in proOptions
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = option, color = if (requiresPro && !isPro) TextSecondary else TextPrimary)
                            if (requiresPro && !isPro) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "PRO", color = Secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        if (requiresPro && !isPro) {
                            onProRequired()
                        } else {
                            onValueChange(option)
                        }
                    },
                )
            }
        }
    }
}
