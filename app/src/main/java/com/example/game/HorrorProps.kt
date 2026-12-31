package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.JasmineCream
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LanternGlow
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

internal data class WorldTextures(
    val wood: ImageBitmap,
    val carpet: ImageBitmap,
    val wall: ImageBitmap,
    val stone: ImageBitmap,
    val spriteRaka: ImageBitmap,
    val spriteRakaFront1: ImageBitmap,
    val spriteRakaFront2: ImageBitmap,
    val spriteRakaSide1: ImageBitmap,
    val spriteRakaSide2: ImageBitmap,
    val spriteRakaBack1: ImageBitmap,
    val spriteRakaBack2: ImageBitmap,
    val spriteSari: ImageBitmap,
    val spriteShadow: ImageBitmap,
    val spriteDarmo: ImageBitmap,
    val spriteNaya: ImageBitmap,
    val spriteRatna: ImageBitmap,
)

/**
 * Draws a hand-painted transparent chibi anime sprite as one seamless artwork
 * (no visible cut seams) with smooth elastic breathing, stride squash/stretch,
 * directional flip, lean, and dynamic contact shadow.
 */
internal fun DrawScope.drawCharacterBitmap(
    bitmap: ImageBitmap,
    cx: Float,
    footY: Float,
    targetH: Float,
    alpha: Float = 1f,
    flipX: Boolean = false,
    tiltDeg: Float = 0f,
    auraColor: Color? = null,
    auraRadius: Float = targetH * 0.55f,
    drawFloorShadow: Boolean = true,
    isMoving: Boolean = false,
    walkPhase: Float = 0f,
    idleTime: Float = 0f,
    isFloating: Boolean = false,
) {
    val bw = bitmap.width
    val bh = bitmap.height
    val aspect = bw.toFloat() / bh.toFloat().coerceAtLeast(1f)
    val baseH = targetH.coerceAtLeast(16f)
    val baseW = (baseH * aspect).coerceAtLeast(12f)

    val stride = if (isMoving) sin(walkPhase) else 0f
    val doubleStep = if (isMoving) kotlin.math.abs(sin(walkPhase)) else 0f
    val idleBreath = sin(idleTime * 2.15f)

    // Subtle elastic squash & stretch anchored at feet for snappy RPG Maker feel
    val squashY = if (isMoving) (1f + (doubleStep - 0.45f) * 0.06f) else (1f + idleBreath * 0.022f)
    val squashX = if (isMoving) (1f - (doubleStep - 0.45f) * 0.045f) else (1f - idleBreath * 0.012f)
    val drawH = baseH * squashY
    val drawW = baseW * squashX
    val safeAlpha = alpha.coerceIn(0f, 1f)

    // Ambient aura halo
    if (auraColor != null && safeAlpha > 0.02f) {
        val rad = auraRadius.coerceAtLeast(10f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = auraColor.alpha * safeAlpha), Color.Transparent),
                center = Offset(cx, footY - drawH * 0.42f),
                radius = rad,
            ),
            radius = rad,
            center = Offset(cx, footY - drawH * 0.42f),
        )
    }

    // Dynamic elliptical contact shadow (expands/contracts with step lift)
    if (drawFloorShadow) {
        val shadowScale = if (isMoving) 1f - doubleStep * 0.14f else if (isFloating) 0.90f - idleBreath * 0.08f else 1f
        val sw = (baseH * 0.60f) * shadowScale
        val sh = drawH * 0.17f * shadowScale
        val shRad = (sw * 0.65f).coerceAtLeast(8f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xB808040C).copy(alpha = 0.74f * safeAlpha), Color.Transparent),
                center = Offset(cx + stride * baseH * 0.03f, footY - drawH * 0.03f),
                radius = shRad,
            ),
            topLeft = Offset(cx - sw * 0.5f + stride * baseH * 0.03f, footY - drawH * 0.09f),
            size = Size(sw, sh),
        )
    }

    val canvas = drawContext.canvas
    val lean = if (isMoving) tiltDeg + sin(walkPhase) * 2.2f else tiltDeg + sin(idleTime * 1.15f) * (if (isFloating) 2.2f else 1.1f)
    canvas.save()
    canvas.translate(cx, footY)
    if (flipX) {
        canvas.scale(-1f, 1f)
    }
    if (lean != 0f) {
        val m = androidx.compose.ui.graphics.Matrix()
        m.rotateZ(lean)
        canvas.concat(m)
    }
    drawImage(
        image = bitmap,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bw, bh),
        dstOffset = IntOffset((-drawW * 0.5f).toInt(), (-drawH).toInt()),
        dstSize = IntSize(drawW.toInt().coerceAtLeast(1), drawH.toInt().coerceAtLeast(1)),
        alpha = safeAlpha,
        filterQuality = FilterQuality.Medium,
    )
    canvas.restore()
}

/**
 * Selects the exact hand-drawn directional animation frame for Raka based on
 * facing direction and walk phase, returning the frame bitmap and whether to flip horizontally.
 */
internal fun selectRakaFrame(
    textures: WorldTextures,
    dir: Direction,
    isMoving: Boolean,
    walkPhase: Float,
): Pair<ImageBitmap, Boolean> {
    val cycleIdx = (((walkPhase / 1.5707964f).toInt()) % 4 + 4) % 4
    return when (dir) {
        Direction.DOWN -> {
            if (!isMoving) {
                textures.spriteRaka to false
            } else {
                val frame = when (cycleIdx) {
                    0 -> textures.spriteRakaFront1
                    2 -> textures.spriteRakaFront2
                    else -> textures.spriteRaka
                }
                frame to false
            }
        }
        Direction.UP -> {
            if (!isMoving) {
                textures.spriteRakaBack1 to false
            } else {
                val frame = if (cycleIdx == 0 || cycleIdx == 1) textures.spriteRakaBack1 else textures.spriteRakaBack2
                frame to false
            }
        }
        Direction.RIGHT -> {
            if (!isMoving) {
                textures.spriteRakaSide2 to false
            } else {
                val frame = if (cycleIdx == 0 || cycleIdx == 2) textures.spriteRakaSide1 else textures.spriteRakaSide2
                frame to false
            }
        }
        Direction.LEFT -> {
            if (!isMoving) {
                textures.spriteRakaSide2 to true
            } else {
                val frame = if (cycleIdx == 0 || cycleIdx == 2) textures.spriteRakaSide1 else textures.spriteRakaSide2
                frame to true
            }
        }
    }
}

/**
 * Draws the terrifying twin-entity ghost as 5 undulating horizontal veil slices
 * so its shroud ripples organically while keeping the exact generated artwork intact
 * and omitting any floor shadow (per Pak Darmo's rule).
 */
internal fun DrawScope.drawGhostSegmentedBitmap(
    bitmap: ImageBitmap,
    cx: Float,
    footY: Float,
    targetH: Float,
    alpha: Float,
    glitchPhase: Float,
    chasing: Boolean,
    auraColor: Color,
    auraRadius: Float,
) {
    val bw = bitmap.width
    val bh = bitmap.height
    val aspect = bw.toFloat() / bh.toFloat().coerceAtLeast(1f)
    val drawH = targetH.coerceAtLeast(24f)
    val drawW = (drawH * aspect).coerceAtLeast(18f)
    val safeAlpha = alpha.coerceIn(0f, 1f)

    if (safeAlpha > 0.02f) {
        val rad = auraRadius.coerceAtLeast(12f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = auraColor.alpha * safeAlpha), Color.Transparent),
                center = Offset(cx, footY - drawH * 0.45f),
                radius = rad,
            ),
            radius = rad,
            center = Offset(cx, footY - drawH * 0.45f),
        )
    }

    val bands = 5
    val bandSrcH = bh.toFloat() / bands
    val bandDstH = drawH / bands
    val overlapPx = 2f
    val canvas = drawContext.canvas
    canvas.save()
    canvas.translate(cx, footY)
    for (i in 0 until bands) {
        val t = i.toFloat() / (bands - 1).coerceAtLeast(1) // 0=top (head), 1=bottom (hem)
        val waveAmp = (drawW * (0.018f + t * 0.095f)) * (if (chasing) 1.45f else 1.0f)
        val waveX = sin(glitchPhase * (2.6f + t * 0.9f) - i * 0.85f) * waveAmp
        val glitchSnap = if (chasing && i % 2 == 1) sin(glitchPhase * 19.0f + i * 3.1f) * drawW * 0.055f else 0f
        val sy0 = (i * bandSrcH).toInt().coerceIn(0, bh - 1)
        val sy1 = (((i + 1) * bandSrcH).toInt() + 2).coerceIn(sy0 + 1, bh)
        val dy0 = -drawH + i * bandDstH
        drawImage(
            image = bitmap,
            srcOffset = IntOffset(0, sy0),
            srcSize = IntSize(bw, (sy1 - sy0).coerceAtLeast(1)),
            dstOffset = IntOffset((-drawW * 0.5f + waveX + glitchSnap).toInt(), dy0.toInt()),
            dstSize = IntSize(drawW.toInt().coerceAtLeast(1), (bandDstH + overlapPx).toInt().coerceAtLeast(1)),
            alpha = safeAlpha,
            filterQuality = FilterQuality.Medium,
        )
    }
    canvas.restore()
}

/**
 * Draws a continuous sub-region of a seamless 384x384 texture using a 2x2 macro grid
 * so adjacent tiles blend naturally without repetitive square-grid artifacts.
 */
private fun DrawScope.drawTiledSubRect(
    bitmap: ImageBitmap,
    tx: Int,
    ty: Int,
    px: Float,
    py: Float,
    s: Float,
    macroGrid: Int = 2,
) {
    val srcW = (bitmap.width / macroGrid).coerceAtLeast(1)
    val srcH = (bitmap.height / macroGrid).coerceAtLeast(1)
    val gx = ((tx % macroGrid) + macroGrid) % macroGrid
    val gy = ((ty % macroGrid) + macroGrid) % macroGrid
    val dstX = px.toInt()
    val dstY = py.toInt()
    val dstW = ceil(px + s + 1f).toInt() - dstX
    val dstH = ceil(py + s + 1f).toInt() - dstY
    drawImage(
        image = bitmap,
        srcOffset = IntOffset(gx * srcW, gy * srcH),
        srcSize = IntSize(srcW, srcH),
        dstOffset = IntOffset(dstX, dstY),
        dstSize = IntSize(dstW.coerceAtLeast(1), dstH.coerceAtLeast(1)),
        filterQuality = FilterQuality.Low,
    )
}

private fun DrawScope.drawSoftContactShadow(px: Float, py: Float, s: Float, yFrac: Float = 0.72f, wFrac: Float = 0.86f) {
    val cx = px + s * 0.5f
    val cy = py + s * yFrac
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xA608040A), Color.Transparent),
            center = Offset(cx, cy),
            radius = (s * wFrac * 0.52f).coerceAtLeast(6f),
        ),
        topLeft = Offset(cx - s * wFrac * 0.5f, cy - s * 0.22f),
        size = Size(s * wFrac, s * 0.44f),
    )
}

internal fun DrawScope.drawBaseFloor(
    room: RoomDefinition,
    tx: Int,
    ty: Int,
    px: Float,
    py: Float,
    s: Float,
    time: Float,
    textures: WorldTextures,
) {
    when {
        room.isOutdoorRain -> {
            drawTiledSubRect(textures.stone, tx, ty, px, py, s, macroGrid = 2)
            // Subtle cold night tint & occasional rain ripple
            drawRect(Color(0x280D1B2A), Offset(px, py), Size(s + 1f, s + 1f))
            if ((tx + ty * 5) % 4 == 0) {
                val rp = (time * 0.88f + tx * 0.37f) % 1f
                drawCircle(
                    color = Color(0xFFBFE0FF).copy(alpha = (1f - rp) * 0.26f),
                    radius = (s * (0.06f + rp * 0.28f)).coerceAtLeast(1f),
                    center = Offset(px + s * 0.52f, py + s * 0.50f),
                    style = Stroke(width = 1.2f),
                )
            }
        }
        room.id == RoomId.STORAGE -> {
            val check = (tx + ty) % 2 == 0
            drawRect(
                color = if (check) Color(0xFF394048) else Color(0xFF272D34),
                topLeft = Offset(px, py),
                size = Size(s + 1f, s + 1f),
            )
            // Soft painted ceramic sheen & aged grout bevel
            drawOval(
                color = Color(0x14A4B6C7),
                topLeft = Offset(px + s * 0.14f, py + s * 0.12f),
                size = Size(s * 0.62f, s * 0.38f),
            )
            if ((tx * 7 + ty * 3) % 5 == 0) {
                drawLine(
                    color = Color(0x5512161B),
                    start = Offset(px + s * 0.22f, py + s * 0.20f),
                    end = Offset(px + s * 0.68f, py + s * 0.62f),
                    strokeWidth = 1.3f,
                )
            }
            drawRect(
                color = Color(0x5514181E),
                topLeft = Offset(px, py),
                size = Size(s, s),
                style = Stroke(width = 1.2f),
            )
        }
        else -> {
            drawTiledSubRect(textures.wood, tx, ty, px, py, s, macroGrid = 2)
        }
    }
}

internal fun DrawScope.drawPaintedTile(
    room: RoomDefinition,
    tile: TileType,
    tx: Int,
    ty: Int,
    px: Float,
    py: Float,
    s: Float,
    time: Float,
    engine: HorrorEngine,
    flags: Set<StoryFlag>,
    textures: WorldTextures,
    room13Label: TextLayoutResult,
) {
    val ink = (s * 0.024f).coerceIn(1.2f, 2.4f)

    when (tile) {
        TileType.VOID -> Unit

        TileType.WALL -> {
            val gx = ((tx % 2) + 2) % 2
            val srcW = (textures.wall.width / 2).coerceAtLeast(1)
            val dstX = px.toInt()
            val dstY = py.toInt()
            val dstW = ceil(px + s + 1f).toInt() - dstX
            val dstH = ceil(py + s + 1f).toInt() - dstY
            drawImage(
                image = textures.wall,
                srcOffset = IntOffset(gx * srcW, 0),
                srcSize = IntSize(srcW, textures.wall.height),
                dstOffset = IntOffset(dstX, dstY),
                dstSize = IntSize(dstW.coerceAtLeast(1), dstH.coerceAtLeast(1)),
                filterQuality = FilterQuality.Low,
            )
            // Soft outer darkness cap if this wall borders VOID/top edge
            val hasTop = ty == 0 || room.tiles[ty - 1][tx] == TileType.VOID
            if (hasTop) {
                drawRect(Color(0xFF140D15), Offset(px, py), Size(s + 1f, s * 0.10f))
                drawLine(Color(0xFF4A3531), Offset(px, py + s * 0.10f), Offset(px + s, py + s * 0.10f), 1.4f)
            }
            // Subtle baseboard contact shadow at floor edge
            drawLine(InkOutline, Offset(px, py + s), Offset(px + s, py + s), ink * 0.9f)
        }

        TileType.WINDOW_WALL -> {
            drawPaintedTile(room, TileType.WALL, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            // Arched gothic rainy window with warm dark timber molding
            val winPath = Path().apply {
                moveTo(px + s * 0.16f, py + s * 0.78f)
                lineTo(px + s * 0.16f, py + s * 0.34f)
                quadraticTo(px + s * 0.50f, py + s * 0.04f, px + s * 0.84f, py + s * 0.34f)
                lineTo(px + s * 0.84f, py + s * 0.78f)
                close()
            }
            drawPath(
                winPath,
                brush = Brush.verticalGradient(
                    colors = if (engine.lightningAlpha > 0.15f) {
                        listOf(Color(0xFFCDE6FF), Color(0xFF7CA7DB))
                    } else {
                        listOf(Color(0xFF3E6188), Color(0xFF1E2D45))
                    },
                    startY = py + s * 0.08f,
                    endY = py + s * 0.78f,
                ),
            )
            // Diagonal rain reflection glint on window glass
            drawLine(Color(0x66DCEEFF), Offset(px + s * 0.30f, py + s * 0.36f), Offset(px + s * 0.44f, py + s * 0.62f), 1.5f)
            // Window mullions & arch ink frame
            drawLine(InkOutline, Offset(px + s * 0.50f, py + s * 0.14f), Offset(px + s * 0.50f, py + s * 0.78f), ink * 1.1f)
            drawLine(InkOutline, Offset(px + s * 0.16f, py + s * 0.46f), Offset(px + s * 0.84f, py + s * 0.46f), ink * 1.0f)
            drawPath(winPath, color = Color(0xFF51382C), style = Stroke(width = ink * 1.6f, join = StrokeJoin.Round))
            // Wooden sill ledge
            drawRoundRect(
                color = Color(0xFF473026),
                topLeft = Offset(px + s * 0.10f, py + s * 0.74f),
                size = Size(s * 0.80f, s * 0.10f),
                cornerRadius = CornerRadius(3f, 3f),
            )
        }

        TileType.FLOOR_WOOD, TileType.FLOORBOARD -> {
            drawTiledSubRect(textures.wood, tx, ty, px, py, s, macroGrid = 2)
            if (tile == TileType.FLOORBOARD && StoryFlag.BRASS_KEY_TAKEN !in flags) {
                val glint = 0.45f + 0.55f * sin(time * 4.5f)
                // Raised loose floorboard seam with glowing brass glint
                drawRoundRect(
                    color = Color(0xC0120A07),
                    topLeft = Offset(px + s * 0.16f, py + s * 0.38f),
                    size = Size(s * 0.68f, s * 0.18f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LanternGlow.copy(alpha = glint * 0.9f), Color.Transparent),
                        center = Offset(px + s * 0.52f, py + s * 0.47f),
                        radius = (s * 0.24f).coerceAtLeast(6f),
                    ),
                    radius = (s * 0.24f).coerceAtLeast(6f),
                    center = Offset(px + s * 0.52f, py + s * 0.47f),
                )
            }
        }

        TileType.FLOOR_CARPET -> {
            drawTiledSubRect(textures.wood, tx, ty, px, py, s, macroGrid = 2)
            drawTiledSubRect(textures.carpet, tx, ty, px, py, s, macroGrid = 2)
            // Auto-tiled antique gold velvet trim on edges bordering non-carpet tiles
            val isCarpet: (Int, Int) -> Boolean = { cx, cy ->
                cx in 0 until room.width && cy in 0 until room.height &&
                    (room.tiles[cy][cx] == TileType.FLOOR_CARPET || room.tiles[cy][cx] == TileType.NOTE_GLOW)
            }
            val trimCol = LanternAmber.copy(alpha = 0.68f)
            val edgeW = (s * 0.055f).coerceAtLeast(2.2f)
            if (!isCarpet(tx, ty - 1)) drawRect(trimCol, Offset(px, py), Size(s + 1f, edgeW))
            if (!isCarpet(tx, ty + 1)) drawRect(trimCol, Offset(px, py + s - edgeW), Size(s + 1f, edgeW))
            if (!isCarpet(tx - 1, ty)) drawRect(trimCol, Offset(px, py), Size(edgeW, s + 1f))
            if (!isCarpet(tx + 1, ty)) drawRect(trimCol, Offset(px + s - edgeW, py), Size(edgeW, s + 1f))
        }

        TileType.FLOOR_TILE -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
        }

        TileType.FLOOR_STONE -> {
            drawTiledSubRect(textures.stone, tx, ty, px, py, s, macroGrid = 2)
            if ((tx + ty * 5) % 4 == 0) {
                val rp = (time * 0.88f + tx * 0.37f) % 1f
                drawCircle(
                    color = Color(0xFFBFE0FF).copy(alpha = (1f - rp) * 0.28f),
                    radius = (s * (0.06f + rp * 0.28f)).coerceAtLeast(1f),
                    center = Offset(px + s * 0.52f, py + s * 0.50f),
                    style = Stroke(width = 1.2f),
                )
            }
        }

        TileType.DOOR_OPEN -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            val arch = Path().apply {
                moveTo(px + s * 0.14f, py + s * 0.96f)
                lineTo(px + s * 0.14f, py + s * 0.32f)
                quadraticTo(px + s * 0.50f, py + s * 0.02f, px + s * 0.86f, py + s * 0.32f)
                lineTo(px + s * 0.86f, py + s * 0.96f)
                close()
            }
            drawPath(
                arch,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B070E), Color(0xFF1F1319)),
                    startY = py,
                    endY = py + s,
                ),
            )
            drawPath(arch, Color(0xFF6B4734), style = Stroke(width = ink * 1.8f, join = StrokeJoin.Round))
            drawPath(arch, InkOutline, style = Stroke(width = ink * 0.8f, join = StrokeJoin.Round))
            // Warm inviting light spill across threshold
            val spillRad = (s * 0.48f).coerceAtLeast(10f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(LanternAmber.copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(px + s * 0.5f, py + s * 0.90f),
                    radius = spillRad,
                ),
                topLeft = Offset(px + s * 0.06f, py + s * 0.74f),
                size = Size(s * 0.88f, s * 0.32f),
            )
        }

        TileType.DOOR_LOCKED -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            val arch = Path().apply {
                moveTo(px + s * 0.12f, py + s * 0.98f)
                lineTo(px + s * 0.12f, py + s * 0.28f)
                quadraticTo(px + s * 0.50f, py + s * 0.00f, px + s * 0.88f, py + s * 0.28f)
                lineTo(px + s * 0.88f, py + s * 0.98f)
                close()
            }
            drawPath(
                arch,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF472128), Color(0xFF281217)),
                    startY = py,
                    endY = py + s,
                ),
            )
            drawPath(arch, Color(0xFF7A443C), style = Stroke(width = ink * 1.6f, join = StrokeJoin.Round))
            if (tx == 8 && ty == 0) {
                drawText(
                    room13Label,
                    topLeft = Offset(px + (s - room13Label.size.width) * 0.5f, py + s * 0.24f),
                )
            }
            // Ornate brass padlock
            drawArc(
                color = LanternGlow,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(px + s * 0.42f, py + s * 0.54f),
                size = Size(s * 0.16f, s * 0.16f),
                style = Stroke(width = ink * 1.0f),
            )
            drawRoundRect(
                color = LanternAmber,
                topLeft = Offset(px + s * 0.39f, py + s * 0.62f),
                size = Size(s * 0.22f, s * 0.17f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawRoundRect(
                color = InkOutline,
                topLeft = Offset(px + s * 0.39f, py + s * 0.62f),
                size = Size(s * 0.22f, s * 0.17f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = ink * 0.7f),
            )
        }

        TileType.FURNITURE_DESK -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.84f, wFrac = 1.0f)
            // 2.5D mahogany desk front face + beveled top surface
            drawRoundRect(
                color = Color(0xFF3E241C),
                topLeft = Offset(px + 2f, py + s * 0.46f),
                size = Size(s - 4f, s * 0.40f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF704531), Color(0xFF523123)),
                    startY = py + s * 0.16f,
                    endY = py + s * 0.58f,
                ),
                topLeft = Offset(px + 2f, py + s * 0.16f),
                size = Size(s - 4f, s * 0.42f),
                cornerRadius = CornerRadius(5f, 5f),
            )
            drawRoundRect(
                color = InkOutline,
                topLeft = Offset(px + 2f, py + s * 0.16f),
                size = Size(s - 4f, s * 0.70f),
                cornerRadius = CornerRadius(5f, 5f),
                style = Stroke(width = ink * 0.9f),
            )
            // Open leather-bound guestbook on Reception desk
            if (room.id == RoomId.RECEPTION && tx == 6 && ty == 2) {
                drawRoundRect(Color(0xFF2D1B17), Offset(px + s * 0.18f, py + s * 0.24f), Size(s * 0.64f, s * 0.30f), CornerRadius(3f, 3f))
                drawRect(JasmineCream.copy(alpha = 0.88f), Offset(px + s * 0.23f, py + s * 0.27f), Size(s * 0.24f, s * 0.24f))
                drawRect(JasmineCream.copy(alpha = 0.82f), Offset(px + s * 0.53f, py + s * 0.27f), Size(s * 0.24f, s * 0.24f))
            }
        }

        TileType.FURNITURE_PHONE -> {
            drawPaintedTile(room, TileType.FURNITURE_DESK, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            val jitter = if (StoryFlag.PHONE_ANSWERED !in flags) sin(time * 32f) * 1.8f else 0f
            val cx = px + s * 0.5f + jitter
            drawOval(Color(0xFF1A141F), Offset(cx - s * 0.20f, py + s * 0.26f), Size(s * 0.40f, s * 0.26f))
            drawCircle(Color(0xFF393242), s * 0.11f, Offset(cx, py + s * 0.39f))
            // Curved antique handset resting on cradle
            drawArc(
                color = Color(0xFF261E2E),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.26f, py + s * 0.16f),
                size = Size(s * 0.52f, s * 0.28f),
                style = Stroke(width = s * 0.085f, cap = StrokeCap.Round),
            )
            drawCircle(LanternAmber.copy(alpha = 0.7f), s * 0.03f, Offset(cx, py + s * 0.39f))
        }

        TileType.FURNITURE_CLOCK -> {
            drawPaintedTile(room, TileType.WALL, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            val cx = px + s * 0.5f
            val cy = py + s * 0.44f
            drawCircle(color = InkOutline, radius = s * 0.34f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF5D3E2B), radius = s * 0.31f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFFF3E6D3), radius = s * 0.23f, center = Offset(cx, cy))
            drawCircle(color = LanternAmber.copy(alpha = 0.55f), radius = s * 0.23f, center = Offset(cx, cy), style = Stroke(width = 1.6f))
            // Frozen hands at 02:14
            drawLine(InkOutline, Offset(cx, cy), Offset(cx + s * 0.10f, cy - s * 0.08f), 2.3f)
            drawLine(InkOutline, Offset(cx, cy), Offset(cx + s * 0.16f, cy + s * 0.02f), 1.8f)
            drawCircle(BloodCrimson, s * 0.028f, Offset(cx, cy))
        }

        TileType.FURNITURE_BED -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.88f, wFrac = 0.96f)
            // Carved headboard + draped burgundy velvet quilt
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF834A54), Color(0xFF542C34)),
                    startY = py + 4f,
                    endY = py + s - 4f,
                ),
                topLeft = Offset(px + 2f, py + 4f),
                size = Size(s - 4f, s - 8f),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
            )
            // Soft blanket fold highlight
            drawArc(
                color = Color(0x33FFDCE2),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(px + s * 0.10f, py + s * 0.26f),
                size = Size(s * 0.80f, s * 0.28f),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round),
            )
            drawRoundRect(
                color = InkOutline,
                topLeft = Offset(px + 2f, py + 4f),
                size = Size(s - 4f, s - 8f),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
                style = Stroke(width = ink),
            )
            if (tx == 1) {
                drawOval(
                    color = Color(0xFFF3E4D7),
                    topLeft = Offset(px + s * 0.14f, py + s * 0.18f),
                    size = Size(s * 0.62f, s * 0.44f),
                )
                drawOval(
                    color = InkOutline,
                    topLeft = Offset(px + s * 0.14f, py + s * 0.18f),
                    size = Size(s * 0.62f, s * 0.44f),
                    style = Stroke(width = ink * 0.8f),
                )
            }
        }

        TileType.FURNITURE_WARDROBE -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.88f, wFrac = 0.96f)
            // Tall arched antique wardrobe
            val wd = Path().apply {
                moveTo(px + s * 0.08f, py + s * 0.94f)
                lineTo(px + s * 0.08f, py + s * 0.18f)
                quadraticTo(px + s * 0.50f, py + s * 0.02f, px + s * 0.92f, py + s * 0.18f)
                lineTo(px + s * 0.92f, py + s * 0.94f)
                close()
            }
            drawPath(
                wd,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF5A392E), Color(0xFF341E17)),
                    startY = py,
                    endY = py + s,
                ),
            )
            drawPath(wd, color = InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))
            drawLine(InkOutline, Offset(px + s * 0.50f, py + s * 0.10f), Offset(px + s * 0.50f, py + s * 0.92f), ink)
            drawCircle(LanternAmber, radius = s * 0.042f, center = Offset(px + s * 0.40f, py + s * 0.56f))
            drawCircle(LanternAmber, radius = s * 0.042f, center = Offset(px + s * 0.60f, py + s * 0.56f))
        }

        TileType.FURNITURE_MIRROR -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.88f, wFrac = 0.78f)
            // Ornate baroque golden oval mirror with cracked misty glass
            drawOval(Color(0xFF836038), Offset(px + s * 0.14f, py + s * 0.06f), Size(s * 0.72f, s * 0.86f))
            drawOval(InkOutline, Offset(px + s * 0.14f, py + s * 0.06f), Size(s * 0.72f, s * 0.86f), style = Stroke(width = ink))
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF88A9C4), Color(0xFF36495B)),
                    center = Offset(px + s * 0.40f, py + s * 0.34f),
                    radius = (s * 0.45f).coerceAtLeast(8f),
                ),
                topLeft = Offset(px + s * 0.23f, py + s * 0.15f),
                size = Size(s * 0.54f, s * 0.68f),
            )
            // Jagged mirror crack + gleam
            drawLine(JasmineCream.copy(alpha = 0.82f), Offset(px + s * 0.34f, py + s * 0.28f), Offset(px + s * 0.54f, py + s * 0.50f), 1.5f)
            drawLine(JasmineCream.copy(alpha = 0.72f), Offset(px + s * 0.54f, py + s * 0.50f), Offset(px + s * 0.44f, py + s * 0.72f), 1.3f)
        }

        TileType.FURNITURE_FUSEBOX -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.86f, wFrac = 0.78f)
            drawRoundRect(
                color = Color(0xFF47525B),
                topLeft = Offset(px + s * 0.16f, py + s * 0.10f),
                size = Size(s * 0.68f, s * 0.78f),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f),
            )
            drawRoundRect(
                color = InkOutline,
                topLeft = Offset(px + s * 0.16f, py + s * 0.10f),
                size = Size(s * 0.68f, s * 0.78f),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f),
                style = Stroke(width = ink),
            )
            val lampColor = if (StoryFlag.FUSE_FIXED in flags) Color(0xFF7CF0A8) else BloodCrimson
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lampColor.copy(alpha = 0.9f), Color.Transparent),
                    center = Offset(px + s * 0.5f, py + s * 0.34f),
                    radius = (s * 0.20f).coerceAtLeast(5f),
                ),
                radius = (s * 0.20f).coerceAtLeast(5f),
                center = Offset(px + s * 0.5f, py + s * 0.34f),
            )
            drawCircle(lampColor, radius = s * 0.08f, center = Offset(px + s * 0.5f, py + s * 0.34f))
        }

        TileType.FURNITURE_CABINET -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.88f, wFrac = 0.90f)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF4E5760), Color(0xFF333940)),
                    startY = py + 4f,
                    endY = py + s - 4f,
                ),
                topLeft = Offset(px + s * 0.10f, py + 4f),
                size = Size(s * 0.80f, s - 8f),
                cornerRadius = CornerRadius(s * 0.09f, s * 0.09f),
            )
            drawRoundRect(
                color = InkOutline,
                topLeft = Offset(px + s * 0.10f, py + 4f),
                size = Size(s * 0.80f, s - 8f),
                cornerRadius = CornerRadius(s * 0.09f, s * 0.09f),
                style = Stroke(width = ink),
            )
            drawLine(InkOutline, Offset(px + s * 0.12f, py + s * 0.40f), Offset(px + s * 0.88f, py + s * 0.40f), ink)
            drawLine(InkOutline, Offset(px + s * 0.12f, py + s * 0.68f), Offset(px + s * 0.88f, py + s * 0.68f), ink)
            drawCircle(LanternAmber, s * 0.032f, Offset(px + s * 0.50f, py + s * 0.24f))
            drawCircle(LanternAmber, s * 0.032f, Offset(px + s * 0.50f, py + s * 0.54f))
            if (StoryFlag.FUSE_FIXED in flags && StoryFlag.MEDICAL_READ !in flags) {
                val glint = 0.45f + 0.55f * sin(time * 5f)
                drawCircle(LanternGlow.copy(alpha = glint), radius = s * 0.12f, center = Offset(px + s * 0.5f, py + s * 0.54f))
            }
        }

        TileType.FURNITURE_DOLL -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.80f, wFrac = 0.54f)
            val cx = px + s * 0.5f
            val cy = py + s * 0.52f
            // Creepy anime porcelain doll whose dark eyes track Raka!
            val dress = Path().apply {
                moveTo(cx - s * 0.14f, cy - s * 0.02f)
                lineTo(cx + s * 0.14f, cy - s * 0.02f)
                quadraticTo(cx + s * 0.24f, cy + s * 0.28f, cx, cy + s * 0.30f)
                quadraticTo(cx - s * 0.24f, cy + s * 0.28f, cx - s * 0.14f, cy - s * 0.02f)
                close()
            }
            drawPath(dress, Color(0xFF7B3D47))
            drawPath(dress, InkOutline, style = Stroke(width = ink * 0.85f))
            drawCircle(Color(0xFFE5D2C0), s * 0.18f, Offset(cx, cy - s * 0.12f))
            drawCircle(InkOutline, s * 0.18f, Offset(cx, cy - s * 0.12f), style = Stroke(width = ink * 0.85f))
            val ang = atan2(engine.playerY - (ty + 0.5f), engine.playerX - (tx + 0.5f))
            val ex = cos(ang) * s * 0.05f
            val ey = sin(ang) * s * 0.04f
            drawCircle(InkOutline, s * 0.045f, Offset(cx - s * 0.065f + ex, cy - s * 0.12f + ey))
            drawCircle(InkOutline, s * 0.045f, Offset(cx + s * 0.065f + ex, cy - s * 0.12f + ey))
            drawCircle(BloodCrimson.copy(alpha = 0.8f), s * 0.016f, Offset(cx - s * 0.065f + ex, cy - s * 0.12f + ey))
            drawCircle(BloodCrimson.copy(alpha = 0.8f), s * 0.016f, Offset(cx + s * 0.065f + ex, cy - s * 0.12f + ey))
        }

        TileType.FURNITURE_CRATE -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.88f, wFrac = 0.96f)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF6B4C35), Color(0xFF422C1E)),
                    startY = py + 4f,
                    endY = py + s - 4f,
                ),
                topLeft = Offset(px + 4f, py + 4f),
                size = Size(s - 8f, s - 8f),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f),
            )
            drawLine(Color(0xFF2B1C12), Offset(px + 7f, py + 7f), Offset(px + s - 7f, py + s - 7f), ink)
            drawLine(Color(0xFF2B1C12), Offset(px + s - 7f, py + 7f), Offset(px + 7f, py + s - 7f), ink)
            drawRoundRect(InkOutline, Offset(px + 4f, py + 4f), Size(s - 8f, s - 8f), CornerRadius(s * 0.10f, s * 0.10f), style = Stroke(width = ink))
        }

        TileType.PHOTO_WALL -> {
            drawPaintedTile(room, TileType.WALL, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            drawRoundRect(Color(0xFF836038), Offset(px + s * 0.16f, py + s * 0.14f), Size(s * 0.68f, s * 0.50f), CornerRadius(4f, 4f))
            drawRoundRect(InkOutline, Offset(px + s * 0.16f, py + s * 0.14f), Size(s * 0.68f, s * 0.50f), CornerRadius(4f, 4f), style = Stroke(width = ink * 0.85f))
            drawRect(Color(0xFFCBBBA9), Offset(px + s * 0.22f, py + s * 0.20f), Size(s * 0.56f, s * 0.38f))
            // Tiny sepia silhouettes of Raka & Sari
            drawCircle(Color(0xFF473732), s * 0.06f, Offset(px + s * 0.40f, py + s * 0.35f))
            drawCircle(Color(0xFF473732), s * 0.055f, Offset(px + s * 0.58f, py + s * 0.37f))
        }

        TileType.NOTE_GLOW -> {
            drawPaintedTile(room, if (room.isOutdoorRain) TileType.FLOOR_STONE else TileType.FLOOR_CARPET, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            val pulse = 0.55f + 0.45f * sin(time * 4f)
            val rad = (s * 0.48f).coerceAtLeast(10f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LanternGlow.copy(alpha = pulse * 0.36f), Color.Transparent),
                    center = Offset(px + s * 0.5f, py + s * 0.5f),
                    radius = rad,
                ),
                radius = rad,
                center = Offset(px + s * 0.5f, py + s * 0.5f),
            )
            // Slightly angled parchment note / jasmine charm
            val paper = Path().apply {
                moveTo(px + s * 0.28f, py + s * 0.36f)
                lineTo(px + s * 0.68f, py + s * 0.28f)
                lineTo(px + s * 0.74f, py + s * 0.62f)
                lineTo(px + s * 0.34f, py + s * 0.70f)
                close()
            }
            drawPath(paper, JasmineCream.copy(alpha = 0.85f + pulse * 0.14f))
            drawPath(paper, InkOutline, style = Stroke(width = ink * 0.75f))
        }

        TileType.TAPE_RECORDER -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.76f, wFrac = 0.78f)
            drawRoundRect(Color(0xFF3E3545), Offset(px + s * 0.16f, py + s * 0.24f), Size(s * 0.68f, s * 0.48f), CornerRadius(s * 0.10f, s * 0.10f))
            drawRoundRect(InkOutline, Offset(px + s * 0.16f, py + s * 0.24f), Size(s * 0.68f, s * 0.48f), CornerRadius(s * 0.10f, s * 0.10f), style = Stroke(width = ink))
            drawCircle(LanternAmber, radius = s * 0.09f, center = Offset(px + s * 0.36f, py + s * 0.48f))
            drawCircle(LanternAmber, radius = s * 0.09f, center = Offset(px + s * 0.64f, py + s * 0.48f))
            drawCircle(InkOutline, radius = s * 0.04f, center = Offset(px + s * 0.36f, py + s * 0.48f))
            drawCircle(InkOutline, radius = s * 0.04f, center = Offset(px + s * 0.64f, py + s * 0.48f))
        }

        TileType.FURNITURE_WELL -> {
            drawPaintedTile(room, TileType.FLOOR_STONE, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            val cx = px + s * 0.5f
            val cy = py + s * 0.52f
            drawSoftContactShadow(px, py, s, yFrac = 0.64f, wFrac = 0.96f)
            drawCircle(color = Color(0xFF53606B), radius = s * 0.44f, center = Offset(cx, cy))
            drawCircle(color = InkOutline, radius = s * 0.44f, center = Offset(cx, cy), style = Stroke(width = ink))
            drawCircle(color = Color(0xFF2D3841), radius = s * 0.35f, center = Offset(cx, cy))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1F425E), Color(0xFF0A1622)),
                    center = Offset(cx, cy),
                    radius = (s * 0.30f).coerceAtLeast(8f),
                ),
                radius = s * 0.28f,
                center = Offset(cx, cy),
            )
            val ripple = (time * 0.55f) % 1f
            drawCircle(
                color = Color(0xFFAED4FA).copy(alpha = (1f - ripple) * 0.42f),
                radius = (s * (0.07f + ripple * 0.20f)).coerceAtLeast(1f),
                center = Offset(cx, cy),
                style = Stroke(width = 1.4f),
            )
        }

        TileType.FURNITURE_BUSH -> {
            drawPaintedTile(room, TileType.FLOOR_STONE, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            val cx = px + s * 0.5f
            val cy = py + s * 0.52f
            drawSoftContactShadow(px, py, s, yFrac = 0.72f, wFrac = 0.92f)
            drawCircle(Color(0xFF163329), s * 0.34f, Offset(cx - s * 0.16f, cy + s * 0.04f))
            drawCircle(Color(0xFF1D4436), s * 0.34f, Offset(cx + s * 0.16f, cy + s * 0.04f))
            drawCircle(Color(0xFF265A46), s * 0.31f, Offset(cx, cy - s * 0.10f))
            drawCircle(InkOutline, s * 0.34f, Offset(cx - s * 0.16f, cy + s * 0.04f), style = Stroke(width = ink * 0.7f))
            drawCircle(InkOutline, s * 0.34f, Offset(cx + s * 0.16f, cy + s * 0.04f), style = Stroke(width = ink * 0.7f))
            drawCircle(InkOutline, s * 0.31f, Offset(cx, cy - s * 0.10f), style = Stroke(width = ink * 0.7f))
            val glow = 0.75f + 0.25f * sin(time * 2.2f + tx)
            drawCircle(JasmineCream.copy(alpha = glow), s * 0.072f, Offset(cx - s * 0.16f, cy - s * 0.12f))
            drawCircle(JasmineCream.copy(alpha = glow), s * 0.065f, Offset(cx + s * 0.18f, cy - s * 0.02f))
            drawCircle(JasmineCream.copy(alpha = glow), s * 0.068f, Offset(cx + s * 0.02f, cy + s * 0.16f))
        }

        TileType.FURNITURE_MEMORIAL -> {
            drawPaintedTile(room, TileType.FLOOR_STONE, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            val cx = px + s * 0.5f
            drawSoftContactShadow(px, py, s, yFrac = 0.80f, wFrac = 0.78f)
            drawRoundRect(Color(0xFF424D57), Offset(cx - s * 0.30f, py + s * 0.64f), Size(s * 0.60f, s * 0.22f), CornerRadius(5f, 5f))
            val stone = Path().apply {
                moveTo(cx - s * 0.24f, py + s * 0.68f)
                lineTo(cx - s * 0.24f, py + s * 0.32f)
                quadraticTo(cx, py + s * 0.06f, cx + s * 0.24f, py + s * 0.32f)
                lineTo(cx + s * 0.24f, py + s * 0.68f)
                close()
            }
            drawPath(
                stone,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF7C8B97), Color(0xFF535E68)),
                    startY = py + s * 0.10f,
                    endY = py + s * 0.68f,
                ),
            )
            drawPath(stone, InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))
            // Offering candle + crimson ribbon tie
            drawCircle(LanternGlow.copy(alpha = 0.9f), s * 0.065f, Offset(cx - s * 0.14f, py + s * 0.64f))
            drawCircle(BloodCrimson, s * 0.06f, Offset(cx + s * 0.14f, py + s * 0.64f))
        }

        TileType.FURNITURE_SARI -> {
            drawPaintedTile(room, TileType.FLOOR_CARPET, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            if (StoryFlag.ROOM13_UNLOCKED in flags) {
                val floatOff = sin(time * 2.1f) * s * 0.035f
                drawCharacterBitmap(
                    bitmap = textures.spriteSari,
                    cx = px + s * 0.5f,
                    footY = py + s * 0.86f + floatOff,
                    targetH = s * 1.38f,
                    auraColor = Color(0x52F09CB8),
                    auraRadius = s * 0.88f,
                    idleTime = time,
                    isFloating = true,
                )
            }
        }

        TileType.FURNITURE_BOOKSHELF -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.90f, wFrac = 0.98f)
            drawRoundRect(Color(0xFF42281F), Offset(px + 2f, py + s * 0.06f), Size(s - 4f, s * 0.86f), CornerRadius(4f, 4f))
            drawRoundRect(InkOutline, Offset(px + 2f, py + s * 0.06f), Size(s - 4f, s * 0.86f), CornerRadius(4f, 4f), style = Stroke(width = ink))
            val bookColors = listOf(Color(0xFF7D343E), Color(0xFF2D5B57), Color(0xFF6B532C), Color(0xFF46426C))
            for (row in 0..2) {
                val sy = py + s * (0.16f + row * 0.24f)
                drawLine(Color(0xFF241510), Offset(px + 5f, sy + s * 0.16f), Offset(px + s - 5f, sy + s * 0.16f), ink)
                for (b in 0..3) {
                    val col = bookColors[(tx + row + b) % bookColors.size]
                    drawRect(col, Offset(px + s * (0.12f + b * 0.20f), sy), Size(s * 0.15f, s * 0.15f))
                }
            }
        }

        TileType.FURNITURE_ALTAR -> {
            drawPaintedTile(room, TileType.FLOOR_CARPET, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            drawSoftContactShadow(px, py, s, yFrac = 0.86f, wFrac = 0.98f)
            drawRoundRect(Color(0xFF533325), Offset(px + 2f, py + s * 0.22f), Size(s - 4f, s * 0.62f), CornerRadius(5f, 5f))
            drawRect(JasmineCream.copy(alpha = 0.88f), Offset(px + s * 0.06f, py + s * 0.22f), Size(s * 0.88f, s * 0.20f))
            drawRoundRect(InkOutline, Offset(px + 2f, py + s * 0.22f), Size(s - 4f, s * 0.62f), CornerRadius(5f, 5f), style = Stroke(width = ink))
            // Jasmine offering flowers & glowing prayer candle
            drawCircle(JasmineCream, s * 0.08f, Offset(px + s * 0.30f, py + s * 0.32f))
            drawCircle(LanternGlow.copy(alpha = 0.92f), s * 0.065f, Offset(px + s * 0.68f, py + s * 0.28f))
        }

        TileType.FURNITURE_SOFA -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            drawSoftContactShadow(px, py, s, yFrac = 0.86f, wFrac = 0.96f)
            drawRoundRect(Color(0xFF5E2B38), Offset(px + s * 0.08f, py + s * 0.16f), Size(s * 0.84f, s * 0.64f), CornerRadius(s * 0.14f, s * 0.14f))
            drawRoundRect(Color(0xFF7D3D4D), Offset(px + s * 0.16f, py + s * 0.34f), Size(s * 0.68f, s * 0.38f), CornerRadius(s * 0.10f, s * 0.10f))
            drawRoundRect(InkOutline, Offset(px + s * 0.08f, py + s * 0.16f), Size(s * 0.84f, s * 0.64f), CornerRadius(s * 0.14f, s * 0.14f), style = Stroke(width = ink))
        }

        TileType.FURNITURE_PIANO -> {
            drawPaintedTile(room, TileType.FLOOR_CARPET, tx, ty, px, py, s, time, engine, flags, textures, room13Label)
            drawSoftContactShadow(px, py, s, yFrac = 0.88f, wFrac = 0.98f)
            drawRoundRect(Color(0xFF1E1721), Offset(px + s * 0.06f, py + s * 0.12f), Size(s * 0.88f, s * 0.74f), CornerRadius(5f, 5f))
            drawRect(JasmineCream.copy(alpha = 0.92f), Offset(px + s * 0.14f, py + s * 0.56f), Size(s * 0.72f, s * 0.18f))
            for (k in 0..4) {
                drawRect(InkOutline, Offset(px + s * (0.20f + k * 0.13f), py + s * 0.56f), Size(s * 0.06f, s * 0.11f))
            }
            drawRoundRect(InkOutline, Offset(px + s * 0.06f, py + s * 0.12f), Size(s * 0.88f, s * 0.74f), CornerRadius(5f, 5f), style = Stroke(width = ink))
        }

        TileType.FURNITURE_CANDLE -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            val cx = px + s * 0.5f
            val cy = py + s * 0.48f
            val pulse = 0.88f + 0.12f * sin(time * 8.2f + tx)
            val rad = (s * 1.15f * pulse).coerceAtLeast(10f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LanternGlow.copy(alpha = 0.36f), LanternAmber.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(cx, cy - s * 0.08f),
                    radius = rad,
                ),
                radius = rad,
                center = Offset(cx, cy - s * 0.08f),
            )
            // Brass stand + ivory candle + flame
            drawCircle(Color(0xFF705330), s * 0.16f, Offset(cx, cy + s * 0.14f))
            drawRoundRect(JasmineCream.copy(alpha = 0.92f), Offset(cx - s * 0.065f, cy - s * 0.12f), Size(s * 0.13f, s * 0.26f), CornerRadius(3f, 3f))
            drawCircle(LanternGlow, s * 0.06f * pulse, Offset(cx, cy - s * 0.18f))
            drawCircle(Color.White, s * 0.028f, Offset(cx, cy - s * 0.17f))
        }

        TileType.FURNITURE_NPC_DARMO -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            val breathe = sin(time * 1.9f) * s * 0.02f
            drawCharacterBitmap(
                bitmap = textures.spriteDarmo,
                cx = px + s * 0.5f,
                footY = py + s * 0.86f,
                targetH = s * 1.34f + breathe,
                auraColor = LanternAmber.copy(alpha = 0.28f),
                auraRadius = s * 0.82f,
                idleTime = time,
            )
            if (StoryFlag.MET_DARMO !in flags) {
                drawQuestDot(px + s * 0.5f, py - s * 0.62f, s, time)
            }
        }

        TileType.FURNITURE_NPC_NAYA -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            val showNaya = (room.id == RoomId.LIBRARY && StoryFlag.MET_NAYA !in flags) ||
                (room.id == RoomId.STORAGE && StoryFlag.MET_NAYA in flags)
            if (showNaya) {
                val breathe = sin(time * 2.4f + 1.1f) * s * 0.02f
                drawCharacterBitmap(
                    bitmap = textures.spriteNaya,
                    cx = px + s * 0.5f,
                    footY = py + s * 0.86f,
                    targetH = s * 1.34f + breathe,
                    auraColor = Color(0x407FD9B8),
                    auraRadius = s * 0.82f,
                    idleTime = time + 1.1f,
                )
                if ((room.id == RoomId.LIBRARY && StoryFlag.MET_NAYA !in flags) ||
                    (room.id == RoomId.STORAGE && StoryFlag.ARCHIVE_VISITED !in flags)
                ) {
                    drawQuestDot(px + s * 0.5f, py - s * 0.62f, s, time)
                }
            }
        }

        TileType.FURNITURE_NPC_RATNA -> {
            drawBaseFloor(room, tx, ty, px, py, s, time, textures)
            val showRatna = (room.id == RoomId.GARDEN && StoryFlag.MET_RATNA_GARDEN !in flags) ||
                (room.id == RoomId.CHAPEL && StoryFlag.MET_RATNA_GARDEN in flags)
            if (showRatna) {
                val breathe = sin(time * 1.8f + 2.2f) * s * 0.02f
                drawCharacterBitmap(
                    bitmap = textures.spriteRatna,
                    cx = px + s * 0.5f,
                    footY = py + s * 0.86f,
                    targetH = s * 1.34f + breathe,
                    auraColor = Color(0x4AD0A8E8),
                    auraRadius = s * 0.86f,
                    idleTime = time + 2.2f,
                )
                if ((room.id == RoomId.GARDEN && StoryFlag.MET_RATNA_GARDEN !in flags) ||
                    (room.id == RoomId.CHAPEL && StoryFlag.RATNA_CONFESSED !in flags)
                ) {
                    drawQuestDot(px + s * 0.5f, py - s * 0.62f, s, time)
                }
            }
        }
    }
}

private fun DrawScope.drawQuestDot(cx: Float, cy: Float, s: Float, time: Float) {
    val bob = sin(time * 4.5f) * s * 0.07f
    val y = cy + bob
    val pulse = 0.85f + 0.15f * sin(time * 6.0f)
    val haloRad = (s * 0.24f * pulse).coerceAtLeast(8f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(LanternGlow.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(cx, y),
            radius = haloRad,
        ),
        radius = haloRad,
        center = Offset(cx, y),
    )
    drawCircle(Color(0xEE1A1220), s * 0.12f, Offset(cx, y))
    drawCircle(LanternAmber, s * 0.12f, Offset(cx, y), style = Stroke(width = (s * 0.032f).coerceAtLeast(1.4f)))
    // Exclamation mark inside bubble
    drawLine(
        color = LanternGlow,
        start = Offset(cx, y - s * 0.065f),
        end = Offset(cx, y + s * 0.015f),
        strokeWidth = (s * 0.036f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round,
    )
    drawCircle(LanternGlow, (s * 0.022f).coerceAtLeast(1.3f), Offset(cx, y + s * 0.058f))
}
