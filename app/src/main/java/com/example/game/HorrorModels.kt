package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.GhostCyan
import com.example.ui.theme.JasmineCream
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.WhisperRose

enum class RoomId {
    HALL,
    RECEPTION,
    SARI_ROOM,
    STORAGE,
    ROOM_13,
}

enum class Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT,
}

enum class TileType {
    VOID,
    WALL,
    FLOOR_WOOD,
    FLOOR_CARPET,
    FLOOR_TILE,
    WINDOW_WALL,
    DOOR_OPEN,
    DOOR_LOCKED,
    FURNITURE_DESK,
    FURNITURE_BED,
    FURNITURE_WARDROBE,
    FURNITURE_MIRROR,
    FURNITURE_PHONE,
    FURNITURE_CLOCK,
    FURNITURE_FUSEBOX,
    FURNITURE_CABINET,
    FURNITURE_DOLL,
    FURNITURE_CRATE,
    FURNITURE_SARI,
    FLOORBOARD,
    NOTE_GLOW,
    PHOTO_WALL,
    TAPE_RECORDER,
}

enum class StoryFlag {
    INTRO_DONE,
    GUESTBOOK_READ,
    PHONE_ANSWERED,
    PHOTO_TAKEN,
    BRASS_KEY_TAKEN,
    OLD_FUSE_TAKEN,
    DIARY_READ,
    FUSE_FIXED,
    MIRROR_CHECKED,
    RED_RIBBON_TAKEN,
    MEDICAL_READ,
    ROOM13_UNLOCKED,
    ENTITY_ACTIVE,
    DOLL_SEEN,
    HALL_NOTE_READ,
    TAPE_PLAYED,
}

enum class ItemId(
    val title: String,
    val description: String,
) {
    BRASS_KEY(
        title = "Kunci Kuningan",
        description = "Kunci tua berkarat berukir nomor '01'. Mungkin cocok untuk laci meja resepsionis.",
    ),
    OLD_FUSE(
        title = "Sekring Tua",
        description = "Sekring kaca dari laci resepsionis. Filamennya masih utuh untuk kotak listrik.",
    ),
    FAMILY_PHOTO(
        title = "Foto Keluarga",
        description = "Foto ulang tahun bertanggal 14 Oktober. Di belakang Sari tampak bayangan tinggi tanpa wajah.",
    ),
    TORN_DIARY(
        title = "Sobekan Catatan",
        description = "\"Aku mengunci pintu dari luar... tapi saat menoleh, dia masih mengetuk dari dalam.\"",
    ),
    MEDICAL_FILE(
        title = "Arsip Medis",
        description = "Laporan kebakaran 15 Okt 2023. Tercatat: Raka tidak selamat di Kamar 13. Margin berstempel '4'.",
    ),
    RED_RIBBON(
        title = "Pita Merah Pudar",
        description = "Pita rambut milik Kak Sari yang disembunyikan di balik cermin. Tercium bau melati hangat.",
    ),
}

enum class Speaker(val displayName: String, val color: Color) {
    NARRATOR("", JasmineCream),
    RAKA("Raka", LanternAmber),
    SARI("Sari", WhisperRose),
    WHISPER("???", BloodCrimson),
    NOTE("Catatan", GhostCyan),
}

data class DialogueChoice(
    val label: String,
    val requiresItems: Set<ItemId> = emptySet(),
    val lockedHint: String? = null,
    val nextAction: DialogueAction,
)

sealed class DialogueAction {
    data object Close : DialogueAction()
    data class JumpTo(val lines: List<DialogueLine>) : DialogueAction()
    data class TriggerEnding(val ending: EndingType) : DialogueAction()
}

data class DialogueLine(
    val speaker: Speaker,
    val text: String,
    val glitch: Boolean = false,
    val showMirrorArt: Boolean = false,
    val sfx: String? = null,
    val choices: List<DialogueChoice> = emptyList(),
    val onShowFlag: StoryFlag? = null,
    val grantItem: ItemId? = null,
    val triggerLightning: Boolean = false,
    val triggerShake: Boolean = false,
    val openPadlockAfter: Boolean = false,
)

enum class EndingType(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val epilogue: String,
    val isGood: Boolean,
) {
    LOOP(
        id = "ending_a",
        code = "ENDING A",
        title = "Loop Abadi",
        subtitle = "Kamu memilih tetap tinggal",
        epilogue = "Lenteramu padam. Hujan berhenti jatuh.\nJarum jam berdetak mundur menuju 02:14.\n\n\"Selamat datang kembali, Raka.\"",
        isGood = false,
    ),
    LET_GO(
        id = "ending_b",
        code = "ENDING B",
        title = "Melepaskan",
        subtitle = "Cahaya fajar di balik abu",
        epilogue = "Kak Sari tersenyum sambil mengusap foto yang terbakar.\nUntuk pertama kalinya dalam tiga tahun, pintu depan terbuka menuju pagi yang tenang.\n\n\"Terima kasih sudah menjagaku sampai sini, Raka.\"",
        isGood = true,
    ),
    TRUE_TRUTH(
        id = "ending_c",
        code = "ENDING C • SEJATI",
        title = "Kebenaran Sejati",
        subtitle = "Kutukan Kamar 13 hancur",
        epilogue = "Ketika kau menolak menyebut namanya, sosok tanpa wajah di balik cermin retak menjadi debu kelopak melati.\n\nKak Sari bangun dengan tenang dari mimpi buruk tiga tahun itu.\nDan untuk selamanya, jam dinding kembali berjalan: 02:15.",
        isGood = true,
    ),
}

enum class GameScreen {
    TITLE,
    PLAYING,
    PAUSED,
    CAUGHT,
    ENDING,
}

data class InteractTarget(
    val id: String,
    val tx: Int,
    val ty: Int,
    val label: String,
    val isHideSpot: Boolean = false,
    val isDoor: Boolean = false,
)

data class RoomDefinition(
    val id: RoomId,
    val displayNameRes: Int,
    val width: Int,
    val height: Int,
    val tiles: Array<Array<TileType>>,
    val doors: Map<Pair<Int, Int>, DoorLink>,
    val interactables: List<InteractTarget>,
    val ambientTint: Color,
    val entityPatrolY: Float? = null,
) {
    fun isWalkable(tx: Int, ty: Int): Boolean {
        if (tx < 0 || ty < 0 || tx >= width || ty >= height) return false
        return when (tiles[ty][tx]) {
            TileType.FLOOR_WOOD,
            TileType.FLOOR_CARPET,
            TileType.FLOOR_TILE,
            TileType.DOOR_OPEN,
            TileType.FLOORBOARD,
            TileType.NOTE_GLOW -> true
            else -> false
        }
    }
}

data class DoorLink(
    val targetRoom: RoomId,
    val spawnX: Float,
    val spawnY: Float,
    val spawnDir: Direction,
    val lockedByFlag: StoryFlag? = null,
)

data class ShadowEntity(
    var x: Float = 2.5f,
    var y: Float = 4.5f,
    var dir: Float = 1f,
    var speed: Float = 1.65f,
    var active: Boolean = false,
    var chasing: Boolean = false,
    var glitchPhase: Float = 0f,
    var visibleAlpha: Float = 0f,
)

data class DustMote(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val alpha: Float,
)

data class HorrorUiState(
    val screen: GameScreen = GameScreen.TITLE,
    val currentRoom: RoomId = RoomId.HALL,
    val objectiveHint: String = "Periksa koridor dan cari tahu ke mana Kak Sari pergi.",
    val nearbyActionLabel: String? = null,
    val isHiding: Boolean = false,
    val lanternBright: Boolean = true,
    val showInventory: Boolean = false,
    val showPadlock: Boolean = false,
    val padlockError: Boolean = false,
    val inventory: List<ItemId> = emptyList(),
    val flags: Set<StoryFlag> = emptySet(),
    val activeDialogue: DialogueLine? = null,
    val dialogueQueue: List<DialogueLine> = emptyList(),
    val ending: EndingType? = null,
    val unlockedEndings: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val dangerLevel: Float = 0f,
    val roomTransitionAlpha: Float = 0f,
    val jumpscareFlash: Float = 0f,
    val clockDisplay: String = "02:14",
)
