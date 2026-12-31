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
        var searchScareCount = 0
        engine.onCaught = { caughtCount++ }
        engine.onSearchReached = { searchScareCount++ }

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
    fun `entity investigates the last place seen when Raka hides`() {
        val engine = HorrorEngine()
        val flags = setOf(StoryFlag.BRASS_KEY_TAKEN)
        engine.restoreCheckpoint(
            roomId = RoomId.HALL,
            x = 8.5f,
            y = 4.0f,
            lanternOn = true,
            flags = flags,
        )
        // Put the already-active entity within its normal lantern detection range.
        engine.entity.x = 12.5f
        engine.entity.y = 4.0f
        var caughtCount = 0
        engine.onCaught = { caughtCount++ }

        engine.step(0.05f, canMove = true, flags = flags)
        assertTrue("The entity should notice Raka before he hides", engine.entity.chasing)

        engine.setHiding(true)
        engine.step(0.05f, canMove = true, flags = flags)
        assertTrue("Hiding should start an investigation, not instantly reset the entity", engine.entity.searching)
        assertTrue("The entity should stop its direct chase while searching", !engine.entity.chasing)

        // Briefly emerge: if the entity is still close enough, it reacquires the player.
        engine.setHiding(false)
        engine.step(0.05f, canMove = true, flags = flags)
        assertTrue("Leaving cover nearby should let the entity reacquire Raka", engine.entity.chasing)

        engine.setHiding(true)
        engine.step(0.05f, canMove = true, flags = flags)
        assertTrue(engine.entity.searching)

        // It reaches the last known position, waits, then resumes its corridor patrol.
        repeat(180) { engine.step(0.05f, canMove = true, flags = flags) }
        assertTrue("The search should eventually end", !engine.entity.searching)
        assertEquals("A search scare should fire once per hide encounter", 1, searchScareCount)
        assertEquals("Raka remains safe while hidden", 0, caughtCount)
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
        val finalePartial = StoryScript.inspect(
            "r13_sari",
            flags = setOf(StoryFlag.ROOM13_UNLOCKED, StoryFlag.MEDICAL_READ),
            items = setOf(ItemId.RED_RIBBON, ItemId.MEDICAL_FILE, ItemId.FAMILY_PHOTO),
        )
        assertTrue(finalePartial.last().choices.size == 3)

        val finaleAllFour = StoryScript.inspect(
            "r13_sari",
            flags = setOf(StoryFlag.ROOM13_UNLOCKED, StoryFlag.MEDICAL_READ),
            items = setOf(ItemId.RED_RIBBON, ItemId.MEDICAL_FILE, ItemId.FAMILY_PHOTO, ItemId.JASMINE_CHARM),
        )
        assertTrue("All 4 evidence items should add extra monologue line", finaleAllFour.size > finalePartial.size)
        assertTrue("True Ending requires all 4 items", finaleAllFour.last().choices.last().requiresItems.size == 4)

        val engine = HorrorEngine()
        assertEquals("Expected 8 rooms", 8, engine.rooms.size)
        assertTrue(engine.rooms.containsKey(RoomId.LIBRARY))
        assertTrue(engine.rooms.containsKey(RoomId.CHAPEL))
        assertTrue(engine.rooms.containsKey(RoomId.GARDEN))
        assertTrue(engine.rooms.getValue(RoomId.GARDEN).isOutdoorRain)
        assertTrue(engine.triggerRoomDoor("sto_door_garden", emptySet()) == false) // only works inside STORAGE
        // Spawn in ROOM_13 must be walkable
        assertEquals(RoomId.ROOM_13, engine.currentRoomId)
        assertTrue(engine.rooms.getValue(RoomId.ROOM_13).isWalkable(engine.playerX.toInt(), engine.playerY.toInt()))

        // All 3 NPCs have rich intro dialogue in their canon starting locations
        assertTrue(StoryScript.inspect("npc_darmo", emptySet(), emptySet(), RoomId.RECEPTION).size >= 3)
        assertTrue(StoryScript.inspect("npc_naya", emptySet(), emptySet(), RoomId.LIBRARY).size >= 3)
        assertTrue(StoryScript.inspect("npc_ratna", emptySet(), emptySet(), RoomId.GARDEN).size >= 3)
        assertTrue(StoryScript.inspect("npc_ratna", setOf(StoryFlag.MET_RATNA_GARDEN), emptySet(), RoomId.CHAPEL).size >= 3)

        // All 5 chapter banners exist
        assertTrue(StoryScript.intro().any { it.chapterTitle?.contains("BAB 1") == true })
        assertTrue(StoryScript.inspect("npc_naya", emptySet(), emptySet(), RoomId.LIBRARY).any { it.chapterTitle?.contains("BAB 2") == true })
        assertTrue(StoryScript.inspect("npc_ratna", emptySet(), emptySet(), RoomId.GARDEN).any { it.chapterTitle?.contains("BAB 3") == true })
        assertTrue(StoryScript.inspect("npc_ratna", setOf(StoryFlag.MET_RATNA_GARDEN), emptySet(), RoomId.CHAPEL).any { it.chapterTitle?.contains("BAB 4") == true })
        assertTrue(finalePartial.any { it.chapterTitle?.contains("BAB 5") == true })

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
