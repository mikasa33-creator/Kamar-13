package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.GraphicsQuality
import com.example.game.ItemId
import com.example.game.RoomId
import com.example.game.ScreenOrientationMode
import com.example.game.StoryFlag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.horrorStore: DataStore<Preferences> by preferencesDataStore(name = "kamar13_prefs")

data class SavedRunCheckpoint(
    val roomId: RoomId,
    val playerX: Float,
    val playerY: Float,
    val flags: Set<StoryFlag>,
    val inventory: List<ItemId>,
    val lanternBright: Boolean,
)

data class SavedHorrorMeta(
    val unlockedEndings: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val orientationMode: ScreenOrientationMode = ScreenOrientationMode.PORTRAIT,
    val hasSavedRun: Boolean = false,
)

class HorrorSaveStore(private val context: Context) {

    private object Keys {
        val ENDINGS = stringSetPreferencesKey("unlocked_endings")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val GRAPHICS = stringPreferencesKey("graphics_quality")
        val ORIENTATION = stringPreferencesKey("orientation_mode")

        val HAS_RUN = booleanPreferencesKey("has_saved_run")
        val RUN_ROOM = stringPreferencesKey("run_room")
        val RUN_X = floatPreferencesKey("run_player_x")
        val RUN_Y = floatPreferencesKey("run_player_y")
        val RUN_FLAGS = stringSetPreferencesKey("run_flags")
        val RUN_ITEMS = stringPreferencesKey("run_items")
        val RUN_LANTERN = booleanPreferencesKey("run_lantern")
    }

    val meta: Flow<SavedHorrorMeta> = context.horrorStore.data.map { prefs ->
        SavedHorrorMeta(
            unlockedEndings = prefs[Keys.ENDINGS] ?: emptySet(),
            soundEnabled = prefs[Keys.SOUND] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            graphicsQuality = GraphicsQuality.fromId(prefs[Keys.GRAPHICS]),
            orientationMode = ScreenOrientationMode.fromId(prefs[Keys.ORIENTATION]),
            hasSavedRun = prefs[Keys.HAS_RUN] ?: false,
        )
    }

    suspend fun saveRun(checkpoint: SavedRunCheckpoint) {
        context.horrorStore.edit { prefs ->
            prefs[Keys.HAS_RUN] = true
            prefs[Keys.RUN_ROOM] = checkpoint.roomId.name
            prefs[Keys.RUN_X] = checkpoint.playerX
            prefs[Keys.RUN_Y] = checkpoint.playerY
            prefs[Keys.RUN_FLAGS] = checkpoint.flags.map { it.name }.toSet()
            prefs[Keys.RUN_ITEMS] = checkpoint.inventory.joinToString(",") { it.name }
            prefs[Keys.RUN_LANTERN] = checkpoint.lanternBright
        }
    }

    suspend fun loadRun(): SavedRunCheckpoint? {
        val prefs = context.horrorStore.data.first()
        if (prefs[Keys.HAS_RUN] != true) return null
        val room = runCatching { RoomId.valueOf(prefs[Keys.RUN_ROOM] ?: "") }.getOrDefault(RoomId.HALL)
        val flags = (prefs[Keys.RUN_FLAGS] ?: emptySet()).mapNotNull {
            runCatching { StoryFlag.valueOf(it) }.getOrNull()
        }.toSet()
        val items = (prefs[Keys.RUN_ITEMS] ?: "")
            .split(",")
            .filter { it.isNotBlank() }
            .mapNotNull { runCatching { ItemId.valueOf(it) }.getOrNull() }
        return SavedRunCheckpoint(
            roomId = room,
            playerX = prefs[Keys.RUN_X] ?: 8.5f,
            playerY = prefs[Keys.RUN_Y] ?: 8.2f,
            flags = flags,
            inventory = items,
            lanternBright = prefs[Keys.RUN_LANTERN] ?: true,
        )
    }

    suspend fun clearRun() {
        context.horrorStore.edit { prefs ->
            prefs[Keys.HAS_RUN] = false
            prefs.remove(Keys.RUN_ROOM)
            prefs.remove(Keys.RUN_X)
            prefs.remove(Keys.RUN_Y)
            prefs.remove(Keys.RUN_FLAGS)
            prefs.remove(Keys.RUN_ITEMS)
            prefs.remove(Keys.RUN_LANTERN)
        }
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
