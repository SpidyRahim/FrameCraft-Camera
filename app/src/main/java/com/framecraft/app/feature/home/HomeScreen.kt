package com.framecraft.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.framecraft.app.core.permissions.PermissionManager
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.GalleryPhoto
import com.framecraft.app.ui.components.CompositionThumbnail
import com.framecraft.app.ui.components.FrameCraftLogo
import com.framecraft.app.ui.components.SectionHeader
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenCamera: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenPresets: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenPhoto: (Long) -> Unit,
    onOpenLearning: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (PermissionManager.hasGalleryReadPermission(context)) {
            viewModel.refreshRecentPhotos()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = FrameCraftColors.Obsidian
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Minimal brand header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FrameCraftLogo(modifier = Modifier.size(38.dp))
                        Column {
                            Text(
                                text = "FrameCraft",
                                style = MaterialTheme.typography.headlineSmall,
                                color = FrameCraftColors.PureWhite
                            )
                            Text(
                                text = "Master the Art of Composition.",
                                style = MaterialTheme.typography.bodySmall,
                                color = FrameCraftColors.SecondaryText
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(FrameCraftColors.Graphite)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = FrameCraftColors.PureWhite
                        )
                    }
                }
            }

            // Primary Open Camera Hero Card (minimal, tactile, dark photography aesthetic)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(FrameCraftColors.Charcoal)
                        .border(1.dp, FrameCraftColors.SubtleBorder, RoundedCornerShape(20.dp))
                        .clickable { onOpenCamera() }
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ACTIVE GUIDE",
                                style = MaterialTheme.typography.labelSmall,
                                color = FrameCraftColors.AmberGold
                            )
                            Text(
                                text = state.settings.overlayConfig.primaryGuide.title,
                                style = MaterialTheme.typography.headlineSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val count = state.settings.overlayConfig.activeGuides.size
                            Text(
                                text = if (count > 1) {
                                    "$count layered guides ready · Clean raw capture"
                                } else {
                                    "Live overlay preview · Never burned into photo"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = FrameCraftColors.SecondaryText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = onOpenCamera,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FrameCraftColors.AmberGold,
                                    contentColor = FrameCraftColors.Obsidian
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Camera", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        CompositionThumbnail(
                            guides = state.settings.overlayConfig.activeGuides,
                            colorOption = state.settings.overlayConfig.colorOption,
                            highlighted = true,
                            modifier = Modifier
                                .width(92.dp)
                                .aspectRatio(3f / 4f)
                        )
                    }
                }
            }

            // Quick Tools 2x2 Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeActionTile(
                            title = "Composition Library",
                            subtitle = "15 distinct guides",
                            icon = Icons.Rounded.GridOn,
                            onClick = onOpenLibrary,
                            modifier = Modifier.weight(1f)
                        )
                        HomeActionTile(
                            title = "Photo Presets",
                            subtitle = "${state.presets.size} ready kits",
                            icon = Icons.Rounded.AutoAwesomeMosaic,
                            onClick = onOpenPresets,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeActionTile(
                            title = "Learning Center",
                            subtitle = "8 photo disciplines",
                            icon = Icons.Rounded.School,
                            onClick = onOpenLearning,
                            modifier = Modifier.weight(1f)
                        )
                        HomeActionTile(
                            title = "Recent Gallery",
                            subtitle = if (state.recentPhotos.isEmpty()) "View captures" else "${state.recentPhotos.size}+ photos",
                            icon = Icons.Rounded.PhotoLibrary,
                            onClick = onOpenGallery,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Photography Presets Horizontal Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Photography Presets",
                        actionLabel = "See All",
                        onActionClick = onOpenPresets
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.presets, key = { it.id }) { preset ->
                            PresetQuickCard(
                                preset = preset,
                                onClick = { viewModel.activatePreset(preset, onOpenCamera) }
                            )
                        }
                    }
                }
            }

            // Recent Photos Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Recent Photos",
                        actionLabel = "Open Gallery",
                        onActionClick = onOpenGallery
                    )
                    if (state.recentPhotos.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(FrameCraftColors.Charcoal)
                                .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(14.dp))
                                .clickable { onOpenCamera() }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "No captures yet",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Open the camera to capture your first composed shot.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FrameCraftColors.SecondaryText
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = FrameCraftColors.SecondaryText
                            )
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.recentPhotos, key = { it.id }) { photo ->
                                RecentPhotoThumb(
                                    photo = photo,
                                    onClick = { onOpenPhoto(photo.id) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HomeActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(FrameCraftColors.Charcoal)
            .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(FrameCraftColors.Graphite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = FrameCraftColors.AmberGold,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = FrameCraftColors.SecondaryText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PresetQuickCard(
    preset: CompositionPreset,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(132.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(FrameCraftColors.Charcoal)
            .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CompositionThumbnail(
            guides = preset.guides.take(3).toSet(),
            colorOption = preset.suggestedColor ?: com.framecraft.app.domain.model.OverlayColorOption.WARM_GOLD,
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
        )
        Text(
            text = preset.name.replace(" Photography", ""),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${preset.guides.size} guides",
            style = MaterialTheme.typography.labelSmall,
            color = FrameCraftColors.TertiaryText
        )
    }
}

@Composable
private fun RecentPhotoThumb(
    photo: GalleryPhoto,
    onClick: () -> Unit
) {
    AsyncImage(
        model = photo.uriString,
        contentDescription = photo.displayName,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(86.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    )
}
