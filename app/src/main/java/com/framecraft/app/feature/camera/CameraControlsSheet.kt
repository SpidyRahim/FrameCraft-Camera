package com.framecraft.app.feature.camera

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.framecraft.app.core.utils.FormatUtils
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.CaptureResolutionOption
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.TimerOption
import com.framecraft.app.ui.theme.FrameCraftColors
import kotlin.math.roundToInt

@Composable
fun CameraControlsSheet(
    state: CameraUiState,
    onDismiss: () -> Unit,
    onAspectRatioSelected: (AspectRatioOption) -> Unit,
    onTimerSelected: (TimerOption) -> Unit,
    onResolutionSelected: (CaptureResolutionOption?) -> Unit,
    onExposureIndexChanged: (Int) -> Unit,
    onHorizonToggle: (Boolean) -> Unit,
    onFaceToggle: (Boolean) -> Unit,
    onObjectToggle: (Boolean) -> Unit,
    onPresetSelected: (CompositionPreset) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FrameCraftColors.Charcoal,
        contentColor = FrameCraftColors.PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Camera Controls", style = MaterialTheme.typography.titleLarge)

            // Aspect Ratio
            Text("Aspect Ratio", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AspectRatioOption.entries.forEach { ratio ->
                    FilterChip(
                        selected = state.aspectRatio == ratio,
                        onClick = { onAspectRatioSelected(ratio) },
                        label = { Text(ratio.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                            selectedLabelColor = FrameCraftColors.AmberGold
                        )
                    )
                }
            }

            // Capture Timer
            Text("Capture Timer", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TimerOption.entries.forEach { timer ->
                    FilterChip(
                        selected = state.timerOption == timer,
                        onClick = { onTimerSelected(timer) },
                        label = { Text(timer.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                            selectedLabelColor = FrameCraftColors.AmberGold
                        )
                    )
                }
            }

            // Exposure Compensation (only shown if hardware supports EV adjustment)
            if (state.capabilities.supportsExposureCompensation) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Exposure Compensation", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                        Text(
                            text = FormatUtils.formatExposureCompensation(state.exposureEvValue),
                            style = MaterialTheme.typography.labelLarge,
                            color = FrameCraftColors.AmberGold
                        )
                    }
                    Slider(
                        value = state.exposureIndex.toFloat(),
                        onValueChange = { onExposureIndexChanged(it.roundToInt()) },
                        valueRange = state.capabilities.exposureIndexMin.toFloat()..state.capabilities.exposureIndexMax.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = FrameCraftColors.AmberGold,
                            activeTrackColor = FrameCraftColors.AmberGold,
                            inactiveTrackColor = FrameCraftColors.SlateSurface
                        )
                    )
                }
            }

            // Capture Resolution (only shown when hardware reports JPEG output sizes)
            if (state.capabilities.supportedResolutions.isNotEmpty()) {
                Text("Capture Resolution", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.selectedResolution == null,
                        onClick = { onResolutionSelected(null) },
                        label = { Text("Auto Max") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                            selectedLabelColor = FrameCraftColors.AmberGold
                        )
                    )
                    state.capabilities.supportedResolutions.forEach { res ->
                        FilterChip(
                            selected = state.selectedResolution?.key == res.key,
                            onClick = { onResolutionSelected(res) },
                            label = { Text(res.megapixelsLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                selectedLabelColor = FrameCraftColors.AmberGold
                            )
                        )
                    }
                }
            }

            HorizontalDivider(color = FrameCraftColors.Divider)

            // Smart Photography Assistance
            Text("Smart Assistance (Offline)", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
            ControlSwitchRow(
                title = "Horizon Level Indicator",
                subtitle = "Uses motion sensors to track tilt angle",
                checked = state.settings.horizonLevelEnabled,
                onCheckedChange = onHorizonToggle
            )
            ControlSwitchRow(
                title = "Face Alignment Guide",
                subtitle = "On-device ML Kit face markers near guide points",
                checked = state.settings.faceDetectionEnabled,
                onCheckedChange = onFaceToggle
            )
            ControlSwitchRow(
                title = "Subject Detection Guide",
                subtitle = "On-device ML Kit object framing markers",
                checked = state.settings.objectDetectionEnabled,
                onCheckedChange = onObjectToggle
            )

            // Quick Presets
            if (state.presets.isNotEmpty()) {
                HorizontalDivider(color = FrameCraftColors.Divider)
                Text("Quick Presets", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.presets.forEach { preset ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                onPresetSelected(preset)
                                onDismiss()
                            },
                            label = { Text(preset.name.replace(" Photography", "")) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlSwitchRow(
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
