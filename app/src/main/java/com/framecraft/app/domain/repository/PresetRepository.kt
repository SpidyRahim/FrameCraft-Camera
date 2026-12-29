package com.framecraft.app.domain.repository

import com.framecraft.app.domain.model.CompositionPreset
import kotlinx.coroutines.flow.Flow

interface PresetRepository {
    val allPresetsFlow: Flow<List<CompositionPreset>>
    val customPresetsFlow: Flow<List<CompositionPreset>>
    suspend fun saveCustomPreset(preset: CompositionPreset)
    suspend fun deleteCustomPreset(presetId: String)
}
