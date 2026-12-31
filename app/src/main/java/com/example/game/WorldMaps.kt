package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.R

object WorldMaps {

    private fun parseMap(
        rows: List<String>,
        override: Map<Pair<Int, Int>, TileType> = emptyMap(),
    ): Array<Array<TileType>> {
        val h = rows.size
        val w = rows.first().length
        return Array(h) { y ->
            Array(w) { x ->
                override[x to y] ?: when (rows[y][x]) {
                    '#' -> TileType.WALL
                    'W' -> TileType.WINDOW_WALL
                    '.' -> TileType.FLOOR_WOOD
                    'c' -> TileType.FLOOR_CARPET
                    't' -> TileType.FLOOR_TILE
                    's' -> TileType.FLOOR_STONE
                    'D' -> TileType.DOOR_OPEN
                    'L' -> TileType.DOOR_LOCKED
                    '_' -> TileType.VOID
                    else -> TileType.WALL
                }
            }
        }
    }

    fun buildAllRooms(): Map<RoomId, RoomDefinition> = mapOf(
        RoomId.HALL to buildHall(),
        RoomId.RECEPTION to buildReception(),
        RoomId.SARI_ROOM to buildSariRoom(),
        RoomId.STORAGE to buildStorage(),
        RoomId.LIBRARY to buildLibrary(),
        RoomId.CHAPEL to buildChapel(),
        RoomId.GARDEN to buildGarden(),
        RoomId.ROOM_13 to buildRoom13(),
    )

    private fun buildHall(): RoomDefinition {
        val rows = listOf(
            "###WD###L###DW####",
            "#................#",
            "#.......c........#",
            "#.......c........#",
            "#.......c........#",
            "D.cccccccccccccc.D",
            "#.......c........#",
            "#.......c........#",
            "#.......c........#",
            "#................#",
            "####W###L###DW####",
        )
        val overrides = mapOf(
            (4 to 0) to TileType.DOOR_OPEN,
            (8 to 0) to TileType.DOOR_LOCKED,
            (12 to 0) to TileType.DOOR_OPEN,
            (0 to 5) to TileType.DOOR_OPEN,
            (17 to 5) to TileType.DOOR_OPEN,
            (8 to 10) to TileType.DOOR_LOCKED,
            (12 to 10) to TileType.DOOR_OPEN,
            (1 to 1) to TileType.FURNITURE_WARDROBE,
            (16 to 1) to TileType.FURNITURE_WARDROBE,
            (6 to 1) to TileType.FURNITURE_CANDLE,
            (10 to 1) to TileType.FURNITURE_CANDLE,
            (2 to 8) to TileType.FURNITURE_SOFA,
            (14 to 8) to TileType.FURNITURE_SOFA,
            (6 to 2) to TileType.NOTE_GLOW,
            (10 to 2) to TileType.FURNITURE_CLOCK,
            (12 to 7) to TileType.PHOTO_WALL,
            (8 to 7) to TileType.NOTE_GLOW,
        )
        val doors = mapOf(
            (0 to 5) to DoorLink(RoomId.RECEPTION, 11.8f, 5.0f, Direction.LEFT),
            (4 to 0) to DoorLink(RoomId.SARI_ROOM, 6.5f, 7.6f, Direction.UP),
            (12 to 0) to DoorLink(RoomId.CHAPEL, 5.5f, 7.6f, Direction.UP),
            (17 to 5) to DoorLink(RoomId.STORAGE, 1.8f, 5.0f, Direction.RIGHT),
            (12 to 10) to DoorLink(RoomId.LIBRARY, 6.5f, 1.8f, Direction.DOWN),
            (8 to 0) to DoorLink(RoomId.ROOM_13, 5.5f, 7.6f, Direction.UP, lockedByFlag = StoryFlag.ROOM13_UNLOCKED),
        )
        val interactables = listOf(
            InteractTarget("hall_door_13", 8, 0, "Pintu 13", isDoor = true),
            InteractTarget("hall_door_sari", 4, 0, "Kamar 02", isDoor = true),
            InteractTarget("hall_door_cha", 12, 0, "Kamar 05", isDoor = true),
            InteractTarget("hall_door_rec", 0, 5, "Kamar 01", isDoor = true),
            InteractTarget("hall_door_sto", 17, 5, "Kamar 03", isDoor = true),
            InteractTarget("hall_door_lib", 12, 10, "Kamar 04", isDoor = true),
            InteractTarget("hall_front_door", 8, 10, "Pintu Keluar"),
            InteractTarget("hall_tv", 6, 2, "TV Tua"),
            InteractTarget("hall_clock", 10, 2, "Jam 02:14"),
            InteractTarget("hall_photos", 12, 7, "Foto Lama"),
            InteractTarget("hall_wardrobe", 1, 1, "Sembunyi", isHideSpot = true),
            InteractTarget("hall_wardrobe_east", 16, 1, "Sembunyi", isHideSpot = true),
            InteractTarget("hall_note", 8, 7, "Denah"),
        )
        return RoomDefinition(
            id = RoomId.HALL,
            displayNameRes = R.string.room_hall,
            width = rows.first().length,
            height = rows.size,
            tiles = parseMap(rows, overrides),
            doors = doors,
            interactables = interactables,
            ambientTint = Color(0xFF14101A),
            entityPatrolY = 5.0f,
        )
    }

    private fun buildReception(): RoomDefinition {
        val rows = listOf(
            "###W######W###",
            "#............#",
            "#............#",
            "#............#",
            "#..ccc.......#",
            "#..ccc.......D",
            "#..ccc.......#",
            "#............#",
            "#............#",
            "##############",
        )
        val overrides = mapOf(
            (6 to 1) to TileType.FURNITURE_CLOCK,
            (4 to 2) to TileType.FURNITURE_PHONE,
            (5 to 2) to TileType.FURNITURE_DESK,
            (6 to 2) to TileType.FURNITURE_DESK,
            (7 to 2) to TileType.FURNITURE_DESK,
            (8 to 2) to TileType.FURNITURE_DESK,
            (9 to 2) to TileType.FURNITURE_NPC_DARMO,
            (2 to 7) to TileType.FURNITURE_CABINET,
            (10 to 7) to TileType.FURNITURE_SOFA,
            (11 to 1) to TileType.FURNITURE_CANDLE,
            (13 to 5) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (13 to 5) to DoorLink(RoomId.HALL, 1.8f, 5.0f, Direction.RIGHT),
        )
        val interactables = listOf(
            InteractTarget("npc_darmo", 9, 2, "Pak Darmo", isNpc = true),
            InteractTarget("rec_guestbook", 6, 2, "Buku Tamu"),
            InteractTarget("rec_phone", 4, 2, "Telepon"),
            InteractTarget("rec_clock", 6, 1, "Jam Dinding"),
            InteractTarget("rec_drawer", 8, 2, "Laci"),
            InteractTarget("rec_cabinet", 2, 7, "Lemari Kunci"),
        )
        return RoomDefinition(
            id = RoomId.RECEPTION,
            displayNameRes = R.string.room_reception,
            width = rows.first().length,
            height = rows.size,
            tiles = parseMap(rows, overrides),
            doors = doors,
            interactables = interactables,
            ambientTint = Color(0xFF161015),
        )
    }

    private fun buildSariRoom(): RoomDefinition {
        val rows = listOf(
            "###W##W###W###",
            "#............#",
            "#...cccccc...#",
            "#...cccccc...#",
            "#...cccccc...#",
            "#...cccccc...#",
            "#...cccccc...#",
            "#............#",
            "#............#",
            "######D#######",
        )
        val overrides = mapOf(
            (1 to 1) to TileType.FURNITURE_BED,
            (2 to 1) to TileType.FURNITURE_BED,
            (4 to 0) to TileType.PHOTO_WALL,
            (7 to 1) to TileType.FURNITURE_MIRROR,
            (9 to 1) to TileType.FURNITURE_CANDLE,
            (12 to 1) to TileType.FURNITURE_WARDROBE,
            (10 to 5) to TileType.FLOORBOARD,
            (2 to 7) to TileType.FURNITURE_SOFA,
            (6 to 9) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (6 to 9) to DoorLink(RoomId.HALL, 4.5f, 1.7f, Direction.DOWN),
        )
        val interactables = listOf(
            InteractTarget("sari_bed", 1, 1, "Ranjang"),
            InteractTarget("sari_mirror", 7, 1, "Cermin"),
            InteractTarget("sari_wardrobe", 12, 1, "Sembunyi", isHideSpot = true),
            InteractTarget("sari_floorboard", 10, 5, "Lantai Retak"),
            InteractTarget("sari_photo", 4, 0, "Foto"),
        )
        return RoomDefinition(
            id = RoomId.SARI_ROOM,
            displayNameRes = R.string.room_sari,
            width = rows.first().length,
            height = rows.size,
            tiles = parseMap(rows, overrides),
            doors = doors,
            interactables = interactables,
            ambientTint = Color(0xFF19121B),
        )
    }

    private fun buildStorage(): RoomDefinition {
        val rows = listOf(
            "###W######W###",
            "#tttttttttttt#",
            "#tttttttttttt#",
            "#tttttttttttt#",
            "#tttttttttttt#",
            "DttttttttttttD",
            "#tttttttttttt#",
            "#tttttttttttt#",
            "#tttttttttttt#",
            "##############",
        )
        val overrides = mapOf(
            (1 to 1) to TileType.FURNITURE_CANDLE,
            (3 to 1) to TileType.FURNITURE_FUSEBOX,
            (8 to 1) to TileType.FURNITURE_CABINET,
            (7 to 2) to TileType.FURNITURE_NPC_NAYA,
            (10 to 2) to TileType.NOTE_GLOW,
            (4 to 7) to TileType.FURNITURE_CRATE,
            (5 to 7) to TileType.FURNITURE_CRATE,
            (9 to 7) to TileType.FURNITURE_CRATE,
            (0 to 5) to TileType.DOOR_OPEN,
            (13 to 5) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (0 to 5) to DoorLink(RoomId.HALL, 15.8f, 5.0f, Direction.LEFT),
            (13 to 5) to DoorLink(RoomId.GARDEN, 1.8f, 5.0f, Direction.RIGHT),
        )
        val interactables = listOf(
            InteractTarget("npc_naya", 7, 2, "Naya", isNpc = true),
            InteractTarget("sto_fusebox", 3, 1, "Kotak Sekring"),
            InteractTarget("sto_archive", 8, 1, "Arsip 2023"),
            InteractTarget("sto_clipping", 10, 2, "Koran 2016"),
            InteractTarget("sto_crates", 4, 7, "Peti Tua"),
            InteractTarget("sto_door_garden", 13, 5, "Taman Melati", isDoor = true),
        )
        return RoomDefinition(
            id = RoomId.STORAGE,
            displayNameRes = R.string.room_storage,
            width = rows.first().length,
            height = rows.size,
            tiles = parseMap(rows, overrides),
            doors = doors,
            interactables = interactables,
            ambientTint = Color(0xFF11151B),
        )
    }

    private fun buildLibrary(): RoomDefinition {
        val rows = listOf(
            "######D#######",
            "#............#",
            "#..cccccccc..#",
            "#..cccccccc..#",
            "#..cccccccc..#",
            "#..cccccccc..#",
            "#..cccccccc..#",
            "#............#",
            "#............#",
            "###W######W###",
        )
        val overrides = mapOf(
            (6 to 0) to TileType.DOOR_OPEN,
            (1 to 1) to TileType.FURNITURE_BOOKSHELF,
            (2 to 1) to TileType.FURNITURE_BOOKSHELF,
            (3 to 1) to TileType.FURNITURE_BOOKSHELF,
            (9 to 1) to TileType.FURNITURE_BOOKSHELF,
            (10 to 1) to TileType.FURNITURE_BOOKSHELF,
            (11 to 1) to TileType.FURNITURE_BOOKSHELF,
            (2 to 4) to TileType.FURNITURE_PIANO,
            (6 to 4) to TileType.FURNITURE_NPC_NAYA,
            (9 to 5) to TileType.FURNITURE_DESK,
            (9 to 4) to TileType.NOTE_GLOW,
            (4 to 7) to TileType.FURNITURE_SOFA,
            (11 to 7) to TileType.FURNITURE_CANDLE,
        )
        val doors = mapOf(
            (6 to 0) to DoorLink(RoomId.HALL, 12.5f, 9.0f, Direction.UP),
        )
        val interactables = listOf(
            InteractTarget("npc_naya", 6, 4, "Naya", isNpc = true),
            InteractTarget("lib_books", 2, 1, "Rak Arsip"),
            InteractTarget("lib_piano", 2, 4, "Piano Tua"),
            InteractTarget("lib_note", 9, 4, "Catatan Riset"),
        )
        return RoomDefinition(
            id = RoomId.LIBRARY,
            displayNameRes = R.string.room_library,
            width = rows.first().length,
            height = rows.size,
            tiles = parseMap(rows, overrides),
            doors = doors,
            interactables = interactables,
            ambientTint = Color(0xFF131421),
        )
    }

    private fun buildChapel(): RoomDefinition {
        val rows = listOf(
            "###W####W###",
            "#..cccccc..#",
            "#..cccccc..#",
            "#..cccccc..#",
            "#..cccccc..#",
            "#..cccccc..#",
            "#..cccccc..#",
            "#..cccccc..#",
            "#..........#",
            "#####D######",
        )
        val overrides = mapOf(
            (5 to 1) to TileType.FURNITURE_ALTAR,
            (6 to 1) to TileType.FURNITURE_ALTAR,
            (3 to 2) to TileType.FURNITURE_CANDLE,
            (8 to 2) to TileType.FURNITURE_CANDLE,
            (2 to 5) to TileType.FURNITURE_CANDLE,
            (9 to 5) to TileType.FURNITURE_CANDLE,
            (5 to 3) to TileType.FURNITURE_NPC_RATNA,
            (9 to 7) to TileType.FURNITURE_MEMORIAL,
            (5 to 9) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (5 to 9) to DoorLink(RoomId.HALL, 12.5f, 1.7f, Direction.DOWN),
        )
        val interactables = listOf(
            InteractTarget("npc_ratna", 5, 3, "Ibu Ratna", isNpc = true),
            InteractTarget("cha_altar", 5, 1, "Altar Melati"),
            InteractTarget("cha_candles", 3, 2, "Lilin Doa"),
            InteractTarget("cha_plaque", 9, 7, "Prasasti"),
        )
        return RoomDefinition(
            id = RoomId.CHAPEL,
            displayNameRes = R.string.room_chapel,
            width = rows.first().length,
            height = rows.size,
            tiles = parseMap(rows, overrides),
            doors = doors,
            interactables = interactables,
            ambientTint = Color(0xFF1A1320),
        )
    }

    private fun buildGarden(): RoomDefinition {
        val rows = listOf(
            "################",
            "#ssssssssssssss#",
            "#ssssssssssssss#",
            "#ssssssssssssss#",
            "#ssssssssssssss#",
            "Dssssssssssssss#",
            "#ssssssssssssss#",
            "#ssssssssssssss#",
            "#ssssssssssssss#",
            "################",
        )
        val overrides = mapOf(
            (0 to 5) to TileType.DOOR_OPEN,
            (6 to 3) to TileType.FURNITURE_WELL,
            (11 to 2) to TileType.FURNITURE_MEMORIAL,
            (2 to 1) to TileType.FURNITURE_BUSH,
            (3 to 1) to TileType.FURNITURE_BUSH,
            (4 to 1) to TileType.FURNITURE_BUSH,
            (13 to 1) to TileType.FURNITURE_BUSH,
            (14 to 1) to TileType.FURNITURE_BUSH,
            (2 to 8) to TileType.FURNITURE_BUSH,
            (3 to 8) to TileType.FURNITURE_BUSH,
            (12 to 8) to TileType.FURNITURE_BUSH,
            (13 to 8) to TileType.FURNITURE_BUSH,
            (10 to 5) to TileType.FURNITURE_CANDLE,
            (9 to 4) to TileType.FURNITURE_NPC_RATNA,
            (9 to 5) to TileType.FURNITURE_SOFA,
            (8 to 6) to TileType.NOTE_GLOW,
        )
        val doors = mapOf(
            (0 to 5) to DoorLink(RoomId.STORAGE, 11.8f, 5.0f, Direction.LEFT),
        )
        val interactables = listOf(
            InteractTarget("npc_ratna", 9, 4, "Ibu Ratna", isNpc = true),
            InteractTarget("gar_well", 6, 3, "Sumur Tua"),
            InteractTarget("gar_memorial", 11, 2, "Batu Peringatan"),
            InteractTarget("gar_bench", 9, 5, "Bangku Kayu"),
            InteractTarget("gar_bush", 3, 1, "Semak Melati"),
            InteractTarget("gar_note", 8, 6, "Jimat Melati"),
        )
        return RoomDefinition(
            id = RoomId.GARDEN,
            displayNameRes = R.string.room_garden,
            width = rows.first().length,
            height = rows.size,
            tiles = parseMap(rows, overrides),
            doors = doors,
            interactables = interactables,
            ambientTint = Color(0xFF0E1624),
            isOutdoorRain = true,
        )
    }

    private fun buildRoom13(): RoomDefinition {
        val rows = listOf(
            "###W####W###",
            "#...cccc...#",
            "#...cccc...#",
            "#...cccc...#",
            "#...cccc...#",
            "#...cccc...#",
            "#...cccc...#",
            "#...cccc...#",
            "#..........#",
            "#####D######",
        )
        val overrides = mapOf(
            (5 to 2) to TileType.FURNITURE_SARI,
            (2 to 3) to TileType.FURNITURE_MIRROR,
            (9 to 3) to TileType.TAPE_RECORDER,
            (7 to 5) to TileType.FURNITURE_PHONE,
            (3 to 1) to TileType.FURNITURE_CANDLE,
            (8 to 1) to TileType.FURNITURE_CANDLE,
            (2 to 6) to TileType.FURNITURE_BED,
            (5 to 9) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (5 to 9) to DoorLink(RoomId.HALL, 8.5f, 1.7f, Direction.DOWN, lockedByFlag = StoryFlag.R13_PHONE_DONE),
        )
        val interactables = listOf(
            InteractTarget("r13_sari", 5, 2, "Sosok Sari"),
            InteractTarget("r13_phone", 7, 5, "Ponsel Tua"),
            InteractTarget("r13_bed", 2, 6, "Ranjang Tua"),
            InteractTarget("r13_mirror", 2, 3, "Cermin Retak"),
            InteractTarget("r13_tape", 9, 3, "Pita Kaset"),
        )
        return RoomDefinition(
            id = RoomId.ROOM_13,
            displayNameRes = R.string.room_13,
            width = rows.first().length,
            height = rows.size,
            tiles = parseMap(rows, overrides),
            doors = doors,
            interactables = interactables,
            ambientTint = Color(0xFF201518),
        )
    }
}
