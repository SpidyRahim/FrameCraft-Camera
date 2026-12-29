package com.framecraft.app.composition.customization

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.OverlayConfig
import com.framecraft.app.domain.model.PerspectiveMode
import com.framecraft.app.domain.model.SpiralOrientation
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun OverlayCustomizationSheet(
    config: OverlayConfig,
    onDismiss: () -> Unit,
    onUpdate: ((OverlayConfig) -> OverlayConfig) -> Unit,
    onResetOverlay: () -> Unit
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Overlay Customization", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onResetOverlay) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = FrameCraftColors.AmberGold
                    )
                    Spacer(Modifier.size(4.dp))
                    Text("Reset", color = FrameCraftColors.AmberGold)
                }
            }

            // Line Color picker
            Text("Guide Color", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OverlayColorOption.entries.forEach { option ->
                    val selected = config.colorOption == option
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(option.argb))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) FrameCraftColors.AmberGold else FrameCraftColors.SubtleBorder,
                                shape = CircleShape
                            )
                            .clickable { onUpdate { it.copy(colorOption = option) } }
                    )
                }
            }

            // Opacity slider
            LabeledSlider(
                label = "Opacity",
                valueText = "${(config.opacity * 100).toInt()}%",
                value = config.opacity,
                range = 0.15f..1f,
                onValueChange = { value -> onUpdate { it.copy(opacity = value) } }
            )

            // Line thickness slider
            LabeledSlider(
                label = "Line Thickness",
                valueText = String.format("%.1f dp", config.lineThicknessDp),
                value = config.lineThicknessDp,
                range = 0.75f..3.5f,
                onValueChange = { value -> onUpdate { it.copy(lineThicknessDp = value) } }
            )

            // Rotation (when applicable)
            if (config.activeGuides.any { it.supportsRotation }) {
                LabeledSlider(
                    label = "Guide Rotation",
                    valueText = "${config.guideRotationDegrees.toInt()}°",
                    value = config.guideRotationDegrees,
                    range = -180f..180f,
                    onValueChange = { value -> onUpdate { it.copy(guideRotationDegrees = value) } }
                )
            }

            // Vanishing Point reset & perspective mode
            if (config.activeGuides.contains(CompositionGuideType.VANISHING_POINT)) {
                Text("Perspective Mode", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PerspectiveMode.entries.forEach { mode ->
                        FilterChip(
                            selected = config.perspectiveMode == mode,
                            onClick = { onUpdate { it.copy(perspectiveMode = mode) } },
                            label = { Text(mode.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                selectedLabelColor = FrameCraftColors.AmberGold
                            )
                        )
                    }
                }
                TextButton(
                    onClick = { onUpdate { it.copy(vanishingPointX = 0.5f, vanishingPointY = 0.42f) } }
                ) {
                    Text("Center Vanishing Point", color = FrameCraftColors.FocusCyan)
                }
            }

            // Golden Spiral orientation
            if (config.activeGuides.contains(CompositionGuideType.GOLDEN_RATIO)) {
                ToggleRow(
                    title = "Show Fibonacci Spiral",
                    checked = config.showGoldenSpiral,
                    onCheckedChange = { checked -> onUpdate { it.copy(showGoldenSpiral = checked) } }
                )
                if (config.showGoldenSpiral) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpiralOrientation.entries.forEach { orient ->
                            FilterChip(
                                selected = config.spiralOrientation == orient,
                                onClick = { onUpdate { it.copy(spiralOrientation = orient) } },
                                label = { Text(orient.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                    selectedLabelColor = FrameCraftColors.AmberGold
                                )
                            )
                        }
                    }
                }
            }

            // Rule of Space flip
            if (config.activeGuides.contains(CompositionGuideType.RULE_OF_SPACE)) {
                ToggleRow(
                    title = "Lead Room Direction: ${if (config.ruleOfSpaceRightward) "Right →" else "← Left"}",
                    checked = config.ruleOfSpaceRightward,
                    onCheckedChange = { checked -> onUpdate { it.copy(ruleOfSpaceRightward = checked) } }
                )
            }

            // Rule of Odds count
            if (config.activeGuides.contains(CompositionGuideType.RULE_OF_ODDS)) {
                Text("Subject Markers", style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 5).forEach { count ->
                        FilterChip(
                            selected = config.ruleOfOddsCount == count,
                            onClick = { onUpdate { it.copy(ruleOfOddsCount = count) } },
                            label = { Text("$count Subjects") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                selectedLabelColor = FrameCraftColors.AmberGold
                            )
                        )
                    }
                }
            }

            HorizontalDivider(color = FrameCraftColors.Divider)

            ToggleRow(
                title = "Show Intersection Dots",
                checked = config.showDots,
                onCheckedChange = { checked -> onUpdate { it.copy(showDots = checked) } }
            )
            ToggleRow(
                title = "Show Secondary Guides",
                checked = config.showSecondaryGuides,
                onCheckedChange = { checked -> onUpdate { it.copy(showSecondaryGuides = checked) } }
            )
            ToggleRow(
                title = "Show Guide Labels",
                checked = config.showLabels,
                onCheckedChange = { checked -> onUpdate { it.copy(showLabels = checked) } }
            )

            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(FrameCraftColors.Graphite)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Tip: Overlays are live preview guides only and are never burned into saved photographs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FrameCraftColors.SecondaryText
                )
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.SecondaryText)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = FrameCraftColors.AmberGold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = FrameCraftColors.AmberGold,
                activeTrackColor = FrameCraftColors.AmberGold,
                inactiveTrackColor = FrameCraftColors.SlateSurface
            )
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = FrameCraftColors.PureWhite)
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
