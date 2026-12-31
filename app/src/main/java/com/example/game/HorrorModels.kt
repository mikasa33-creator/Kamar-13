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
    LIBRARY,
    CHAPEL,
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
    DARMO,
    NAYA,
    RATNA,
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
    FURNITURE_BOOKSHELF,
    FURNITURE_ALTAR,
    FURNITURE_SOFA,
    FURNITURE_PIANO,
    FURNITURE_CANDLE,
    FURNITURE_NPC_DARMO,
    FURNITURE_NPC_NAYA,
    FURNITURE_NPC_RATNA,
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
    CHAPTER_5_SHOWN,
    MET_DARMO,
    MET_NAYA,
    MET_RATNA,
    GUESTBOOK_READ,
    PHONE_ANSWERED,
    PHOTO_TAKEN,
    BRASS_KEY_TAKEN,
    OLD_FUSE_TAKEN,
    DIARY_READ,
    LIBRARY_NOTE_READ,
    CHAPEL_ALTAR_CHECKED,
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
    ARMAN_ARCHIVE_FOUND,
    ARMAN_WARNING_FOUND,
}

enum class ItemId(
    val title: String,
    val description: String,
) {
    BRASS_KEY(
        title = "Kunci Kuningan",
        description = "Kunci tua berukir '01' dari lemari lobi. Cocok untuk laci terkunci di meja resepsionis.",
    ),
    OLD_FUSE(
        title = "Sekring Tua",
        description = "Sekring kaca dari laci resepsionis. Digunakan untuk menyalakan kotak sekring di Kamar 03 (Dapur & Arsip).",
    ),
    FAMILY_PHOTO(
        title = "Foto Keluarga",
        description = "Foto ulang tahun bertanggal 14 Okt 2023. Di belakang Sari tampak bayangan tinggi berwajah retak.",
    ),
    TORN_DIARY(
        title = "Sobekan Catatan Sari",
        description = "\"Aku mengunci pintu agar api tak mengejarnya... tapi aku justru meninggalkan Raka di dalam.\"",
    ),
    MEDICAL_FILE(
        title = "Laporan Kebakaran",
        description = "Arsip 15 Okt 2023: satu korban tak selamat di Kamar 13—Raka. Kak Sari selamat. Angka arsip di pojok: '4'.",
    ),
    RED_RIBBON(
        title = "Pita Merah Pudar",
        description = "Pita rambut kesayangan Kak Sari dari balik cermin retak. Hangat dan menjadi bukti ikatan keluarga kalian.",
    ),
    JASMINE_CHARM(
        title = "Jimat Melati",
        description = "Untaian melati dari taman belakang. Pesannya jelas: \"Kutukan Kamar 13 hanya meniru suara orang yang kau rindukan.\"",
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
    DARMO("Pak Darmo", Color(0xFFE0B47E), PortraitId.DARMO),
    NAYA("Naya", Color(0xFF7FD9B8), PortraitId.NAYA),
    RATNA("Ibu Ratna", Color(0xFFD0A8E8), PortraitId.RATNA),
    WHISPER("???", BloodCrimson, PortraitId.SHADOW),
    NOTE("Catatan", GhostCyan, PortraitId.NONE),
}

data class JournalEntry(
    val title: String,
    val body: String,
)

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
        subtitle = "Kamu terjebak dalam suara palsu Kamar 13",
        epilogue = "Lenteramu redup lalu padam di pelukan angin dingin.\nSuara hujan berhenti tepat di udara.\n\nSenyum 'Sari' di hadapanmu retak seperti porselen, sementara jarum jam berdetak mundur kembali ke pukul 02:14.\n\n\"Tinggallah bersamaku lagi, Raka... malam ini takkan pernah usai.\"",
        isGood = false,
        portrait = PortraitId.SHADOW,
    ),
    LET_GO(
        id = "ending_b",
        code = "ENDING B",
        title = "Melepaskan",
        subtitle = "Perpisahan tulus di bawah cahaya fajar",
        epilogue = "Kak Sari menggenggam foto yang hangus di tepinya sambil menangis lega.\nKebenaran yang menyakitkan kini sudah terucap.\n\nUntuk pertama kalinya sejak kebakaran 2023, pintu depan penginapan terbuka sendiri menyambut fajar pucat.\n\n\"Terima kasih sudah menjagaku sampai akhir, Raka. Tidurlah dengan tenang.\"",
        isGood = true,
        portrait = PortraitId.SARI,
    ),
    TRUE_TRUTH(
        id = "ending_c",
        code = "ENDING C • SEJATI",
        title = "Kebenaran Sejati",
        subtitle = "Kutukan Penginapan Melati hancur selamanya",
        epilogue = "Pita Merah dan Jimat Melati berpendar keemasan saat kau menolak suara palsu di balik cermin.\n\nSosok peniru itu terurai menjadi kelopak melati hangat—membebaskan roh penghuni lama, Pak Darmo, Naya, dan Ibu Ratna dari malam 02:14.\n\nDi dunia nyata, Kak Sari terbangun dari mimpi buruk tiga tahun itu sambil tersenyum tenang.\n\nJam dinding pun kembali bergerak: 02:15.",
        isGood = true,
        portrait = PortraitId.RAKA,
    ),
    SECRET(
        id = "ending_secret",
        code = "ENDING D • RAHASIA",
        title = "Tamu Terakhir",
        subtitle = "Peringatan Arman akhirnya didengar",
        epilogue = "Di balik lapisan terakhir cermin, Raka menemukan catatan Arman: ia telah mencoba memperingatkan setiap tamu, tetapi suaranya selalu ditiru oleh sesuatu yang bersembunyi di dalam kaca.\n\nKetika nama Arman disebut dan semua bukti disatukan, pantulan itu berhenti bergerak. Untuk pertama kalinya, cermin hanya memantulkan ruangan kosong.\n\nRaka tidak menghapus masa lalu. Ia memastikan kisah Arman tidak lagi dikubur bersama rahasia penginapan. Di luar, jam bergerak melewati 02:15.",
        isGood = true,
        portrait = PortraitId.RAKA,
    ),
}

enum class GraphicsQuality(val id: String, val label: String) {
    LOW("low", "Rendah"),
    MEDIUM("medium", "Sedang"),
    HIGH("high", "Tinggi");

    companion object {
        fun fromId(id: String?): GraphicsQuality = entries.firstOrNull { it.id == id } ?: HIGH
    }
}

enum class ScreenOrientationMode(val id: String, val label: String) {
    PORTRAIT("portrait", "Potrait"),
    LANDSCAPE("landscape", "Landscape"),
    AUTO("auto", "Otomatis");

    companion object {
        fun fromId(id: String?): ScreenOrientationMode = entries.firstOrNull { it.id == id } ?: PORTRAIT
    }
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
    val isNpc: Boolean = false,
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
    var y: Float = 5.0f,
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
    val objectiveHint: String = "Masuk ke Kamar 01 (kiri) dan temui Pak Darmo.",
    val objectiveRoom: RoomId = RoomId.RECEPTION,
    val chapterBanner: String? = null,
    val nearbyActionLabel: String? = null,
    val nearbyIsNpc: Boolean = false,
    val isHiding: Boolean = false,
    val lanternBright: Boolean = true,
    val showInventory: Boolean = false,
    val showMap: Boolean = false,
    val showPadlock: Boolean = false,
    val showSettings: Boolean = false,
    val padlockError: Boolean = false,
    val inventory: List<ItemId> = emptyList(),
    val flags: Set<StoryFlag> = emptySet(),
    val activeDialogue: DialogueLine? = null,
    val dialogueQueue: List<DialogueLine> = emptyList(),
    val ending: EndingType? = null,
    val unlockedEndings: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val orientationMode: ScreenOrientationMode = ScreenOrientationMode.PORTRAIT,
    val dangerLevel: Float = 0f,
    val roomTransitionAlpha: Float = 0f,
    val jumpscareFlash: Float = 0f,
    val clockDisplay: String = "02:14",
)
