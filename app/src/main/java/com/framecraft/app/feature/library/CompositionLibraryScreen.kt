package com.framecraft.app.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.GuideCategory
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.ui.components.CompositionThumbnail
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun CompositionLibraryScreen(
    viewModel: LibraryViewModel,
    onBack: () -> Unit,
    onOpenCameraWithGuide: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = FrameCraftColors.Obsidian,
        topBar = {
            TopAppBar(
                title = { Text("Composition Library") },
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Category filter strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { viewModel.selectCategory(null) },
                        label = { Text("All (${CompositionGuideType.entries.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                            selectedLabelColor = FrameCraftColors.AmberGold
                        )
                    )
                }
                items(GuideCategory.entries, key = { it.name }) { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { viewModel.selectCategory(category) },
                        label = { Text(category.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                            selectedLabelColor = FrameCraftColors.AmberGold
                        )
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.filteredGuides, key = { it.id }) { guide ->
                    val isActive = state.overlayConfig.activeGuides.contains(guide)
                    GuideLibraryCard(
                        guide = guide,
                        isActive = isActive,
                        colorOption = state.overlayConfig.colorOption,
                        onSelectSingle = { viewModel.selectGuideAndOpen(guide, onOpenCameraWithGuide) },
                        onToggleStack = { viewModel.toggleGuideInStack(guide) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideLibraryCard(
    guide: CompositionGuideType,
    isActive: Boolean,
    colorOption: OverlayColorOption,
    onSelectSingle: () -> Unit,
    onToggleStack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FrameCraftColors.Charcoal)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) FrameCraftColors.AmberGold else FrameCraftColors.Divider,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionThumbnail(
            guides = setOf(guide),
            colorOption = colorOption,
            highlighted = isActive,
            modifier = Modifier
                .width(86.dp)
                .aspectRatio(3f / 4f)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = guide.category.displayName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = FrameCraftColors.AmberGold
            )
            Text(
                text = guide.title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = guide.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = FrameCraftColors.SecondaryText
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Button(
                    onClick = onSelectSingle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FrameCraftColors.AmberGold,
                        contentColor = FrameCraftColors.Obsidian
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Use Guide", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onToggleStack,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isActive) FrameCraftColors.AmberGold else FrameCraftColors.PureWhite
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isActive) "Layered" else "Layer",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isActive) FrameCraftColors.AmberGold else FrameCraftColors.PureWhite
                    )
                }
            }
        }
    }
}
