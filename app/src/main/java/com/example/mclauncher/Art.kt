package com.mcpemcje.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope

private fun DrawScope.mountain(
    cx: Float,
    peakY: Float,
    halfW: Float,
    baseY: Float,
    body: Color,
    snow: Color?
) {
    val p = Path().apply {
        moveTo(cx - halfW, baseY)
        lineTo(cx, peakY)
        lineTo(cx + halfW, baseY)
        close()
    }
    drawPath(p, body)
    if (snow != null) {
        val capH = (baseY - peakY) * 0.22f
        val capW = halfW * 0.22f
        val cap = Path().apply {
            moveTo(cx - capW, peakY + capH)
            lineTo(cx, peakY)
            lineTo(cx + capW, peakY + capH)
            close()
        }
        drawPath(cap, snow)
    }
}

private fun DrawScope.blockTree(x: Float, ground: Float, s: Float) {
    val trunk = Color(0xFF5A3A1A)
    val leafDark = Color(0xFF2F6B2A)
    val leafMid = Color(0xFF3F8A35)
    val leafLight = Color(0xFF55A845)
    drawRect(trunk, Offset(x, ground - s * 3f), Size(s, s * 3f))
    drawRect(leafDark, Offset(x - s * 1.5f, ground - s * 5f), Size(s * 4f, s * 2f))
    drawRect(leafMid, Offset(x - s, ground - s * 6.2f), Size(s * 3f, s * 1.4f))
    drawRect(leafLight, Offset(x - s * 0.5f, ground - s * 7f), Size(s * 2f, s * 1f))
}

@Composable
fun LandscapeArt(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height

        // Sky (sunset)
        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFFF2B5A0), Color(0xFFF7CFA8), Color(0xFFFCE6BC)),
                endY = h * 0.62f
            )
        )

        // Sun glow
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(0xFFFFF3C9).copy(alpha = 0.95f), Color.Transparent),
                center = Offset(w * 0.38f, h * 0.50f),
                radius = w * 0.45f
            )
        )

        // Clouds
        val cloud = Color.White.copy(alpha = 0.55f)
        fun cloud(x: Float, y: Float, s: Float) {
            drawRect(cloud, Offset(x, y), Size(s * 3.2f, s * 0.7f))
            drawRect(cloud, Offset(x + s * 0.8f, y - s * 0.5f), Size(s * 1.6f, s * 0.5f))
        }
        cloud(w * 0.06f, h * 0.20f, w * 0.05f)
        cloud(w * 0.62f, h * 0.14f, w * 0.055f)
        cloud(w * 0.80f, h * 0.30f, w * 0.04f)

        val horizon = h * 0.60f

        // Far mountains
        mountain(w * 0.20f, h * 0.38f, w * 0.30f, horizon, Color(0xFFC9A0A8), null)
        mountain(w * 0.85f, h * 0.40f, w * 0.30f, horizon, Color(0xFFC4A0A8), null)
        // Main mountain
        mountain(w * 0.62f, h * 0.30f, w * 0.34f, horizon, Color(0xFF9A8AA6), Color(0xFFF4EDEA))
        mountain(w * 0.40f, h * 0.42f, w * 0.26f, horizon, Color(0xFFB59BA6), null)

        // Ground blocks and river
        val cols = 16
        val cell = w / cols
        val grassTop = horizon + h * 0.02f
        for (c in 0 until cols) {
            val inRiver = c in 6..9
            if (inRiver) {
                // water
                drawRect(
                    Color(0xFF4E87B8),
                    Offset(c * cell, grassTop + cell * 0.6f),
                    Size(cell + 1f, h)
                )
                drawRect(
                    Color(0xFF7FB3DA),
                    Offset(c * cell, grassTop + cell * 0.6f),
                    Size(cell + 1f, cell * 0.35f)
                )
            } else {
                val lift = ((c * 5 + 2) % 3) * cell * 0.45f
                val top = grassTop - lift
                drawRect(Color(0xFF5D9B3A), Offset(c * cell, top), Size(cell + 1f, cell * 0.6f))
                drawRect(Color(0xFF8A5A2B), Offset(c * cell, top + cell * 0.6f), Size(cell + 1f, h))
            }
        }

        // Trees
        blockTree(w * 0.06f, h * 0.80f, w * 0.045f)
        blockTree(w * 0.22f, h * 0.72f, w * 0.032f)
        blockTree(w * 0.84f, h * 0.74f, w * 0.034f)
        blockTree(w * 0.95f, h * 0.82f, w * 0.045f)

        // Bottom shade (text readable)
        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)),
                startY = h * 0.55f,
                endY = h
            )
        )
    }
}

@Composable
fun PixelAvatar(modifier: Modifier = Modifier) {
    val rows = listOf(
        "HHHHHHHH",
        "HHHHHHHH",
        "HSSSSSSH",
        "SWBSSBWS",
        "SSSSSSSS",
        "SSSNNSSS",
        "SSMMMMSS",
        "SSSSSSSS"
    )
    Canvas(modifier) {
        val cell = size.width / 8f
        rows.forEachIndexed { r, line ->
            line.forEachIndexed { c, ch ->
                val color = when (ch) {
                    'H' -> Color(0xFF4B2E1B)
                    'S' -> Color(0xFFC68E65)
                    'W' -> Color.White
                    'B' -> Color(0xFF3A4FA8)
                    'N' -> Color(0xFFA8704A)
                    else -> Color(0xFF6B3F25)
                }
                drawRect(color, Offset(c * cell, r * cell), Size(cell + 0.5f, cell + 0.5f))
            }
        }
    }
}
