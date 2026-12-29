package com.framecraft.app.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.framecraft.app.BuildConfig
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.LensFacingOption
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.SaveFolderOption
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showResetConfirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = FrameCraftColors.Obsidian,
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FrameCraftColors.Obsidian,
                    titleContentColor = FrameCraftColors.PureWhite,
                    navigationIconContentColor = FrameCraftColors.PureWhite
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Camera Defaults
            item {
                SettingsGroup("CAMERA DEFAULTS") {
                    Text("Default Camera", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LensFacingOption.entries.forEach { option ->
                            FilterChip(
                                selected = settings.defaultLensFacing == option,
                                onClick = { viewModel.setDefaultLens(option) },
                                label = { Text(option.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                    selectedLabelColor = FrameCraftColors.AmberGold
                                )
                            )
                        }
                    }

                    Text("Default Aspect Ratio", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AspectRatioOption.entries.forEach { ratio ->
                            FilterChip(
                                selected = settings.defaultAspectRatio == ratio,
                                onClick = { viewModel.setDefaultAspectRatio(ratio) },
                                label = { Text(ratio.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                    selectedLabelColor = FrameCraftColors.AmberGold
                                )
                            )
                        }
                    }

                    Text("Save Location", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SaveFolderOption.entries.forEach { folder ->
                            FilterChip(
                                selected = settings.saveFolder == folder,
                                onClick = { viewModel.setSaveFolder(folder) },
                                label = { Text(folder.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                    selectedLabelColor = FrameCraftColors.AmberGold
                                )
                            )
                        }
                    }
                }
            }

            // Overlay Defaults
            item {
                SettingsGroup("OVERLAY DEFAULTS") {
                    Text("Default Guide", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompositionGuideType.entries.forEach { guide ->
                            FilterChip(
                                selected = settings.overlayConfig.primaryGuide == guide,
                                onClick = { viewModel.setDefaultGuide(guide) },
                                label = { Text(guide.shortTitle) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                    selectedLabelColor = FrameCraftColors.AmberGold
                                )
                            )
                        }
                    }

                    Text("Overlay Color", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OverlayColorOption.entries.forEach { option ->
                            val selected = settings.overlayConfig.colorOption == option
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(option.argb))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) FrameCraftColors.AmberGold else FrameCraftColors.SubtleBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.setOverlayColor(option) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Overlay Opacity", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                        Text("${(settings.overlayConfig.opacity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.AmberGold)
                    }
                    Slider(
                        value = settings.overlayConfig.opacity,
                        onValueChange = viewModel::setOverlayOpacity,
                        valueRange = 0.15f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = FrameCraftColors.AmberGold,
                            activeTrackColor = FrameCraftColors.AmberGold
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Line Thickness", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                        Text(String.format("%.1f dp", settings.overlayConfig.lineThicknessDp), style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.AmberGold)
                    }
                    Slider(
                        value = settings.overlayConfig.lineThicknessDp,
                        onValueChange = viewModel::setOverlayThickness,
                        valueRange = 0.75f..3.5f,
                        colors = SliderDefaults.colors(
                            thumbColor = FrameCraftColors.AmberGold,
                            activeTrackColor = FrameCraftColors.AmberGold
                        )
                    )
                }
            }

            // Smart Assistance & Feedback
            item {
                SettingsGroup("SMART ASSISTANCE & FEEDBACK") {
                    SettingsSwitchRow("Horizon Level Indicator", "Hardware motion tilt indicator", settings.horizonLevelEnabled, viewModel::setHorizonLevel)
                    SettingsSwitchRow("Face Alignment Guide", "Offline ML Kit face markers", settings.faceDetectionEnabled, viewModel::setFaceDetection)
                    SettingsSwitchRow("Subject Detection Guide", "Offline ML Kit object markers", settings.objectDetectionEnabled, viewModel::setObjectDetection)
                    SettingsSwitchRow("Shutter Sound", "Audible click on capture", settings.shutterSoundEnabled, viewModel::setShutterSound)
                    SettingsSwitchRow("Haptic Feedback", "Subtle ticks for shutter and level lock", settings.hapticFeedbackEnabled, viewModel::setHaptics)
                }
            }

            // Privacy & About
            item {
                SettingsGroup("ABOUT & PRIVACY") {
                    Text(
                        text = "FrameCraft v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Master the Art of Composition.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FrameCraftColors.AmberGold
                    )
                    Text(
                        text = "FrameCraft works 100% offline. No account, no cloud uploads, no analytics, and no internet permission requested. Every photograph remains exclusively on your device unless you share it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FrameCraftColors.SecondaryText
                    )
                }
            }

            // Reset button
            item {
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset All Settings to Default", color = FrameCraftColors.WarningCoral)
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = FrameCraftColors.Charcoal,
            title = { Text("Reset All Settings?", color = FrameCraftColors.PureWhite) },
            text = {
                Text(
                    "All camera defaults, overlay customizations, and smart assistance toggles will revert to factory defaults.",
                    color = FrameCraftColors.SecondaryText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAll()
                        showResetConfirm = false
                    }
                ) {
                    Text("Reset", color = FrameCraftColors.WarningCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = FrameCraftColors.PureWhite)
                }
            }
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FrameCraftColors.Charcoal)
            .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = FrameCraftColors.AmberGold)
        content()
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = FrameCraftColors.SecondaryText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = FrameCraftColors.Obsidian,
                checkedTrackColor = FrameCraftColors.AmberGold,
                uncheckedTrackColor = FrameCraftColors.SlateSurface
            )
        )
    }
}
