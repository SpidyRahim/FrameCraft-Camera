package com.framecraft.app.feature.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.framecraft.app.domain.model.LearningCategory
import com.framecraft.app.domain.model.LearningLesson
import com.framecraft.app.ui.components.CompositionThumbnail
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun LearningCenterScreen(
    viewModel: LearningViewModel,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val filteredLessons = if (selectedCategory == null) {
        viewModel.allLessons
    } else {
        viewModel.allLessons.filter { it.category == selectedCategory }
    }

    Scaffold(
        containerColor = FrameCraftColors.Obsidian,
        topBar = {
            TopAppBar(
                title = { Text("Learning Center") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.selectCategory(null) },
                        label = { Text("All Topics") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FrameCraftColors.AmberGoldMuted,
                            selectedLabelColor = FrameCraftColors.AmberGold
                        )
                    )
                }
                items(LearningCategory.entries, key = { it.name }) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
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
                items(filteredLessons, key = { it.id }) { lesson ->
                    LessonCard(
                        lesson = lesson,
                        onClick = { onOpenLesson(lesson.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: LearningLesson,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FrameCraftColors.Charcoal)
            .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionThumbnail(
            guides = setOf(lesson.relatedGuide ?: CompositionGuideType.RULE_OF_THIRDS),
            modifier = Modifier
                .width(66.dp)
                .aspectRatio(3f / 4f)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${lesson.category.displayName.uppercase()} · ${lesson.readTimeMinutes} MIN",
                style = MaterialTheme.typography.labelSmall,
                color = FrameCraftColors.AmberGold
            )
            Text(text = lesson.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = lesson.definition,
                style = MaterialTheme.typography.bodySmall,
                color = FrameCraftColors.SecondaryText,
                maxLines = 2
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = FrameCraftColors.SecondaryText
        )
    }
}
