package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.JasmineCream
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LanternGlow
import com.example.ui.theme.WhisperRose
import kotlin.math.cos
import kotlin.math.sin

internal val InkOutline = Color(0xFF120B16)

internal fun DrawScope.drawPlayerSprite(
    cx: Float,
    cy: Float,
    tileSize: Float,
    dir: Direction,
    walkPhase: Float,
    bob: Float,
    lanternBright: Boolean,
    time: Float,
) {
    val stride = if (walkPhase == 0f) 0f else sin(walkPhase)
    val footSwing = stride * tileSize * 0.14f
    val bodySway = if (walkPhase == 0f) sin(time * 1.15f) * tileSize * 0.008f else cos(walkPhase * 2f) * tileSize * 0.018f
    val breathe = sin(time * 2.4f) * tileSize * 0.012f
    val scarfWave = sin(time * 4.2f + walkPhase) * tileSize * 0.075f
    val ink = (tileSize * 0.026f).coerceIn(1.3f, 2.8f)

    // Soft elliptical ambient contact shadow
    val shadowRad = (tileSize * 0.34f).coerceAtLeast(8f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xB808040C), Color.Transparent),
            center = Offset(cx, cy + tileSize * 0.25f),
            radius = shadowRad,
        ),
        topLeft = Offset(cx - tileSize * 0.32f, cy + tileSize * 0.14f),
        size = Size(tileSize * 0.64f, tileSize * 0.26f),
    )

    // Smooth curved trailing anime scarf tail behind Raka
    val tailDir = when (dir) {
        Direction.LEFT -> 1f
        Direction.RIGHT -> -1f
        else -> -0.75f
    }
    val tail = Path().apply {
        moveTo(cx + tailDir * tileSize * 0.08f, cy - tileSize * 0.16f + bob)
        quadraticTo(
            cx + tailDir * tileSize * 0.28f + scarfWave * 0.5f,
            cy - tileSize * 0.06f + bob,
            cx + tailDir * tileSize * 0.26f + scarfWave,
            cy + tileSize * 0.11f + bob,
        )
        quadraticTo(
            cx + tailDir * tileSize * 0.14f + scarfWave * 0.6f,
            cy + tileSize * 0.14f + bob,
            cx + tailDir * tileSize * 0.04f,
            cy - tileSize * 0.08f + bob,
        )
        close()
    }
    drawPath(tail, color = JasmineCream.copy(alpha = 0.92f))
    drawPath(tail, color = InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))

    // Boots & legs animated smoothly
    val legW = tileSize * 0.125f
    val legH = tileSize * 0.23f
    val leftLegTop = cy + tileSize * 0.05f + footSwing + bob
    val rightLegTop = cy + tileSize * 0.05f - footSwing + bob
    drawRoundRect(
        color = Color(0xFF212A3A),
        topLeft = Offset(cx - tileSize * 0.15f, leftLegTop),
        size = Size(legW, legH),
        cornerRadius = CornerRadius(tileSize * 0.05f, tileSize * 0.05f),
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(cx - tileSize * 0.15f, leftLegTop),
        size = Size(legW, legH),
        cornerRadius = CornerRadius(tileSize * 0.05f, tileSize * 0.05f),
        style = Stroke(width = ink),
    )
    drawRoundRect(
        color = Color(0xFF212A3A),
        topLeft = Offset(cx + tileSize * 0.025f, rightLegTop),
        size = Size(legW, legH),
        cornerRadius = CornerRadius(tileSize * 0.05f, tileSize * 0.05f),
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(cx + tileSize * 0.025f, rightLegTop),
        size = Size(legW, legH),
        cornerRadius = CornerRadius(tileSize * 0.05f, tileSize * 0.05f),
        style = Stroke(width = ink),
    )

    // Tapered anime coat/jacket torso (less boxy than a plain rounded rect!)
    val coatTop = cy - tileSize * 0.18f + bob + breathe + bodySway
    val coatPath = Path().apply {
        moveTo(cx - tileSize * 0.19f, coatTop)
        lineTo(cx + tileSize * 0.19f, coatTop)
        quadraticTo(cx + tileSize * 0.27f, coatTop + tileSize * 0.18f, cx + tileSize * 0.23f, coatTop + tileSize * 0.34f)
        quadraticTo(cx, coatTop + tileSize * 0.37f, cx - tileSize * 0.23f, coatTop + tileSize * 0.34f)
        quadraticTo(cx - tileSize * 0.27f, coatTop + tileSize * 0.18f, cx - tileSize * 0.19f, coatTop)
        close()
    }
    drawPath(
        coatPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF566882), Color(0xFF394657), Color(0xFF28303E)),
            startX = cx - tileSize * 0.26f,
            endX = cx + tileSize * 0.26f,
        ),
    )
    drawPath(coatPath, color = InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))

    // Collar trim & warm brass buttons
    if (dir != Direction.UP) {
        drawCircle(LanternAmber, radius = tileSize * 0.022f, center = Offset(cx, coatTop + tileSize * 0.16f))
        drawCircle(LanternAmber, radius = tileSize * 0.022f, center = Offset(cx, coatTop + tileSize * 0.25f))
    }

    // Wrapped cozy cream scarf with soft shadow crease
    val scarfRectTop = cy - tileSize * 0.20f + bob + breathe
    drawOval(
        color = Color(0xFFEDE0CE),
        topLeft = Offset(cx - tileSize * 0.22f, scarfRectTop),
        size = Size(tileSize * 0.44f, tileSize * 0.14f),
    )
    drawOval(
        color = InkOutline,
        topLeft = Offset(cx - tileSize * 0.22f, scarfRectTop),
        size = Size(tileSize * 0.44f, tileSize * 0.14f),
        style = Stroke(width = ink),
    )
    drawArc(
        color = Color(0xFFB5A391),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - tileSize * 0.16f, scarfRectTop + tileSize * 0.03f),
        size = Size(tileSize * 0.32f, tileSize * 0.08f),
        style = Stroke(width = ink * 0.75f, cap = StrokeCap.Round),
    )

    // Anime head with soft cel shadow under chin/hair
    val headCy = cy - tileSize * 0.34f + bob + breathe + bodySway * 0.65f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF6D9C3), Color(0xFFE3BBA0)),
            center = Offset(cx - tileSize * 0.06f, headCy - tileSize * 0.05f),
            radius = (tileSize * 0.26f).coerceAtLeast(8f),
        ),
        radius = tileSize * 0.215f,
        center = Offset(cx, headCy),
    )
    drawCircle(
        color = InkOutline,
        radius = tileSize * 0.215f,
        center = Offset(cx, headCy),
        style = Stroke(width = ink),
    )

    // Expressive amber anime eyes + catchlights
    if (dir != Direction.UP) {
        val exOff = when (dir) {
            Direction.LEFT -> -tileSize * 0.065f
            Direction.RIGHT -> tileSize * 0.065f
            else -> 0f
        }
        val eyeY = headCy + tileSize * 0.03f
        for (sign in listOf(-1f, 1f)) {
            val ex = cx + sign * tileSize * 0.075f + exOff
            drawOval(Color(0xFF1A121C), Offset(ex - tileSize * 0.036f, eyeY - tileSize * 0.048f), Size(tileSize * 0.072f, tileSize * 0.092f))
            drawCircle(LanternAmber, tileSize * 0.024f, Offset(ex, eyeY + tileSize * 0.015f))
            drawCircle(Color.White.copy(alpha = 0.96f), tileSize * 0.017f, Offset(ex - tileSize * 0.012f, eyeY - tileSize * 0.020f))
        }
    }

    // Layered windswept anime hair silhouette with cel-shaded indigo sheen
    val hairColor = Color(0xFF1D1827)
    val hairPath = Path().apply {
        if (dir == Direction.UP) {
            addOval(androidx.compose.ui.geometry.Rect(cx - tileSize * 0.24f, headCy - tileSize * 0.24f, cx + tileSize * 0.24f, headCy + tileSize * 0.19f))
        } else {
            moveTo(cx - tileSize * 0.24f, headCy + tileSize * 0.02f)
            quadraticTo(cx - tileSize * 0.28f, headCy - tileSize * 0.24f, cx, headCy - tileSize * 0.27f)
            quadraticTo(cx + tileSize * 0.28f, headCy - tileSize * 0.24f, cx + tileSize * 0.24f, headCy + tileSize * 0.02f)
            lineTo(cx + tileSize * 0.16f, headCy - tileSize * 0.02f)
            lineTo(cx + tileSize * 0.10f, headCy - tileSize * 0.11f)
            lineTo(cx + tileSize * 0.02f, headCy + tileSize * 0.01f)
            lineTo(cx - tileSize * 0.04f, headCy - tileSize * 0.11f)
            lineTo(cx - tileSize * 0.12f, headCy + tileSize * 0.01f)
            lineTo(cx - tileSize * 0.18f, headCy - tileSize * 0.07f)
            close()
        }
    }
    drawPath(hairPath, color = hairColor)
    drawPath(hairPath, color = InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))

    // Curved anime halo sheen across top hair
    drawArc(
        color = Color(0xFF8E99C7).copy(alpha = 0.48f),
        startAngle = 205f,
        sweepAngle = 100f,
        useCenter = false,
        topLeft = Offset(cx - tileSize * 0.17f, headCy - tileSize * 0.20f),
        size = Size(tileSize * 0.34f, tileSize * 0.20f),
        style = Stroke(width = ink * 1.1f, cap = StrokeCap.Round),
    )

    // Swinging antique brass cage lantern with glowing teardrop flame
    val lx = cx + when (dir) {
        Direction.LEFT -> -tileSize * 0.30f
        Direction.RIGHT -> tileSize * 0.30f
        else -> tileSize * 0.28f
    }
    val ly = cy + tileSize * 0.01f + bob + sin(time * 4.0f) * tileSize * 0.025f
    val haloRad = (tileSize * 0.34f).coerceAtLeast(8f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(LanternGlow.copy(alpha = if (lanternBright) 0.62f else 0.22f), Color.Transparent),
            center = Offset(lx, ly),
            radius = haloRad,
        ),
        radius = haloRad,
        center = Offset(lx, ly),
    )
    // Handle ring
    drawArc(
        color = Color(0xFF8A673B),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(lx - tileSize * 0.055f, ly - tileSize * 0.145f),
        size = Size(tileSize * 0.11f, tileSize * 0.10f),
        style = Stroke(width = ink * 0.9f),
    )
    // Glass body
    drawRoundRect(
        color = if (lanternBright) LanternGlow.copy(alpha = 0.92f) else LanternAmber.copy(alpha = 0.48f),
        topLeft = Offset(lx - tileSize * 0.072f, ly - tileSize * 0.08f),
        size = Size(tileSize * 0.144f, tileSize * 0.17f),
        cornerRadius = CornerRadius(tileSize * 0.045f, tileSize * 0.045f),
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(lx - tileSize * 0.072f, ly - tileSize * 0.08f),
        size = Size(tileSize * 0.144f, tileSize * 0.17f),
        cornerRadius = CornerRadius(tileSize * 0.045f, tileSize * 0.045f),
        style = Stroke(width = ink * 0.9f),
    )
    // Teardrop flame core
    val flame = Path().apply {
        moveTo(lx, ly - tileSize * 0.055f)
        quadraticTo(lx + tileSize * 0.042f, ly + tileSize * 0.02f, lx, ly + tileSize * 0.055f)
        quadraticTo(lx - tileSize * 0.042f, ly + tileSize * 0.02f, lx, ly - tileSize * 0.055f)
        close()
    }
    drawPath(flame, color = Color.White.copy(alpha = if (lanternBright) 0.95f else 0.45f))
}

internal fun DrawScope.drawSariSprite(
    cx: Float,
    cy: Float,
    s: Float,
    time: Float,
) {
    val ink = (s * 0.025f).coerceIn(1.3f, 2.6f)
    val floatOff = sin(time * 2.1f) * s * 0.035f
    val y = cy + floatOff
    val hairSway = sin(time * 2.6f) * s * 0.04f

    // Warm rose ethereal halo
    val haloRad = (s * 0.85f).coerceAtLeast(12f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(WhisperRose.copy(alpha = 0.34f), Color.Transparent),
            center = Offset(cx, y - s * 0.04f),
            radius = haloRad,
        ),
        radius = haloRad,
        center = Offset(cx, y - s * 0.04f),
    )
    // Ground contact shadow
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x990A040C), Color.Transparent),
            center = Offset(cx, cy + s * 0.25f),
            radius = (s * 0.30f).coerceAtLeast(8f),
        ),
        topLeft = Offset(cx - s * 0.28f, cy + s * 0.14f),
        size = Size(s * 0.56f, s * 0.22f),
    )

    // Flowing curved back hair silhouette
    val backHair = Path().apply {
        moveTo(cx - s * 0.21f, y - s * 0.30f)
        quadraticTo(cx - s * 0.32f + hairSway, y + s * 0.04f, cx - s * 0.20f + hairSway * 1.4f, y + s * 0.26f)
        quadraticTo(cx, y + s * 0.32f, cx + s * 0.20f + hairSway * 1.4f, y + s * 0.26f)
        quadraticTo(cx + s * 0.32f + hairSway, y + s * 0.04f, cx + s * 0.21f, y - s * 0.30f)
        close()
    }
    drawPath(backHair, color = Color(0xFF1A1222))
    drawPath(backHair, color = InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))

    // Draped dusty-rose cardigan & pleated skirt
    val dress = Path().apply {
        moveTo(cx - s * 0.16f, y - s * 0.05f)
        lineTo(cx + s * 0.16f, y - s * 0.05f)
        quadraticTo(cx + s * 0.28f, y + s * 0.18f, cx + s * 0.22f, y + s * 0.29f)
        quadraticTo(cx, y + s * 0.34f, cx - s * 0.22f, y + s * 0.29f)
        quadraticTo(cx - s * 0.28f, y + s * 0.18f, cx - s * 0.16f, y - s * 0.05f)
        close()
    }
    drawPath(
        dress,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF8C5A6D), Color(0xFF5D3A49)),
            startY = y - s * 0.05f,
            endY = y + s * 0.32f,
        ),
    )
    drawPath(dress, color = InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))

    // Cream blouse collar V
    val collar = Path().apply {
        moveTo(cx - s * 0.08f, y - s * 0.05f)
        lineTo(cx, y + s * 0.07f)
        lineTo(cx + s * 0.08f, y - s * 0.05f)
        close()
    }
    drawPath(collar, color = Color(0xFFF6E7DF))

    // Anime face
    val headCy = y - s * 0.20f
    drawCircle(color = Color(0xFFF4D6C3), radius = s * 0.185f, center = Offset(cx, headCy))
    drawCircle(color = InkOutline, radius = s * 0.185f, center = Offset(cx, headCy), style = Stroke(width = ink))

    // Glistening dark anime eyes
    for (sign in listOf(-1f, 1f)) {
        val ex = cx + sign * s * 0.068f
        drawOval(Color(0xFF281722), Offset(ex - s * 0.032f, headCy - s * 0.02f), Size(s * 0.064f, s * 0.088f))
        drawCircle(Color.White.copy(alpha = 0.94f), s * 0.017f, Offset(ex - s * 0.012f, headCy + s * 0.002f))
    }

    // Soft rose-highlighted bangs
    val bangs = Path().apply {
        moveTo(cx - s * 0.20f, headCy - s * 0.02f)
        quadraticTo(cx - s * 0.22f, headCy - s * 0.24f, cx, headCy - s * 0.24f)
        quadraticTo(cx + s * 0.22f, headCy - s * 0.24f, cx + s * 0.20f, headCy - s * 0.02f)
        quadraticTo(cx + s * 0.08f, headCy - s * 0.09f, cx, headCy - s * 0.01f)
        quadraticTo(cx - s * 0.08f, headCy - s * 0.09f, cx - s * 0.20f, headCy - s * 0.02f)
        close()
    }
    drawPath(bangs, color = Color(0xFF1F1627))
    drawArc(
        color = WhisperRose.copy(alpha = 0.42f),
        startAngle = 210f,
        sweepAngle = 100f,
        useCenter = false,
        topLeft = Offset(cx - s * 0.14f, headCy - s * 0.18f),
        size = Size(s * 0.28f, s * 0.16f),
        style = Stroke(width = ink, cap = StrokeCap.Round),
    )

    // Iconic crimson red hair ribbon bow
    val rx = cx + s * 0.16f + hairSway * 0.5f
    val ry = headCy - s * 0.14f
    val bowLeft = Path().apply {
        moveTo(rx, ry)
        quadraticTo(rx - s * 0.11f, ry - s * 0.09f, rx - s * 0.12f, ry + s * 0.02f)
        close()
    }
    val bowRight = Path().apply {
        moveTo(rx, ry)
        quadraticTo(rx + s * 0.11f, ry - s * 0.08f, rx + s * 0.11f, ry + s * 0.03f)
        close()
    }
    drawPath(bowLeft, BloodCrimson)
    drawPath(bowRight, BloodCrimson)
    drawPath(bowLeft, InkOutline, style = Stroke(width = ink * 0.8f))
    drawPath(bowRight, InkOutline, style = Stroke(width = ink * 0.8f))
    drawCircle(Color(0xFFFF8F9C), s * 0.028f, Offset(rx, ry))
}

internal fun DrawScope.drawShadowEntity(
    cx: Float,
    cy: Float,
    tileSize: Float,
    alpha: Float,
    glitchPhase: Float,
    chasing: Boolean,
) {
    val jitterX = sin(glitchPhase * 4.5f) * (if (chasing) 6.5f else 2.2f)
    val floatY = sin(glitchPhase * 1.4f) * tileSize * 0.10f
    val sx = cx + jitterX
    val sy = cy + floatY
    val ink = (tileSize * 0.025f).coerceIn(1.2f, 2.4f)

    // Crimson eerie mist aura
    val auraRad = (tileSize * 1.15f).coerceAtLeast(14f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                BloodCrimson.copy(alpha = alpha * (if (chasing) 0.42f else 0.20f)),
                Color.Transparent,
            ),
            center = Offset(sx, sy - tileSize * 0.22f),
            radius = auraRad,
        ),
        radius = auraRad,
        center = Offset(sx, sy - tileSize * 0.22f),
    )

    // Curved waving ink-black hair tendrils
    for (i in -2..2) {
        val wave = sin(glitchPhase * 2.1f + i * 0.85f) * tileSize * 0.09f
        val tendril = Path().apply {
            moveTo(sx + i * tileSize * 0.075f, sy - tileSize * 0.42f)
            quadraticTo(
                sx + i * tileSize * 0.18f + wave,
                sy - tileSize * 0.04f,
                sx + i * tileSize * 0.12f + wave * 1.3f,
                sy + tileSize * 0.34f,
            )
            quadraticTo(
                sx + i * tileSize * 0.04f + wave * 0.4f,
                sy + tileSize * 0.02f,
                sx + i * tileSize * 0.03f,
                sy - tileSize * 0.38f,
            )
            close()
        }
        drawPath(tendril, color = Color(0xFF0A0610).copy(alpha = alpha * 0.88f))
    }

    // Flowing tattered indigo coat silhouette
    val cloak = Path().apply {
        moveTo(sx, sy - tileSize * 0.56f)
        quadraticTo(sx + tileSize * 0.28f, sy - tileSize * 0.26f, sx + tileSize * 0.32f, sy + tileSize * 0.34f)
        quadraticTo(sx + tileSize * 0.14f, sy + tileSize * 0.22f, sx, sy + tileSize * 0.46f)
        quadraticTo(sx - tileSize * 0.14f, sy + tileSize * 0.22f, sx - tileSize * 0.32f, sy + tileSize * 0.36f)
        quadraticTo(sx - tileSize * 0.28f, sy - tileSize * 0.26f, sx, sy - tileSize * 0.56f)
        close()
    }
    drawPath(cloak, color = Color(0xFF151024).copy(alpha = alpha * 0.94f))
    drawPath(cloak, color = InkOutline.copy(alpha = alpha), style = Stroke(width = ink))

    // Pale cracked-porcelain face mask
    drawOval(
        color = Color(0xFFDCD2E0).copy(alpha = alpha * 0.78f),
        topLeft = Offset(sx - tileSize * 0.14f, sy - tileSize * 0.53f),
        size = Size(tileSize * 0.28f, tileSize * 0.32f),
    )
    drawLine(
        color = Color(0xFF1B0C1C).copy(alpha = alpha),
        start = Offset(sx - tileSize * 0.06f, sy - tileSize * 0.50f),
        end = Offset(sx + tileSize * 0.05f, sy - tileSize * 0.26f),
        strokeWidth = ink * 0.85f,
    )

    // Orbiting fractured mirror shards
    for (k in 0..2) {
        val ang = glitchPhase * 0.75f + k * 2.1f
        val mx = sx + cos(ang) * tileSize * 0.48f
        val my = sy - tileSize * 0.18f + sin(ang) * tileSize * 0.22f
        val shard = Path().apply {
            moveTo(mx, my - tileSize * 0.08f)
            lineTo(mx + tileSize * 0.055f, my)
            lineTo(mx, my + tileSize * 0.08f)
            lineTo(mx - tileSize * 0.045f, my + tileSize * 0.01f)
            close()
        }
        drawPath(shard, color = Color(0xFFC2DCFF).copy(alpha = alpha * 0.68f))
    }

    // Piercing glowing anime eyes
    val eyeColor = if (chasing) BloodCrimson else JasmineCream
    for (sign in listOf(-1f, 1f)) {
        val ex = sx + sign * tileSize * 0.062f
        drawOval(
            color = eyeColor.copy(alpha = alpha),
            topLeft = Offset(ex - tileSize * 0.032f, sy - tileSize * 0.41f),
            size = Size(tileSize * 0.064f, tileSize * 0.082f),
        )
    }
}

internal fun DrawScope.drawDarmoSprite(
    cx: Float,
    cy: Float,
    s: Float,
    time: Float,
) {
    val ink = (s * 0.025f).coerceIn(1.3f, 2.6f)
    val breathe = sin(time * 1.9f) * s * 0.015f
    val y = cy + breathe

    // Subtle warm lantern glow beside Pak Darmo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(LanternAmber.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(cx, y - s * 0.02f),
            radius = (s * 0.72f).coerceAtLeast(10f),
        ),
        radius = (s * 0.72f).coerceAtLeast(10f),
        center = Offset(cx, y - s * 0.02f),
    )
    drawOval(
        color = Color(0x990A040C),
        topLeft = Offset(cx - s * 0.28f, cy + s * 0.16f),
        size = Size(s * 0.56f, s * 0.22f),
    )
    // Brown watchman vest over cream shirt
    val vest = Path().apply {
        moveTo(cx - s * 0.18f, y - s * 0.06f)
        lineTo(cx + s * 0.18f, y - s * 0.06f)
        quadraticTo(cx + s * 0.27f, y + s * 0.16f, cx + s * 0.23f, y + s * 0.30f)
        quadraticTo(cx, y + s * 0.34f, cx - s * 0.23f, y + s * 0.30f)
        quadraticTo(cx - s * 0.27f, y + s * 0.16f, cx - s * 0.18f, y - s * 0.06f)
        close()
    }
    drawPath(vest, Color(0xFF6B4A31))
    drawPath(vest, InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))
    drawRect(Color(0xFFE7DAC7), Offset(cx - s * 0.07f, y - s * 0.04f), Size(s * 0.14f, s * 0.28f))

    // Face with warm skin & gentle dark eyes
    val headCy = y - s * 0.22f
    drawCircle(Color(0xFFDAB090), s * 0.19f, Offset(cx, headCy))
    drawCircle(InkOutline, s * 0.19f, Offset(cx, headCy), style = Stroke(width = ink))
    for (sign in listOf(-1f, 1f)) {
        val ex = cx + sign * s * 0.07f
        drawCircle(InkOutline, s * 0.025f, Offset(ex, headCy + s * 0.02f))
    }
    // Silver mustache
    drawArc(
        color = Color(0xFFD9D4CF),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - s * 0.08f, headCy + s * 0.06f),
        size = Size(s * 0.16f, s * 0.07f),
        style = Stroke(width = ink * 1.15f, cap = StrokeCap.Round),
    )
    // Iconic dark velvet peci cap
    drawRoundRect(
        color = Color(0xFF1F1C26),
        topLeft = Offset(cx - s * 0.19f, headCy - s * 0.26f),
        size = Size(s * 0.38f, s * 0.20f),
        cornerRadius = CornerRadius(s * 0.06f, s * 0.06f),
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(cx - s * 0.19f, headCy - s * 0.26f),
        size = Size(s * 0.38f, s * 0.20f),
        cornerRadius = CornerRadius(s * 0.06f, s * 0.06f),
        style = Stroke(width = ink),
    )
    // Tiny antique lantern in left hand
    drawCircle(LanternGlow.copy(alpha = 0.9f), s * 0.075f, Offset(cx + s * 0.28f, y + s * 0.10f))
    drawCircle(InkOutline, s * 0.075f, Offset(cx + s * 0.28f, y + s * 0.10f), style = Stroke(width = ink * 0.7f))
}

internal fun DrawScope.drawNayaSprite(
    cx: Float,
    cy: Float,
    s: Float,
    time: Float,
) {
    val ink = (s * 0.025f).coerceIn(1.3f, 2.6f)
    val breathe = sin(time * 2.5f + 1.2f) * s * 0.015f
    val y = cy + breathe

    // Soft mint-cyan journal aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF7FD9B8).copy(alpha = 0.26f), Color.Transparent),
            center = Offset(cx, y - s * 0.02f),
            radius = (s * 0.72f).coerceAtLeast(10f),
        ),
        radius = (s * 0.72f).coerceAtLeast(10f),
        center = Offset(cx, y - s * 0.02f),
    )
    drawOval(
        color = Color(0x990A040C),
        topLeft = Offset(cx - s * 0.27f, cy + s * 0.16f),
        size = Size(s * 0.54f, s * 0.22f),
    )
    // Emerald cardigan
    val cardigan = Path().apply {
        moveTo(cx - s * 0.17f, y - s * 0.05f)
        lineTo(cx + s * 0.17f, y - s * 0.05f)
        quadraticTo(cx + s * 0.26f, y + s * 0.18f, cx + s * 0.21f, y + s * 0.30f)
        quadraticTo(cx, y + s * 0.33f, cx - s * 0.21f, y + s * 0.30f)
        quadraticTo(cx - s * 0.26f, y + s * 0.18f, cx - s * 0.17f, y - s * 0.05f)
        close()
    }
    drawPath(cardigan, Color(0xFF2E6B5D))
    drawPath(cardigan, InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))
    drawRect(JasmineCream.copy(alpha = 0.9f), Offset(cx - s * 0.06f, y - s * 0.04f), Size(s * 0.12f, s * 0.24f))

    // Bob hair silhouette behind face
    val headCy = y - s * 0.21f
    drawRoundRect(
        color = Color(0xFF2C1E26),
        topLeft = Offset(cx - s * 0.23f, headCy - s * 0.20f),
        size = Size(s * 0.46f, s * 0.39f),
        cornerRadius = CornerRadius(s * 0.14f, s * 0.14f),
    )
    // Face
    drawCircle(Color(0xFFF5D8C4), s * 0.18f, Offset(cx, headCy))
    drawCircle(InkOutline, s * 0.18f, Offset(cx, headCy), style = Stroke(width = ink))
    // Round glasses + glint
    for (sign in listOf(-1f, 1f)) {
        val ex = cx + sign * s * 0.07f
        drawCircle(Color(0xFF243B3A), s * 0.025f, Offset(ex, headCy + s * 0.01f))
        drawCircle(LanternGlow, s * 0.052f, Offset(ex, headCy + s * 0.01f), style = Stroke(width = ink * 0.72f))
    }
    // Bob bangs
    val bangs = Path().apply {
        moveTo(cx - s * 0.21f, headCy - s * 0.02f)
        quadraticTo(cx - s * 0.20f, headCy - s * 0.23f, cx, headCy - s * 0.23f)
        quadraticTo(cx + s * 0.20f, headCy - s * 0.23f, cx + s * 0.21f, headCy - s * 0.02f)
        quadraticTo(cx, headCy - s * 0.12f, cx - s * 0.21f, headCy - s * 0.02f)
        close()
    }
    drawPath(bangs, Color(0xFF2C1E26))
    // Leather notebook in right hand
    drawRoundRect(
        color = Color(0xFF6B4229),
        topLeft = Offset(cx - s * 0.30f, y + s * 0.04f),
        size = Size(s * 0.14f, s * 0.19f),
        cornerRadius = CornerRadius(3f, 3f),
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(cx - s * 0.30f, y + s * 0.04f),
        size = Size(s * 0.14f, s * 0.19f),
        cornerRadius = CornerRadius(3f, 3f),
        style = Stroke(width = ink * 0.7f),
    )
}

internal fun DrawScope.drawRatnaSprite(
    cx: Float,
    cy: Float,
    s: Float,
    time: Float,
) {
    val ink = (s * 0.025f).coerceIn(1.3f, 2.6f)
    val breathe = sin(time * 1.8f + 2.4f) * s * 0.015f
    val y = cy + breathe

    // Soft lavender spiritual aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFD0A8E8).copy(alpha = 0.30f), Color.Transparent),
            center = Offset(cx, y - s * 0.04f),
            radius = (s * 0.80f).coerceAtLeast(10f),
        ),
        radius = (s * 0.80f).coerceAtLeast(10f),
        center = Offset(cx, y - s * 0.04f),
    )
    drawOval(
        color = Color(0x990A040C),
        topLeft = Offset(cx - s * 0.28f, cy + s * 0.16f),
        size = Size(s * 0.56f, s * 0.22f),
    )
    // Graceful muted plum kebaya & shawl
    val kebaya = Path().apply {
        moveTo(cx - s * 0.16f, y - s * 0.05f)
        lineTo(cx + s * 0.16f, y - s * 0.05f)
        quadraticTo(cx + s * 0.29f, y + s * 0.18f, cx + s * 0.24f, y + s * 0.32f)
        quadraticTo(cx, y + s * 0.36f, cx - s * 0.24f, y + s * 0.32f)
        quadraticTo(cx - s * 0.29f, y + s * 0.18f, cx - s * 0.16f, y - s * 0.05f)
        close()
    }
    drawPath(kebaya, Color(0xFF5A3D61))
    drawPath(kebaya, InkOutline, style = Stroke(width = ink, join = StrokeJoin.Round))
    // Embroidered cream shawl line
    drawLine(JasmineCream.copy(alpha = 0.72f), Offset(cx - s * 0.13f, y - s * 0.02f), Offset(cx + s * 0.12f, y + s * 0.26f), ink * 1.4f)

    // Bun hairstyle with white jasmine blossom
    val headCy = y - s * 0.21f
    drawCircle(Color(0xFF2B2230), s * 0.11f, Offset(cx, headCy - s * 0.21f))
    drawCircle(Color(0xFFF3ECE4), s * 0.048f, Offset(cx + s * 0.09f, headCy - s * 0.18f))
    drawCircle(Color(0xFFEED0BF), s * 0.18f, Offset(cx, headCy))
    drawCircle(InkOutline, s * 0.18f, Offset(cx, headCy), style = Stroke(width = ink))
    // Calm dark eyes
    for (sign in listOf(-1f, 1f)) {
        val ex = cx + sign * s * 0.068f
        drawOval(Color(0xFF291A2E), Offset(ex - s * 0.028f, headCy - s * 0.01f), Size(s * 0.056f, s * 0.066f))
    }
    // Silver-streaked dark bangs
    val hair = Path().apply {
        moveTo(cx - s * 0.19f, headCy - s * 0.03f)
        quadraticTo(cx - s * 0.20f, headCy - s * 0.23f, cx, headCy - s * 0.23f)
        quadraticTo(cx + s * 0.20f, headCy - s * 0.23f, cx + s * 0.19f, headCy - s * 0.03f)
        quadraticTo(cx, headCy - s * 0.11f, cx - s * 0.19f, headCy - s * 0.03f)
        close()
    }
    drawPath(hair, Color(0xFF2D2533))
    drawArc(
        color = Color(0xFFD6CEDC).copy(alpha = 0.65f),
        startAngle = 215f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(cx - s * 0.13f, headCy - s * 0.18f),
        size = Size(s * 0.26f, s * 0.15f),
        style = Stroke(width = ink, cap = StrokeCap.Round),
    )
}

