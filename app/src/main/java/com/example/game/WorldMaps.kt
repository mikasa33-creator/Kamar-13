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
        RoomId.GARDEN to buildGarden(),
        RoomId.ROOM_13 to buildRoom13(),
    )

    private fun buildHall(): RoomDefinition {
        val rows = listOf(
            "###W##L##W###",
            "#..D.....D..#",
            "#.....c.....#",
            "#.....c.....#",
            "D.cccccccc.D#",
            "#.....c.....#",
            "#.....c.....#",
            "#.....c.....#",
            "#####W#W#####",
        )
        val overrides = mapOf(
            (3 to 1) to TileType.DOOR_OPEN,
            (6 to 0) to TileType.DOOR_LOCKED,
            (9 to 1) to TileType.FURNITURE_WARDROBE,
            (0 to 4) to TileType.DOOR_OPEN,
            (11 to 4) to TileType.DOOR_OPEN,
            (12 to 4) to TileType.WALL,
            (6 to 6) to TileType.NOTE_GLOW,
            (6 to 8) to TileType.DOOR_LOCKED,
        )
        val doors = mapOf(
            (0 to 4) to DoorLink(RoomId.RECEPTION, 8.2f, 4.0f, Direction.LEFT),
            (3 to 1) to DoorLink(RoomId.SARI_ROOM, 4.5f, 5.8f, Direction.UP),
            (11 to 4) to DoorLink(RoomId.STORAGE, 1.8f, 4.0f, Direction.RIGHT),
            (6 to 0) to DoorLink(RoomId.ROOM_13, 4.0f, 5.8f, Direction.UP, lockedByFlag = StoryFlag.ROOM13_UNLOCKED),
        )
        val interactables = listOf(
            InteractTarget("hall_door_13", 6, 0, "Pintu 13", isDoor = true),
            InteractTarget("hall_wardrobe", 9, 1, "Sembunyi", isHideSpot = true),
            InteractTarget("hall_note", 6, 6, "Catatan"),
            InteractTarget("hall_front_door", 6, 8, "Pintu Keluar"),
            InteractTarget("hall_door_sari", 3, 1, "Kamar 02", isDoor = true),
            InteractTarget("hall_door_rec", 0, 4, "Kamar 01", isDoor = true),
            InteractTarget("hall_door_sto", 11, 4, "Kamar 03", isDoor = true),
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
            entityPatrolY = 4.4f,
        )
    }

    private fun buildReception(): RoomDefinition {
        val rows = listOf(
            "###W####W#",
            "#........#",
            "#........#",
            "#........#",
            "#........D",
            "#........#",
            "#........#",
            "##########",
        )
        val overrides = mapOf(
            (4 to 1) to TileType.FURNITURE_CLOCK,
            (2 to 2) to TileType.FURNITURE_PHONE,
            (3 to 2) to TileType.FURNITURE_DESK,
            (4 to 2) to TileType.FURNITURE_DESK,
            (5 to 2) to TileType.FURNITURE_DESK,
            (2 to 5) to TileType.FURNITURE_CABINET,
            (9 to 4) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (9 to 4) to DoorLink(RoomId.HALL, 1.8f, 4.0f, Direction.RIGHT),
        )
        val interactables = listOf(
            InteractTarget("rec_guestbook", 4, 2, "Buku Tamu"),
            InteractTarget("rec_phone", 2, 2, "Telepon"),
            InteractTarget("rec_clock", 4, 1, "Jam Dinding"),
            InteractTarget("rec_drawer", 5, 2, "Laci"),
            InteractTarget("rec_cabinet", 2, 5, "Lemari Kunci"),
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
            "##W####W##",
            "#........#",
            "#..cccc..#",
            "#..cccc..#",
            "#..cccc..#",
            "#........#",
            "#...D....#",
            "####D#####",
        )
        val overrides = mapOf(
            (1 to 1) to TileType.FURNITURE_BED,
            (2 to 1) to TileType.FURNITURE_BED,
            (5 to 1) to TileType.FURNITURE_MIRROR,
            (8 to 1) to TileType.FURNITURE_WARDROBE,
            (7 to 4) to TileType.FLOORBOARD,
            (3 to 0) to TileType.PHOTO_WALL,
            (4 to 6) to TileType.FLOOR_WOOD,
            (4 to 7) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (4 to 7) to DoorLink(RoomId.HALL, 3.0f, 2.2f, Direction.DOWN),
        )
        val interactables = listOf(
            InteractTarget("sari_bed", 1, 1, "Ranjang"),
            InteractTarget("sari_mirror", 5, 1, "Cermin"),
            InteractTarget("sari_wardrobe", 8, 1, "Sembunyi", isHideSpot = true),
            InteractTarget("sari_floorboard", 7, 4, "Lantai Retak"),
            InteractTarget("sari_photo", 3, 0, "Foto"),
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
            "###W###W##",
            "#tttttttt#",
            "#tttttttt#",
            "#tttttttt#",
            "DttttttttD",
            "#tttttttt#",
            "#tttttttt#",
            "##########",
        )
        val overrides = mapOf(
            (3 to 1) to TileType.FURNITURE_FUSEBOX,
            (7 to 1) to TileType.FURNITURE_CABINET,
            (7 to 2) to TileType.FURNITURE_DOLL,
            (5 to 5) to TileType.FURNITURE_CRATE,
            (6 to 5) to TileType.FURNITURE_CRATE,
            (0 to 4) to TileType.DOOR_OPEN,
            (9 to 4) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (0 to 4) to DoorLink(RoomId.HALL, 10.2f, 4.0f, Direction.LEFT),
            (9 to 4) to DoorLink(RoomId.GARDEN, 1.6f, 4.0f, Direction.RIGHT),
        )
        val interactables = listOf(
            InteractTarget("sto_fusebox", 3, 1, "Kotak Sekring"),
            InteractTarget("sto_archive", 7, 1, "Arsip Medis"),
            InteractTarget("sto_doll", 7, 2, "Boneka Kayu"),
            InteractTarget("sto_crates", 5, 5, "Peti Tua"),
            InteractTarget("sto_door_garden", 9, 4, "Taman", isDoor = true),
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

    private fun buildGarden(): RoomDefinition {
        val rows = listOf(
            "##########",
            "#ssssssss#",
            "#ssssssss#",
            "#ssssssss#",
            "Dssssssss#",
            "#ssssssss#",
            "#ssssssss#",
            "##########",
        )
        val overrides = mapOf(
            (0 to 4) to TileType.DOOR_OPEN,
            (4 to 2) to TileType.FURNITURE_WELL,
            (7 to 2) to TileType.FURNITURE_MEMORIAL,
            (2 to 1) to TileType.FURNITURE_BUSH,
            (3 to 1) to TileType.FURNITURE_BUSH,
            (6 to 6) to TileType.FURNITURE_BUSH,
            (7 to 6) to TileType.FURNITURE_BUSH,
            (5 to 5) to TileType.NOTE_GLOW,
        )
        val doors = mapOf(
            (0 to 4) to DoorLink(RoomId.STORAGE, 8.2f, 4.0f, Direction.LEFT),
        )
        val interactables = listOf(
            InteractTarget("gar_well", 4, 2, "Sumur Tua"),
            InteractTarget("gar_memorial", 7, 2, "Batu Peringatan"),
            InteractTarget("gar_bush", 2, 1, "Semak Melati"),
            InteractTarget("gar_note", 5, 5, "Jimat Melati"),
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
            "###W#W###",
            "#..ccc..#",
            "#..ccc..#",
            "#..ccc..#",
            "#..ccc..#",
            "#.......#",
            "#...D...#",
            "####D####",
        )
        val overrides = mapOf(
            (4 to 1) to TileType.FURNITURE_SARI,
            (2 to 2) to TileType.FURNITURE_MIRROR,
            (6 to 2) to TileType.TAPE_RECORDER,
            (4 to 6) to TileType.FLOOR_WOOD,
            (4 to 7) to TileType.DOOR_OPEN,
        )
        val doors = mapOf(
            (4 to 7) to DoorLink(RoomId.HALL, 6.0f, 1.4f, Direction.DOWN),
        )
        val interactables = listOf(
            InteractTarget("r13_sari", 4, 1, "Sosok Sari"),
            InteractTarget("r13_mirror", 2, 2, "Cermin Retak"),
            InteractTarget("r13_tape", 6, 2, "Pita Kaset"),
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
