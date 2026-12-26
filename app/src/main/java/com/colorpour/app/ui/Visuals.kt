package com.colorpour.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

internal val liquidColors = listOf(
    Color(0xFFE53935),
    Color(0xFFFF8F00),
    Color(0xFFFFD600),
    Color(0xFF43A047),
    Color(0xFF00ACC1),
    Color(0xFF1E88E5),
    Color(0xFF3949AB),
    Color(0xFF8E24AA),
    Color(0xFFD81B60),
    Color(0xFF6D4C41),
    Color(0xFF78909C),
    Color(0xFF7CB342)
)

internal val colorSymbols = listOf("●", "▲", "■", "◆", "★", "♥", "♣", "♠", "✚", "✖", "⬟", "☾")

internal val liquidGradientBrushes = liquidColors.map { color ->
    Brush.verticalGradient(
        colors = listOf(color.lightened(0.18f), color.darkened(0.12f))
    )
}

private fun Color.lightened(amount: Float) = Color(
    red = red + (1f - red) * amount,
    green = green + (1f - green) * amount,
    blue = blue + (1f - blue) * amount,
    alpha = alpha
)

private fun Color.darkened(amount: Float) = Color(
    red = red * (1f - amount),
    green = green * (1f - amount),
    blue = blue * (1f - amount),
    alpha = alpha
)

@Composable
internal fun AppBackdrop(content: @Composable BoxScope.() -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val top = if (dark) Color(0xFF0B1026) else Color(0xFFF3F0FF)
    val bottom = if (dark) Color(0xFF2A1650) else Color(0xFFE3F6F5)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val background = Brush.verticalGradient(
                    colors = listOf(top, bottom),
                    startY = 0f,
                    endY = size.height
                )
                val tealCenter = Offset(size.width * 0.16f, size.height * 0.22f)
                val violetCenter = Offset(size.width * 0.92f, size.height * 0.55f)
                val magentaCenter = Offset(size.width * 0.52f, size.height * 0.96f)
                val glowRadius = size.maxDimension * 0.58f
                val tealGlow = Brush.radialGradient(
                    colors = listOf(Color(0xFF14B8A6).copy(alpha = 0.12f), Color.Transparent),
                    center = tealCenter,
                    radius = glowRadius
                )
                val violetGlow = Brush.radialGradient(
                    colors = listOf(Color(0xFF7C3AED).copy(alpha = 0.09f), Color.Transparent),
                    center = violetCenter,
                    radius = glowRadius
                )
                val magentaGlow = Brush.radialGradient(
                    colors = listOf(Color(0xFFD946EF).copy(alpha = 0.11f), Color.Transparent),
                    center = magentaCenter,
                    radius = glowRadius * 0.76f
                )
                onDrawBehind {
                    drawRect(background)
                    if (dark) {
                        drawCircle(tealGlow, radius = glowRadius, center = tealCenter)
                        drawCircle(violetGlow, radius = glowRadius, center = violetCenter)
                        drawCircle(magentaGlow, radius = glowRadius * 0.76f, center = magentaCenter)
                    }
                }
            },
        content = content
    )
}

@Composable
internal fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                MaterialTheme.colorScheme.surface.copy(
                    alpha = if (dark) 0.66f else 0.72f
                )
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (dark) 0.13f else 0.22f),
                shape = shape
            ),
        content = content
    )
}
