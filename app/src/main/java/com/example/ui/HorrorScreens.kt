package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.geometry.Offset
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
import com.example.game.GraphicsQuality
import com.example.game.HorrorCanvas
import com.example.game.HorrorUiState
import com.example.game.ItemId
import com.example.game.PortraitId
import com.example.game.PrologueBackdrop
import com.example.game.PrologueSlide
import com.example.game.RoomId
import com.example.game.ScreenOrientationMode
import com.example.game.Speaker
import com.example.game.StoryFlag
import com.example.game.StoryScript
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
        enabled = state.showSettings || state.showInventory || state.showMap || state.showPadlock || state.screen != GameScreen.TITLE,
    ) {
        when {
            state.showSettings -> viewModel.toggleSettings(false)
            state.showInventory -> viewModel.toggleInventory(false)
            state.showMap -> viewModel.toggleMap(false)
            state.showPadlock -> viewModel.closePadlock()
            state.activeDialogue != null -> viewModel.advanceDialogue()
            state.screen == GameScreen.PROLOGUE -> viewModel.returnToTitle()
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
            GameScreen.TITLE -> {
                TitleScreen(
                    state = state,
                    onContinue = viewModel::continueSavedGame,
                    onNewGame = viewModel::startNewGame,
                    onToggleSound = viewModel::toggleSound,
                    onToggleHaptics = viewModel::toggleHaptics,
                    onOpenSettings = { viewModel.toggleSettings(true) },
                )
                if (state.showSettings) {
                    SettingsModal(
                        state = state,
                        onToggleSound = viewModel::toggleSound,
                        onToggleHaptics = viewModel::toggleHaptics,
                        onSelectGraphics = viewModel::setGraphicsQuality,
                        onSelectOrientation = viewModel::setOrientationMode,
                        onDismiss = { viewModel.toggleSettings(false) },
                    )
                }
            }

            GameScreen.PROLOGUE -> {
                val slides = remember { StoryScript.prologue() }
                val slide = slides.getOrElse(state.prologueIndex) { slides.last() }
                PrologueScreen(
                    slide = slide,
                    slideIndex = state.prologueIndex,
                    totalSlides = slides.size,
                    onTypeTick = { viewModel.soundManager.playTypeTick(slide.speaker.name) },
                    onAdvance = viewModel::advancePrologue,
                    onSkip = viewModel::skipPrologue,
                )
            }

            GameScreen.PLAYING, GameScreen.PAUSED -> {
                val canMove = state.screen == GameScreen.PLAYING &&
                    state.activeDialogue == null &&
                    !state.showInventory &&
                    !state.showMap &&
                    !state.showPadlock

                HorrorCanvas(
                    engine = viewModel.engine,
                    canMove = canMove,
                    flags = state.flags,
                    nearbyTarget = nearbyTarget,
                    graphicsQuality = state.graphicsQuality,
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
                    onOpenMap = { viewModel.toggleMap(true) },
                    onOpenBag = { viewModel.toggleInventory(true) },
                )

                // Cinematic chapter title banner overlay
                AnimatedVisibility(
                    visible = state.chapterBanner != null,
                    enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { -it / 2 },
                    exit = fadeOut(tween(500)) + slideOutVertically(tween(500)) { -it / 2 },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 74.dp, start = 20.dp, end = 20.dp),
                ) {
                    Surface(
                        color = PanelDark.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.2.dp, BrassBorder),
                        modifier = Modifier.widthIn(max = 420.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(1.dp)
                                    .background(LanternAmber.copy(alpha = 0.65f)),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = state.chapterBanner.orEmpty(),
                                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.2.sp),
                                color = LanternGlow,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(1.dp)
                                    .background(LanternAmber.copy(alpha = 0.65f)),
                            )
                        }
                    }
                }

                // Item Discovery toast banner
                AnimatedVisibility(
                    visible = state.itemToast != null,
                    enter = fadeIn(tween(260)) + slideInVertically(tween(300)) { -it / 2 },
                    exit = fadeOut(tween(320)) + slideOutVertically(tween(300)) { -it / 2 },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 112.dp, start = 20.dp, end = 20.dp),
                ) {
                    state.itemToast?.let { item ->
                        Surface(
                            color = PanelElevated.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.4.dp, LanternAmber),
                            modifier = Modifier
                                .widthIn(max = 360.dp)
                                .testTag("item_toast_banner"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Backpack,
                                    contentDescription = null,
                                    tint = LanternGlow,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.label_item_found),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LanternAmber,
                                    )
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = JasmineCream,
                                    )
                                }
                            }
                        }
                    }
                }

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
                if (state.activeDialogue == null && !state.showInventory && !state.showMap && !state.showPadlock && state.screen == GameScreen.PLAYING) {
                    ControlsOverlay(
                        actionLabel = state.nearbyActionLabel,
                        isNpc = state.nearbyIsNpc,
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
                        onTypeTick = { viewModel.soundManager.playTypeTick(line.speaker.name) },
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

                // Inventory / Story Journal Drawer Modal
                if (state.showInventory) {
                    InventoryModal(
                        items = state.inventory,
                        flags = state.flags,
                        onDismiss = { viewModel.toggleInventory(false) },
                    )
                }

                // Mini-Map Modal showing all 8 rooms
                if (state.showMap) {
                    MapModal(
                        currentRoom = state.currentRoom,
                        objectiveRoom = state.objectiveRoom,
                        flags = state.flags,
                        onDismiss = { viewModel.toggleMap(false) },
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
                        onSelectGraphics = viewModel::setGraphicsQuality,
                        onSelectOrientation = viewModel::setOrientationMode,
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
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val inf = rememberInfiniteTransition(label = "titlePulse")
    val flickerAlpha by inf.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "flicker",
    )
    val rainPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "titleRain",
    )
    val titleDrops = remember {
        val rng = Random(77)
        List(32) {
            Triple(rng.nextFloat(), rng.nextFloat(), 0.04f + rng.nextFloat() * 0.06f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_horror_title_bg),
            contentDescription = stringResource(R.string.cd_title_bg),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        // Subtle anime-style diagonal rain streaks behind title UI (scaled by graphics quality)
        if (state.graphicsQuality != GraphicsQuality.LOW) {
            val step = if (state.graphicsQuality == GraphicsQuality.MEDIUM) 2 else 1
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 1f || h <= 1f) return@Canvas
                for ((idx, drop) in titleDrops.withIndex()) {
                    if (idx % step != 0) continue
                    val (sx, sy, lenNorm) = drop
                    val y = ((sy + rainPhase) % 1.15f - 0.08f) * h
                    val x = ((sx - rainPhase * 0.22f + 1f) % 1.1f) * w
                    val len = lenNorm * h
                    drawLine(
                        color = Color(0xFFD0E4FF).copy(alpha = 0.20f),
                        start = Offset(x, y),
                        end = Offset(x - len * 0.22f, y + len),
                        strokeWidth = 1.3f * density,
                    )
                }
            }
        }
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
                        text = "${stringResource(R.string.label_endings)} ${state.unlockedEndings.size}/4",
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
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("title_settings_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = PanelDark,
                            contentColor = LanternGlow,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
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
                EndingBadgeChip("?", EndingType.SECRET.id in state.unlockedEndings)
            }

            // Continue saved run button (only shown when checkpoint exists)
            if (state.hasSavedGame) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 360.dp)
                        .height(54.dp)
                        .testTag("continue_game_button"),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, LanternGlow),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LanternAmber.copy(alpha = 0.92f),
                        contentColor = ObsidianBg,
                    ),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ObsidianBg)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_continue).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.6.sp),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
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
private fun PrologueScreen(
    slide: PrologueSlide,
    slideIndex: Int,
    totalSlides: Int,
    onTypeTick: () -> Unit,
    onAdvance: () -> Unit,
    onSkip: () -> Unit,
) {
    val isLastSlide = slideIndex >= totalSlides - 1
    var visibleChars by remember(slideIndex) { mutableIntStateOf(0) }
    val isFinished = visibleChars >= slide.text.length

    LaunchedEffect(slideIndex) {
        visibleChars = 0
        for (i in 1..slide.text.length) {
            if (visibleChars >= slide.text.length) break
            visibleChars = i
            if (i % 3 == 0 && slide.text[i - 1] != ' ') onTypeTick()
            delay(if (slide.glitch) 26L else 19L)
        }
    }

    val inf = rememberInfiniteTransition(label = "prologueFx")
    val rainPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "prologueRain",
    )
    val caretAlpha by inf.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "prologueCaret",
    )
    val rainDrops = remember {
        val rng = Random(2023)
        List(30) {
            Triple(rng.nextFloat(), rng.nextFloat(), 0.045f + rng.nextFloat() * 0.055f)
        }
    }
    val glitchOffset = remember(slideIndex, visibleChars) {
        if (slide.glitch && visibleChars < slide.text.length) {
            IntOffset(Random.nextInt(-3, 4), Random.nextInt(-1, 2))
        } else {
            IntOffset.Zero
        }
    }

    val advanceOrComplete = {
        if (!isFinished) {
            visibleChars = slide.text.length
        } else {
            onAdvance()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("prologue_screen"),
    ) {
        // Crossfading dramatic background illustration
        AnimatedContent(
            targetState = slide.backdrop,
            transitionSpec = { fadeIn(tween(650)) togetherWith fadeOut(tween(450)) },
            label = "prologueBackdrop",
        ) { backdrop ->
            val bgRes = when (backdrop) {
                PrologueBackdrop.RAIN_HALL -> R.drawable.img_horror_title_bg
                PrologueBackdrop.FLASHBACK_MIRROR -> R.drawable.img_twist_mirror
            }
            Image(
                painter = painterResource(id = bgRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(if (backdrop == PrologueBackdrop.FLASHBACK_MIRROR) 0.56f else 0.70f),
            )
        }

        // Animated rain overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas
            val dropColor = if (slide.glitch) BloodCrimson.copy(alpha = 0.22f) else Color(0xFFD0E4FF).copy(alpha = 0.22f)
            for ((sx, sy, lenNorm) in rainDrops) {
                val y = ((sy + rainPhase) % 1.15f - 0.08f) * h
                val x = ((sx - rainPhase * 0.22f + 1f) % 1.1f) * w
                val len = lenNorm * h
                drawLine(
                    color = dropColor,
                    start = Offset(x, y),
                    end = Offset(x - len * 0.22f, y + len),
                    strokeWidth = 1.3f * density,
                )
            }
        }

        // Moody gradient scrim for crystal-clear reading contrast (tap anywhere to advance)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianBg.copy(alpha = 0.88f),
                        0.42f to ObsidianBg.copy(alpha = 0.36f),
                        0.72f to ObsidianBg.copy(alpha = 0.80f),
                        1.0f to ObsidianBg.copy(alpha = 0.96f),
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = advanceOrComplete,
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: PROLOG pill + Skip button (48dp touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = PanelDark.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (slide.glitch) BloodCrimson else BrassSoft),
                ) {
                    Text(
                        text = "${stringResource(R.string.label_prologue)} • ${slideIndex + 1}/$totalSlides",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (slide.glitch) BloodCrimson else LanternGlow,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }

                Surface(
                    onClick = onSkip,
                    shape = RoundedCornerShape(6.dp),
                    color = PanelDark.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, BrassSoft),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("skip_prologue_button"),
                ) {
                    Text(
                        text = "${stringResource(R.string.action_skip)} →",
                        style = MaterialTheme.typography.labelMedium,
                        color = JasmineCream,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            // Animated timestamp & dramatic scene title
            AnimatedContent(
                targetState = slide.timestamp to slide.title,
                transitionSpec = {
                    (fadeIn(tween(420)) + slideInVertically(tween(420)) { -it / 4 }) togetherWith fadeOut(tween(260))
                },
                label = "prologueHeader",
            ) { (timestamp, title) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = timestamp,
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp),
                        color = if (slide.glitch) BloodCrimson else LanternAmber,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                        color = JasmineCream,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Large visual-novel anime portrait centerpiece
            AnimatedContent(
                targetState = slide.portrait,
                transitionSpec = {
                    (fadeIn(tween(380)) + scaleIn(tween(380), initialScale = 0.94f)) togetherWith fadeOut(tween(240))
                },
                label = "prologuePortrait",
            ) { portrait ->
                val portraitRes = when (portrait) {
                    PortraitId.RAKA -> R.drawable.img_portrait_raka
                    PortraitId.SARI -> R.drawable.img_portrait_sari
                    PortraitId.SHADOW -> R.drawable.img_portrait_shadow
                    PortraitId.DARMO -> R.drawable.img_portrait_darmo
                    PortraitId.NAYA -> R.drawable.img_portrait_naya
                    PortraitId.RATNA -> R.drawable.img_portrait_ratna
                    PortraitId.NONE -> null
                }
                if (portraitRes != null) {
                    val borderCol = when (portrait) {
                        PortraitId.SHADOW -> BloodCrimson
                        PortraitId.SARI -> WhisperRose
                        PortraitId.NAYA -> Color(0xFF7FD9B8)
                        PortraitId.RATNA -> Color(0xFFD0A8E8)
                        else -> BrassBorder
                    }
                    val portraitCd = when (portrait) {
                        PortraitId.RAKA -> R.string.cd_portrait_raka
                        PortraitId.SARI -> R.string.cd_portrait_sari
                        PortraitId.DARMO -> R.string.cd_portrait_darmo
                        PortraitId.NAYA -> R.string.cd_portrait_naya
                        PortraitId.RATNA -> R.string.cd_portrait_ratna
                        else -> R.string.cd_portrait_shadow
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBg,
                        border = BorderStroke(2.dp, borderCol),
                        modifier = Modifier
                            .padding(bottom = 14.dp)
                            .size(width = 168.dp, height = 224.dp)
                            .offset { if (slide.glitch) glitchOffset else IntOffset.Zero },
                    ) {
                        Image(
                            painter = painterResource(id = portraitRes),
                            contentDescription = stringResource(portraitCd),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            // Story narration card
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PanelDark.copy(alpha = 0.94f),
                border = BorderStroke(1.6.dp, if (slide.glitch) BloodCrimson else BrassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .offset { glitchOffset }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = advanceOrComplete,
                    )
                    .testTag("prologue_card"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    if (slide.speaker != Speaker.NARRATOR) {
                        Text(
                            text = slide.speaker.displayName.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = slide.speaker.color,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    Text(
                        text = slide.text.take(visibleChars),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = 24.sp,
                            color = if (slide.glitch) WhisperRose else JasmineCream,
                        ),
                        modifier = Modifier.heightIn(min = 66.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Slide progress dots
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(totalSlides) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(width = if (idx == slideIndex) 18.dp else 7.dp, height = 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                idx == slideIndex && slide.glitch -> BloodCrimson
                                                idx == slideIndex -> LanternAmber
                                                idx < slideIndex -> BrassSoft
                                                else -> AgedAsh.copy(alpha = 0.35f)
                                            }
                                        ),
                                )
                            }
                        }

                        if (isFinished && !isLastSlide) {
                            Text(
                                text = "${stringResource(R.string.label_tap_continue)} ▼",
                                style = MaterialTheme.typography.labelSmall,
                                color = LanternAmber,
                                modifier = Modifier.alpha(caretAlpha),
                            )
                        }
                    }
                }
            }

            // Explicit final CTA button on the last prologue slide
            AnimatedVisibility(
                visible = isFinished && isLastSlide,
                enter = fadeIn(tween(300)) + slideInVertically { it / 2 },
            ) {
                Button(
                    onClick = onAdvance,
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .fillMaxWidth()
                        .widthIn(max = 360.dp)
                        .height(54.dp)
                        .testTag("enter_inn_button"),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, BrassBorder),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xE02B1B1D),
                        contentColor = JasmineCream,
                    ),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = LanternAmber)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_enter_inn).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.4.sp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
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
    onOpenMap: () -> Unit,
    onOpenBag: () -> Unit,
) {
    val roomName = stringResource(
        when (state.currentRoom) {
            RoomId.HALL -> R.string.room_hall
            RoomId.RECEPTION -> R.string.room_reception
            RoomId.SARI_ROOM -> R.string.room_sari
            RoomId.STORAGE -> R.string.room_storage
            RoomId.LIBRARY -> R.string.room_library
            RoomId.CHAPEL -> R.string.room_chapel
            RoomId.GARDEN -> R.string.room_garden
            RoomId.ROOM_13 -> R.string.room_13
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

            // Right utility icons (Lantern stealth toggle, Map, Bag/Journal, Pause)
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

                IconButton(
                    onClick = onOpenMap,
                    modifier = Modifier.testTag("map_button"),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = PanelDark,
                        contentColor = LanternGlow,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = stringResource(R.string.cd_open_map),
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

        // Subtle current objective whisper line + live stealth awareness pill in Hall
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = PanelDark.copy(alpha = 0.72f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Text(
                    text = state.objectiveHint,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                    color = AgedAsh,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            val entityActiveInHall = state.currentRoom == RoomId.HALL &&
                (StoryFlag.BRASS_KEY_TAKEN in state.flags || StoryFlag.MEDICAL_READ in state.flags) &&
                StoryFlag.ROOM13_UNLOCKED !in state.flags
            if (entityActiveInHall) {
                val (labelRes, tintColor) = when {
                    state.isHiding -> R.string.label_stealth_hidden to Color(0xFF7FD9B8)
                    state.dangerLevel > 0.58f -> R.string.label_stealth_danger to BloodCrimson
                    state.dangerLevel > 0.25f -> R.string.label_stealth_alert to LanternAmber
                    else -> R.string.label_stealth_safe to AgedAsh
                }
                Surface(
                    color = PanelDark.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, tintColor.copy(alpha = 0.75f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(tintColor),
                        )
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = tintColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlsOverlay(
    actionLabel: String?,
    isNpc: Boolean,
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
                    imageVector = if (isNpc) Icons.Rounded.RecordVoiceOver else Icons.Rounded.Search,
                    contentDescription = stringResource(if (isNpc) R.string.action_talk else R.string.action_interact),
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

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            activeDir = ""
            onDirectionChange(0f, 0f)
        }
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(PanelDark.copy(alpha = 0.72f))
            .border(1.5.dp, BrassSoft, CircleShape)
            .testTag("dpad_control")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    resolve(down.position.x - size.width * 0.5f, down.position.y - size.height * 0.5f)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        change.consume()
                        resolve(change.position.x - size.width * 0.5f, change.position.y - size.height * 0.5f)
                    }
                    activeDir = ""
                    onDirectionChange(0f, 0f)
                }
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
            if (visibleChars >= line.text.length) break
            visibleChars = i
            if (i % 3 == 0 && line.text[i - 1] != ' ') onTypeTick()
            delay(if (line.glitch) 26L else 18L)
        }
    }

    val glitchOffset = remember(line, visibleChars) {
        if (line.glitch && visibleChars < line.text.length) {
            IntOffset(Random.nextInt(-2, 3), Random.nextInt(-1, 2))
        } else {
            IntOffset.Zero
        }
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

        // Anime character portrait bust sliding above the dialogue frame
        val shownPortrait = if (isFinished && line.choices.isNotEmpty()) PortraitId.NONE else line.portrait
        AnimatedContent(
            targetState = shownPortrait,
            transitionSpec = {
                (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 4 }) togetherWith fadeOut(tween(180))
            },
            label = "portraitTransition",
        ) { portrait ->
            val portraitRes = when (portrait) {
                PortraitId.RAKA -> R.drawable.img_portrait_raka
                PortraitId.SARI -> R.drawable.img_portrait_sari
                PortraitId.SHADOW -> R.drawable.img_portrait_shadow
                PortraitId.DARMO -> R.drawable.img_portrait_darmo
                PortraitId.NAYA -> R.drawable.img_portrait_naya
                PortraitId.RATNA -> R.drawable.img_portrait_ratna
                PortraitId.NONE -> null
            }
            if (portraitRes != null) {
                val alignRight = portrait == PortraitId.SARI || portrait == PortraitId.SHADOW || portrait == PortraitId.NAYA
                val frameBorder = when (portrait) {
                    PortraitId.SHADOW -> BloodCrimson
                    PortraitId.SARI -> WhisperRose.copy(alpha = 0.85f)
                    PortraitId.NAYA -> Color(0xFF7FD9B8)
                    PortraitId.RATNA -> Color(0xFFD0A8E8)
                    else -> BrassBorder
                }
                val cdRes = when (portrait) {
                    PortraitId.RAKA -> R.string.cd_portrait_raka
                    PortraitId.SARI -> R.string.cd_portrait_sari
                    PortraitId.DARMO -> R.string.cd_portrait_darmo
                    PortraitId.NAYA -> R.string.cd_portrait_naya
                    PortraitId.RATNA -> R.string.cd_portrait_ratna
                    else -> R.string.cd_portrait_shadow
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    contentAlignment = if (alignRight) Alignment.BottomEnd else Alignment.BottomStart,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianBg,
                        border = BorderStroke(
                            width = if (portrait == PortraitId.SHADOW || line.glitch) 2.dp else 1.5.dp,
                            color = if (line.glitch) BloodCrimson else frameBorder,
                        ),
                        modifier = Modifier
                            .size(width = 112.dp, height = 148.dp)
                            .offset { if (portrait == PortraitId.SHADOW && line.glitch) glitchOffset else IntOffset.Zero }
                            .testTag("dialogue_portrait"),
                    ) {
                        Box {
                            Image(
                                painter = painterResource(id = portraitRes),
                                contentDescription = stringResource(cdRes),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            // Bottom soft gradient blend into dialogue box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.72f)),
                                        )
                                    ),
                            )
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
    flags: Set<StoryFlag>,
    onDismiss: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Jurnal, 1 = Barang
    val journalEntries = remember(flags, items) { StoryScript.computeJournalEntries(flags, items.toSet()) }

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
                .widthIn(max = 440.dp)
                .heightIn(max = 520.dp)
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
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("inventory_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close), tint = JasmineCream)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Toggle tabs: Jurnal Cerita & Barang
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { selectedTab = 0 },
                        shape = RoundedCornerShape(6.dp),
                        color = if (selectedTab == 0) LanternAmber else ObsidianBg.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, if (selectedTab == 0) LanternAmber else BrassSoft),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tab_journal"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${stringResource(R.string.label_journal)} (${journalEntries.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedTab == 0) ObsidianBg else JasmineCream,
                            )
                        }
                    }
                    Surface(
                        onClick = { selectedTab = 1 },
                        shape = RoundedCornerShape(6.dp),
                        color = if (selectedTab == 1) LanternAmber else ObsidianBg.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, if (selectedTab == 1) LanternAmber else BrassSoft),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tab_items"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${stringResource(R.string.label_items)} (${items.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedTab == 1) ObsidianBg else JasmineCream,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (selectedTab == 0) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        for (entry in journalEntries) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ObsidianBg.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, BrassSoft.copy(alpha = 0.8f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LanternGlow,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = entry.body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = JasmineCream.copy(alpha = 0.9f),
                                    )
                                }
                            }
                        }
                    }
                } else {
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
}

@Composable
private fun MapModal(
    currentRoom: RoomId,
    objectiveRoom: RoomId,
    flags: Set<StoryFlag>,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.80f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PanelElevated,
            border = BorderStroke(1.6.dp, BrassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .testTag("map_modal"),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_map),
                        style = MaterialTheme.typography.titleLarge,
                        color = JasmineCream,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close), tint = JasmineCream)
                    }
                }

                // Top wing: Kamar 02 | Kamar 13 | Kamar 05
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MapRoomNode("02\nSari", RoomId.SARI_ROOM, currentRoom, objectiveRoom, false, Modifier.weight(1f))
                    MapRoomNode("13\nTerakhir", RoomId.ROOM_13, currentRoom, objectiveRoom, StoryFlag.ROOM13_UNLOCKED !in flags, Modifier.weight(1f))
                    MapRoomNode("05\nIbu Ratna", RoomId.CHAPEL, currentRoom, objectiveRoom, false, Modifier.weight(1f))
                }

                // Middle wing: Kamar 01 | Koridor Utama | Kamar 03 | Taman
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MapRoomNode("01\nPak Darmo", RoomId.RECEPTION, currentRoom, objectiveRoom, false, Modifier.weight(1f))
                    MapRoomNode("Koridor\nUtama", RoomId.HALL, currentRoom, objectiveRoom, false, Modifier.weight(1.3f))
                    MapRoomNode("03\nArsip", RoomId.STORAGE, currentRoom, objectiveRoom, false, Modifier.weight(0.95f))
                    MapRoomNode("Taman\nMelati", RoomId.GARDEN, currentRoom, objectiveRoom, false, Modifier.weight(0.95f))
                }

                // Bottom wing: Kamar 04 (Naya)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    MapRoomNode("04 • Ruang Baca\n(Naya)", RoomId.LIBRARY, currentRoom, objectiveRoom, false, Modifier.fillMaxWidth(0.55f))
                }

                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.label_map_hint),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                    color = AgedAsh,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MapRoomNode(
    label: String,
    roomId: RoomId,
    currentRoom: RoomId,
    objectiveRoom: RoomId,
    locked: Boolean,
    modifier: Modifier = Modifier,
) {
    val isCurrent = roomId == currentRoom
    val isObjective = roomId == objectiveRoom && !isCurrent
    val borderCol = when {
        isCurrent -> LanternAmber
        locked -> BloodCrimson.copy(alpha = 0.7f)
        isObjective -> Color(0xFF7FD9B8)
        else -> BrassSoft.copy(alpha = 0.45f)
    }
    val bgCol = when {
        isCurrent -> Color(0x66402B20)
        locked -> Color(0x55301319)
        else -> ObsidianBg.copy(alpha = 0.72f)
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bgCol,
        border = BorderStroke(if (isCurrent || isObjective) 1.8.dp else 1.dp, borderCol),
        modifier = modifier.height(60.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isObjective) "● $label" else label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                    color = if (isCurrent) LanternGlow else if (locked) WhisperRose else JasmineCream,
                    textAlign = TextAlign.Center,
                )
                if (locked) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = BloodCrimson,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsOptionSection(
    state: HorrorUiState,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onSelectOrientation: (ScreenOrientationMode) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.label_graphics),
            style = MaterialTheme.typography.labelLarge,
            color = LanternGlow,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            GraphicsQuality.entries.forEach { quality ->
                val selected = state.graphicsQuality == quality
                Surface(
                    onClick = { onSelectGraphics(quality) },
                    shape = RoundedCornerShape(6.dp),
                    color = if (selected) LanternAmber.copy(alpha = 0.22f) else ObsidianBg,
                    border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) LanternAmber else BrassSoft),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("graphics_${quality.id}_button"),
                ) {
                    Text(
                        text = quality.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) LanternGlow else AgedAsh,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.label_graphics_hint),
            style = MaterialTheme.typography.bodySmall,
            color = AgedAsh.copy(alpha = 0.85f),
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.label_orientation),
            style = MaterialTheme.typography.labelLarge,
            color = LanternGlow,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ScreenOrientationMode.entries.forEach { mode ->
                val selected = state.orientationMode == mode
                Surface(
                    onClick = { onSelectOrientation(mode) },
                    shape = RoundedCornerShape(6.dp),
                    color = if (selected) LanternAmber.copy(alpha = 0.22f) else ObsidianBg,
                    border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) LanternAmber else BrassSoft),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("orientation_${mode.id}_button"),
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) LanternGlow else AgedAsh,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.label_orientation_hint),
            style = MaterialTheme.typography.bodySmall,
            color = AgedAsh.copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun SettingsModal(
    state: HorrorUiState,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onSelectOrientation: (ScreenOrientationMode) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.78f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PanelElevated,
            border = BorderStroke(1.6.dp, BrassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_settings),
                        style = MaterialTheme.typography.headlineMedium,
                        color = JasmineCream,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_modal_close"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close), tint = AgedAsh)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = onToggleSound,
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, if (state.soundEnabled) LanternAmber else BrassSoft),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = null,
                                tint = JasmineCream,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.label_sound), style = MaterialTheme.typography.labelMedium, color = JasmineCream)
                        }
                    }
                    Surface(
                        onClick = onToggleHaptics,
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, if (state.hapticsEnabled) LanternAmber else BrassSoft),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Vibration, contentDescription = null, tint = JasmineCream, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.label_haptics), style = MaterialTheme.typography.labelMedium, color = JasmineCream)
                        }
                    }
                }
                SettingsOptionSection(
                    state = state,
                    onSelectGraphics = onSelectGraphics,
                    onSelectOrientation = onSelectOrientation,
                )
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LanternAmber, contentColor = ObsidianBg),
                ) {
                    Text(stringResource(R.string.action_close), style = MaterialTheme.typography.labelLarge)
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
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onSelectOrientation: (ScreenOrientationMode) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.72f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PanelElevated,
            border = BorderStroke(1.6.dp, BrassBorder),
            modifier = Modifier.fillMaxWidth().widthIn(max = 380.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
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
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = null,
                                tint = JasmineCream,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.label_sound), style = MaterialTheme.typography.labelMedium, color = JasmineCream)
                        }
                    }
                    Surface(
                        onClick = onToggleHaptics,
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, if (state.hapticsEnabled) LanternAmber else BrassSoft),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Vibration, contentDescription = null, tint = JasmineCream, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.label_haptics), style = MaterialTheme.typography.labelMedium, color = JasmineCream)
                        }
                    }
                }
                SettingsOptionSection(
                    state = state,
                    onSelectGraphics = onSelectGraphics,
                    onSelectOrientation = onSelectOrientation,
                )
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
            val endingPortraitRes = when (ending.portrait) {
                PortraitId.RAKA -> R.drawable.img_portrait_raka
                PortraitId.SARI -> R.drawable.img_portrait_sari
                PortraitId.SHADOW -> R.drawable.img_portrait_shadow
                PortraitId.DARMO -> R.drawable.img_portrait_darmo
                PortraitId.NAYA -> R.drawable.img_portrait_naya
                PortraitId.RATNA -> R.drawable.img_portrait_ratna
                PortraitId.NONE -> null
            }
            val endingPortraitCd = when (ending.portrait) {
                PortraitId.RAKA -> R.string.cd_portrait_raka
                PortraitId.SARI -> R.string.cd_portrait_sari
                PortraitId.DARMO -> R.string.cd_portrait_darmo
                PortraitId.NAYA -> R.string.cd_portrait_naya
                PortraitId.RATNA -> R.string.cd_portrait_ratna
                else -> R.string.cd_portrait_shadow
            }

            AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_twist_mirror),
                        contentDescription = stringResource(R.string.cd_twist_mirror),
                        modifier = Modifier
                            .weight(1f)
                            .height(176.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.5.dp, BrassBorder, RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    if (endingPortraitRes != null) {
                        Image(
                            painter = painterResource(id = endingPortraitRes),
                            contentDescription = stringResource(endingPortraitCd),
                            modifier = Modifier
                                .size(width = 112.dp, height = 176.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.5.dp,
                                    if (ending.isGood) LanternAmber else BloodCrimson,
                                    RoundedCornerShape(8.dp),
                                ),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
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
                text = "Ending Terbuka: $unlockedCount / ${EndingType.entries.size}",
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
