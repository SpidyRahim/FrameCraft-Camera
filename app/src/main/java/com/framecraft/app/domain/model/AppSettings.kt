package com.framecraft.app.domain.model

data class AppSettings(
    val defaultLensFacing: LensFacingOption = LensFacingOption.BACK,
    val defaultAspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3,
    val saveFolder: SaveFolderOption = SaveFolderOption.PICTURES,
    val shutterSoundEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val horizonLevelEnabled: Boolean = true,
    val faceDetectionEnabled: Boolean = false,
    val objectDetectionEnabled: Boolean = false,
    val overlayConfig: OverlayConfig = OverlayConfig()
)
