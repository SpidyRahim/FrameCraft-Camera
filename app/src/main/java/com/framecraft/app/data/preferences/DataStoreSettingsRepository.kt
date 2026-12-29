package com.framecraft.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.framecraft.app.domain.model.AppSettings
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.LensFacingOption
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.OverlayConfig
import com.framecraft.app.domain.model.PerspectiveMode
import com.framecraft.app.domain.model.SaveFolderOption
import com.framecraft.app.domain.model.SpiralOrientation
import com.framecraft.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.frameCraftSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "framecraft_settings"
)

class DataStoreSettingsRepository(
    private val context: Context
) : SettingsRepository {

    private object Keys {
        val DEFAULT_LENS = stringPreferencesKey("default_lens_facing")
        val DEFAULT_ASPECT = stringPreferencesKey("default_aspect_ratio")
        val SAVE_FOLDER = stringPreferencesKey("save_folder")
        val SHUTTER_SOUND = booleanPreferencesKey("shutter_sound")
        val HAPTICS = booleanPreferencesKey("haptics")
        val HORIZON_LEVEL = booleanPreferencesKey("horizon_level")
        val FACE_DETECTION = booleanPreferencesKey("face_detection")
        val OBJECT_DETECTION = booleanPreferencesKey("object_detection")

        val OVERLAY_VISIBLE = booleanPreferencesKey("overlay_visible")
        val ACTIVE_GUIDES = stringPreferencesKey("active_guides_csv")
        val OVERLAY_OPACITY = floatPreferencesKey("overlay_opacity")
        val OVERLAY_THICKNESS = floatPreferencesKey("overlay_thickness_dp")
        val OVERLAY_COLOR = stringPreferencesKey("overlay_color")
        val SHOW_DOTS = booleanPreferencesKey("show_dots")
        val SHOW_SECONDARY = booleanPreferencesKey("show_secondary")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val SHOW_SPIRAL = booleanPreferencesKey("show_golden_spiral")
        val SPIRAL_ORIENTATION = stringPreferencesKey("spiral_orientation")
        val VP_X = floatPreferencesKey("vp_x")
        val VP_Y = floatPreferencesKey("vp_y")
        val PERSPECTIVE_MODE = stringPreferencesKey("perspective_mode")
        val GUIDE_ROTATION = floatPreferencesKey("guide_rotation_deg")
        val RULE_OF_SPACE_RIGHT = booleanPreferencesKey("rule_of_space_rightward")
        val RULE_OF_ODDS_COUNT = intPreferencesKey("rule_of_odds_count")
    }

    override val settingsFlow: Flow<AppSettings> = context.frameCraftSettingsDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> mapPreferences(prefs) }

    private fun mapPreferences(prefs: Preferences): AppSettings {
        val guidesCsv = prefs[Keys.ACTIVE_GUIDES]
        val activeGuides = if (guidesCsv.isNullOrBlank()) {
            setOf(CompositionGuideType.RULE_OF_THIRDS)
        } else {
            guidesCsv.split(",")
                .filter { it.isNotBlank() }
                .map { CompositionGuideType.fromId(it.trim()) }
                .toSet()
                .ifEmpty { setOf(CompositionGuideType.RULE_OF_THIRDS) }
        }

        val spiralName = prefs[Keys.SPIRAL_ORIENTATION]
        val spiralOrientation = SpiralOrientation.entries.firstOrNull { it.name == spiralName }
            ?: SpiralOrientation.BOTTOM_RIGHT

        val perspName = prefs[Keys.PERSPECTIVE_MODE]
        val perspectiveMode = PerspectiveMode.entries.firstOrNull { it.name == perspName }
            ?: PerspectiveMode.ONE_POINT

        val overlayConfig = OverlayConfig(
            isVisible = prefs[Keys.OVERLAY_VISIBLE] ?: true,
            activeGuides = activeGuides,
            opacity = (prefs[Keys.OVERLAY_OPACITY] ?: 0.65f).coerceIn(0.15f, 1f),
            lineThicknessDp = (prefs[Keys.OVERLAY_THICKNESS] ?: 1.25f).coerceIn(0.75f, 4f),
            colorOption = OverlayColorOption.fromId(prefs[Keys.OVERLAY_COLOR] ?: OverlayColorOption.WHITE.id),
            showDots = prefs[Keys.SHOW_DOTS] ?: true,
            showSecondaryGuides = prefs[Keys.SHOW_SECONDARY] ?: true,
            showLabels = prefs[Keys.SHOW_LABELS] ?: true,
            showGoldenSpiral = prefs[Keys.SHOW_SPIRAL] ?: true,
            spiralOrientation = spiralOrientation,
            vanishingPointX = (prefs[Keys.VP_X] ?: 0.5f).coerceIn(0.08f, 0.92f),
            vanishingPointY = (prefs[Keys.VP_Y] ?: 0.42f).coerceIn(0.08f, 0.92f),
            perspectiveMode = perspectiveMode,
            guideRotationDegrees = (prefs[Keys.GUIDE_ROTATION] ?: 0f).coerceIn(-180f, 180f),
            ruleOfSpaceRightward = prefs[Keys.RULE_OF_SPACE_RIGHT] ?: true,
            ruleOfOddsCount = if ((prefs[Keys.RULE_OF_ODDS_COUNT] ?: 3) >= 5) 5 else 3
        )

        return AppSettings(
            defaultLensFacing = LensFacingOption.fromId(prefs[Keys.DEFAULT_LENS] ?: LensFacingOption.BACK.id),
            defaultAspectRatio = AspectRatioOption.fromId(prefs[Keys.DEFAULT_ASPECT] ?: AspectRatioOption.RATIO_4_3.id),
            saveFolder = SaveFolderOption.fromId(prefs[Keys.SAVE_FOLDER] ?: SaveFolderOption.PICTURES.id),
            shutterSoundEnabled = prefs[Keys.SHUTTER_SOUND] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTICS] ?: true,
            horizonLevelEnabled = prefs[Keys.HORIZON_LEVEL] ?: true,
            faceDetectionEnabled = prefs[Keys.FACE_DETECTION] ?: false,
            objectDetectionEnabled = prefs[Keys.OBJECT_DETECTION] ?: false,
            overlayConfig = overlayConfig
        )
    }

    override suspend fun updateOverlayConfig(transform: (OverlayConfig) -> OverlayConfig) {
        context.frameCraftSettingsDataStore.edit { prefs ->
            val current = mapPreferences(prefs).overlayConfig
            val updated = transform(current)
            prefs[Keys.OVERLAY_VISIBLE] = updated.isVisible
            prefs[Keys.ACTIVE_GUIDES] = updated.activeGuides.joinToString(",") { it.id }
            prefs[Keys.OVERLAY_OPACITY] = updated.opacity.coerceIn(0.15f, 1f)
            prefs[Keys.OVERLAY_THICKNESS] = updated.lineThicknessDp.coerceIn(0.75f, 4f)
            prefs[Keys.OVERLAY_COLOR] = updated.colorOption.id
            prefs[Keys.SHOW_DOTS] = updated.showDots
            prefs[Keys.SHOW_SECONDARY] = updated.showSecondaryGuides
            prefs[Keys.SHOW_LABELS] = updated.showLabels
            prefs[Keys.SHOW_SPIRAL] = updated.showGoldenSpiral
            prefs[Keys.SPIRAL_ORIENTATION] = updated.spiralOrientation.name
            prefs[Keys.VP_X] = updated.vanishingPointX.coerceIn(0.08f, 0.92f)
            prefs[Keys.VP_Y] = updated.vanishingPointY.coerceIn(0.08f, 0.92f)
            prefs[Keys.PERSPECTIVE_MODE] = updated.perspectiveMode.name
            prefs[Keys.GUIDE_ROTATION] = updated.guideRotationDegrees.coerceIn(-180f, 180f)
            prefs[Keys.RULE_OF_SPACE_RIGHT] = updated.ruleOfSpaceRightward
            prefs[Keys.RULE_OF_ODDS_COUNT] = if (updated.ruleOfOddsCount >= 5) 5 else 3
        }
    }

    override suspend fun setDefaultLensFacing(lensFacing: LensFacingOption) {
        context.frameCraftSettingsDataStore.edit { it[Keys.DEFAULT_LENS] = lensFacing.id }
    }

    override suspend fun setDefaultAspectRatio(aspectRatio: AspectRatioOption) {
        context.frameCraftSettingsDataStore.edit { it[Keys.DEFAULT_ASPECT] = aspectRatio.id }
    }

    override suspend fun setSaveFolder(saveFolder: SaveFolderOption) {
        context.frameCraftSettingsDataStore.edit { it[Keys.SAVE_FOLDER] = saveFolder.id }
    }

    override suspend fun setShutterSoundEnabled(enabled: Boolean) {
        context.frameCraftSettingsDataStore.edit { it[Keys.SHUTTER_SOUND] = enabled }
    }

    override suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.frameCraftSettingsDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    override suspend fun setHorizonLevelEnabled(enabled: Boolean) {
        context.frameCraftSettingsDataStore.edit { it[Keys.HORIZON_LEVEL] = enabled }
    }

    override suspend fun setFaceDetectionEnabled(enabled: Boolean) {
        context.frameCraftSettingsDataStore.edit { it[Keys.FACE_DETECTION] = enabled }
    }

    override suspend fun setObjectDetectionEnabled(enabled: Boolean) {
        context.frameCraftSettingsDataStore.edit { it[Keys.OBJECT_DETECTION] = enabled }
    }

    override suspend fun resetAll() {
        context.frameCraftSettingsDataStore.edit { it.clear() }
    }

    override suspend fun resetOverlayOnly() {
        updateOverlayConfig { OverlayConfig() }
    }
}
