package com.framecraft.app.feature.presets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.PerspectiveMode
import com.framecraft.app.ui.components.CompositionThumbnail
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun PresetsScreen(
    viewModel: PresetsViewModel,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    var editingPreset by remember { mutableStateOf<CompositionPreset?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = FrameCraftColors.Obsidian,
        topBar = {
            TopAppBar(
                title = { Text("Photography Presets") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FrameCraftColors.Obsidian,
                    titleContentColor = FrameCraftColors.PureWhite,
                    navigationIconContentColor = FrameCraftColors.PureWhite
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPreset = null
                    showEditorDialog = true
                },
                containerColor = FrameCraftColors.AmberGold,
                contentColor = FrameCraftColors.Obsidian
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create custom preset")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(presets, key = { it.id }) { preset ->
                PresetDetailCard(
                    preset = preset,
                    onActivate = { viewModel.activatePreset(preset, onOpenCamera) },
                    onEdit = {
                        editingPreset = preset
                        showEditorDialog = true
                    },
                    onDelete = { viewModel.deleteCustomPreset(preset.id) }
                )
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showEditorDialog) {
        PresetEditorDialog(
            initial = editingPreset,
            onDismiss = { showEditorDialog = false },
            onSave = { name, desc, guides, color, perspective ->
                viewModel.saveCustomPreset(
                    existingId = editingPreset?.takeIf { !it.isBuiltIn }?.id,
                    name = name,
                    description = desc,
                    guides = guides,
                    colorOption = color,
                    perspectiveMode = perspective
                )
                showEditorDialog = false
            }
        )
    }
}

@Composable
private fun PresetDetailCard(
    preset: CompositionPreset,
    onActivate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FrameCraftColors.Charcoal)
            .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionThumbnail(
            guides = preset.guides.toSet(),
            colorOption = preset.suggestedColor ?: OverlayColorOption.WARM_GOLD,
            modifier = Modifier
                .width(84.dp)
                .aspectRatio(3f / 4f)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (preset.isBuiltIn) "BUILT-IN" else "CUSTOM",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (preset.isBuiltIn) FrameCraftColors.AmberGold else FrameCraftColors.FocusCyan
                )
                if (!preset.isBuiltIn) {
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit preset", modifier = Modifier.size(16.dp), tint = FrameCraftColors.SecondaryText)
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete preset", modifier = Modifier.size(16.dp), tint = FrameCraftColors.WarningCoral)
                        }
                    }
                }
            }
            Text(text = preset.name, style = MaterialTheme.typography.titleMedium)
            Text(text = preset.description, style = MaterialTheme.typography.bodySmall, color = FrameCraftColors.SecondaryText)
            Text(
                text = preset.guides.joinToString(" · ") { it.shortTitle },
                style = MaterialTheme.typography.labelSmall,
                color = FrameCraftColors.TertiaryText
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                Button(
                    onClick = onActivate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FrameCraftColors.AmberGold,
                        contentColor = FrameCraftColors.Obsidian
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text("Activate", style = MaterialTheme.typography.labelLarge)
                }
                if (preset.isBuiltIn) {
                    TextButton(onClick = onEdit) {
                        Text("Duplicate & Edit", color = FrameCraftColors.PureWhite)
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetEditorDialog(
    initial: CompositionPreset?,
    onDismiss: () -> Unit,
    onSave: (String, String, List<CompositionGuideType>, OverlayColorOption?, PerspectiveMode) -> Unit
) {
    var name by remember { mutableStateOf(initial?.let { if (it.isBuiltIn) "${it.name} Copy" else it.name } ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var selectedGuides by remember {
        mutableStateOf(initial?.guides?.toSet() ?: setOf(CompositionGuideType.RULE_OF_THIRDS))
    }
    var selectedColor by remember { mutableStateOf(initial?.suggestedColor ?: OverlayColorOption.WARM_GOLD) }
    val perspective = initial?.suggestedPerspective ?: PerspectiveMode.ONE_POINT

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FrameCraftColors.Charcoal,
        titleContentColor = FrameCraftColors.PureWhite,
        textContentColor = FrameCraftColors.PureWhite,
        title = {
            Text(if (initial != null && !initial.isBuiltIn) "Edit Preset" else "New Custom Preset")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Preset name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Select up to 4 guides (${selectedGuides.size}/4)",
                    style = MaterialTheme.typography.labelMedium,
                    color = FrameCraftColors.SecondaryText
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompositionGuideType.entries.forEach { guide ->
                        val selected = selectedGuides.contains(guide)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedGuides = if (selected) {
                                    if (selectedGuides.size > 1) selectedGuides - guide else selectedGuides
                                } else if (selectedGuides.size < 4) {
                                    selectedGuides + guide
                                } else {
                                    selectedGuides
                                }
                            },
                            label = { Text(guide.shortTitle) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                                selectedLabelColor = FrameCraftColors.AmberGold
                            )
                        )
                    }
                }
                Text(
                    text = "Suggested overlay color",
                    style = MaterialTheme.typography.labelMedium,
                    color = FrameCraftColors.SecondaryText
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OverlayColorOption.entries.forEach { color ->
                        FilterChip(
                            selected = selectedColor == color,
                            onClick = { selectedColor = color },
                            label = { Text(color.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, description, selectedGuides.toList(), selectedColor, perspective) },
                enabled = name.isNotBlank() && selectedGuides.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FrameCraftColors.AmberGold,
                    contentColor = FrameCraftColors.Obsidian
                )
            ) {
                Text("Save Preset")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = FrameCraftColors.SecondaryText)
            }
        }
    )
}
