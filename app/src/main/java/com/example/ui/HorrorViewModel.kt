package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.HorrorSaveStore
import com.example.data.SavedRunCheckpoint
import com.example.game.DialogueAction
import com.example.game.DialogueChoice
import com.example.game.DialogueLine
import com.example.game.EndingType
import com.example.game.GameScreen
import com.example.game.GraphicsQuality
import com.example.game.HorrorEngine
import com.example.game.HorrorUiState
import com.example.game.InteractTarget
import com.example.game.ItemId
import com.example.game.RoomId
import com.example.game.ScreenOrientationMode
import com.example.game.Speaker
import com.example.game.StoryFlag
import com.example.game.StoryScript
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HorrorViewModel(application: Application) : AndroidViewModel(application) {

    val engine = HorrorEngine()
    val soundManager = SoundManager(application)
    private val saveStore = HorrorSaveStore(application)

    private val _uiState = MutableStateFlow(HorrorUiState())
    val uiState: StateFlow<HorrorUiState> = _uiState.asStateFlow()

    private val _nearbyTarget = MutableStateFlow<InteractTarget?>(null)
    val nearbyTarget: StateFlow<InteractTarget?> = _nearbyTarget.asStateFlow()

    private var proximityJob: Job? = null
    private var chapterJob: Job? = null
    private var toastJob: Job? = null
    private val prologueSlides = StoryScript.prologue()

    init {
        engine.onFootstep = { soundManager.playFootstep() }
        engine.onDoorEnter = { roomId ->
            soundManager.playDoorCreak()
            soundManager.setOutdoorRain(roomId == RoomId.GARDEN)
            _uiState.update { it.copy(currentRoom = roomId) }
            val cur = _uiState.value
            if (roomId == RoomId.HALL && StoryFlag.R13_PHONE_DONE in cur.flags && StoryFlag.LEFT_R13_ONCE !in cur.flags) {
                startDialogue(StoryScript.hallSlamEvent())
            }
            saveCheckpoint()
        }
        engine.onDoorLocked = {
            soundManager.playLocked()
            val cur = _uiState.value
            if (cur.activeDialogue == null) {
                val targetKey = if (engine.currentRoomId == RoomId.ROOM_13) "r13_exit_locked" else "hall_door_13"
                startDialogue(StoryScript.inspect(targetKey, cur.flags, cur.inventory.toSet(), engine.currentRoomId))
            }
        }
        engine.onThunder = { soundManager.playThunder() }
        engine.onHeartbeat = { intensity -> soundManager.playHeartbeat(intensity) }
        engine.onCaught = { onPlayerCaught() }
        engine.onSearchReached = {
            soundManager.playTwistSting()
            engine.triggerLightning()
            engine.triggerShake(0.58f)
        }

        viewModelScope.launch {
            saveStore.meta.collect { meta ->
                soundManager.soundEnabled = meta.soundEnabled
                soundManager.hapticsEnabled = meta.hapticsEnabled
                _uiState.update {
                    it.copy(
                        unlockedEndings = meta.unlockedEndings,
                        soundEnabled = meta.soundEnabled,
                        hapticsEnabled = meta.hapticsEnabled,
                        graphicsQuality = meta.graphicsQuality,
                        orientationMode = meta.orientationMode,
                        hasSavedGame = meta.hasSavedRun,
                    )
                }
            }
        }

        proximityJob = viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                if (state.screen == GameScreen.PLAYING && state.activeDialogue == null && !state.showPadlock && !state.showInventory && !state.showMap) {
                    val target = engine.findNearbyInteractable(state.flags)
                    _nearbyTarget.value = target
                    val label = when {
                        state.isHiding -> "Keluar"
                        target == null -> null
                        target.isHideSpot -> "Sembunyi"
                        target.isNpc -> "Bicara: ${target.label}"
                        target.isDoor -> "Buka ${target.label}"
                        else -> target.label
                    }
                    val isNpc = target?.isNpc == true
                    if (label != state.nearbyActionLabel || isNpc != state.nearbyIsNpc) {
                        _uiState.update { it.copy(nearbyActionLabel = label, nearbyIsNpc = isNpc) }
                    }
                } else if (_nearbyTarget.value != null || state.nearbyActionLabel != null) {
                    _nearbyTarget.value = null
                    _uiState.update { it.copy(nearbyActionLabel = null, nearbyIsNpc = false) }
                }
                delay(80L)
            }
        }
    }

    fun startNewGame() {
        chapterJob?.cancel()
        soundManager.playSwitch()
        soundManager.startAmbience()
        soundManager.setOutdoorRain(false)
        engine.resetNewGame()
        _uiState.update {
            HorrorUiState(
                screen = GameScreen.PROLOGUE,
                prologueIndex = 0,
                currentRoom = RoomId.ROOM_13,
                objectiveHint = StoryScript.computeObjective(emptySet(), emptySet()),
                objectiveRoom = StoryScript.computeObjectiveRoom(emptySet(), emptySet()),
                unlockedEndings = it.unlockedEndings,
                soundEnabled = it.soundEnabled,
                hapticsEnabled = it.hapticsEnabled,
                graphicsQuality = it.graphicsQuality,
                orientationMode = it.orientationMode,
                hasSavedGame = it.hasSavedGame,
                clockDisplay = "02:14",
            )
        }
        playSfx(prologueSlides.firstOrNull()?.sfx)
    }

    fun continueSavedGame() {
        viewModelScope.launch {
            val saved = saveStore.loadRun() ?: return@launch
            chapterJob?.cancel()
            toastJob?.cancel()
            soundManager.playSwitch()
            soundManager.startAmbience()
            soundManager.setOutdoorRain(saved.roomId == RoomId.GARDEN)
            engine.restoreCheckpoint(
                roomId = saved.roomId,
                x = saved.playerX,
                y = saved.playerY,
                lanternOn = saved.lanternBright,
                flags = saved.flags,
            )
            val invSet = saved.inventory.toSet()
            _uiState.update {
                it.copy(
                    screen = GameScreen.PLAYING,
                    currentRoom = saved.roomId,
                    flags = saved.flags,
                    inventory = saved.inventory,
                    lanternBright = saved.lanternBright,
                    isHiding = false,
                    activeDialogue = null,
                    dialogueQueue = emptyList(),
                    showInventory = false,
                    showMap = false,
                    showPadlock = false,
                    showSettings = false,
                    itemToast = null,
                    chapterBanner = null,
                    objectiveHint = StoryScript.computeObjective(saved.flags, invSet),
                    objectiveRoom = StoryScript.computeObjectiveRoom(saved.flags, invSet),
                    clockDisplay = "02:14",
                )
            }
        }
    }

    private fun saveCheckpoint() {
        val state = _uiState.value
        if (state.screen != GameScreen.PLAYING && state.screen != GameScreen.PAUSED) return
        val checkpoint = SavedRunCheckpoint(
            roomId = engine.currentRoomId,
            playerX = engine.playerX,
            playerY = engine.playerY,
            flags = state.flags,
            inventory = state.inventory,
            lanternBright = engine.lanternBright,
        )
        viewModelScope.launch {
            saveStore.saveRun(checkpoint)
        }
        if (!state.hasSavedGame) {
            _uiState.update { it.copy(hasSavedGame = true) }
        }
    }

    fun advancePrologue() {
        val state = _uiState.value
        if (state.screen != GameScreen.PROLOGUE) return
        val nextIndex = state.prologueIndex + 1
        if (nextIndex >= prologueSlides.size) {
            beginGameplay()
        } else {
            _uiState.update { it.copy(prologueIndex = nextIndex) }
            playSfx(prologueSlides[nextIndex].sfx)
        }
    }

    fun skipPrologue() {
        if (_uiState.value.screen != GameScreen.PROLOGUE) return
        soundManager.playSwitch()
        beginGameplay()
    }

    private fun beginGameplay() {
        chapterJob?.cancel()
        engine.resetNewGame()
        _uiState.update {
            it.copy(
                screen = GameScreen.PLAYING,
                prologueIndex = 0,
                currentRoom = RoomId.ROOM_13,
                objectiveHint = StoryScript.computeObjective(emptySet(), emptySet()),
                objectiveRoom = StoryScript.computeObjectiveRoom(emptySet(), emptySet()),
                clockDisplay = "02:14",
            )
        }
        startDialogue(StoryScript.intro())
    }

    fun setMoveInput(dx: Float, dy: Float) {
        engine.inputX = dx
        engine.inputY = dy
    }

    fun onDangerTick(danger: Float) {
        soundManager.updateTension(danger)
        if (kotlin.math.abs(_uiState.value.dangerLevel - danger) > 0.04f) {
            _uiState.update { it.copy(dangerLevel = danger) }
        }
    }

    fun toggleLantern() {
        val next = !engine.lanternBright
        engine.lanternBright = next
        soundManager.playSwitch()
        _uiState.update { it.copy(lanternBright = next) }
    }

    fun toggleInventory(show: Boolean) {
        if (show) soundManager.playPageRustle() else soundManager.playSwitch()
        setMoveInput(0f, 0f)
        _uiState.update { it.copy(showInventory = show, showMap = false) }
    }

    fun toggleMap(show: Boolean) {
        if (show) soundManager.playPageRustle() else soundManager.playSwitch()
        setMoveInput(0f, 0f)
        _uiState.update { it.copy(showMap = show, showInventory = false) }
    }

    fun pauseGame() {
        if (_uiState.value.screen == GameScreen.PLAYING) {
            soundManager.playSwitch()
            setMoveInput(0f, 0f)
            saveCheckpoint()
            _uiState.update { it.copy(screen = GameScreen.PAUSED) }
        }
    }

    fun resumeGame() {
        if (_uiState.value.screen == GameScreen.PAUSED) {
            soundManager.playSwitch()
            _uiState.update { it.copy(screen = GameScreen.PLAYING) }
        }
    }

    fun returnToTitle() {
        chapterJob?.cancel()
        toastJob?.cancel()
        saveCheckpoint()
        soundManager.playSwitch()
        soundManager.stopAmbience()
        setMoveInput(0f, 0f)
        _uiState.update {
            it.copy(
                screen = GameScreen.TITLE,
                chapterBanner = null,
                itemToast = null,
                activeDialogue = null,
                dialogueQueue = emptyList(),
                showInventory = false,
                showMap = false,
                showPadlock = false,
                ending = null,
            )
        }
    }

    fun onInteractPressed() {
        val state = _uiState.value
        if (state.screen != GameScreen.PLAYING || state.showInventory || state.showMap || state.showPadlock) return

        // If dialogue active, advance it
        if (state.activeDialogue != null) {
            advanceDialogue()
            return
        }

        // Toggle out of wardrobe hiding
        if (state.isHiding) {
            soundManager.playDoorCreak()
            engine.setHiding(false)
            _uiState.update { it.copy(isHiding = false) }
            return
        }

        val target = engine.findNearbyInteractable(state.flags) ?: return
        setMoveInput(0f, 0f)

        if (target.isHideSpot) {
            soundManager.playDoorCreak()
            engine.setHiding(true)
            _uiState.update { it.copy(isHiding = true) }
            return
        }

        // Direct unlocked door shortcut
        if (target.isDoor && target.id != "hall_door_13") {
            engine.triggerRoomDoor(target.id, state.flags)
            return
        }

        if (target.id == "hall_door_13" && StoryFlag.ROOM13_UNLOCKED in state.flags) {
            engine.triggerRoomDoor("hall_door_13", state.flags)
            return
        }

        val lines = StoryScript.inspect(target.id, state.flags, state.inventory.toSet(), engine.currentRoomId)
        if (lines.isNotEmpty()) {
            startDialogue(lines)
        }
    }

    private fun startDialogue(lines: List<DialogueLine>) {
        if (lines.isEmpty()) return
        setMoveInput(0f, 0f)
        val first = lines.first()
        val rest = lines.drop(1)
        applyLineEffects(first)
        _uiState.update {
            it.copy(
                activeDialogue = first,
                dialogueQueue = rest,
            )
        }
    }

    fun advanceDialogue() {
        val state = _uiState.value
        val current = state.activeDialogue ?: return
        // Wait for choice button click if choices exist
        if (current.choices.isNotEmpty()) return

        if (current.openPadlockAfter) {
            _uiState.update {
                it.copy(
                    activeDialogue = null,
                    dialogueQueue = emptyList(),
                    showPadlock = true,
                    padlockError = false,
                )
            }
            return
        }

        val nextQueue = state.dialogueQueue
        if (nextQueue.isEmpty()) {
            _uiState.update {
                it.copy(
                    activeDialogue = null,
                    dialogueQueue = emptyList(),
                    objectiveHint = StoryScript.computeObjective(it.flags, it.inventory.toSet()),
                    objectiveRoom = StoryScript.computeObjectiveRoom(it.flags, it.inventory.toSet()),
                )
            }
        } else {
            val next = nextQueue.first()
            applyLineEffects(next)
            _uiState.update {
                it.copy(
                    activeDialogue = next,
                    dialogueQueue = nextQueue.drop(1),
                )
            }
        }
    }

    fun selectChoice(choice: DialogueChoice) {
        val state = _uiState.value
        val inventorySet = state.inventory.toSet()
        if (!choice.requiresItems.all { it in inventorySet }) {
            soundManager.playLocked()
            return
        }

        soundManager.playSwitch()
        when (val action = choice.nextAction) {
            DialogueAction.Close -> _uiState.update {
                it.copy(activeDialogue = null, dialogueQueue = emptyList())
            }
            is DialogueAction.JumpTo -> startDialogue(action.lines)
            is DialogueAction.TriggerEnding -> triggerEnding(action.ending)
        }
    }

    private fun playSfx(sfx: String?) {
        when (sfx) {
            "thunder" -> soundManager.playThunder()
            "twist" -> soundManager.playTwistSting()
            "locked" -> soundManager.playLocked()
            "pickup" -> soundManager.playPickup()
            "phone" -> soundManager.playPhoneRing()
            "switch" -> soundManager.playSwitch()
            "heartbeat" -> soundManager.playHeartbeat(0.9f)
            "door" -> soundManager.playDoorCreak()
            "chime" -> soundManager.playChime()
            "splash" -> soundManager.playWaterSplash()
            "rustle" -> soundManager.playPageRustle()
        }
    }

    private fun applyLineEffects(line: DialogueLine) {
        playSfx(line.sfx)
        if (line.triggerLightning) engine.triggerLightning()
        if (line.triggerShake) engine.triggerShake(0.75f)

        if (line.chapterTitle != null) {
            chapterJob?.cancel()
            soundManager.playChime()
            val title = line.chapterTitle
            _uiState.update { it.copy(chapterBanner = title) }
            chapterJob = viewModelScope.launch {
                delay(3200L)
                _uiState.update { cur ->
                    if (cur.chapterBanner == title) cur.copy(chapterBanner = null) else cur
                }
            }
        }

        var grantedNewItem: ItemId? = null
        var stateChangedForSave = false
        _uiState.update { state ->
            val newFlags = if (line.onShowFlag != null) state.flags + line.onShowFlag else state.flags
            val isNewItem = line.grantItem != null && line.grantItem !in state.inventory
            val newItems = if (isNewItem) {
                grantedNewItem = line.grantItem
                state.inventory + line.grantItem
            } else {
                state.inventory
            }
            if (isNewItem || (line.onShowFlag != null && line.onShowFlag !in state.flags)) {
                stateChangedForSave = true
            }
            if (line.onShowFlag == StoryFlag.BRASS_KEY_TAKEN || line.onShowFlag == StoryFlag.MEDICAL_READ) {
                engine.activateEntity()
            }
            state.copy(
                flags = newFlags,
                inventory = newItems,
                objectiveHint = StoryScript.computeObjective(newFlags, newItems.toSet()),
                objectiveRoom = StoryScript.computeObjectiveRoom(newFlags, newItems.toSet()),
            )
        }

        grantedNewItem?.let { item ->
            toastJob?.cancel()
            _uiState.update { it.copy(itemToast = item) }
            toastJob = viewModelScope.launch {
                delay(2800L)
                _uiState.update { cur -> if (cur.itemToast == item) cur.copy(itemToast = null) else cur }
            }
        }
        if (stateChangedForSave) {
            saveCheckpoint()
        }
    }

    fun submitPadlockCode(code: String) {
        if (code == StoryScript.PADLOCK_CODE) {
            soundManager.playPickup()
            engine.triggerLightning()
            _uiState.update { state ->
                val newFlags = state.flags + StoryFlag.ROOM13_UNLOCKED
                state.copy(
                    showPadlock = false,
                    padlockError = false,
                    flags = newFlags,
                    objectiveHint = StoryScript.computeObjective(newFlags, state.inventory.toSet()),
                    objectiveRoom = StoryScript.computeObjectiveRoom(newFlags, state.inventory.toSet()),
                )
            }
            startDialogue(
                listOf(
                    DialogueLine(
                        speaker = Speaker.NARRATOR,
                        text = "Klik! Gembok berkarat terbuka dan jatuh ke karpet. Udara hangat beraroma melati mengalir keluar dari Kamar 13.",
                        sfx = "door",
                    ),
                )
            )
        } else {
            soundManager.playLocked()
            engine.triggerShake(0.45f)
            _uiState.update { it.copy(padlockError = true) }
        }
    }

    fun closePadlock() {
        soundManager.playSwitch()
        _uiState.update { it.copy(showPadlock = false, padlockError = false) }
    }

    private fun onPlayerCaught() {
        if (_uiState.value.screen != GameScreen.PLAYING) return
        soundManager.playJumpscare()
        setMoveInput(0f, 0f)
        _uiState.update {
            it.copy(
                screen = GameScreen.CAUGHT,
                jumpscareFlash = 1f,
                activeDialogue = null,
                dialogueQueue = emptyList(),
            )
        }
    }

    fun respawnAfterCaught() {
        soundManager.playSwitch()
        soundManager.setOutdoorRain(false)
        engine.respawnAtHallSafe()
        _uiState.update {
            it.copy(
                screen = GameScreen.PLAYING,
                currentRoom = RoomId.HALL,
                jumpscareFlash = 0f,
                isHiding = false,
            )
        }
    }

    private fun triggerEnding(ending: EndingType) {
        if (ending.isGood) {
            soundManager.playEndingGood()
        } else {
            soundManager.playTwistSting()
            engine.triggerShake(1f)
        }
        viewModelScope.launch {
            saveStore.unlockEnding(ending.id)
            saveStore.clearRun()
        }
        _uiState.update { state ->
            state.copy(
                screen = GameScreen.ENDING,
                ending = ending,
                activeDialogue = null,
                dialogueQueue = emptyList(),
                itemToast = null,
                hasSavedGame = false,
                unlockedEndings = state.unlockedEndings + ending.id,
                clockDisplay = if (ending == EndingType.TRUE_TRUTH || ending == EndingType.SECRET) "02:15" else "02:14",
            )
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundManager.soundEnabled = next
        if (next) soundManager.playSwitch()
        _uiState.update { it.copy(soundEnabled = next) }
        viewModelScope.launch { saveStore.setSoundEnabled(next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        soundManager.hapticsEnabled = next
        soundManager.playSwitch()
        _uiState.update { it.copy(hapticsEnabled = next) }
        viewModelScope.launch { saveStore.setHapticsEnabled(next) }
    }

    fun toggleSettings(show: Boolean) {
        soundManager.playSwitch()
        setMoveInput(0f, 0f)
        _uiState.update { it.copy(showSettings = show) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        soundManager.playSwitch()
        _uiState.update { it.copy(graphicsQuality = quality) }
        viewModelScope.launch { saveStore.setGraphicsQuality(quality) }
    }

    fun setOrientationMode(mode: ScreenOrientationMode) {
        soundManager.playSwitch()
        _uiState.update { it.copy(orientationMode = mode) }
        viewModelScope.launch { saveStore.setOrientationMode(mode) }
    }

    fun onAppBackgrounded() {
        setMoveInput(0f, 0f)
        soundManager.stopAmbience()
        if (_uiState.value.screen == GameScreen.PLAYING) {
            saveCheckpoint()
            _uiState.update { it.copy(screen = GameScreen.PAUSED) }
        }
    }

    fun onAppResumed() {
        if (_uiState.value.screen == GameScreen.PLAYING) {
            soundManager.startAmbience()
        }
    }

    override fun onCleared() {
        proximityJob?.cancel()
        chapterJob?.cancel()
        toastJob?.cancel()
        soundManager.release()
        super.onCleared()
    }
}
