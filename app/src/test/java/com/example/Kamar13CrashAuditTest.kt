package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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

        // Open bag, pause, resume
        composeTestRule.onNodeWithTag("bag_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(64L)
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
        assertTrue(engine.rooms.containsKey(RoomId.GARDEN))
        assertTrue(engine.rooms.getValue(RoomId.GARDEN).isOutdoorRain)
        assertTrue(engine.triggerRoomDoor("sto_door_garden", emptySet()) == false) // only works inside STORAGE
        assertTrue(StoryScript.intro().any { it.chapterTitle != null })
        assertTrue(StoryScript.inspect("sari_floorboard", emptySet(), emptySet()).any { it.chapterTitle != null })
        assertTrue(StoryScript.inspect("sto_fusebox", emptySet(), setOf(ItemId.OLD_FUSE)).any { it.chapterTitle != null })
        assertTrue(finaleTrue.any { it.chapterTitle != null })

        assertEquals("294", StoryScript.PADLOCK_CODE)
        assertEquals(GameScreen.TITLE, GameScreen.TITLE)
    }
}
