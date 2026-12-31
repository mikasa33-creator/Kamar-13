package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.game.EndingType
import com.example.game.GameScreen
import com.example.game.HorrorEngine
import com.example.game.ItemId
import com.example.game.RoomId
import com.example.game.StoryFlag
import com.example.game.StoryScript
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Kamar13CrashAuditTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `launch activity, start game, render canvas frames, and advance intro dialogue without crashing`() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.mainClock.advanceTimeBy(300L)

        composeTestRule.onNodeWithTag("start_game_button").performClick()
        repeat(6) { composeTestRule.mainClock.advanceTimeBy(16L) }

        // Verify cinematic prologue opens before gameplay
        composeTestRule.onNodeWithTag("prologue_screen").assertExists()
        composeTestRule.onNodeWithTag("prologue_card").assertExists()
        composeTestRule.onNodeWithTag("prologue_card").performClick()
        repeat(4) { composeTestRule.mainClock.advanceTimeBy(16L) }
        composeTestRule.onNodeWithTag("prologue_card").performClick()
        repeat(4) { composeTestRule.mainClock.advanceTimeBy(16L) }

        // Skip prologue directly into the hallway gameplay
        composeTestRule.onNodeWithTag("skip_prologue_button").performClick()
        repeat(10) { composeTestRule.mainClock.advanceTimeBy(16L) }

        composeTestRule.onNodeWithTag("dialogue_box").assertExists()
        // Advance through all intro dialogue lines safely
        repeat(6) {
            composeTestRule.onNodeWithTag("dialogue_box").performClick()
            repeat(4) { composeTestRule.mainClock.advanceTimeBy(16L) }
        }

        // Open bag/journal tabs, close, open map modal
        composeTestRule.onNodeWithTag("bag_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(64L)
        composeTestRule.onNodeWithTag("tab_journal").assertExists()
        composeTestRule.onNodeWithTag("tab_items").performClick()
        composeTestRule.mainClock.advanceTimeBy(32L)
        composeTestRule.onNodeWithTag("inventory_close_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(32L)
        composeTestRule.onNodeWithTag("map_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(64L)
        composeTestRule.onNodeWithTag("map_modal").assertExists()
        composeTestRule.onNodeWithTag("pause_button").assertExists()
    }

    @Test
    fun `all rooms, doors, spawns, and story interactions are valid`() {
        val engine = HorrorEngine()
        val allFlags = StoryFlag.entries.toSet()
        val allItems = ItemId.entries.toSet()

        for ((roomId, room) in engine.rooms) {
            assertEquals("Height mismatch in $roomId", room.height, room.tiles.size)
            for (row in room.tiles) {
                assertEquals("Width mismatch in $roomId", room.width, row.size)
            }
            for ((pos, door) in room.doors) {
                val targetRoom = engine.rooms.getValue(door.targetRoom)
                assertTrue(
                    "Door from $roomId@$pos spawns at unwalkable tile (${door.spawnX},${door.spawnY}) in ${door.targetRoom}",
                    targetRoom.isWalkable(door.spawnX.toInt(), door.spawnY.toInt()),
                )
            }
            for (target in room.interactables) {
                if (!target.isHideSpot && !target.isDoor) {
                    val emptyLines = StoryScript.inspect(target.id, emptySet(), emptySet())
                    val fullLines = StoryScript.inspect(target.id, allFlags, allItems)
                    assertNotNull(emptyLines)
                    assertNotNull(fullLines)
                }
            }
        }

        engine.resetNewGame()
        engine.activateEntity()
        var caughtCount = 0
        engine.onCaught = { caughtCount++ }

        repeat(200) { i ->
            engine.inputX = if (i < 100) -1f else 1f
            engine.inputY = if (i % 2 == 0) -1f else 0.5f
            engine.step(0.05f, canMove = true, flags = setOf(StoryFlag.BRASS_KEY_TAKEN))
            assertTrue("playerX finite", engine.playerX.isFinite())
            assertTrue("playerY finite", engine.playerY.isFinite())
        }
        assertTrue("onCaught should fire at most once before respawn", caughtCount <= 1)

        engine.respawnAtHallSafe()
        assertEquals(RoomId.HALL, engine.currentRoomId)
    }


    @Test
    fun `secret ending requires both Arman clues and all four keepsakes`() {
        val allKeepsakes = setOf(
            ItemId.RED_RIBBON,
            ItemId.FAMILY_PHOTO,
            ItemId.MEDICAL_FILE,
            ItemId.JASMINE_CHARM,
        )
        val withoutArmanClues = StoryScript.inspect(
            "r13_sari",
            flags = setOf(StoryFlag.ROOM13_UNLOCKED, StoryFlag.MEDICAL_READ),
            items = allKeepsakes,
        )
        assertEquals(3, withoutArmanClues.last().choices.size)

        val withOnlyOneClue = StoryScript.inspect(
            "r13_sari",
            flags = setOf(
                StoryFlag.ROOM13_UNLOCKED,
                StoryFlag.MEDICAL_READ,
                StoryFlag.ARMAN_ARCHIVE_FOUND,
            ),
            items = allKeepsakes,
        )
        assertEquals(3, withOnlyOneClue.last().choices.size)

        val secretUnlocked = StoryScript.inspect(
            "r13_sari",
            flags = setOf(
                StoryFlag.ROOM13_UNLOCKED,
                StoryFlag.MEDICAL_READ,
                StoryFlag.ARMAN_ARCHIVE_FOUND,
                StoryFlag.ARMAN_WARNING_FOUND,
            ),
            items = allKeepsakes,
        )
        assertEquals(4, secretUnlocked.last().choices.size)
        assertEquals(EndingType.SECRET, secretUnlocked.last().choices.last().nextAction.let {
            (it as com.example.game.DialogueAction.TriggerEnding).ending
        })
        assertTrue(
            StoryScript.computeJournalEntries(
                setOf(StoryFlag.ARMAN_ARCHIVE_FOUND, StoryFlag.ARMAN_WARNING_FOUND),
                emptySet(),
            ).any { it.title.contains("Peringatan dari Sumur") }
        )
    }

    @Test
    fun `verify padlock code and finale dialogue choices`() {
        val finaleTrue = StoryScript.inspect(
            "r13_sari",
            flags = setOf(StoryFlag.ROOM13_UNLOCKED, StoryFlag.MEDICAL_READ),
            items = setOf(ItemId.RED_RIBBON, ItemId.MEDICAL_FILE, ItemId.FAMILY_PHOTO),
        )
        assertTrue(finaleTrue.last().choices.size == 3)

        val finaleWithCharm = StoryScript.inspect(
            "r13_sari",
            flags = setOf(StoryFlag.ROOM13_UNLOCKED, StoryFlag.MEDICAL_READ),
            items = setOf(ItemId.RED_RIBBON, ItemId.MEDICAL_FILE, ItemId.FAMILY_PHOTO, ItemId.JASMINE_CHARM),
        )
        assertTrue("Jasmine charm should add extra monologue line", finaleWithCharm.size > finaleTrue.size)

        val engine = HorrorEngine()
        assertEquals("Expected 8 rooms", 8, engine.rooms.size)
        assertTrue(engine.rooms.containsKey(RoomId.LIBRARY))
        assertTrue(engine.rooms.containsKey(RoomId.CHAPEL))
        assertTrue(engine.rooms.containsKey(RoomId.GARDEN))
        assertTrue(engine.rooms.getValue(RoomId.GARDEN).isOutdoorRain)
        assertTrue(engine.triggerRoomDoor("sto_door_garden", emptySet()) == false) // only works inside STORAGE
        // Spawn in HALL must be walkable
        assertTrue(engine.rooms.getValue(RoomId.HALL).isWalkable(engine.playerX.toInt(), engine.playerY.toInt()))

        // All 3 new NPCs have rich intro dialogue
        assertTrue(StoryScript.inspect("npc_darmo", emptySet(), emptySet()).size >= 3)
        assertTrue(StoryScript.inspect("npc_naya", emptySet(), emptySet()).size >= 3)
        assertTrue(StoryScript.inspect("npc_ratna", emptySet(), emptySet()).size >= 3)

        // All 5 chapter banners exist
        assertTrue(StoryScript.intro().any { it.chapterTitle?.contains("BABAK I") == true })
        assertTrue(StoryScript.inspect("sari_floorboard", emptySet(), emptySet()).any { it.chapterTitle?.contains("BABAK II") == true })
        assertTrue(StoryScript.inspect("sto_fusebox", emptySet(), setOf(ItemId.OLD_FUSE)).any { it.chapterTitle?.contains("BABAK III") == true })
        assertTrue(StoryScript.inspect("sto_archive", setOf(StoryFlag.FUSE_FIXED), emptySet()).any { it.chapterTitle?.contains("BABAK IV") == true })
        assertTrue(finaleTrue.any { it.chapterTitle?.contains("BABAK V") == true })

        // Journal entries grow as story progresses
        val baseJournal = StoryScript.computeJournalEntries(emptySet(), emptySet())
        val fullJournal = StoryScript.computeJournalEntries(StoryFlag.entries.toSet(), ItemId.entries.toSet())
        assertTrue(baseJournal.isNotEmpty())
        assertTrue(fullJournal.size > baseJournal.size + 5)

        // Objective room always maps to a real room
        assertTrue(engine.rooms.containsKey(StoryScript.computeObjectiveRoom(emptySet(), emptySet())))
        assertTrue(engine.rooms.containsKey(StoryScript.computeObjectiveRoom(StoryFlag.entries.toSet(), ItemId.entries.toSet())))

        assertEquals("294", StoryScript.PADLOCK_CODE)
        assertEquals(GameScreen.TITLE, GameScreen.TITLE)
    }
}
