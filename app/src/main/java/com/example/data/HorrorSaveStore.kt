package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.GraphicsQuality
import com.example.game.ScreenOrientationMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.horrorStore: DataStore<Preferences> by preferencesDataStore(name = "kamar13_prefs")

data class SavedHorrorMeta(
    val unlockedEndings: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val orientationMode: ScreenOrientationMode = ScreenOrientationMode.PORTRAIT,
)

class HorrorSaveStore(private val context: Context) {

    private object Keys {
        val ENDINGS = stringSetPreferencesKey("unlocked_endings")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val GRAPHICS = stringPreferencesKey("graphics_quality")
        val ORIENTATION = stringPreferencesKey("orientation_mode")
    }

    val meta: Flow<SavedHorrorMeta> = context.horrorStore.data.map { prefs ->
        SavedHorrorMeta(
            unlockedEndings = prefs[Keys.ENDINGS] ?: emptySet(),
            soundEnabled = prefs[Keys.SOUND] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            graphicsQuality = GraphicsQuality.fromId(prefs[Keys.GRAPHICS]),
            orientationMode = ScreenOrientationMode.fromId(prefs[Keys.ORIENTATION]),
        )
    }

    suspend fun unlockEnding(endingId: String) {
        context.horrorStore.edit { prefs ->
            val current = (prefs[Keys.ENDINGS] ?: emptySet()).toMutableSet()
            current.add(endingId)
            prefs[Keys.ENDINGS] = current
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.horrorStore.edit { prefs -> prefs[Keys.SOUND] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.horrorStore.edit { prefs -> prefs[Keys.HAPTICS] = enabled }
    }

    suspend fun setGraphicsQuality(quality: GraphicsQuality) {
        context.horrorStore.edit { prefs -> prefs[Keys.GRAPHICS] = quality.id }
    }

    suspend fun setOrientationMode(mode: ScreenOrientationMode) {
        context.horrorStore.edit { prefs -> prefs[Keys.ORIENTATION] = mode.id }
    }
}
