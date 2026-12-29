package com.framecraft.app.domain.repository

import com.framecraft.app.domain.model.AppSettings
import com.framecraft.app.domain.model.AspectRatioOption
import com.framecraft.app.domain.model.LensFacingOption
import com.framecraft.app.domain.model.OverlayConfig
import com.framecraft.app.domain.model.SaveFolderOption
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settingsFlow: Flow<AppSettings>
    suspend fun updateOverlayConfig(transform: (OverlayConfig) -> OverlayConfig)
    suspend fun setDefaultLensFacing(lensFacing: LensFacingOption)
    suspend fun setDefaultAspectRatio(aspectRatio: AspectRatioOption)
    suspend fun setSaveFolder(saveFolder: SaveFolderOption)
    suspend fun setShutterSoundEnabled(enabled: Boolean)
    suspend fun setHapticFeedbackEnabled(enabled: Boolean)
    suspend fun setHorizonLevelEnabled(enabled: Boolean)
    suspend fun setFaceDetectionEnabled(enabled: Boolean)
    suspend fun setObjectDetectionEnabled(enabled: Boolean)
    suspend fun resetAll()
    suspend fun resetOverlayOnly()
}
