package com.framecraft.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val FrameCraftDarkColorScheme = darkColorScheme(
    primary = FrameCraftColors.AmberGold,
    onPrimary = FrameCraftColors.Obsidian,
    primaryContainer = FrameCraftColors.AmberGoldMuted,
    onPrimaryContainer = FrameCraftColors.AmberGold,
    secondary = FrameCraftColors.PureWhite,
    onSecondary = FrameCraftColors.Obsidian,
    secondaryContainer = FrameCraftColors.SlateSurface,
    onSecondaryContainer = FrameCraftColors.PureWhite,
    tertiary = FrameCraftColors.FocusCyan,
    onTertiary = FrameCraftColors.Obsidian,
    background = FrameCraftColors.Obsidian,
    onBackground = FrameCraftColors.PureWhite,
    surface = FrameCraftColors.Charcoal,
    onSurface = FrameCraftColors.PureWhite,
    surfaceVariant = FrameCraftColors.Graphite,
    onSurfaceVariant = FrameCraftColors.SecondaryText,
    outline = FrameCraftColors.SubtleBorder,
    outlineVariant = FrameCraftColors.Divider,
    error = FrameCraftColors.WarningCoral,
    onError = FrameCraftColors.Obsidian
)

@Composable
fun FrameCraftTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = FrameCraftDarkColorScheme,
        typography = FrameCraftTypography,
        shapes = FrameCraftShapes,
        content = content
    )
}
