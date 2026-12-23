package com.example.emptycomp

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.*

private data class StarNode(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float,
    val hasSpikes: Boolean
)

@Composable
fun CinematicTrailerBackdrop(
    accent: Color,
    isWhaleScene: Boolean,
    isSpaceScene: Boolean,
    whaleProg: Float,
    spaceProg: Float
) {
    val stars = remember {
        List(160) { i ->
            val sx = ((i * 73 + 19) % 1000) / 1000f
            val sy = ((i * 137 + 43) % 1000) / 1000f
            val r = if (i % 14 == 0) 2.6f else if (i % 5 == 0) 1.6f else 0.95f
            StarNode(sx, sy, r, (i * 0.618f) % 6.28f, i % 14 == 0)
        }
    }

    val inf = rememberInfiniteTransition(label = "ambient")
    val ambientDrift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(color = BgWarmDark)

        val gridStep = 44f
        val shift = (ambientDrift / 6.28318f) * gridStep
        val gridAlpha = if (isWhaleScene || isSpaceScene) 0.03f else 0.06f
        val gridColor = accent.copy(alpha = gridAlpha)

        var gx = -gridStep + shift
        while (gx < w + gridStep) {
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += gridStep
        }
        var gy = -gridStep + shift
        while (gy < h + gridStep) {
            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += gridStep
        }

        if (!isWhaleScene && !isSpaceScene) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.44f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.5f, h * 0.44f)
            )
        }

        if (isWhaleScene && whaleProg > 0f) {
            drawTopDownGiantWhale(w, h, whaleProg, accent)
        }

        if (isSpaceScene && spaceProg > 0f) {
            drawPillarsOfCreation(w, h, spaceProg, stars, ambientDrift)
        }
    }
}

private fun DrawScope.drawTopDownGiantWhale(
    w: Float,
    h: Float,
    p: Float,
    accent: Color
) {
    val sceneFade = when {
        p < 0.12f -> p / 0.12f
        p > 0.86f -> (1f - p) / 0.14f
        else -> 1f
    }.coerceIn(0f, 1f)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A1926).copy(alpha = 0.78f * sceneFade),
                Color(0xFF07111A).copy(alpha = 0.88f * sceneFade),
                Color(0xFF04090E).copy(alpha = 0.94f * sceneFade)
            )
        )
    )

    val cx = w * (1.28f - 1.58f * p)
    val cy = h * (1.16f - 1.34f * p)
    val headingDeg = -48f + sin(p * 16f) * 3.5f
    val giantScale = (w / 245f) * (1.18f + 0.18f * sin(p * PI.toFloat()))
    val swimPhase = p * 22f

    translate(left = cx, top = cy) {
        rotate(degrees = headingDeg, pivot = Offset.Zero) {
            scale(scale = giantScale, pivot = Offset.Zero) {
                for (r in 1..4) {
                    val rippleRad = 95f + r * 42f + ((swimPhase * 12f) % 42f)
                    drawCircle(
                        color = Color(0xFF66B2D6).copy(alpha = (0.09f / r) * sceneFade),
                        radius = rippleRad,
                        center = Offset(0f, 18f),
                        style = Stroke(width = 1.6f)
                    )
                }

                val tailSway = sin(swimPhase) * 20f
                val flukeSway = sin(swimPhase - 0.85f) * 30f
                val pecWave = sin(swimPhase - 0.4f) * 8f

                val unifiedWhale = Path().apply {
                    moveTo(0f, -155f)
                    cubicTo(20f, -152f, 34f, -118f, 37f, -72f)
                    cubicTo(68f, -56f, 118f, -24f + pecWave, 146f, -4f + pecWave)
                    cubicTo(152f, 3f + pecWave, 142f, 12f + pecWave, 124f, 6f + pecWave)
                    cubicTo(94f, -3f + pecWave, 58f, -18f, 35f, -22f)
                    cubicTo(30f, 24f, 19f, 76f, 10f + tailSway, 122f)
                    cubicTo(28f + flukeSway, 134f, 52f + flukeSway, 144f, 64f + flukeSway, 156f)
                    cubicTo(42f + flukeSway, 152f, 18f + flukeSway, 146f, 0f + flukeSway, 141f)
                    cubicTo(-18f + flukeSway, 146f, -42f + flukeSway, 152f, -64f + flukeSway, 156f)
                    cubicTo(-52f + flukeSway, 144f, -28f + flukeSway, 134f, -10f + tailSway, 122f)
                    cubicTo(-19f, 76f, -30f, 24f, -35f, -22f)
                    cubicTo(-58f, -18f, -94f, -3f - pecWave, -124f, 6f - pecWave)
                    cubicTo(-142f, 12f - pecWave, -152f, 3f - pecWave, -146f, -4f - pecWave)
                    cubicTo(-118f, -24f - pecWave, -68f, -56f, -37f, -72f)
                    cubicTo(-34f, -118f, -20f, -152f, 0f, -155f)
                    close()
                }

                drawPath(
                    path = unifiedWhale,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF284863).copy(alpha = 0.94f * sceneFade),
                            Color(0xFF172C3E).copy(alpha = 0.96f * sceneFade),
                            Color(0xFF0E1D2B).copy(alpha = 0.96f * sceneFade)
                        ),
                        startY = -155f,
                        endY = 156f
                    )
                )

                drawPath(
                    path = unifiedWhale,
                    color = accent.copy(alpha = 0.34f * sceneFade),
                    style = Stroke(width = 1.6f)
                )

                drawLine(
                    color = Color(0xFF8CC8E8).copy(alpha = 0.25f * sceneFade),
                    start = Offset(0f, -125f),
                    end = Offset(tailSway * 0.85f, 118f),
                    strokeWidth = 3.2f,
                    cap = StrokeCap.Round
                )

                drawCircle(
                    color = Color(0xFFAADDF5).copy(alpha = 0.42f * sceneFade),
                    radius = 2.6f,
                    center = Offset(-3.2f, -102f)
                )
                drawCircle(
                    color = Color(0xFFAADDF5).copy(alpha = 0.42f * sceneFade),
                    radius = 2.6f,
                    center = Offset(3.2f, -102f)
                )
            }
        }
    }
}

private fun DrawScope.drawPillarsOfCreation(
    w: Float,
    h: Float,
    p: Float,
    stars: List<StarNode>,
    drift: Float
) {
    val starsAlpha = (p / 0.25f).coerceIn(0f, 1f) * if (p > 0.88f) ((1f - p) / 0.12f) else 1f
    val pillarsAlpha = ((p - 0.22f) / 0.32f).coerceIn(0f, 1f) * if (p > 0.86f) ((1f - p) / 0.14f) else 1f
    val zoom = 1f + p * 0.16f

    drawRect(color = Color(0xFF05060A).copy(alpha = 0.92f * starsAlpha))

    stars.forEach { st ->
        val twinkle = 0.55f + 0.45f * sin(drift * 2.4f + st.phase)
        val a = (starsAlpha * twinkle).coerceIn(0f, 1f)
        val pos = Offset(st.x * w, st.y * h)
        drawCircle(color = Color(0xFFF5F2EB).copy(alpha = a), radius = st.radius, center = pos)
        if (st.hasSpikes && a > 0.2f) {
            val spLen = st.radius * 5.2f
            drawLine(Color(0xFFD99B66).copy(alpha = a * 0.75f), Offset(pos.x - spLen, pos.y), Offset(pos.x + spLen, pos.y), 1.1f)
            drawLine(Color(0xFFD99B66).copy(alpha = a * 0.75f), Offset(pos.x, pos.y - spLen), Offset(pos.x, pos.y + spLen), 1.1f)
            drawLine(Color(0xFFA8D4F5).copy(alpha = a * 0.5f), Offset(pos.x - spLen * 0.7f, pos.y - spLen * 0.45f), Offset(pos.x + spLen * 0.7f, pos.y + spLen * 0.45f), 0.9f)
            drawLine(Color(0xFFA8D4F5).copy(alpha = a * 0.5f), Offset(pos.x - spLen * 0.7f, pos.y + spLen * 0.45f), Offset(pos.x + spLen * 0.7f, pos.y - spLen * 0.45f), 0.9f)
        }
    }

    if (pillarsAlpha > 0.01f) {
        scale(scale = zoom, pivot = Offset(w * 0.5f, h * 0.5f)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF285582).copy(alpha = 0.45f * pillarsAlpha),
                        Color(0xFF152942).copy(alpha = 0.25f * pillarsAlpha),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.55f, h * 0.36f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.55f, h * 0.36f)
            )

            val pillarLeft = Path().apply {
                moveTo(w * 0.08f, h * 1.02f)
                cubicTo(w * 0.14f, h * 0.72f, w * 0.24f, h * 0.44f, w * 0.34f, h * 0.22f)
                cubicTo(w * 0.39f, h * 0.14f, w * 0.48f, h * 0.16f, w * 0.47f, h * 0.25f)
                cubicTo(w * 0.45f, h * 0.34f, w * 0.41f, h * 0.38f, w * 0.44f, h * 0.46f)
                cubicTo(w * 0.46f, h * 0.58f, w * 0.38f, h * 0.82f, w * 0.36f, h * 1.02f)
                close()
            }
            drawPath(
                path = pillarLeft,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE6B67E).copy(alpha = 0.88f * pillarsAlpha),
                        Color(0xFF7A4B2E).copy(alpha = 0.85f * pillarsAlpha),
                        Color(0xFF2A1A14).copy(alpha = 0.92f * pillarsAlpha)
                    ),
                    startY = h * 0.15f,
                    endY = h * 1.0f
                )
            )
            drawPath(
                path = pillarLeft,
                color = Color(0xFF9AD4FF).copy(alpha = 0.42f * pillarsAlpha),
                style = Stroke(width = 2.4f)
            )

            val pillarMid = Path().apply {
                moveTo(w * 0.38f, h * 1.02f)
                cubicTo(w * 0.44f, h * 0.78f, w * 0.52f, h * 0.56f, w * 0.62f, h * 0.38f)
                cubicTo(w * 0.66f, h * 0.32f, w * 0.74f, h * 0.35f, w * 0.71f, h * 0.44f)
                cubicTo(w * 0.67f, h * 0.58f, w * 0.61f, h * 0.80f, w * 0.58f, h * 1.02f)
                close()
            }
            drawPath(
                path = pillarMid,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFD98A54).copy(alpha = 0.86f * pillarsAlpha),
                        Color(0xFF693B24).copy(alpha = 0.86f * pillarsAlpha),
                        Color(0xFF231510).copy(alpha = 0.92f * pillarsAlpha)
                    ),
                    startY = h * 0.32f,
                    endY = h * 1.0f
                )
            )
            drawPath(
                path = pillarMid,
                color = Color(0xFFFFB273).copy(alpha = 0.38f * pillarsAlpha),
                style = Stroke(width = 2f)
            )

            val pillarRight = Path().apply {
                moveTo(w * 0.62f, h * 1.02f)
                cubicTo(w * 0.68f, h * 0.84f, w * 0.76f, h * 0.68f, w * 0.85f, h * 0.54f)
                cubicTo(w * 0.89f, h * 0.49f, w * 0.95f, h * 0.53f, w * 0.91f, h * 0.62f)
                cubicTo(w * 0.86f, h * 0.76f, w * 0.82f, h * 0.90f, w * 0.80f, h * 1.02f)
                close()
            }
            drawPath(
                path = pillarRight,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFC97848).copy(alpha = 0.82f * pillarsAlpha),
                        Color(0xFF54301E).copy(alpha = 0.85f * pillarsAlpha),
                        Color(0xFF1C110D).copy(alpha = 0.92f * pillarsAlpha)
                    ),
                    startY = h * 0.50f,
                    endY = h * 1.0f
                )
            )

            drawCircle(
                color = Color(0xFFFF4D3B).copy(alpha = 0.75f * pillarsAlpha),
                radius = 4.5f,
                center = Offset(w * 0.67f, h * 0.37f)
            )
            drawCircle(
                color = Color(0xFFFF5E47).copy(alpha = 0.65f * pillarsAlpha),
                radius = 3.5f,
                center = Offset(w * 0.42f, h * 0.19f)
            )

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0B0B0A).copy(alpha = 0.52f * pillarsAlpha),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = w * 0.48f
                )
            )
        }
    }
}
