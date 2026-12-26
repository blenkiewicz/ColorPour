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

internal val liquidColorNames = listOf(
    "red",
    "orange",
    "yellow",
    "green",
    "teal",
    "blue",
    "indigo",
    "purple",
    "magenta",
    "brown",
    "slate",
    "lime"
)

internal val colorSymbols = listOf("●", "▲", "■", "◆", "★", "♥", "♣", "♠", "✚", "✖", "⬟", "☾")
internal val colorSymbolNames = listOf(
    "circle",
    "triangle",
    "square",
    "diamond",
    "star",
    "heart",
    "clover",
    "spade",
    "plus",
    "cross",
    "hexagon",
    "crescent"
)

internal val liquidSideGradientBrushes = liquidColors.map { color ->
    val edge = color.darkened(0.30f)
    Brush.horizontalGradient(
        colorStops = arrayOf(
            0f to edge,
            0.18f to color,
            0.30f to color.lightened(0.18f),
            0.38f to color.lightened(0.18f),
            0.46f to color,
            0.76f to color,
            0.86f to color.darkened(0.10f),
            1f to edge
        )
    )
}

internal val liquidSurfaceBrushes = liquidColors.map { color ->
    Brush.horizontalGradient(
        colorStops = arrayOf(
            0f to color.lightened(0.18f),
            0.35f to color.lightened(0.25f),
            1f to color.lightened(0.18f)
        )
    )
}

internal val liquidVerticalShadeBrush = Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.12f))
)

internal fun Color.lightened(amount: Float) = Color(
    red = red + (1f - red) * amount,
    green = green + (1f - green) * amount,
    blue = blue + (1f - blue) * amount,
    alpha = alpha
)

internal fun Color.darkened(amount: Float) = Color(
    red = red * (1f - amount),
    green = green * (1f - amount),
    blue = blue * (1f - amount),
    alpha = alpha
)

private data class BokehSpec(
    val x: Float,
    val y: Float,
    val diameterDp: Float,
    val color: Color,
    val alpha: Float
)

private data class BokehCircle(val center: Offset, val radius: Float, val color: Color)

private val bokehSpecs = listOf(
    BokehSpec(0.08f, 0.13f, 18f, Color(0xFF14B8A6), 0.07f),
    BokehSpec(0.79f, 0.09f, 31f, Color(0xFFD946EF), 0.05f),
    BokehSpec(0.91f, 0.28f, 12f, Color(0xFF3B82F6), 0.08f),
    BokehSpec(0.23f, 0.34f, 25f, Color(0xFF3B82F6), 0.05f),
    BokehSpec(0.68f, 0.41f, 11f, Color(0xFF14B8A6), 0.09f),
    BokehSpec(0.12f, 0.56f, 34f, Color(0xFFD946EF), 0.04f),
    BokehSpec(0.83f, 0.63f, 22f, Color(0xFF3B82F6), 0.06f),
    BokehSpec(0.38f, 0.70f, 14f, Color(0xFF14B8A6), 0.08f),
    BokehSpec(0.94f, 0.82f, 38f, Color(0xFFD946EF), 0.04f),
    BokehSpec(0.09f, 0.88f, 12f, Color(0xFF3B82F6), 0.09f),
    BokehSpec(0.57f, 0.92f, 28f, Color(0xFF14B8A6), 0.05f),
    BokehSpec(0.46f, 0.22f, 9f, Color(0xFFD946EF), 0.10f)
)

@Composable
internal fun AmbientBokeh(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawWithCache {
            val circles = Array(bokehSpecs.size) { index ->
                val spec = bokehSpecs[index]
                BokehCircle(
                    center = Offset(size.width * spec.x, size.height * spec.y),
                    radius = with(this) { spec.diameterDp.dp.toPx() / 2f },
                    color = spec.color.copy(alpha = spec.alpha)
                )
            }
            onDrawBehind {
                var index = 0
                while (index < circles.size) {
                    val circle = circles[index]
                    drawCircle(circle.color, circle.radius, circle.center)
                    index++
                }
            }
        }
    ) {}
}

internal fun Modifier.boardSpotlight(): Modifier = drawWithCache {
    val spotlight = Brush.radialGradient(
        colors = listOf(
            Color(0xFF7168F4).copy(alpha = 0.18f),
            Color(0xFF3B82F6).copy(alpha = 0.08f),
            Color.Transparent
        ),
        center = Offset(size.width * 0.5f, size.height * 0.52f),
        radius = size.maxDimension * 0.74f
    )
    onDrawBehind { drawRect(spotlight) }
}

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
