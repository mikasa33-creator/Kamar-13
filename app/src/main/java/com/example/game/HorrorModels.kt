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
    GARDEN,
    ROOM_13,
}

enum class Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT,
}

enum class PortraitId {
    NONE,
    RAKA,
    SARI,
    SHADOW,
}

enum class TileType {
    VOID,
    WALL,
    FLOOR_WOOD,
    FLOOR_CARPET,
    FLOOR_TILE,
    FLOOR_STONE,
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
    FURNITURE_WELL,
    FURNITURE_BUSH,
    FURNITURE_MEMORIAL,
    FLOORBOARD,
    NOTE_GLOW,
    PHOTO_WALL,
    TAPE_RECORDER,
}

enum class StoryFlag {
    INTRO_DONE,
    CHAPTER_2_SHOWN,
    CHAPTER_3_SHOWN,
    CHAPTER_4_SHOWN,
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
    WELL_CHECKED,
    JASMINE_CHARM_TAKEN,
    MEMORIAL_READ,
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
        description = "Kunci tua berkarat berukir '01'. Gagangnya terasa dingin, cocok untuk laci meja resepsionis.",
    ),
    OLD_FUSE(
        title = "Sekring Tua",
        description = "Sekring kaca dari laci resepsionis. Di dalamnya tertera tanda tahun '2023'.",
    ),
    FAMILY_PHOTO(
        title = "Foto Keluarga",
        description = "Foto ulang tahun bertanggal 14 Okt. Di belakang Sari tampak sosok jangkung tanpa wajah memegang pita merah.",
    ),
    TORN_DIARY(
        title = "Sobekan Catatan Sari",
        description = "\"Aku mengunci pintu agar api tak mengejarnya. Namun saat menoleh... Raka masih mengetuk dari dalam.\"",
    ),
    MEDICAL_FILE(
        title = "Arsip Medis",
        description = "Laporan kebakaran 15 Okt 2023. Raka tidak selamat di Kamar 13; Sari selamat dengan trauma berat. Stempel margin: '4'.",
    ),
    RED_RIBBON(
        title = "Pita Merah Pudar",
        description = "Pita rambut kesayangan Kak Sari yang terselip di balik cermin retak. Hangat dan beraroma melati.",
    ),
    JASMINE_CHARM(
        title = "Jimat Melati",
        description = "Untaian melati basah dari taman belakang bertuliskan: \"Jangan pernah percaya suara yang memanggil dari dalam cermin.\"",
    ),
}

enum class Speaker(
    val displayName: String,
    val color: Color,
    val defaultPortrait: PortraitId,
) {
    NARRATOR("", JasmineCream, PortraitId.NONE),
    RAKA("Raka", LanternAmber, PortraitId.RAKA),
    SARI("Sari", WhisperRose, PortraitId.SARI),
    WHISPER("???", BloodCrimson, PortraitId.SHADOW),
    NOTE("Catatan", GhostCyan, PortraitId.NONE),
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
    val portrait: PortraitId = speaker.defaultPortrait,
    val glitch: Boolean = false,
    val showMirrorArt: Boolean = false,
    val sfx: String? = null,
    val choices: List<DialogueChoice> = emptyList(),
    val onShowFlag: StoryFlag? = null,
    val grantItem: ItemId? = null,
    val triggerLightning: Boolean = false,
    val triggerShake: Boolean = false,
    val openPadlockAfter: Boolean = false,
    val chapterTitle: String? = null,
)

enum class EndingType(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val epilogue: String,
    val isGood: Boolean,
    val portrait: PortraitId,
) {
    LOOP(
        id = "ending_a",
        code = "ENDING A",
        title = "Loop Abadi",
        subtitle = "Kamu memilih tetap tinggal dalam kenangan",
        epilogue = "Lenteramu meredup, lalu padam ditelan angin dingin.\nHujan di luar berhenti jatuh tepat di udara.\n\nSuara tawa samar terdengar dari balik cermin, sementara jarum jam berdetak mundur ke angka 02:14.\n\n\"Selamat datang kembali, Raka. Jangan pergi lagi, ya.\"",
        isGood = false,
        portrait = PortraitId.SHADOW,
    ),
    LET_GO(
        id = "ending_b",
        code = "ENDING B",
        title = "Melepaskan",
        subtitle = "Cahaya fajar di balik abu",
        epilogue = "Kak Sari mengusap foto yang terbakar sambil menangis lega.\nUntuk pertama kalinya dalam tiga tahun, pintu depan terbuka sendiri menyambut langit pagi pucat.\n\nTubuhmu terasa ringan seperti embun pagi yang perlahan menghilang.\n\n\"Terima kasih sudah menjagaku sampai sini, Raka. Sampai jumpa.\"",
        isGood = true,
        portrait = PortraitId.SARI,
    ),
    TRUE_TRUTH(
        id = "ending_c",
        code = "ENDING C • SEJATI",
        title = "Kebenaran Sejati",
        subtitle = "Kutukan Kamar 13 hancur selamanya",
        epilogue = "Pita merah dan jimat melati berpendar keemasan saat kau menolak menyebut nama Kak Sari.\n\nTopeng retak di balik cermin pecah berkeping-keping menjadi debu kelopak melati yang hangat. Penghuni Kamar 13 akhirnya musnah bersama penyesalan penginapan tua ini.\n\nKak Sari terbangun dari mimpi buruk tiga tahun itu dengan senyum tenang—dan jam dinding kembali berdetak:\n\n02:15.",
        isGood = true,
        portrait = PortraitId.RAKA,
    ),
}

enum class GameScreen {
    TITLE,
    PROLOGUE,
    PLAYING,
    PAUSED,
    CAUGHT,
    ENDING,
}

enum class PrologueBackdrop {
    RAIN_HALL,
    FLASHBACK_MIRROR,
}

data class PrologueSlide(
    val timestamp: String,
    val title: String,
    val speaker: Speaker,
    val text: String,
    val portrait: PortraitId = speaker.defaultPortrait,
    val backdrop: PrologueBackdrop = PrologueBackdrop.RAIN_HALL,
    val glitch: Boolean = false,
    val sfx: String? = null,
)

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
    val isOutdoorRain: Boolean = false,
    val entityPatrolY: Float? = null,
) {
    fun isWalkable(tx: Int, ty: Int): Boolean {
        if (tx < 0 || ty < 0 || tx >= width || ty >= height) return false
        return when (tiles[ty][tx]) {
            TileType.FLOOR_WOOD,
            TileType.FLOOR_CARPET,
            TileType.FLOOR_TILE,
            TileType.FLOOR_STONE,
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

data class RainDrop(
    var x: Float,
    var y: Float,
    val speed: Float,
    val length: Float,
    val alpha: Float,
)

data class HorrorUiState(
    val screen: GameScreen = GameScreen.TITLE,
    val prologueIndex: Int = 0,
    val currentRoom: RoomId = RoomId.HALL,
    val objectiveHint: String = "Periksa Buku Tamu di Kamar 01.",
    val chapterBanner: String? = null,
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
