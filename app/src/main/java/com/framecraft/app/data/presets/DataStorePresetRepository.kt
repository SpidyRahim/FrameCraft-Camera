package com.framecraft.app.data.presets

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.framecraft.app.domain.model.CompositionGuideType
import com.framecraft.app.domain.model.CompositionPreset
import com.framecraft.app.domain.model.OverlayColorOption
import com.framecraft.app.domain.model.PerspectiveMode
import com.framecraft.app.domain.repository.PresetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.presetsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "framecraft_presets"
)

class DataStorePresetRepository(
    private val context: Context
) : PresetRepository {

    private object Keys {
        val CUSTOM_PRESETS_JSON = stringPreferencesKey("custom_presets_json")
    }

    override val customPresetsFlow: Flow<List<CompositionPreset>> = context.presetsDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> decodePresets(prefs[Keys.CUSTOM_PRESETS_JSON]) }

    override val allPresetsFlow: Flow<List<CompositionPreset>> =
        customPresetsFlow.map { custom -> BuiltInPresets.all + custom }

    override suspend fun saveCustomPreset(preset: CompositionPreset) {
        context.presetsDataStore.edit { prefs ->
            val current = decodePresets(prefs[Keys.CUSTOM_PRESETS_JSON]).toMutableList()
            val sanitized = preset.copy(
                isBuiltIn = false,
                guides = preset.guides.distinct().take(4)
            )
            val existingIndex = current.indexOfFirst { it.id == sanitized.id }
            if (existingIndex >= 0) {
                current[existingIndex] = sanitized
            } else {
                current.add(0, sanitized)
            }
            prefs[Keys.CUSTOM_PRESETS_JSON] = encodePresets(current)
        }
    }

    override suspend fun deleteCustomPreset(presetId: String) {
        context.presetsDataStore.edit { prefs ->
            val updated = decodePresets(prefs[Keys.CUSTOM_PRESETS_JSON])
                .filterNot { it.id == presetId }
            prefs[Keys.CUSTOM_PRESETS_JSON] = encodePresets(updated)
        }
    }

    private fun encodePresets(presets: List<CompositionPreset>): String {
        val array = JSONArray()
        presets.forEach { preset ->
            val obj = JSONObject().apply {
                put("id", preset.id)
                put("name", preset.name)
                put("description", preset.description)
                put("perspective", preset.suggestedPerspective.name)
                put("color", preset.suggestedColor?.id ?: "")
                val guidesArray = JSONArray()
                preset.guides.forEach { guidesArray.put(it.id) }
                put("guides", guidesArray)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodePresets(rawJson: String?): List<CompositionPreset> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(rawJson)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val guidesArray = obj.optJSONArray("guides") ?: JSONArray()
                    val guides = buildList {
                        for (g in 0 until guidesArray.length()) {
                            add(CompositionGuideType.fromId(guidesArray.getString(g)))
                        }
                    }.ifEmpty { listOf(CompositionGuideType.RULE_OF_THIRDS) }

                    val perspectiveRaw = obj.optString("perspective", PerspectiveMode.ONE_POINT.name)
                    val perspective = PerspectiveMode.entries.firstOrNull { it.name == perspectiveRaw }
                        ?: PerspectiveMode.ONE_POINT

                    val colorId = obj.optString("color", "")
                    val color = if (colorId.isNotBlank()) OverlayColorOption.fromId(colorId) else null

                    add(
                        CompositionPreset(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            description = obj.optString("description", "Custom composition preset."),
                            guides = guides,
                            isBuiltIn = false,
                            suggestedPerspective = perspective,
                            suggestedColor = color
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
