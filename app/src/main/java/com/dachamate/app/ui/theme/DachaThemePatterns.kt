package com.dachamate.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws each theme's distinctive geometric, botanical, architectural, cosmic,
 * or camouflage motif using pure lightweight native Compose vector primitives.
 * Zero large bitmaps, zero allocation spikes, safe for 60fps phone & tablet rendering.
 */
fun DrawScope.drawDachaThemePattern(
    pattern: DachaThemePattern,
    primaryAccent: Color,
    secondaryAccent: Color,
    intensity: Float = 1f,
) {
    val a = intensity.coerceIn(0f, 1.5f)
    when (pattern) {
        DachaThemePattern.METRO_ARCHES -> drawMetroArches(primaryAccent, secondaryAccent, a)
        DachaThemePattern.AURORA_RIBBONS -> drawAuroraRibbons(primaryAccent, secondaryAccent, a)
        DachaThemePattern.TWILIGHT_HORIZON -> drawTwilightHorizon(primaryAccent, secondaryAccent, a)
        DachaThemePattern.BIRCH_BARK -> drawBirchBark(primaryAccent, secondaryAccent, a)
        DachaThemePattern.PINE_NEEDLES -> drawPineRidges(primaryAccent, secondaryAccent, a)
        DachaThemePattern.RIVER_WAVES -> drawRiverWaves(primaryAccent, secondaryAccent, a)
        DachaThemePattern.AUTUMN_LEAVES -> drawAutumnLeaves(primaryAccent, secondaryAccent, a)
        DachaThemePattern.AMBER_DUNES -> drawAmberDunes(primaryAccent, secondaryAccent, a)
        DachaThemePattern.FROST_CRYSTALS -> drawFrostCrystals(primaryAccent, secondaryAccent, a)
        DachaThemePattern.KHOKHLOMA_MOTIF -> drawKhokhlomaMotif(primaryAccent, secondaryAccent, a)
        DachaThemePattern.GARDEN_TRELLIS -> drawGardenTrellis(primaryAccent, secondaryAccent, a)
        DachaThemePattern.MEADOW_PETALS -> drawMeadowPetals(primaryAccent, secondaryAccent, a)
        DachaThemePattern.FOREST_CAMO -> drawForestCamo(primaryAccent, secondaryAccent, a)
        DachaThemePattern.DIGITAL_ARCTIC_CAMO -> drawDigitalArcticCamo(primaryAccent, secondaryAccent, a)
        DachaThemePattern.FERN_FRONDS -> drawFernFronds(primaryAccent, secondaryAccent, a)
        DachaThemePattern.SAKURA_BLOSSOMS -> drawSakuraBlossoms(primaryAccent, secondaryAccent, a)
        DachaThemePattern.GRANITE_RIPPLES -> drawGraniteRipples(primaryAccent, secondaryAccent, a)
        DachaThemePattern.MOUNTAIN_PEAKS -> drawMountainPeaks(primaryAccent, secondaryAccent, a)
        DachaThemePattern.WOODEN_CARVING -> drawWoodenCarving(primaryAccent, secondaryAccent, a)
        DachaThemePattern.COSMIC_ICE -> drawCosmicIce(primaryAccent, secondaryAccent, a)
    }
}

/**
 * Lightweight full-screen ambient accent layer that sits *behind* the Scaffold content.
 * Opacity is kept whisper-subtle so text and cards always maintain high contrast.
 */
@Composable
fun DachaThemeAmbientBackdrop(
    themeOption: DachaMateThemeOption,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = themeOption.paletteFor(isDark)
    val accent = Color(palette.patternAccentArgb)
    val secondary = Color(palette.patternSecondaryArgb)
    val bg = Color(palette.backgroundArgb)
    val motifIntensity = if (isDark) 0.24f else 0.16f

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    bg,
                    Color(palette.softAccentSurfaceArgb).copy(alpha = if (isDark) 0.40f else 0.32f),
                    bg,
                ),
            ),
        )
        drawDachaThemePattern(
            pattern = themeOption.pattern,
            primaryAccent = accent,
            secondaryAccent = secondary,
            intensity = motifIntensity,
        )
    }
}

private fun DrawScope.drawMetroArches(p: Color, s: Color, a: Float) {
    val strokeW = size.minDimension * 0.012f
    for (i in 0..3) {
        val radius = size.width * (0.28f + i * 0.14f)
        drawArc(
            color = p.copy(alpha = (0.20f - i * 0.03f).coerceAtLeast(0.05f) * a),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.92f - radius, size.height * 0.65f - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokeW * 1.4f),
        )
    }
    // Brass horizontal station guide lines
    drawLine(
        color = s.copy(alpha = 0.26f * a),
        start = Offset(0f, size.height * 0.82f),
        end = Offset(size.width * 0.55f, size.height * 0.82f),
        strokeWidth = strokeW,
    )
    drawCircle(
        color = s.copy(alpha = 0.28f * a),
        radius = strokeW * 2.2f,
        center = Offset(size.width * 0.55f, size.height * 0.82f),
    )
}

private fun DrawScope.drawAuroraRibbons(p: Color, s: Color, a: Float) {
    val path1 = Path().apply {
        moveTo(-size.width * 0.05f, size.height * 0.28f)
        cubicTo(
            size.width * 0.28f, size.height * 0.06f,
            size.width * 0.62f, size.height * 0.44f,
            size.width * 1.08f, size.height * 0.16f,
        )
    }
    val path2 = Path().apply {
        moveTo(-size.width * 0.05f, size.height * 0.42f)
        cubicTo(
            size.width * 0.35f, size.height * 0.18f,
            size.width * 0.72f, size.height * 0.58f,
            size.width * 1.08f, size.height * 0.28f,
        )
    }
    drawPath(
        path = path1,
        brush = Brush.horizontalGradient(listOf(p.copy(alpha = 0.28f * a), s.copy(alpha = 0.22f * a))),
        style = Stroke(width = size.minDimension * 0.14f, cap = StrokeCap.Round),
    )
    drawPath(
        path = path2,
        brush = Brush.horizontalGradient(listOf(s.copy(alpha = 0.18f * a), p.copy(alpha = 0.22f * a))),
        style = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawTwilightHorizon(p: Color, s: Color, a: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(s.copy(alpha = 0.30f * a), Color.Transparent),
            center = Offset(size.width * 0.82f, size.height * 0.22f),
            radius = size.maxDimension * 0.48f,
        ),
        radius = size.maxDimension * 0.48f,
        center = Offset(size.width * 0.82f, size.height * 0.22f),
    )
    for (i in 0..2) {
        val y = size.height * (0.68f + i * 0.09f)
        drawLine(
            color = p.copy(alpha = (0.20f - i * 0.04f) * a),
            start = Offset(0f, y),
            end = Offset(size.width, y - size.height * 0.03f),
            strokeWidth = size.minDimension * 0.012f,
        )
    }
    val stars = listOf(0.18f to 0.16f, 0.34f to 0.24f, 0.56f to 0.12f, 0.72f to 0.30f, 0.88f to 0.18f)
    stars.forEach { (fx, fy) ->
        drawCircle(
            color = s.copy(alpha = 0.35f * a),
            radius = size.minDimension * 0.011f,
            center = Offset(size.width * fx, size.height * fy),
        )
    }
}

private fun DrawScope.drawBirchBark(p: Color, s: Color, a: Float) {
    val marks = listOf(
        Triple(0.08f, 0.18f, 0.14f),
        Triple(0.68f, 0.14f, 0.20f),
        Triple(0.24f, 0.34f, 0.12f),
        Triple(0.76f, 0.42f, 0.18f),
        Triple(0.12f, 0.58f, 0.16f),
        Triple(0.60f, 0.70f, 0.22f),
        Triple(0.30f, 0.84f, 0.14f),
        Triple(0.82f, 0.88f, 0.12f),
    )
    val h = (size.minDimension * 0.016f).coerceAtLeast(2f)
    marks.forEachIndexed { idx, (fx, fy, fw) ->
        drawRoundRect(
            color = (if (idx % 3 == 0) s else p).copy(alpha = 0.22f * a),
            topLeft = Offset(size.width * fx, size.height * fy),
            size = Size(size.width * fw, h),
            cornerRadius = CornerRadius(h, h),
        )
    }
    // Delicate vertical trunk edge tint
    drawRect(
        color = p.copy(alpha = 0.06f * a),
        topLeft = Offset(size.width * 0.88f, 0f),
        size = Size(size.width * 0.06f, size.height),
    )
}

private fun DrawScope.drawPineRidges(p: Color, s: Color, a: Float) {
    val trees = listOf(0.12f to 0.32f, 0.28f to 0.26f, 0.74f to 0.38f, 0.88f to 0.44f, 0.62f to 0.22f)
    trees.forEachIndexed { idx, (fx, fh) ->
        val cx = size.width * fx
        val baseY = size.height * 0.98f
        val halfW = size.width * (0.09f + (idx % 2) * 0.03f)
        val path = Path().apply {
            moveTo(cx, baseY - size.height * fh)
            lineTo(cx + halfW, baseY)
            lineTo(cx - halfW, baseY)
            close()
        }
        drawPath(
            path = path,
            color = (if (idx % 2 == 0) p else s).copy(alpha = (0.14f + idx * 0.02f) * a),
        )
    }
}

private fun DrawScope.drawRiverWaves(p: Color, s: Color, a: Float) {
    for (i in 0..3) {
        val baseY = size.height * (0.34f + i * 0.17f)
        val amp = size.height * 0.055f
        val path = Path().apply {
            moveTo(0f, baseY)
            cubicTo(
                size.width * 0.30f, baseY - amp,
                size.width * 0.66f, baseY + amp,
                size.width, baseY - amp * 0.4f,
            )
        }
        drawPath(
            path = path,
            color = (if (i % 2 == 0) p else s).copy(alpha = 0.22f * a),
            style = Stroke(width = size.minDimension * 0.022f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawAutumnLeaves(p: Color, s: Color, a: Float) {
    val leaves = listOf(
        Triple(0.18f, 0.24f, -28f),
        Triple(0.76f, 0.20f, 34f),
        Triple(0.86f, 0.58f, -18f),
        Triple(0.28f, 0.78f, 42f),
        Triple(0.58f, 0.84f, -36f),
    )
    val leafSize = size.minDimension * 0.13f
    leaves.forEachIndexed { idx, (fx, fy, angle) ->
        val cx = size.width * fx
        val cy = size.height * fy
        rotate(degrees = angle, pivot = Offset(cx, cy)) {
            val path = Path().apply {
                moveTo(cx, cy - leafSize * 0.6f)
                quadraticTo(cx + leafSize * 0.55f, cy, cx, cy + leafSize * 0.6f)
                quadraticTo(cx - leafSize * 0.55f, cy, cx, cy - leafSize * 0.6f)
                close()
            }
            drawPath(path, color = (if (idx % 2 == 0) p else s).copy(alpha = 0.22f * a))
        }
    }
}

private fun DrawScope.drawAmberDunes(p: Color, s: Color, a: Float) {
    val dune1 = Path().apply {
        moveTo(0f, size.height * 0.68f)
        quadraticTo(size.width * 0.35f, size.height * 0.48f, size.width, size.height * 0.72f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    val dune2 = Path().apply {
        moveTo(0f, size.height * 0.80f)
        quadraticTo(size.width * 0.62f, size.height * 0.60f, size.width, size.height * 0.86f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(dune1, color = s.copy(alpha = 0.14f * a))
    drawPath(dune2, color = p.copy(alpha = 0.18f * a))
    // Faceted amber sun
    drawCircle(
        color = p.copy(alpha = 0.24f * a),
        radius = size.minDimension * 0.12f,
        center = Offset(size.width * 0.80f, size.height * 0.26f),
    )
}

private fun DrawScope.drawFrostCrystals(p: Color, s: Color, a: Float) {
    val centers = listOf(
        Triple(0.84f, 0.24f, 0.18f),
        Triple(0.16f, 0.74f, 0.14f),
        Triple(0.62f, 0.82f, 0.11f),
    )
    val strokeW = (size.minDimension * 0.012f).coerceAtLeast(1.5f)
    centers.forEachIndexed { idx, (fx, fy, fr) ->
        val cx = size.width * fx
        val cy = size.height * fy
        val radius = size.minDimension * fr
        val color = (if (idx % 2 == 0) p else s).copy(alpha = 0.28f * a)
        for (arm in 0 until 6) {
            val rad = arm * PI / 3.0
            val ex = cx + (cos(rad) * radius).toFloat()
            val ey = cy + (sin(rad) * radius).toFloat()
            drawLine(color, Offset(cx, cy), Offset(ex, ey), strokeWidth = strokeW, cap = StrokeCap.Round)
            val mx = cx + (cos(rad) * radius * 0.62).toFloat()
            val my = cy + (sin(rad) * radius * 0.62).toFloat()
            for (dir in listOf(-1, 1)) {
                val br = rad + dir * PI / 5.0
                drawLine(
                    color,
                    Offset(mx, my),
                    Offset(mx + (cos(br) * radius * 0.30).toFloat(), my + (sin(br) * radius * 0.30).toFloat()),
                    strokeWidth = strokeW * 0.8f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun DrawScope.drawKhokhlomaMotif(p: Color, s: Color, a: Float) {
    val curl = Path().apply {
        moveTo(size.width * 0.96f, size.height * 0.08f)
        cubicTo(
            size.width * 0.68f, size.height * 0.06f,
            size.width * 0.72f, size.height * 0.42f,
            size.width * 0.90f, size.height * 0.46f,
        )
        cubicTo(
            size.width * 1.02f, size.height * 0.49f,
            size.width * 0.98f, size.height * 0.74f,
            size.width * 0.78f, size.height * 0.78f,
        )
    }
    drawPath(curl, color = p.copy(alpha = 0.28f * a), style = Stroke(width = size.minDimension * 0.02f, cap = StrokeCap.Round))
    val berries = listOf(0.84f to 0.20f, 0.78f to 0.26f, 0.86f to 0.28f, 0.80f to 0.68f, 0.86f to 0.74f)
    berries.forEach { (fx, fy) ->
        drawCircle(s.copy(alpha = 0.26f * a), radius = size.minDimension * 0.032f, center = Offset(size.width * fx, size.height * fy))
    }
}

private fun DrawScope.drawGardenTrellis(p: Color, s: Color, a: Float) {
    val step = size.minDimension * 0.24f
    val strokeW = (size.minDimension * 0.008f).coerceAtLeast(1f)
    val c = p.copy(alpha = 0.14f * a)
    var x = -size.height
    while (x < size.width + size.height) {
        drawLine(c, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = strokeW)
        drawLine(c, Offset(x + size.height, 0f), Offset(x, size.height), strokeWidth = strokeW)
        x += step
    }
    drawCircle(s.copy(alpha = 0.20f * a), radius = size.minDimension * 0.14f, center = Offset(size.width * 0.88f, size.height * 0.18f))
}

private fun DrawScope.drawMeadowPetals(p: Color, s: Color, a: Float) {
    val flowers = listOf(
        Triple(0.82f, 0.24f, 0.07f),
        Triple(0.18f, 0.76f, 0.06f),
        Triple(0.70f, 0.80f, 0.055f),
    )
    flowers.forEachIndexed { idx, (fx, fy, fr) ->
        val cx = size.width * fx
        val cy = size.height * fy
        val petalR = size.minDimension * fr
        val petalColor = (if (idx % 2 == 0) p else s).copy(alpha = 0.22f * a)
        for (i in 0 until 5) {
            val rad = i * 2.0 * PI / 5.0
            drawCircle(
                color = petalColor,
                radius = petalR * 0.56f,
                center = Offset(cx + (cos(rad) * petalR * 0.78).toFloat(), cy + (sin(rad) * petalR * 0.78).toFloat()),
            )
        }
        drawCircle(s.copy(alpha = 0.30f * a), radius = petalR * 0.34f, center = Offset(cx, cy))
    }
}

private fun DrawScope.drawForestCamo(p: Color, s: Color, a: Float) {
    val patches = listOf(
        Quad(0.06f, 0.10f, 0.34f, 0.26f),
        Quad(0.58f, 0.04f, 0.38f, 0.30f),
        Quad(0.70f, 0.44f, 0.34f, 0.28f),
        Quad(0.16f, 0.62f, 0.40f, 0.30f),
        Quad(0.52f, 0.74f, 0.36f, 0.24f),
    )
    patches.forEachIndexed { idx, q ->
        val path = Path().apply {
            val l = size.width * q.x
            val t = size.height * q.y
            val w = size.width * q.w
            val h = size.height * q.h
            moveTo(l + w * 0.15f, t + h * 0.25f)
            cubicTo(l + w * 0.45f, t - h * 0.10f, l + w * 0.92f, t + h * 0.08f, l + w * 0.95f, t + h * 0.45f)
            cubicTo(l + w, t + h * 0.85f, l + w * 0.60f, t + h * 1.05f, l + w * 0.30f, t + h * 0.88f)
            cubicTo(l - w * 0.05f, t + h * 0.72f, l - w * 0.02f, t + h * 0.45f, l + w * 0.15f, t + h * 0.25f)
            close()
        }
        drawPath(path, color = (if (idx % 2 == 0) p else s).copy(alpha = 0.20f * a))
    }
}

private fun DrawScope.drawDigitalArcticCamo(p: Color, s: Color, a: Float) {
    val cols = 10
    val rows = 6
    val cw = size.width / cols
    val ch = size.height / rows
    val blocks = listOf(
        0 to 0, 1 to 0, 1 to 1, 2 to 1,
        6 to 0, 7 to 0, 7 to 1, 8 to 1, 9 to 1,
        8 to 2, 7 to 2,
        0 to 4, 1 to 4, 1 to 5, 2 to 5,
        5 to 4, 6 to 4, 6 to 5, 7 to 5, 9 to 4,
    )
    blocks.forEachIndexed { idx, (c, r) ->
        drawRect(
            color = (if (idx % 3 == 0) s else p).copy(alpha = (if (idx % 2 == 0) 0.22f else 0.13f) * a),
            topLeft = Offset(c * cw, r * ch),
            size = Size(cw + 0.5f, ch + 0.5f),
        )
    }
}

private fun DrawScope.drawFernFronds(p: Color, s: Color, a: Float) {
    val strokeW = (size.minDimension * 0.012f).coerceAtLeast(1.5f)
    val start = Offset(size.width * 0.92f, size.height * 0.96f)
    val end = Offset(size.width * 0.68f, size.height * 0.14f)
    drawLine(p.copy(alpha = 0.22f * a), start, end, strokeWidth = strokeW, cap = StrokeCap.Round)
    for (i in 1..6) {
        val t = i / 7f
        val mx = start.x + (end.x - start.x) * t
        val my = start.y + (end.y - start.y) * t
        val spread = size.width * (0.14f * (1f - t * 0.45f))
        drawLine(s.copy(alpha = 0.20f * a), Offset(mx, my), Offset(mx - spread, my - spread * 0.35f), strokeWidth = strokeW * 0.9f, cap = StrokeCap.Round)
        drawLine(p.copy(alpha = 0.20f * a), Offset(mx, my), Offset(mx + spread * 0.7f, my - spread * 0.45f), strokeWidth = strokeW * 0.9f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawSakuraBlossoms(p: Color, s: Color, a: Float) {
    val branch = Path().apply {
        moveTo(size.width * 1.02f, size.height * 0.16f)
        quadraticTo(size.width * 0.76f, size.height * 0.28f, size.width * 0.56f, size.height * 0.12f)
    }
    drawPath(branch, color = s.copy(alpha = 0.20f * a), style = Stroke(width = size.minDimension * 0.016f, cap = StrokeCap.Round))
    val petals = listOf(
        Triple(0.76f, 0.22f, -20f),
        Triple(0.86f, 0.34f, 35f),
        Triple(0.66f, 0.18f, 15f),
        Triple(0.24f, 0.78f, -40f),
        Triple(0.42f, 0.86f, 22f),
    )
    petals.forEach { (fx, fy, angle) ->
        val cx = size.width * fx
        val cy = size.height * fy
        rotate(degrees = angle, pivot = Offset(cx, cy)) {
            drawOval(
                color = p.copy(alpha = 0.26f * a),
                topLeft = Offset(cx - size.minDimension * 0.045f, cy - size.minDimension * 0.026f),
                size = Size(size.minDimension * 0.09f, size.minDimension * 0.052f),
            )
        }
    }
}

private fun DrawScope.drawGraniteRipples(p: Color, s: Color, a: Float) {
    val center = Offset(size.width * 0.80f, size.height * 0.58f)
    val strokeW = (size.minDimension * 0.012f).coerceAtLeast(1.5f)
    for (i in 1..4) {
        drawCircle(
            color = (if (i % 2 == 0) s else p).copy(alpha = (0.26f - i * 0.04f).coerceAtLeast(0.06f) * a),
            radius = size.minDimension * (0.14f * i),
            center = center,
            style = Stroke(width = strokeW),
        )
    }
}

private fun DrawScope.drawMountainPeaks(p: Color, s: Color, a: Float) {
    val backRange = Path().apply {
        moveTo(0f, size.height * 0.84f)
        lineTo(size.width * 0.24f, size.height * 0.50f)
        lineTo(size.width * 0.44f, size.height * 0.74f)
        lineTo(size.width * 0.72f, size.height * 0.36f)
        lineTo(size.width, size.height * 0.70f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    val frontRange = Path().apply {
        moveTo(0f, size.height * 0.92f)
        lineTo(size.width * 0.32f, size.height * 0.64f)
        lineTo(size.width * 0.58f, size.height * 0.84f)
        lineTo(size.width * 0.86f, size.height * 0.56f)
        lineTo(size.width, size.height * 0.78f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(backRange, color = s.copy(alpha = 0.14f * a))
    drawPath(frontRange, color = p.copy(alpha = 0.20f * a))
}

private fun DrawScope.drawWoodenCarving(p: Color, s: Color, a: Float) {
    val unit = size.minDimension * 0.18f
    val strokeW = (size.minDimension * 0.012f).coerceAtLeast(1.5f)
    val centers = listOf(0.84f to 0.24f, 0.84f to 0.54f, 0.16f to 0.80f)
    centers.forEachIndexed { idx, (fx, fy) ->
        val cx = size.width * fx
        val cy = size.height * fy
        val diamond = Path().apply {
            moveTo(cx, cy - unit)
            lineTo(cx + unit * 0.7f, cy)
            lineTo(cx, cy + unit)
            lineTo(cx - unit * 0.7f, cy)
            close()
        }
        drawPath(
            diamond,
            color = (if (idx % 2 == 0) p else s).copy(alpha = 0.24f * a),
            style = Stroke(width = strokeW, join = StrokeJoin.Miter),
        )
        drawCircle(s.copy(alpha = 0.22f * a), radius = unit * 0.18f, center = Offset(cx, cy))
    }
}

private fun DrawScope.drawCosmicIce(p: Color, s: Color, a: Float) {
    val strokeW = (size.minDimension * 0.011f).coerceAtLeast(1.5f)
    // Geometric deep-ice fractures
    drawLine(p.copy(alpha = 0.26f * a), Offset(size.width * 0.08f, size.height * 0.88f), Offset(size.width * 0.52f, size.height * 0.44f), strokeWidth = strokeW)
    drawLine(p.copy(alpha = 0.22f * a), Offset(size.width * 0.52f, size.height * 0.44f), Offset(size.width * 0.94f, size.height * 0.18f), strokeWidth = strokeW)
    drawLine(s.copy(alpha = 0.22f * a), Offset(size.width * 0.52f, size.height * 0.44f), Offset(size.width * 0.82f, size.height * 0.72f), strokeWidth = strokeW)
    // Celestial halo
    drawCircle(
        color = s.copy(alpha = 0.20f * a),
        radius = size.minDimension * 0.26f,
        center = Offset(size.width * 0.80f, size.height * 0.26f),
        style = Stroke(width = strokeW),
    )
    drawCircle(p.copy(alpha = 0.34f * a), radius = strokeW * 2.2f, center = Offset(size.width * 0.52f, size.height * 0.44f))
}

private data class Quad(val x: Float, val y: Float, val w: Float, val h: Float)
