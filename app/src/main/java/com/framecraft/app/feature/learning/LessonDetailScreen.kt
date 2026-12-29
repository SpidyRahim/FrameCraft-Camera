package com.framecraft.app.feature.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.ui.components.CompositionThumbnail
import com.framecraft.app.ui.theme.FrameCraftColors

@Composable
fun LessonDetailScreen(
    lessonId: String,
    viewModel: LearningViewModel,
    onBack: () -> Unit,
    onTryInCamera: () -> Unit
) {
    val lesson = viewModel.getLessonById(lessonId)

    Scaffold(
        containerColor = FrameCraftColors.Obsidian,
        topBar = {
            TopAppBar(
                title = { Text(lesson?.title ?: "Lesson") },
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
        if (lesson == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Lesson not found.", color = FrameCraftColors.SecondaryText)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${lesson.category.displayName.uppercase()} · ${lesson.readTimeMinutes} MIN READ",
                        style = MaterialTheme.typography.labelSmall,
                        color = FrameCraftColors.AmberGold
                    )
                    CompositionThumbnail(
                        guides = setOf(lesson.relatedGuide ?: CompositionGuideType.RULE_OF_THIRDS),
                        highlighted = true,
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .aspectRatio(4f / 3f)
                    )
                }
            }

            item { LessonSection("Definition", lesson.definition) }
            item { LessonSection("Why It Works", lesson.whyItWorks) }
            item { LessonSection("When to Use It", lesson.whenToUse) }
            item { LessonSection("How to Position the Camera", lesson.cameraPositioning) }

            item {
                LessonBulletSection(
                    title = "Example Use Cases",
                    items = lesson.exampleUseCases
                )
            }

            item {
                LessonBulletSection(
                    title = "Common Mistakes to Avoid",
                    items = lesson.commonMistakes,
                    accentColor = FrameCraftColors.WarningCoral
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(FrameCraftColors.AmberGoldMuted)
                        .border(1.dp, FrameCraftColors.AmberGold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "PRACTICAL EXERCISE",
                        style = MaterialTheme.typography.labelSmall,
                        color = FrameCraftColors.AmberGold
                    )
                    Text(
                        text = lesson.practicalExercise,
                        style = MaterialTheme.typography.bodyLarge,
                        color = FrameCraftColors.PureWhite
                    )
                }
            }

            lesson.relatedGuide?.let { guide ->
                item {
                    Button(
                        onClick = { viewModel.activateGuideForLesson(guide, onTryInCamera) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FrameCraftColors.AmberGold,
                            contentColor = FrameCraftColors.Obsidian
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Try ${guide.title} in Camera", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun LessonSection(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FrameCraftColors.Charcoal)
            .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = FrameCraftColors.AmberGold)
        Text(text = body, style = MaterialTheme.typography.bodyLarge, color = FrameCraftColors.PureWhite)
    }
}

@Composable
private fun LessonBulletSection(
    title: String,
    items: List<String>,
    accentColor: androidx.compose.ui.graphics.Color = FrameCraftColors.AmberGold
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FrameCraftColors.Charcoal)
            .border(1.dp, FrameCraftColors.Divider, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = accentColor)
        items.forEach { entry ->
            Text(
                text = "•  $entry",
                style = MaterialTheme.typography.bodyMedium,
                color = FrameCraftColors.PureWhite
            )
        }
    }
}
