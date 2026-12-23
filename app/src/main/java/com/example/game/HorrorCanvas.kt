package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.IbmPlexMonoFamily
import com.example.ui.theme.JasmineCream
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LanternGlow
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.WhisperRose
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun HorrorCanvas(
    engine: HorrorEngine,
    canMove: Boolean,
    flags: Set<StoryFlag>,
    nearbyTarget: InteractTarget?,
    onDangerTick: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(engine, canMove, flags) {
        var lastNanos = 0L
        var uiReportAccum = 0f
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    engine.step(dt, canMove, flags)
                    uiReportAccum += dt
                    if (uiReportAccum > 0.1f) {
                        uiReportAccum = 0f
                        onDangerTick(engine.dangerLevel)
                    }
                }
                lastNanos = now
                frameTick = now
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val tick = frameTick
        val room = engine.currentRoom
        val time = engine.globalTime
        val w = size.width
        val h = size.height

        // Deep obsidian outer void
        drawRect(color = ObsidianBg)

        // Responsive tile sizing for phones, foldables, and tablets
        val tileSize = min(w / 9.2f, h / 11.5f).coerceIn(38f * density, 74f * density)

        // Smooth camera centered on player (or room center if smaller)
        val roomPxW = room.width * tileSize
        val roomPxH = room.height * tileSize
        val shakeMag = engine.shakeStrength * 8f * density
        val shakeX = if (shakeMag > 0.1f) sin(tick * 0.00018f) * shakeMag else 0f
        val shakeY = if (shakeMag > 0.1f) sin(tick * 0.00024f) * shakeMag else 0f

        val offsetX = if (roomPxW <= w * 0.96f) {
            (w - roomPxW) * 0.5f
        } else {
            (w * 0.5f - engine.playerX * tileSize).coerceIn(w - roomPxW - tileSize * 0.4f, tileSize * 0.4f)
        } + shakeX

        val offsetY = if (roomPxH <= h * 0.80f) {
            (h - roomPxH) * 0.43f
        } else {
            (h * 0.44f - engine.playerY * tileSize).coerceIn(h - roomPxH - tileSize * 0.8f, tileSize * 0.8f)
        } + shakeY

        // 1. Draw floor & walls
        for (ty in 0 until room.height) {
            for (tx in 0 until room.width) {
                val tile = room.tiles[ty][tx]
                val px = offsetX + tx * tileSize
                val py = offsetY + ty * tileSize
                drawTile(tile, tx, ty, px, py, tileSize, time, engine, flags, textMeasurer)
            }
        }

        // 2. Draw subtle jasmine petals in Room 13 and Sari's room
        if (room.id == RoomId.ROOM_13 || room.id == RoomId.SARI_ROOM) {
            val petalPositions = if (room.id == RoomId.ROOM_13) {
                listOf(3.4f to 3.0f, 4.6f to 3.2f, 3.8f to 4.2f, 5.1f to 4.6f, 2.9f to 4.9f, 4.3f to 2.4f)
            } else {
                listOf(2.4f to 2.5f, 2.9f to 2.2f, 3.6f to 3.1f)
            }
            for ((px, py) in petalPositions) {
                drawOval(
                    color = JasmineCream.copy(alpha = 0.72f),
                    topLeft = Offset(offsetX + px * tileSize, offsetY + py * tileSize),
                    size = Size(tileSize * 0.14f, tileSize * 0.08f),
                )
            }
        }

        // 3. Draw Player sprite (Raka) unless hidden inside a wardrobe
        if (!engine.isHiding) {
            drawPlayerSprite(
                cx = offsetX + engine.playerX * tileSize,
                cy = offsetY + engine.playerY * tileSize,
                tileSize = tileSize,
                dir = engine.playerDir,
                walkPhase = engine.walkAnimPhase,
                bob = engine.getWalkBob() * tileSize,
                lanternBright = engine.lanternBright,
                time = time,
            )
        }

        // 4. Draw Stalking Shadow Entity if active in current room
        if (engine.entity.visibleAlpha > 0.02f && room.id == RoomId.HALL) {
            drawShadowEntity(
                cx = offsetX + engine.entity.x * tileSize,
                cy = offsetY + engine.entity.y * tileSize,
                tileSize = tileSize,
                alpha = engine.entity.visibleAlpha,
                glitchPhase = engine.entity.glitchPhase,
                chasing = engine.entity.chasing,
            )
        }

        // 5. Drifting dust motes
        for (m in engine.dustMotes) {
            if (m.x < room.width && m.y < room.height) {
                drawCircle(
                    color = LanternGlow.copy(alpha = m.alpha * 0.65f),
                    radius = m.size * density * 0.55f,
                    center = Offset(offsetX + m.x * tileSize, offsetY + m.y * tileSize),
                )
            }
        }

        // 6. Dynamic atmospheric darkness & flickering lantern pool!
        val playerScreenX = offsetX + engine.playerX * tileSize
        val playerScreenY = offsetY + engine.playerY * tileSize
        val flicker = 1f + sin(time * 9.5f) * 0.03f + sin(time * 17.3f) * 0.02f
        val lanternBaseRadius = when {
            room.id == RoomId.ROOM_13 -> tileSize * 4.8f
            StoryFlag.FUSE_FIXED in flags && !engine.isHiding -> tileSize * 4.2f
            engine.isHiding -> tileSize * 1.45f
            engine.lanternBright -> tileSize * 3.55f
            else -> tileSize * 1.95f
        } * flicker

        // Warm amber inner lantern glow
        if (!engine.isHiding) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LanternGlow.copy(alpha = if (engine.lanternBright) 0.24f else 0.10f),
                        LanternAmber.copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    center = Offset(playerScreenX, playerScreenY),
                    radius = lanternBaseRadius * 0.88f,
                ),
                radius = lanternBaseRadius * 0.88f,
                center = Offset(playerScreenX, playerScreenY),
            )
        }

        // Darkness shroud carved around the player lantern
        val outerDarkAlpha = when {
            room.id == RoomId.ROOM_13 -> 0.56f
            StoryFlag.FUSE_FIXED in flags -> 0.72f
            engine.isHiding -> 0.94f
            else -> 0.91f
        } * (1f - engine.lightningAlpha * 0.78f).coerceIn(0.1f, 1f)

        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.42f to ObsidianBg.copy(alpha = outerDarkAlpha * 0.28f),
                    0.78f to ObsidianBg.copy(alpha = outerDarkAlpha * 0.82f),
                    1.0f to ObsidianBg.copy(alpha = outerDarkAlpha),
                ),
                center = Offset(playerScreenX, playerScreenY),
                radius = lanternBaseRadius,
            )
        )

        // Subtle overhead `!` interaction marker above nearby interactable object
        nearbyTarget?.let { target ->
            val bob = sin(time * 5.2f) * 4f * density
            val bx = offsetX + (target.tx + 0.5f) * tileSize
            val by = offsetY + (target.ty - 0.15f) * tileSize + bob
            drawCircle(
                color = Color(0xE816111B),
                radius = 12f * density,
                center = Offset(bx, by),
            )
            drawCircle(
                color = LanternAmber,
                radius = 12f * density,
                center = Offset(bx, by),
                style = Stroke(width = 1.6f * density),
            )
            val mark = textMeasurer.measure(
                if (target.isDoor) "→" else "!",
                TextStyle(
                    fontFamily = IbmPlexMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = LanternGlow,
                ),
            )
            drawText(
                mark,
                topLeft = Offset(bx - mark.size.width * 0.5f, by - mark.size.height * 0.5f),
            )
        }

        // Cool blue lightning flash across screen
        if (engine.lightningAlpha > 0.02f) {
            drawRect(color = Color(0xFFBBD7FF).copy(alpha = engine.lightningAlpha * 0.36f))
        }

        // Red pulsing vignette when Shadow Entity closes in
        if (engine.dangerLevel > 0.12f) {
            val pulse = 0.65f + 0.35f * sin(time * 8f)
            val redAlpha = (engine.dangerLevel * 0.42f * pulse).coerceIn(0f, 0.55f)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, BloodCrimson.copy(alpha = redAlpha)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = maxOf(w, h) * 0.7f,
                )
            )
        }

        // Fade transition curtain between rooms
        if (engine.transitionAlpha > 0.01f) {
            drawRect(color = ObsidianBg.copy(alpha = engine.transitionAlpha))
        }
    }
}

private fun DrawScope.drawTile(
    tile: TileType,
    tx: Int,
    ty: Int,
    px: Float,
    py: Float,
    s: Float,
    time: Float,
    engine: HorrorEngine,
    flags: Set<StoryFlag>,
    textMeasurer: TextMeasurer,
) {
    when (tile) {
        TileType.VOID -> Unit

        TileType.WALL -> {
            drawRect(color = Color(0xFF211B24), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            // Aged wainscoting wood trim
            drawRect(color = Color(0xFF332629), topLeft = Offset(px, py + s * 0.66f), size = Size(s + 1f, s * 0.34f))
            drawLine(
                color = Color(0xFF4A3736),
                start = Offset(px, py + s * 0.66f),
                end = Offset(px + s, py + s * 0.66f),
                strokeWidth = 1.5f,
            )
            // Vertical wallpaper stripe
            drawLine(
                color = Color(0xFF2B222F),
                start = Offset(px + s * 0.5f, py),
                end = Offset(px + s * 0.5f, py + s * 0.66f),
                strokeWidth = 1f,
            )
        }

        TileType.WINDOW_WALL -> {
            drawRect(color = Color(0xFF201A24), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            // Rainy moonlit window frame
            val pad = s * 0.14f
            drawRect(
                color = if (engine.lightningAlpha > 0.15f) Color(0xFF8EB8E5) else Color(0xFF2B415C),
                topLeft = Offset(px + pad, py + s * 0.12f),
                size = Size(s - pad * 2f, s * 0.66f),
            )
            // Window bars
            drawLine(Color(0xFF1A151D), Offset(px + s * 0.5f, py + s * 0.12f), Offset(px + s * 0.5f, py + s * 0.78f), 2.5f)
            drawLine(Color(0xFF1A151D), Offset(px + pad, py + s * 0.45f), Offset(px + s - pad, py + s * 0.45f), 2.5f)
        }

        TileType.FLOOR_WOOD, TileType.FLOORBOARD -> {
            val alt = (tx + ty) % 2 == 0
            drawRect(
                color = if (alt) Color(0xFF3A2923) else Color(0xFF33231E),
                topLeft = Offset(px, py),
                size = Size(s + 1f, s + 1f),
            )
            // Subtle plank seams
            drawLine(Color(0xFF241713), Offset(px, py + s * 0.33f), Offset(px + s, py + s * 0.33f), 1f)
            drawLine(Color(0xFF241713), Offset(px, py + s * 0.67f), Offset(px + s, py + s * 0.67f), 1f)
            if (tile == TileType.FLOORBOARD && StoryFlag.BRASS_KEY_TAKEN !in flags) {
                // Loose creaky plank glint!
                drawRect(
                    color = Color(0xFF1C110D),
                    topLeft = Offset(px + s * 0.18f, py + s * 0.38f),
                    size = Size(s * 0.64f, s * 0.16f),
                )
                val glint = 0.45f + 0.55f * sin(time * 4.5f)
                drawCircle(
                    color = LanternGlow.copy(alpha = glint * 0.8f),
                    radius = s * 0.08f,
                    center = Offset(px + s * 0.5f, py + s * 0.46f),
                )
            }
        }

        TileType.FLOOR_CARPET -> {
            drawRect(color = Color(0xFF5A252A), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            // Javanese batik gold diamond motif
            val diamond = Path().apply {
                moveTo(px + s * 0.5f, py + s * 0.18f)
                lineTo(px + s * 0.82f, py + s * 0.5f)
                lineTo(px + s * 0.5f, py + s * 0.82f)
                lineTo(px + s * 0.18f, py + s * 0.5f)
                close()
            }
            drawPath(diamond, color = LanternAmber.copy(alpha = 0.25f), style = Stroke(width = 1.6f))
            drawCircle(
                color = LanternAmber.copy(alpha = 0.20f),
                radius = s * 0.08f,
                center = Offset(px + s * 0.5f, py + s * 0.5f),
            )
        }

        TileType.FLOOR_TILE -> {
            val check = (tx + ty) % 2 == 0
            drawRect(
                color = if (check) Color(0xFF3A4146) else Color(0xFF282D32),
                topLeft = Offset(px, py),
                size = Size(s + 1f, s + 1f),
            )
            drawRect(
                color = Color(0xFF1A1E21),
                topLeft = Offset(px, py),
                size = Size(s, s),
                style = Stroke(width = 1f),
            )
        }

        TileType.DOOR_OPEN -> {
            drawRect(color = Color(0xFF2B1F1B), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            drawRect(
                color = Color(0xFF120C10),
                topLeft = Offset(px + s * 0.12f, py + s * 0.08f),
                size = Size(s * 0.76f, s * 0.84f),
            )
            // Soft amber threshold inviting player
            drawRect(
                color = LanternAmber.copy(alpha = 0.28f),
                topLeft = Offset(px + s * 0.18f, py + s * 0.80f),
                size = Size(s * 0.64f, s * 0.10f),
            )
        }

        TileType.DOOR_LOCKED -> {
            drawRect(color = Color(0xFF261C1B), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            drawRect(
                color = Color(0xFF3A2024),
                topLeft = Offset(px + s * 0.10f, py + s * 0.06f),
                size = Size(s * 0.80f, s * 0.90f),
            )
            drawRect(
                color = BloodCrimson.copy(alpha = 0.45f),
                topLeft = Offset(px + s * 0.10f, py + s * 0.06f),
                size = Size(s * 0.80f, s * 0.90f),
                style = Stroke(width = 2f),
            )
            if (tx == 6 && ty == 0) {
                val label = textMeasurer.measure(
                    "13",
                    TextStyle(
                        fontFamily = IbmPlexMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = LanternGlow,
                    ),
                )
                drawText(
                    label,
                    topLeft = Offset(px + (s - label.size.width) * 0.5f, py + s * 0.25f),
                )
            }
            // Small padlock icon
            drawCircle(
                color = LanternAmber,
                radius = s * 0.10f,
                center = Offset(px + s * 0.5f, py + s * 0.66f),
            )
        }

        TileType.FURNITURE_DESK -> {
            drawRect(color = Color(0xFF34241F), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            drawRoundRect(
                color = Color(0xFF533426),
                topLeft = Offset(px + 2f, py + s * 0.15f),
                size = Size(s - 4f, s * 0.72f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            // Guestbook paper on center desk tile
            if (tx == 4 && ty == 2) {
                drawRect(
                    color = JasmineCream.copy(alpha = 0.82f),
                    topLeft = Offset(px + s * 0.24f, py + s * 0.28f),
                    size = Size(s * 0.52f, s * 0.36f),
                )
            }
        }

        TileType.FURNITURE_PHONE -> {
            drawTile(TileType.FURNITURE_DESK, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            val jitter = if (StoryFlag.PHONE_ANSWERED !in flags) sin(time * 32f) * 1.6f else 0f
            drawCircle(
                color = Color(0xFF171319),
                radius = s * 0.20f,
                center = Offset(px + s * 0.5f + jitter, py + s * 0.48f),
            )
            drawRoundRect(
                color = Color(0xFF28202C),
                topLeft = Offset(px + s * 0.24f + jitter, py + s * 0.32f),
                size = Size(s * 0.52f, s * 0.14f),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }

        TileType.FURNITURE_CLOCK -> {
            drawTile(TileType.WALL, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            val cx = px + s * 0.5f
            val cy = py + s * 0.44f
            drawCircle(color = Color(0xFF3E2B22), radius = s * 0.30f, center = Offset(cx, cy))
            drawCircle(color = JasmineCream, radius = s * 0.22f, center = Offset(cx, cy))
            // Hands frozen at 02:14
            drawLine(Color(0xFF1C161D), Offset(cx, cy), Offset(cx + s * 0.10f, cy - s * 0.08f), 2f)
            drawLine(Color(0xFF1C161D), Offset(cx, cy), Offset(cx + s * 0.16f, cy + s * 0.02f), 1.6f)
        }

        TileType.FURNITURE_BED -> {
            drawRect(color = Color(0xFF34241F), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            drawRoundRect(
                color = Color(0xFF6B3E44),
                topLeft = Offset(px + 2f, py + 4f),
                size = Size(s - 4f, s - 8f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            if (tx == 1) {
                drawRoundRect(
                    color = JasmineCream.copy(alpha = 0.8f),
                    topLeft = Offset(px + s * 0.14f, py + s * 0.18f),
                    size = Size(s * 0.58f, s * 0.40f),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }

        TileType.FURNITURE_WARDROBE -> {
            drawRect(color = Color(0xFF34241F), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            drawRoundRect(
                color = Color(0xFF422A22),
                topLeft = Offset(px + s * 0.08f, py + 2f),
                size = Size(s * 0.84f, s - 4f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawLine(Color(0xFF21130F), Offset(px + s * 0.5f, py + 6f), Offset(px + s * 0.5f, py + s - 6f), 2f)
            // Brass wardrobe handles
            drawCircle(LanternAmber, radius = 2.8f, center = Offset(px + s * 0.40f, py + s * 0.54f))
            drawCircle(LanternAmber, radius = 2.8f, center = Offset(px + s * 0.60f, py + s * 0.54f))
        }

        TileType.FURNITURE_MIRROR -> {
            drawRect(color = Color(0xFF34241F), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            drawOval(
                color = Color(0xFF6B5036),
                topLeft = Offset(px + s * 0.16f, py + s * 0.08f),
                size = Size(s * 0.68f, s * 0.84f),
            )
            drawOval(
                color = Color(0xFF53697B),
                topLeft = Offset(px + s * 0.24f, py + s * 0.16f),
                size = Size(s * 0.52f, s * 0.68f),
            )
            // Crack line
            drawLine(
                color = JasmineCream.copy(alpha = 0.7f),
                start = Offset(px + s * 0.36f, py + s * 0.30f),
                end = Offset(px + s * 0.62f, py + s * 0.66f),
                strokeWidth = 1.4f,
            )
        }

        TileType.FURNITURE_FUSEBOX -> {
            drawTile(TileType.FLOOR_TILE, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            drawRoundRect(
                color = Color(0xFF454E52),
                topLeft = Offset(px + s * 0.16f, py + s * 0.10f),
                size = Size(s * 0.68f, s * 0.78f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            val lampColor = if (StoryFlag.FUSE_FIXED in flags) Color(0xFF7CF0A8) else BloodCrimson
            drawCircle(lampColor, radius = s * 0.09f, center = Offset(px + s * 0.5f, py + s * 0.34f))
        }

        TileType.FURNITURE_CABINET -> {
            drawRect(color = Color(0xFF282D32), topLeft = Offset(px, py), size = Size(s + 1f, s + 1f))
            drawRoundRect(
                color = Color(0xFF3E454C),
                topLeft = Offset(px + s * 0.10f, py + 4f),
                size = Size(s * 0.80f, s - 8f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawLine(Color(0xFF23272B), Offset(px + s * 0.12f, py + s * 0.42f), Offset(px + s * 0.88f, py + s * 0.42f), 2f)
            drawLine(Color(0xFF23272B), Offset(px + s * 0.12f, py + s * 0.70f), Offset(px + s * 0.88f, py + s * 0.70f), 2f)
            if (StoryFlag.FUSE_FIXED in flags && StoryFlag.MEDICAL_READ !in flags) {
                val glint = 0.5f + 0.5f * sin(time * 5f)
                drawCircle(LanternGlow.copy(alpha = glint), radius = s * 0.10f, center = Offset(px + s * 0.5f, py + s * 0.55f))
            }
        }

        TileType.FURNITURE_DOLL -> {
            drawTile(TileType.FLOOR_TILE, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            val cx = px + s * 0.5f
            val cy = py + s * 0.5f
            // Wooden creepy doll whose painted eyes track Raka across the room!
            drawOval(
                color = Color(0xFF6A3B3E),
                topLeft = Offset(cx - s * 0.18f, cy),
                size = Size(s * 0.36f, s * 0.32f),
            )
            drawCircle(color = Color(0xFFD9C7B4), radius = s * 0.18f, center = Offset(cx, cy - s * 0.10f))
            val ang = atan2(engine.playerY - (ty + 0.5f), engine.playerX - (tx + 0.5f))
            val ex = cos(ang) * s * 0.05f
            val ey = sin(ang) * s * 0.04f
            drawCircle(Color(0xFF140C10), radius = 2.6f, center = Offset(cx - s * 0.06f + ex, cy - s * 0.10f + ey))
            drawCircle(Color(0xFF140C10), radius = 2.6f, center = Offset(cx + s * 0.06f + ex, cy - s * 0.10f + ey))
        }

        TileType.FURNITURE_CRATE -> {
            drawTile(TileType.FLOOR_TILE, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            drawRect(
                color = Color(0xFF5A402D),
                topLeft = Offset(px + 4f, py + 4f),
                size = Size(s - 8f, s - 8f),
            )
            drawLine(Color(0xFF362519), Offset(px + 4f, py + 4f), Offset(px + s - 4f, py + s - 4f), 2f)
            drawLine(Color(0xFF362519), Offset(px + s - 4f, py + 4f), Offset(px + 4f, py + s - 4f), 2f)
        }

        TileType.PHOTO_WALL -> {
            drawTile(TileType.WALL, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            drawRect(
                color = Color(0xFF755739),
                topLeft = Offset(px + s * 0.18f, py + s * 0.16f),
                size = Size(s * 0.64f, s * 0.46f),
            )
            drawRect(
                color = Color(0xFFB5A495),
                topLeft = Offset(px + s * 0.24f, py + s * 0.22f),
                size = Size(s * 0.52f, s * 0.34f),
            )
        }

        TileType.NOTE_GLOW -> {
            drawTile(TileType.FLOOR_CARPET, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            val pulse = 0.55f + 0.45f * sin(time * 4f)
            drawRect(
                color = JasmineCream.copy(alpha = 0.72f + pulse * 0.25f),
                topLeft = Offset(px + s * 0.28f, py + s * 0.34f),
                size = Size(s * 0.44f, s * 0.32f),
            )
            drawCircle(
                color = LanternGlow.copy(alpha = pulse * 0.26f),
                radius = s * 0.42f,
                center = Offset(px + s * 0.5f, py + s * 0.5f),
            )
        }

        TileType.TAPE_RECORDER -> {
            drawTile(TileType.FLOOR_WOOD, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            drawRoundRect(
                color = Color(0xFF39323C),
                topLeft = Offset(px + s * 0.18f, py + s * 0.24f),
                size = Size(s * 0.64f, s * 0.50f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawCircle(LanternAmber, radius = s * 0.08f, center = Offset(px + s * 0.36f, py + s * 0.48f))
            drawCircle(LanternAmber, radius = s * 0.08f, center = Offset(px + s * 0.64f, py + s * 0.48f))
        }

        TileType.FURNITURE_SARI -> {
            drawTile(TileType.FLOOR_CARPET, tx, ty, px, py, s, time, engine, flags, textMeasurer)
            val cx = px + s * 0.5f
            val cy = py + s * 0.5f + sin(time * 2.1f) * 1.6f
            // Soft warm halo behind Sari
            drawCircle(
                color = WhisperRose.copy(alpha = 0.20f),
                radius = s * 0.56f,
                center = Offset(cx, cy),
            )
            // Dress/coat shoulders
            drawOval(
                color = Color(0xFF5D4652),
                topLeft = Offset(cx - s * 0.24f, cy - s * 0.05f),
                size = Size(s * 0.48f, s * 0.44f),
            )
            // Head + long dark hair + red ribbon!
            drawCircle(color = Color(0xFF1F161D), radius = s * 0.20f, center = Offset(cx, cy - s * 0.12f))
            drawCircle(color = BloodCrimson, radius = s * 0.07f, center = Offset(cx + s * 0.12f, cy - s * 0.22f))
        }
    }
}

private fun DrawScope.drawPlayerSprite(
    cx: Float,
    cy: Float,
    tileSize: Float,
    dir: Direction,
    walkPhase: Float,
    bob: Float,
    lanternBright: Boolean,
    time: Float,
) {
    val footSwing = sin(walkPhase) * tileSize * 0.09f

    // Ground contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.42f),
        topLeft = Offset(cx - tileSize * 0.24f, cy + tileSize * 0.16f),
        size = Size(tileSize * 0.48f, tileSize * 0.22f),
    )

    // Legs animated with walk cycle
    drawRoundRect(
        color = Color(0xFF232B38),
        topLeft = Offset(cx - tileSize * 0.14f, cy + tileSize * 0.06f + footSwing + bob),
        size = Size(tileSize * 0.12f, tileSize * 0.22f),
        cornerRadius = CornerRadius(3f, 3f),
    )
    drawRoundRect(
        color = Color(0xFF232B38),
        topLeft = Offset(cx + tileSize * 0.02f, cy + tileSize * 0.06f - footSwing + bob),
        size = Size(tileSize * 0.12f, tileSize * 0.22f),
        cornerRadius = CornerRadius(3f, 3f),
    )

    // Jacket torso
    drawRoundRect(
        color = Color(0xFF3E4A59),
        topLeft = Offset(cx - tileSize * 0.21f, cy - tileSize * 0.16f + bob),
        size = Size(tileSize * 0.42f, tileSize * 0.30f),
        cornerRadius = CornerRadius(8f, 8f),
    )

    // Warm cream scarf accent
    drawRoundRect(
        color = JasmineCream.copy(alpha = 0.9f),
        topLeft = Offset(cx - tileSize * 0.18f, cy - tileSize * 0.18f + bob),
        size = Size(tileSize * 0.36f, tileSize * 0.10f),
        cornerRadius = CornerRadius(4f, 4f),
    )

    // Head
    drawCircle(
        color = Color(0xFFE5C7B2),
        radius = tileSize * 0.19f,
        center = Offset(cx, cy - tileSize * 0.30f + bob),
    )
    // Hair
    drawArc(
        color = Color(0xFF1F181D),
        startAngle = if (dir == Direction.UP) 0f else 170f,
        sweepAngle = if (dir == Direction.UP) 360f else 200f,
        useCenter = true,
        topLeft = Offset(cx - tileSize * 0.20f, cy - tileSize * 0.50f + bob),
        size = Size(tileSize * 0.40f, tileSize * 0.34f),
    )

    // Eyes facing direction (when not looking away)
    if (dir != Direction.UP) {
        val eyeOffsetX = when (dir) {
            Direction.LEFT -> -tileSize * 0.06f
            Direction.RIGHT -> tileSize * 0.06f
            else -> 0f
        }
        drawCircle(Color(0xFF1A1419), 2.2f * density, Offset(cx - tileSize * 0.06f + eyeOffsetX, cy - tileSize * 0.27f + bob))
        drawCircle(Color(0xFF1A1419), 2.2f * density, Offset(cx + tileSize * 0.06f + eyeOffsetX, cy - tileSize * 0.27f + bob))
    }

    // Swinging antique brass lantern held in hand
    val lx = cx + when (dir) {
        Direction.LEFT -> -tileSize * 0.26f
        Direction.RIGHT -> tileSize * 0.26f
        else -> tileSize * 0.24f
    }
    val ly = cy - tileSize * 0.02f + bob + sin(time * 4f) * 2f
    drawCircle(
        color = if (lanternBright) LanternGlow else LanternAmber.copy(alpha = 0.5f),
        radius = tileSize * 0.09f,
        center = Offset(lx, ly),
    )
    drawCircle(
        color = LanternGlow.copy(alpha = if (lanternBright) 0.45f else 0.16f),
        radius = tileSize * 0.22f,
        center = Offset(lx, ly),
    )
}

private fun DrawScope.drawShadowEntity(
    cx: Float,
    cy: Float,
    tileSize: Float,
    alpha: Float,
    glitchPhase: Float,
    chasing: Boolean,
) {
    val jitterX = sin(glitchPhase * 4.5f) * (if (chasing) 6f else 2f)
    val floatY = sin(glitchPhase * 1.4f) * 5f

    // Tall ominous shadow silhouette
    drawOval(
        color = Color(0xFF0A060C).copy(alpha = alpha * 0.92f),
        topLeft = Offset(cx - tileSize * 0.28f + jitterX, cy - tileSize * 0.62f + floatY),
        size = Size(tileSize * 0.56f, tileSize * 1.05f),
    )
    // Subtle crimson mist aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                BloodCrimson.copy(alpha = alpha * (if (chasing) 0.34f else 0.16f)),
                Color.Transparent,
            ),
            center = Offset(cx + jitterX, cy - tileSize * 0.20f + floatY),
            radius = tileSize * 0.92f,
        ),
        radius = tileSize * 0.92f,
        center = Offset(cx + jitterX, cy - tileSize * 0.20f + floatY),
    )
    // Glowing eerie pinprick eyes
    val eyeColor = if (chasing) BloodCrimson else JasmineCream
    drawCircle(
        color = eyeColor.copy(alpha = alpha),
        radius = tileSize * 0.045f,
        center = Offset(cx - tileSize * 0.08f + jitterX, cy - tileSize * 0.34f + floatY),
    )
    drawCircle(
        color = eyeColor.copy(alpha = alpha),
        radius = tileSize * 0.045f,
        center = Offset(cx + tileSize * 0.08f + jitterX, cy - tileSize * 0.34f + floatY),
    )
}
