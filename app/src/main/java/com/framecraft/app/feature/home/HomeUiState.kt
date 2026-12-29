package com.framecraft.app.feature.home

import com.framecraft.app.domain.model.AppSettings
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.GalleryPhoto

data class HomeUiState(
    val settings: AppSettings = AppSettings(),
    val presets: List<CompositionPreset> = emptyList(),
    val recentPhotos: List<GalleryPhoto> = emptyList(),
    val isRefreshingPhotos: Boolean = false
)
