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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.IbmPlexMonoFamily
import com.example.ui.theme.JasmineCream
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LanternGlow
import com.example.ui.theme.ObsidianBg
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun HorrorCanvas(
    engine: HorrorEngine,
    canMove: Boolean,
    flags: Set<StoryFlag>,
    nearbyTarget: InteractTarget?,
    graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    onDangerTick: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val res = LocalContext.current.resources
    val textures = remember(res) {
        WorldTextures(
            wood = ImageBitmap.imageResource(res, R.drawable.img_tex_wood),
            carpet = ImageBitmap.imageResource(res, R.drawable.img_tex_carpet),
            wall = ImageBitmap.imageResource(res, R.drawable.img_tex_wall),
            stone = ImageBitmap.imageResource(res, R.drawable.img_tex_stone),
            spriteRaka = ImageBitmap.imageResource(res, R.drawable.img_sprite_raka),
            spriteRakaFront1 = ImageBitmap.imageResource(res, R.drawable.img_sprite_raka_front_1),
            spriteRakaFront2 = ImageBitmap.imageResource(res, R.drawable.img_sprite_raka_front_2),
            spriteRakaSide1 = ImageBitmap.imageResource(res, R.drawable.img_sprite_raka_side_1),
            spriteRakaSide2 = ImageBitmap.imageResource(res, R.drawable.img_sprite_raka_side_2),
            spriteRakaBack1 = ImageBitmap.imageResource(res, R.drawable.img_sprite_raka_back_1),
            spriteRakaBack2 = ImageBitmap.imageResource(res, R.drawable.img_sprite_raka_back_2),
            spriteSari = ImageBitmap.imageResource(res, R.drawable.img_sprite_sari),
            spriteShadow = ImageBitmap.imageResource(res, R.drawable.img_sprite_shadow),
            spriteDarmo = ImageBitmap.imageResource(res, R.drawable.img_sprite_darmo),
            spriteNaya = ImageBitmap.imageResource(res, R.drawable.img_sprite_naya),
            spriteRatna = ImageBitmap.imageResource(res, R.drawable.img_sprite_ratna),
        )
    }

    val textMeasurer = rememberTextMeasurer()
    val doorMark = remember(textMeasurer) {
        textMeasurer.measure(
            "→",
            TextStyle(
                fontFamily = IbmPlexMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = LanternGlow,
            ),
        )
    }
    val inspectMark = remember(textMeasurer) {
        textMeasurer.measure(
            "!",
            TextStyle(
                fontFamily = IbmPlexMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = LanternGlow,
            ),
        )
    }
    val room13Label = remember(textMeasurer) {
        textMeasurer.measure(
            "13",
            TextStyle(
                fontFamily = IbmPlexMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = LanternGlow,
            ),
        )
    }
    val doorPlaques = remember(textMeasurer) {
        val style = TextStyle(
            fontFamily = IbmPlexMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = JasmineCream,
        )
        mapOf(
            RoomId.RECEPTION to textMeasurer.measure("01", style),
            RoomId.SARI_ROOM to textMeasurer.measure("02", style),
            RoomId.STORAGE to textMeasurer.measure("03", style),
            RoomId.LIBRARY to textMeasurer.measure("04", style),
            RoomId.CHAPEL to textMeasurer.measure("05", style),
            RoomId.GARDEN to textMeasurer.measure("TMN", style),
            RoomId.ROOM_13 to textMeasurer.measure("13", style.copy(color = LanternGlow)),
            RoomId.HALL to textMeasurer.measure("LRG", style),
        )
    }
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
        if (w <= 1f || h <= 1f) return@Canvas

        // Deep obsidian outer void
        drawRect(color = ObsidianBg)

        // Responsive tile sizing for portrait phones, landscape phones, foldables, and tablets
        val isLandscape = w > h
        val tileSize = if (isLandscape) {
            min(w / 14.5f, h / 8.2f).coerceIn(32f * density, 74f * density).coerceAtLeast(16f)
        } else {
            min(w / 9.2f, h / 11.5f).coerceIn(38f * density, 74f * density).coerceAtLeast(16f)
        }

        // Smooth camera centered on player with crash-safe range ordering
        val roomPxW = room.width * tileSize
        val roomPxH = room.height * tileSize
        val shakeMag = engine.shakeStrength * 8f * density
        val shakeX = if (shakeMag > 0.1f) sin(tick * 0.00018f) * shakeMag else 0f
        val shakeY = if (shakeMag > 0.1f) sin(tick * 0.00024f) * shakeMag else 0f

        val offsetX = if (roomPxW <= w - tileSize * 0.8f) {
            (w - roomPxW) * 0.5f
        } else {
            val boundA = w - roomPxW - tileSize * 0.4f
            val boundB = tileSize * 0.4f
            (w * 0.5f - engine.playerX * tileSize).coerceIn(minOf(boundA, boundB), maxOf(boundA, boundB))
        } + shakeX

        val offsetY = if (roomPxH <= h - tileSize * 1.6f) {
            (h - roomPxH) * 0.43f
        } else {
            val boundA = h - roomPxH - tileSize * 0.8f
            val boundB = tileSize * 0.8f
            (h * 0.44f - engine.playerY * tileSize).coerceIn(minOf(boundA, boundB), maxOf(boundA, boundB))
        } + shakeY

        // 1. Hand-painted seamless floor & wall world layer
        for (ty in 0 until room.height) {
            for (tx in 0 until room.width) {
                val tile = room.tiles[ty][tx]
                val px = offsetX + tx * tileSize
                val py = offsetY + ty * tileSize
                drawPaintedTile(room, tile, tx, ty, px, py, tileSize, time, engine, flags, textures, room13Label)

                // Soft ambient wall cast shadow onto floor row directly below
                if (ty > 0) {
                    val above = room.tiles[ty - 1][tx]
                    val isFloorLike = tile == TileType.FLOOR_WOOD || tile == TileType.FLOOR_CARPET ||
                        tile == TileType.FLOOR_TILE || tile == TileType.FLOOR_STONE ||
                        tile == TileType.FLOORBOARD || tile == TileType.NOTE_GLOW
                    if (isFloorLike && (above == TileType.WALL || above == TileType.WINDOW_WALL || above == TileType.DOOR_LOCKED)) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x990A060E), Color.Transparent),
                                startY = py,
                                endY = py + tileSize * 0.42f,
                            ),
                            topLeft = Offset(px, py),
                            size = Size(tileSize + 1f, tileSize * 0.42f),
                        )
                    }
                }
            }
        }

        // 2. Soft diagonal moonlight shafts streaming from rainy windows (Medium/High)
        if (graphicsQuality != GraphicsQuality.LOW) {
            for (ty in 0 until room.height) {
                for (tx in 0 until room.width) {
                    if (room.tiles[ty][tx] == TileType.WINDOW_WALL && ty < room.height - 1) {
                        val sx = offsetX + tx * tileSize
                        val sy = offsetY + (ty + 1) * tileSize
                        val moonAlpha = if (engine.lightningAlpha > 0.15f) 0.25f else 0.12f
                        val shaft = Path().apply {
                            moveTo(sx + tileSize * 0.16f, sy)
                            lineTo(sx + tileSize * 0.84f, sy)
                            lineTo(sx + tileSize * 0.56f, sy + tileSize * 2.1f)
                            lineTo(sx - tileSize * 0.28f, sy + tileSize * 2.1f)
                            close()
                        }
                        drawPath(
                            path = shaft,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFC2DCFF).copy(alpha = moonAlpha), Color.Transparent),
                                startY = sy,
                                endY = sy + tileSize * 2.1f,
                            ),
                        )
                    }
                }
            }
        }

        // 3. Flickering vintage corridor wall sconces in wide HALL
        if (room.id == RoomId.HALL) {
            val sFlicker = if (graphicsQuality == GraphicsQuality.HIGH) 0.88f + 0.12f * sin(time * 7.8f) else 0.94f
            val sRad = (tileSize * 2.0f * sFlicker).coerceAtLeast(12f)
            for ((stx, sty) in listOf(3.0f to 1.15f, 8.5f to 1.15f, 14.5f to 1.15f)) {
                val scx = offsetX + stx * tileSize
                val scy = offsetY + sty * tileSize
                if (graphicsQuality != GraphicsQuality.LOW) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(LanternGlow.copy(alpha = 0.26f), LanternAmber.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(scx, scy),
                            radius = sRad,
                        ),
                        radius = sRad,
                        center = Offset(scx, scy),
                    )
                }
                drawCircle(LanternGlow.copy(alpha = 0.92f), tileSize * 0.068f, Offset(scx, scy - tileSize * 0.16f))
            }
        }

        // 4. Floating jasmine petals in Room 13, Chapel, Sari's room, and Garden (Medium/High)
        if (graphicsQuality != GraphicsQuality.LOW &&
            (room.id == RoomId.ROOM_13 || room.id == RoomId.SARI_ROOM || room.id == RoomId.GARDEN || room.id == RoomId.CHAPEL)
        ) {
            val petalPositions = when (room.id) {
                RoomId.ROOM_13 -> listOf(3.8f to 3.0f, 5.2f to 3.4f, 4.4f to 4.8f, 6.2f to 4.6f, 3.2f to 5.4f, 5.6f to 2.5f, 7.0f to 3.8f)
                RoomId.CHAPEL -> listOf(3.6f to 2.8f, 6.8f to 2.6f, 4.2f to 4.8f, 7.2f to 4.4f, 5.4f to 6.0f)
                RoomId.GARDEN -> listOf(2.8f to 2.8f, 4.4f to 5.4f, 7.2f to 3.4f, 9.2f to 5.8f, 11.4f to 4.2f, 5.6f to 6.4f)
                else -> listOf(3.0f to 2.8f, 4.2f to 2.2f, 6.4f to 3.6f, 8.6f to 2.8f)
            }
            for ((idx, pos) in petalPositions.withIndex()) {
                val driftX = sin(time * 0.85f + idx * 1.4f) * tileSize * 0.10f
                val driftY = cos(time * 0.65f + idx * 1.9f) * tileSize * 0.06f
                drawOval(
                    color = JasmineCream.copy(alpha = 0.78f),
                    topLeft = Offset(offsetX + pos.first * tileSize + driftX, offsetY + pos.second * tileSize + driftY),
                    size = Size(tileSize * 0.14f, tileSize * 0.08f),
                )
            }
        }

        // 5. Soft rolling mist wisps near the floor for painterly atmospheric depth (High only)
        if (graphicsQuality == GraphicsQuality.HIGH &&
            (room.id == RoomId.HALL || room.id == RoomId.GARDEN || room.id == RoomId.ROOM_13)
        ) {
            val mistColor = if (room.id == RoomId.GARDEN) Color(0xFFBFE0FF) else JasmineCream
            for (k in 0..2) {
                val mx = offsetX + ((k * 0.36f + time * 0.025f) % 1.0f) * roomPxW
                val my = offsetY + (0.35f + k * 0.24f) * roomPxH
                val mRad = (tileSize * 2.2f).coerceAtLeast(16f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(mistColor.copy(alpha = 0.055f), Color.Transparent),
                        center = Offset(mx, my),
                        radius = mRad,
                    ),
                    radius = mRad,
                    center = Offset(mx, my),
                )
            }
        }

        // 6. Articulated multi-part Player sprite (Raka) with stepping legs, footstep puffs & swinging lantern
        if (!engine.isHiding) {
            val pxCenter = offsetX + engine.playerX * tileSize
            val footYBase = offsetY + engine.playerY * tileSize + tileSize * 0.34f
            val bob = engine.getWalkBob() * tileSize
            val tilt = when {
                !engine.isMoving -> 0f
                engine.playerDir == Direction.LEFT -> -3.6f
                engine.playerDir == Direction.RIGHT -> 3.6f
                else -> sin(engine.walkAnimPhase) * 3.0f
            }

            // Footstep dust puffs (or rain splash rings in outdoor garden) while walking
            if (engine.isMoving && graphicsQuality != GraphicsQuality.LOW) {
                val puffColor = if (room.isOutdoorRain) Color(0xFFB8E2FF) else Color(0xFFCBB9A4)
                for (footIdx in 0..1) {
                    val phase = (engine.walkAnimPhase * 0.5f + footIdx * 1.57f) % 3.14159f
                    val pFrac = phase / 3.14159f
                    val side = if (footIdx == 0) -1f else 1f
                    val dx = -when (engine.playerDir) {
                        Direction.RIGHT -> tileSize * 0.24f * pFrac
                        Direction.LEFT -> -tileSize * 0.24f * pFrac
                        else -> side * tileSize * 0.14f
                    }
                    val dy = -when (engine.playerDir) {
                        Direction.DOWN -> tileSize * 0.18f * pFrac
                        Direction.UP -> -tileSize * 0.14f * pFrac
                        else -> -tileSize * 0.06f * pFrac
                    }
                    if (room.isOutdoorRain) {
                        drawCircle(
                            color = puffColor.copy(alpha = (1f - pFrac) * 0.42f),
                            radius = (tileSize * (0.08f + pFrac * 0.24f)).coerceAtLeast(1f),
                            center = Offset(pxCenter + dx, footYBase - tileSize * 0.04f + dy),
                            style = Stroke(width = 1.4f),
                        )
                    } else {
                        drawCircle(
                            color = puffColor.copy(alpha = (1f - pFrac) * 0.30f),
                            radius = (tileSize * (0.05f + pFrac * 0.11f)).coerceAtLeast(1f),
                            center = Offset(pxCenter + dx, footYBase - tileSize * 0.05f + dy),
                        )
                    }
                }
            }

            val (rakaBitmap, rakaFlipX) = selectRakaFrame(
                textures = textures,
                dir = engine.playerDir,
                isMoving = engine.isMoving,
                walkPhase = engine.walkAnimPhase,
            )

            drawCharacterBitmap(
                bitmap = rakaBitmap,
                cx = pxCenter,
                footY = footYBase + bob,
                targetH = tileSize * 1.44f,
                flipX = rakaFlipX,
                tiltDeg = tilt * 0.65f,
                auraColor = if (engine.lanternBright) LanternGlow.copy(alpha = 0.24f) else LanternAmber.copy(alpha = 0.10f),
                auraRadius = tileSize * 0.90f,
                isMoving = engine.isMoving,
                walkPhase = engine.walkAnimPhase,
                idleTime = time,
            )

            // Live brass lantern glow aligned with the exact hand position of each directional frame
            val lanternSwing = if (engine.isMoving) sin(engine.walkAnimPhase) * tileSize * 0.04f else sin(time * 2.2f) * tileSize * 0.015f
            val lx = pxCenter + when (engine.playerDir) {
                Direction.LEFT -> -tileSize * 0.48f
                Direction.RIGHT -> tileSize * 0.48f
                Direction.UP -> tileSize * 0.34f
                Direction.DOWN -> -tileSize * 0.34f
            } + lanternSwing
            val ly = footYBase - tileSize * when (engine.playerDir) {
                Direction.LEFT, Direction.RIGHT -> if (engine.isMoving) 0.46f else 0.41f
                else -> 0.40f
            } + bob * 0.7f + sin(time * 3.8f) * tileSize * 0.02f
            val lRad = (tileSize * (if (engine.lanternBright) 0.56f else 0.28f)).coerceAtLeast(8f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LanternGlow.copy(alpha = if (engine.lanternBright) 0.42f else 0.16f),
                        Color.Transparent,
                    ),
                    center = Offset(lx, ly),
                    radius = lRad,
                ),
                radius = lRad,
                center = Offset(lx, ly),
            )
            drawCircle(
                color = if (engine.lanternBright) Color(0xFFFFF0C8) else LanternAmber.copy(alpha = 0.75f),
                radius = tileSize * 0.05f,
                center = Offset(lx, ly),
            )
        }

        // 7. Undulating multi-slice Shadow Entity (shadowless per Pak Darmo's warning + faint 2016 spirit wisp)
        if (engine.entity.visibleAlpha > 0.02f && room.id == RoomId.HALL) {
            val jitterX = sin(engine.entity.glitchPhase * 4.5f) * (if (engine.entity.chasing) 6.5f else 2.2f)
            val floatY = sin(engine.entity.glitchPhase * 1.6f) * tileSize * 0.12f
            val ex = offsetX + engine.entity.x * tileSize + jitterX
            val ey = offsetY + engine.entity.y * tileSize + tileSize * 0.36f + floatY
            drawGhostSegmentedBitmap(
                bitmap = textures.spriteShadow,
                cx = ex,
                footY = ey,
                targetH = tileSize * 1.62f,
                alpha = engine.entity.visibleAlpha,
                glitchPhase = engine.entity.glitchPhase,
                chasing = engine.entity.chasing,
                auraColor = BloodCrimson.copy(alpha = if (engine.entity.chasing) 0.46f else 0.24f),
                auraRadius = tileSize * 1.30f,
            )
            // Subtle icy-cyan flicker hinting at the second presence trailing behind
            val wispX = ex - tileSize * 0.56f + sin(time * 2.1f) * tileSize * 0.08f
            val wispY = ey - tileSize * 1.05f + sin(time * 2.9f + 1.2f) * tileSize * 0.10f
            val wispA = (0.38f + 0.18f * sin(time * 3.4f)) * engine.entity.visibleAlpha
            drawCircle(
                color = Color(0xFF9BE8FF).copy(alpha = wispA * 0.38f),
                radius = tileSize * 0.20f,
                center = Offset(wispX, wispY),
            )
            drawCircle(
                color = Color(0xFFE0F8FF).copy(alpha = wispA),
                radius = tileSize * 0.055f,
                center = Offset(wispX, wispY),
            )
        }

        // 8. Drifting dust motes / warm glowing embers (scaled by GraphicsQuality)
        if (graphicsQuality != GraphicsQuality.LOW) {
            val stepMote = if (graphicsQuality == GraphicsQuality.MEDIUM) 2 else 1
            for ((idx, m) in engine.dustMotes.withIndex()) {
                if (idx % stepMote != 0) continue
                if (m.x < room.width && m.y < room.height) {
                    val moteColor = if (room.id == RoomId.ROOM_13 && idx % 3 == 0) {
                        LanternAmber.copy(alpha = (m.alpha * 1.15f).coerceAtMost(0.85f))
                    } else {
                        LanternGlow.copy(alpha = m.alpha * 0.65f)
                    }
                    drawCircle(
                        color = moteColor,
                        radius = m.size * density * 0.64f,
                        center = Offset(offsetX + m.x * tileSize, offsetY + m.y * tileSize),
                    )
                }
            }
        }

        // 9. Diagonal rain streaks in outdoor Garden (density scaled by GraphicsQuality)
        if (room.isOutdoorRain) {
            val rainStep = when (graphicsQuality) {
                GraphicsQuality.LOW -> 3
                GraphicsQuality.MEDIUM -> 2
                GraphicsQuality.HIGH -> 1
            }
            for ((idx, r) in engine.rainDrops.withIndex()) {
                if (idx % rainStep != 0) continue
                val rx = r.x * w
                val ry = r.y * h
                val len = r.length * h
                drawLine(
                    color = Color(0xFFD0E4FF).copy(alpha = r.alpha),
                    start = Offset(rx, ry),
                    end = Offset(rx - len * 0.24f, ry + len),
                    strokeWidth = 1.4f * density,
                )
            }
        }

        // 10. Dynamic warm lantern pool + moody darkness shroud
        val playerScreenX = offsetX + engine.playerX * tileSize
        val playerScreenY = offsetY + engine.playerY * tileSize
        val flicker = if (graphicsQuality == GraphicsQuality.HIGH) {
            1f + sin(time * 9.5f) * 0.03f + sin(time * 17.3f) * 0.02f
        } else {
            1f
        }
        val lanternBaseRadius = (when {
            room.id == RoomId.ROOM_13 -> tileSize * 5.2f
            room.id == RoomId.GARDEN -> tileSize * 4.4f
            StoryFlag.FUSE_FIXED in flags && !engine.isHiding -> tileSize * 4.4f
            engine.isHiding -> tileSize * 1.45f
            engine.lanternBright -> tileSize * 3.85f
            else -> tileSize * 2.0f
        } * flicker).coerceAtLeast(16f)

        if (!engine.isHiding) {
            val glowRadius = (lanternBaseRadius * 0.90f).coerceAtLeast(8f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LanternGlow.copy(alpha = if (engine.lanternBright) 0.26f else 0.10f),
                        LanternAmber.copy(alpha = 0.07f),
                        Color.Transparent,
                    ),
                    center = Offset(playerScreenX, playerScreenY),
                    radius = glowRadius,
                ),
                radius = glowRadius,
                center = Offset(playerScreenX, playerScreenY),
            )
        }

        val outerDarkAlpha = when {
            room.id == RoomId.ROOM_13 -> 0.48f
            room.id == RoomId.GARDEN -> 0.64f
            StoryFlag.FUSE_FIXED in flags -> 0.65f
            engine.isHiding -> 0.94f
            else -> 0.86f
        } * (1f - engine.lightningAlpha * 0.78f).coerceIn(0.1f, 1f)

        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.44f to ObsidianBg.copy(alpha = outerDarkAlpha * 0.24f),
                    0.80f to ObsidianBg.copy(alpha = outerDarkAlpha * 0.78f),
                    1.0f to ObsidianBg.copy(alpha = outerDarkAlpha),
                ),
                center = Offset(playerScreenX, playerScreenY),
                radius = lanternBaseRadius,
            )
        )

        // Subtle room number plaques above every doorway for effortless navigation
        for ((doorTile, doorLink) in room.doors) {
            val plaque = doorPlaques[doorLink.targetRoom] ?: continue
            val isLocked = doorLink.lockedByFlag != null && doorLink.lockedByFlag !in flags
            val dcx = offsetX + (doorTile.first + 0.5f) * tileSize
            val dcy = offsetY + (doorTile.second + 0.16f) * tileSize
            val pw = plaque.size.width + 10f * density
            val ph = plaque.size.height + 4f * density
            drawRoundRect(
                color = if (isLocked) Color(0xD83A1216) else Color(0xD019121F),
                topLeft = Offset(dcx - pw * 0.5f, dcy - ph * 0.5f),
                size = Size(pw, ph),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * density, 4f * density),
            )
            drawRoundRect(
                color = if (isLocked) BloodCrimson.copy(alpha = 0.85f) else LanternAmber.copy(alpha = 0.65f),
                topLeft = Offset(dcx - pw * 0.5f, dcy - ph * 0.5f),
                size = Size(pw, ph),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * density, 4f * density),
                style = Stroke(width = 1f * density),
            )
            drawText(
                plaque,
                topLeft = Offset(dcx - plaque.size.width * 0.5f, dcy - plaque.size.height * 0.5f),
            )
        }

        // Subtle overhead `!` / `→` marker above nearby interactable
        nearbyTarget?.let { target ->
            val bob = sin(time * 5.2f) * 4f * density
            val bx = offsetX + (target.tx + 0.5f) * tileSize
            val by = offsetY + (target.ty - 0.15f) * tileSize + bob
            drawCircle(Color(0xE816111B), 12f * density, Offset(bx, by))
            drawCircle(LanternAmber, 12f * density, Offset(bx, by), style = Stroke(width = 1.6f * density))
            val mark = if (target.isDoor) doorMark else inspectMark
            drawText(mark, topLeft = Offset(bx - mark.size.width * 0.5f, by - mark.size.height * 0.5f))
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
                    radius = (maxOf(w, h) * 0.7f).coerceAtLeast(16f),
                )
            )
        }

        // Fade transition curtain between rooms
        if (engine.transitionAlpha > 0.01f) {
            drawRect(color = ObsidianBg.copy(alpha = engine.transitionAlpha))
        }
    }
}
