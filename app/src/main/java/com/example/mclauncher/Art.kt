package com.mcpemcje.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun LandscapeArt(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFF4F9BE6), Color(0xFFC4E3F6)),
                endY = h * 0.65f
            )
        )
        val cloud = Color.White.copy(alpha = 0.9f)
        fun cloud(x: Float, y: Float, s: Float) {
            drawRect(cloud, Offset(x, y), Size(s * 3f, s))
            drawRect(cloud, Offset(x + s, y - s * 0.6f), Size(s * 1.5f, s * 0.6f))
        }
        cloud(w * 0.08f, h * 0.14f, w * 0.045f)
        cloud(w * 0.55f, h * 0.08f, w * 0.05f)
        cloud(w * 0.78f, h * 0.22f, w * 0.035f)

        val cell = w / 16f
        val base = h * 0.62f
        for (c in 0 until 16) {
            val lift = ((c * 7 + 3) % 3) * cell * 0.5f
            val top = base - lift
            drawRect(Color(0xFF5D9B3A), Offset(c * cell, top), Size(cell + 1f, cell * 0.6f))
            drawRect(Color(0xFF8A5A2B), Offset(c * cell, top + cell * 0.6f), Size(cell + 1f, h))
        }

        fun tree(x: Float, ground: Float, s: Float, trunk: Color) {
            drawRect(trunk, Offset(x, ground - s * 3f), Size(s, s * 3f))
            val leaf = Color(0xFF2F6B2A)
            val leaf2 = Color(0xFF3F8A35)
            drawRect(leaf, Offset(x - s * 1.5f, ground - s * 5f), Size(s * 4f, s * 2f))
            drawRect(leaf2, Offset(x - s, ground - s * 6f), Size(s * 3f, s * 1.2f))
        }
        tree(w * 0.30f, base, w * 0.025f, Color(0xFFE8E4D8))
        tree(w * 0.62f, base - cell * 0.5f, w * 0.03f, Color(0xFFE8E4D8))
        tree(w * 0.86f, base, w * 0.022f, Color(0xFF5A3A1A))

        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                startY = h * 0.5f,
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
