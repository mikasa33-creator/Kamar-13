package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.DialogueChoice
import com.example.game.DialogueLine
import com.example.game.EndingType
import com.example.game.GameScreen
import com.example.game.HorrorCanvas
import com.example.game.HorrorUiState
import com.example.game.ItemId
import com.example.game.Speaker
import com.example.ui.theme.AgedAsh
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BrassBorder
import com.example.ui.theme.BrassSoft
import com.example.ui.theme.JasmineCream
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LanternGlow
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PanelDark
import com.example.ui.theme.PanelElevated
import com.example.ui.theme.WhisperRose
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun Kamar13Screen(
    viewModel: HorrorViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val nearbyTarget by viewModel.nearbyTarget.collectAsStateWithLifecycle()

    BackHandler(
        enabled = state.showInventory || state.showPadlock || state.screen != GameScreen.TITLE,
    ) {
        when {
            state.showInventory -> viewModel.toggleInventory(false)
            state.showPadlock -> viewModel.closePadlock()
            state.activeDialogue != null -> viewModel.advanceDialogue()
            state.screen == GameScreen.PLAYING -> viewModel.pauseGame()
            state.screen == GameScreen.PAUSED -> viewModel.resumeGame()
            state.screen == GameScreen.CAUGHT -> viewModel.returnToTitle()
            state.screen == GameScreen.ENDING -> viewModel.returnToTitle()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        when (state.screen) {
            GameScreen.TITLE -> TitleScreen(
                state = state,
                onNewGame = viewModel::startNewGame,
                onToggleSound = viewModel::toggleSound,
                onToggleHaptics = viewModel::toggleHaptics,
            )

            GameScreen.PLAYING, GameScreen.PAUSED -> {
                val canMove = state.screen == GameScreen.PLAYING &&
                    state.activeDialogue == null &&
                    !state.showInventory &&
                    !state.showPadlock

                HorrorCanvas(
                    engine = viewModel.engine,
                    canMove = canMove,
                    flags = state.flags,
                    nearbyTarget = nearbyTarget,
                    onDangerTick = viewModel::onDangerTick,
                    modifier = Modifier.fillMaxSize(),
                )

                // Atmospheric mirror illustration overlay for key plot twist reveals
                AnimatedVisibility(
                    visible = state.activeDialogue?.showMirrorArt == true,
                    enter = fadeIn(tween(450)),
                    exit = fadeOut(tween(350)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBg.copy(alpha = 0.72f))
                            .padding(horizontal = 24.dp, vertical = 96.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_twist_mirror),
                            contentDescription = stringResource(R.string.cd_twist_mirror),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 520.dp)
                                .heightIn(max = 260.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.5.dp, BrassBorder, RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }

                // Active top HUD
                HorrorHud(
                    state = state,
                    onPause = viewModel::pauseGame,
                    onToggleLantern = viewModel::toggleLantern,
                    onOpenBag = { viewModel.toggleInventory(true) },
                )

                // Hiding indicator overlay
                AnimatedVisibility(
                    visible = state.isHiding && state.activeDialogue == null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center),
                ) {
                    Surface(
                        color = PanelDark,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BrassSoft),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = AgedAsh, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.label_hiding),
                                style = MaterialTheme.typography.labelLarge,
                                color = JasmineCream,
                            )
                        }
                    }
                }

                // Mobile touch controls (D-Pad + Action button) when not in dialogue/modal
                if (state.activeDialogue == null && !state.showInventory && !state.showPadlock && state.screen == GameScreen.PLAYING) {
                    ControlsOverlay(
                        actionLabel = state.nearbyActionLabel,
                        isHiding = state.isHiding,
                        onDirectionChange = viewModel::setMoveInput,
                        onInteract = viewModel::onInteractPressed,
                    )
                }

                // RPG Maker Dialogue Box
                state.activeDialogue?.let { line ->
                    DialogueBox(
                        line = line,
                        inventory = state.inventory.toSet(),
                        onTypeTick = { viewModel.soundManager.playTypeTick() },
                        onAdvance = viewModel::advanceDialogue,
                        onSelectChoice = viewModel::selectChoice,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                    )
                }

                // 3-Digit Padlock Puzzle Modal
                if (state.showPadlock) {
                    PadlockModal(
                        error = state.padlockError,
                        onUnlock = viewModel::submitPadlockCode,
                        onDismiss = viewModel::closePadlock,
                    )
                }

                // Inventory / Clues Drawer Modal
                if (state.showInventory) {
                    InventoryModal(
                        items = state.inventory,
                        onDismiss = { viewModel.toggleInventory(false) },
                    )
                }

                // Pause Modal
                if (state.screen == GameScreen.PAUSED) {
                    PauseModal(
                        state = state,
                        onResume = viewModel::resumeGame,
                        onRestart = viewModel::startNewGame,
                        onTitle = viewModel::returnToTitle,
                        onToggleSound = viewModel::toggleSound,
                        onToggleHaptics = viewModel::toggleHaptics,
                    )
                }
            }

            GameScreen.CAUGHT -> CaughtScreen(
                onRespawn = viewModel::respawnAfterCaught,
                onTitle = viewModel::returnToTitle,
            )

            GameScreen.ENDING -> EndingScreen(
                ending = state.ending ?: EndingType.LET_GO,
                unlockedCount = state.unlockedEndings.size,
                onPlayAgain = viewModel::startNewGame,
                onTitle = viewModel::returnToTitle,
            )
        }
    }
}

@Composable
private fun TitleScreen(
    state: HorrorUiState,
    onNewGame: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
) {
    val inf = rememberInfiniteTransition(label = "titlePulse")
    val flickerAlpha by inf.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "flicker",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_horror_title_bg),
            contentDescription = stringResource(R.string.cd_title_bg),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        // Dramatic top & bottom vignette for legible typography
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianBg.copy(alpha = 0.84f),
                        0.38f to Color.Transparent,
                        0.72f to ObsidianBg.copy(alpha = 0.65f),
                        1.0f to ObsidianBg.copy(alpha = 0.94f),
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: endings progress badge + sound/haptics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = PanelDark,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, BrassSoft),
                ) {
                    Text(
                        text = "${stringResource(R.string.label_endings)} ${state.unlockedEndings.size}/3",
                        style = MaterialTheme.typography.labelMedium,
                        color = LanternGlow,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("title_sound_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = PanelDark,
                            contentColor = JasmineCream,
                        ),
                    ) {
                        Icon(
                            imageVector = if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_toggle_sound),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleHaptics,
                        modifier = Modifier.testTag("title_haptics_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = PanelDark,
                            contentColor = if (state.hapticsEnabled) JasmineCream else AgedAsh.copy(alpha = 0.45f),
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = stringResource(R.string.cd_toggle_haptics),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(52.dp))

            // Haunting gothic title
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displayLarge,
                color = JasmineCream.copy(alpha = flickerAlpha),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.labelLarge,
                color = LanternAmber,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(1f))

            // Unlocked ending chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 18.dp),
            ) {
                EndingBadgeChip("A", EndingType.LOOP.id in state.unlockedEndings)
                EndingBadgeChip("B", EndingType.LET_GO.id in state.unlockedEndings)
                EndingBadgeChip("C", EndingType.TRUE_TRUTH.id in state.unlockedEndings)
            }

            // RPG Maker brass-bordered Start button
            Button(
                onClick = onNewGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .height(58.dp)
                    .testTag("start_game_button"),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, BrassBorder),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xD92B1B1D),
                    contentColor = JasmineCream,
                ),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = LanternAmber)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_new_game).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.6.sp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun EndingBadgeChip(letter: String, unlocked: Boolean) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = if (unlocked) Color(0x66402B20) else PanelDark,
        border = BorderStroke(1.dp, if (unlocked) LanternAmber else BrassSoft.copy(alpha = 0.35f)),
    ) {
        Text(
            text = if (unlocked) "✦ $letter" else "— $letter",
            style = MaterialTheme.typography.labelSmall,
            color = if (unlocked) LanternGlow else AgedAsh.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun HorrorHud(
    state: HorrorUiState,
    onPause: () -> Unit,
    onToggleLantern: () -> Unit,
    onOpenBag: () -> Unit,
) {
    val roomName = stringResource(
        when (state.currentRoom) {
            com.example.game.RoomId.HALL -> R.string.room_hall
            com.example.game.RoomId.RECEPTION -> R.string.room_reception
            com.example.game.RoomId.SARI_ROOM -> R.string.room_sari
            com.example.game.RoomId.STORAGE -> R.string.room_storage
            com.example.game.RoomId.ROOM_13 -> R.string.room_13
        }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            // Room + eerie clock plaque
            Surface(
                color = PanelDark,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, BrassSoft),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                    Text(
                        text = roomName,
                        style = MaterialTheme.typography.labelMedium,
                        color = JasmineCream,
                    )
                    Text(
                        text = state.clockDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.dangerLevel > 0.3f) BloodCrimson else LanternAmber,
                    )
                }
            }

            // Right utility icons (Lantern stealth toggle, Bag, Pause)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onToggleLantern,
                    modifier = Modifier.testTag("lantern_toggle_button"),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = PanelDark,
                        contentColor = if (state.lanternBright) LanternGlow else AgedAsh,
                    ),
                ) {
                    Icon(
                        imageVector = if (state.lanternBright) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        contentDescription = stringResource(R.string.cd_toggle_lantern),
                        modifier = Modifier.size(21.dp),
                    )
                }

                Box {
                    IconButton(
                        onClick = onOpenBag,
                        modifier = Modifier.testTag("bag_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = PanelDark,
                            contentColor = JasmineCream,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Backpack,
                            contentDescription = stringResource(R.string.cd_open_bag),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    if (state.inventory.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(LanternAmber),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${state.inventory.size}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianBg,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onPause,
                    modifier = Modifier.testTag("pause_button"),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = PanelDark,
                        contentColor = JasmineCream,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = stringResource(R.string.cd_pause),
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Subtle current objective whisper line
        Surface(
            color = PanelDark.copy(alpha = 0.72f),
            shape = RoundedCornerShape(4.dp),
        ) {
            Text(
                text = state.objectiveHint,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = AgedAsh,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun ControlsOverlay(
    actionLabel: String?,
    isHiding: Boolean,
    onDirectionChange: (Float, Float) -> Unit,
    onInteract: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        // Left-thumb smooth virtual D-Pad
        VirtualDPad(
            onDirectionChange = onDirectionChange,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(144.dp),
        )

        // Right-thumb Context Action button
        val enabled = actionLabel != null || isHiding
        Surface(
            onClick = onInteract,
            enabled = enabled,
            shape = CircleShape,
            color = if (enabled) Color(0xE8322224) else PanelDark.copy(alpha = 0.45f),
            border = BorderStroke(
                width = if (enabled) 2.dp else 1.dp,
                color = if (enabled) LanternAmber else BrassSoft.copy(alpha = 0.25f),
            ),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 4.dp)
                .size(84.dp)
                .testTag("interact_button"),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.action_interact),
                    tint = if (enabled) LanternGlow else AgedAsh.copy(alpha = 0.4f),
                    modifier = Modifier.size(26.dp),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = actionLabel ?: stringResource(R.string.action_interact),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (enabled) JasmineCream else AgedAsh.copy(alpha = 0.4f),
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun VirtualDPad(
    onDirectionChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeDir by remember { mutableStateOf("") }

    fun resolve(dx: Float, dy: Float) {
        val deadZone = 18f
        if (abs(dx) < deadZone && abs(dy) < deadZone) {
            activeDir = ""
            onDirectionChange(0f, 0f)
            return
        }
        val norm = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
        activeDir = when {
            abs(dx) > abs(dy) -> if (dx > 0f) "R" else "L"
            else -> if (dy > 0f) "D" else "U"
        }
        onDirectionChange(dx / norm, dy / norm)
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(PanelDark.copy(alpha = 0.72f))
            .border(1.5.dp, BrassSoft, CircleShape)
            .testTag("dpad_control")
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        resolve(offset.x - size.width * 0.5f, offset.y - size.height * 0.5f)
                        tryAwaitRelease()
                        activeDir = ""
                        onDirectionChange(0f, 0f)
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        resolve(offset.x - size.width * 0.5f, offset.y - size.height * 0.5f)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        resolve(change.position.x - size.width * 0.5f, change.position.y - size.height * 0.5f)
                    },
                    onDragEnd = {
                        activeDir = ""
                        onDirectionChange(0f, 0f)
                    },
                    onDragCancel = {
                        activeDir = ""
                        onDirectionChange(0f, 0f)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Directional icons
        Icon(
            Icons.Rounded.KeyboardArrowUp,
            contentDescription = stringResource(R.string.cd_dpad_up),
            tint = if (activeDir == "U") LanternGlow else JasmineCream.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp).size(30.dp),
        )
        Icon(
            Icons.Rounded.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_dpad_down),
            tint = if (activeDir == "D") LanternGlow else JasmineCream.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).size(30.dp),
        )
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.cd_dpad_left),
            tint = if (activeDir == "L") LanternGlow else JasmineCream.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp).size(30.dp),
        )
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = stringResource(R.string.cd_dpad_right),
            tint = if (activeDir == "R") LanternGlow else JasmineCream.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(30.dp),
        )
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(BrassSoft.copy(alpha = 0.45f)),
        )
    }
}

@Composable
private fun DialogueBox(
    line: DialogueLine,
    inventory: Set<ItemId>,
    onTypeTick: () -> Unit,
    onAdvance: () -> Unit,
    onSelectChoice: (DialogueChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    var visibleChars by remember(line) { mutableIntStateOf(0) }
    val isFinished = visibleChars >= line.text.length

    LaunchedEffect(line) {
        visibleChars = 0
        for (i in 1..line.text.length) {
            visibleChars = i
            if (i % 3 == 0 && line.text[i - 1] != ' ') onTypeTick()
            delay(if (line.glitch) 26L else 18L)
        }
    }

    val glitchOffset = if (line.glitch) {
        IntOffset(Random.nextInt(-2, 3), Random.nextInt(-1, 2))
    } else {
        IntOffset.Zero
    }

    val shownText = line.text.take(visibleChars)

    val inf = rememberInfiniteTransition(label = "blink")
    val caretAlpha by inf.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "caret",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .offset { glitchOffset },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Branching choice buttons rendered cleanly above the box once typing completes
        AnimatedVisibility(
            visible = isFinished && line.choices.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 3 },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                line.choices.forEachIndexed { idx, choice ->
                    val unlocked = choice.requiresItems.all { it in inventory }
                    Surface(
                        onClick = { onSelectChoice(choice) },
                        enabled = unlocked,
                        shape = RoundedCornerShape(6.dp),
                        color = if (unlocked) PanelDark else PanelDark.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.2.dp,
                            if (unlocked) BrassBorder else BrassSoft.copy(alpha = 0.25f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("choice_button_$idx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (unlocked) JasmineCream else AgedAsh.copy(alpha = 0.55f),
                                )
                                if (!unlocked && choice.lockedHint != null) {
                                    Text(
                                        text = choice.lockedHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BloodCrimson.copy(alpha = 0.8f),
                                    )
                                }
                            }
                            if (!unlocked) {
                                Icon(
                                    Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = AgedAsh.copy(alpha = 0.5f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Main RPG Maker framed dialog box
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = PanelDark,
            border = BorderStroke(1.8.dp, if (line.glitch) BloodCrimson else BrassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    if (!isFinished) {
                        visibleChars = line.text.length
                    } else {
                        onAdvance()
                    }
                }
                .testTag("dialogue_box"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            ) {
                if (line.speaker != Speaker.NARRATOR) {
                    Text(
                        text = line.speaker.displayName.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = line.speaker.color,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                Text(
                    text = shownText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 23.sp,
                        color = if (line.glitch) WhisperRose else JasmineCream,
                    ),
                    modifier = Modifier.heightIn(min = 52.dp),
                )

                if (isFinished && line.choices.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "▼",
                            fontSize = 12.sp,
                            color = LanternAmber,
                            modifier = Modifier.alpha(caretAlpha),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PadlockModal(
    error: Boolean,
    onUnlock: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var d1 by remember { mutableIntStateOf(0) }
    var d2 by remember { mutableIntStateOf(0) }
    var d3 by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.78f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PanelElevated,
            border = BorderStroke(1.8.dp, if (error) BloodCrimson else BrassBorder),
            modifier = Modifier.widthIn(max = 360.dp),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_padlock_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = JasmineCream,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close), tint = JasmineCream)
                    }
                }

                Text(
                    text = if (error) stringResource(R.string.label_padlock_wrong) else stringResource(R.string.label_padlock_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (error) BloodCrimson else AgedAsh,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    DigitWheel(d1, { d1 = (d1 + 1) % 10 }, { d1 = (d1 + 9) % 10 })
                    DigitWheel(d2, { d2 = (d2 + 1) % 10 }, { d2 = (d2 + 9) % 10 })
                    DigitWheel(d3, { d3 = (d3 + 1) % 10 }, { d3 = (d3 + 9) % 10 })
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = { onUnlock("$d1$d2$d3") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("padlock_unlock_button"),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LanternAmber,
                        contentColor = ObsidianBg,
                    ),
                ) {
                    Text(stringResource(R.string.action_unlock), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun DigitWheel(value: Int, onInc: () -> Unit, onDec: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onInc) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = null, tint = LanternGlow)
        }
        Surface(
            color = ObsidianBg,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.5.dp, BrassBorder),
            modifier = Modifier.size(width = 58.dp, height = 64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "$value",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp),
                    color = JasmineCream,
                )
            }
        }
        IconButton(onClick = onDec) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = LanternGlow)
        }
    }
}

@Composable
private fun InventoryModal(
    items: List<ItemId>,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.78f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PanelElevated,
            border = BorderStroke(1.6.dp, BrassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .heightIn(max = 480.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_inventory),
                        style = MaterialTheme.typography.titleLarge,
                        color = JasmineCream,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close), tint = JasmineCream)
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (items.isEmpty()) {
                    Text(
                        text = stringResource(R.string.label_inventory_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AgedAsh,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        for (item in items) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ObsidianBg.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, BrassSoft),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LanternGlow,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = JasmineCream.copy(alpha = 0.85f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PauseModal(
    state: HorrorUiState,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onTitle: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.72f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PanelElevated,
            border = BorderStroke(1.6.dp, BrassBorder),
            modifier = Modifier.fillMaxWidth().widthIn(max = 340.dp),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.label_paused), style = MaterialTheme.typography.headlineMedium, color = JasmineCream)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = onToggleSound,
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, if (state.soundEnabled) LanternAmber else BrassSoft),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = null,
                                tint = JasmineCream,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(stringResource(R.string.label_sound), style = MaterialTheme.typography.labelMedium, color = JasmineCream)
                        }
                    }
                    Surface(
                        onClick = onToggleHaptics,
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, if (state.hapticsEnabled) LanternAmber else BrassSoft),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Vibration, contentDescription = null, tint = JasmineCream, modifier = Modifier.size(18.dp))
                            Text(stringResource(R.string.label_haptics), style = MaterialTheme.typography.labelMedium, color = JasmineCream)
                        }
                    }
                }
                Button(
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("resume_button"),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LanternAmber, contentColor = ObsidianBg),
                ) {
                    Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, BrassSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = JasmineCream),
                ) {
                    Text(stringResource(R.string.action_new_game), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onTitle,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, BrassSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AgedAsh),
                ) {
                    Text(stringResource(R.string.action_title_screen), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun CaughtScreen(
    onRespawn: () -> Unit,
    onTitle: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF450E16), ObsidianBg),
                )
            )
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.widthIn(max = 360.dp),
        ) {
            Text(
                text = "02:14",
                style = MaterialTheme.typography.labelLarge,
                color = BloodCrimson,
            )
            Text(
                text = stringResource(R.string.label_caught_title),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
                color = JasmineCream,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.label_caught_desc),
                style = MaterialTheme.typography.bodyLarge,
                color = AgedAsh,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onRespawn,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("respawn_button"),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BloodCrimson, contentColor = JasmineCream),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_respawn), style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onTitle,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, BrassSoft),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = JasmineCream),
            ) {
                Text(stringResource(R.string.action_title_screen), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun EndingScreen(
    ending: EndingType,
    unlockedCount: Int,
    onPlayAgain: () -> Unit,
    onTitle: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (ending.isGood) {
                        listOf(Color(0xFF282026), ObsidianBg)
                    } else {
                        listOf(Color(0xFF2B0E14), ObsidianBg)
                    }
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                Image(
                    painter = painterResource(id = R.drawable.img_twist_mirror),
                    contentDescription = stringResource(R.string.cd_twist_mirror),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, BrassBorder, RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                )
            }

            Text(
                text = ending.code,
                style = MaterialTheme.typography.labelLarge,
                color = if (ending.isGood) LanternAmber else BloodCrimson,
            )
            Text(
                text = ending.title,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                color = JasmineCream,
                textAlign = TextAlign.Center,
            )
            Text(
                text = ending.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AgedAsh,
                textAlign = TextAlign.Center,
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = PanelDark,
                border = BorderStroke(1.dp, BrassSoft),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = ending.epilogue,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = JasmineCream,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp),
                )
            }

            Text(
                text = "Ending Terbuka: $unlockedCount / 3",
                style = MaterialTheme.typography.labelMedium,
                color = LanternGlow,
            )

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("ending_play_again_button"),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LanternAmber, contentColor = ObsidianBg),
            ) {
                Text(stringResource(R.string.action_play_again), style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onTitle,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, BrassSoft),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = JasmineCream),
            ) {
                Text(stringResource(R.string.action_title_screen), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
