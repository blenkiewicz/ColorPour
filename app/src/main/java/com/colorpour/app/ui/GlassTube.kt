package com.colorpour.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorpour.app.domain.Board
import kotlin.math.max

private data class LiquidBlock(val colorId: Int, val count: Float)

private data class SparkleSpec(val x: Float, val y: Float, val phase: Float, val size: Float)

@Composable
internal fun TubeView(
    board: Board,
    index: Int,
    tubeWidth: Dp,
    tubeHeight: Dp,
    selected: Boolean = false,
    highlightedFrom: Boolean = false,
    highlightedTo: Boolean = false,
    colorblindSymbols: Boolean = false,
    displayTube: List<Int>? = null,
    fillCountTarget: Float = board.tubes[index].size.toFloat(),
    liquidBob: Float = 0f,
    rotationDegrees: Float = 0f,
    animationsEnabled: Boolean = true,
    showLabel: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val currentTube = board.tubes[index]
    val tube = displayTube ?: currentTube
    val completed = currentTube.size == board.capacity &&
        currentTube.isNotEmpty() &&
        currentTube.all { it == currentTube.first() }
    val completedColor = if (completed) liquidColors[currentTube.first() % liquidColors.size] else null
    val rimShadowColor = if (MaterialTheme.colorScheme.background.red > 0.5f) {
        Color(0xFF1A1240).copy(alpha = 0.16f)
    } else {
        Color.Transparent
    }
    val highlightColor = when {
        selected -> MaterialTheme.colorScheme.primary
        highlightedFrom -> MaterialTheme.colorScheme.secondary
        highlightedTo -> MaterialTheme.colorScheme.tertiary
        else -> null
    }
    val fillCount = animateFloatAsState(
        targetValue = fillCountTarget,
        animationSpec = if (animationsEnabled) {
            tween(durationMillis = 300, easing = FastOutSlowInEasing)
        } else {
            snap()
        },
        label = "tubeFill$index"
    ).value
    val visibleFill = (fillCount + liquidBob).coerceIn(0f, board.capacity.toFloat())
    val blocks = remember(tube) {
        buildList {
            var position = 0
            while (position < tube.size) {
                val colorId = tube[position]
                var count = 1
                while (position + count < tube.size && tube[position + count] == colorId) count++
                add(LiquidBlock(colorId, count.toFloat()))
                position += count
            }
        }
    }
    val visibleBlocks = ArrayList<LiquidBlock>(blocks.size)
    var remaining = visibleFill
    for (block in blocks) {
        if (remaining <= 0f) break
        val visibleCount = minOf(block.count, remaining)
        visibleBlocks += block.copy(count = visibleCount)
        remaining -= visibleCount
    }
    val emptyWeight = (board.capacity - visibleFill).coerceAtLeast(0f)
    val sparkle = remember { Animatable(1f) }
    val sparkleSpecs = remember(index) {
        listOf(
            SparkleSpec(0.20f, 0.18f, 0.00f, 2.4f),
            SparkleSpec(0.73f, 0.24f, 0.11f, 1.9f),
            SparkleSpec(0.39f, 0.39f, 0.22f, 2.2f),
            SparkleSpec(0.83f, 0.48f, 0.34f, 1.7f),
            SparkleSpec(0.16f, 0.57f, 0.46f, 2.0f),
            SparkleSpec(0.61f, 0.66f, 0.58f, 1.6f),
            SparkleSpec(0.31f, 0.80f, 0.69f, 1.8f),
            SparkleSpec(0.78f, 0.84f, 0.80f, 2.1f)
        )
    }
    LaunchedEffect(completed, animationsEnabled) {
        if (completed && animationsEnabled) {
            sparkle.snapTo(0f)
            sparkle.animateTo(1f, tween(durationMillis = 600))
        } else {
            sparkle.snapTo(1f)
        }
    }

    val lift = animateFloatAsState(
        targetValue = if (selected) with(androidx.compose.ui.platform.LocalDensity.current) { (-10).dp.toPx() } else 0f,
        animationSpec = if (animationsEnabled) tween(180) else snap(),
        label = "tubeLift$index"
    ).value
    val innerShape = RoundedCornerShape(
        topStart = 3.dp,
        topEnd = 3.dp,
        bottomStart = (tubeWidth / 2 - 7.dp).coerceAtLeast(3.dp),
        bottomEnd = (tubeWidth / 2 - 7.dp).coerceAtLeast(3.dp)
    )
    val tubeContentDescription = buildString {
        append("Tube ${index + 1}")
        if (selected) append(", selected")
        if (completed) append(", complete")
    }
    val clickModifier = onClick?.let { Modifier.clickable(role = Role.Button, onClick = it) } ?: Modifier

    Column(
        modifier = modifier
            .width(tubeWidth)
            .then(clickModifier)
            .clearAndSetSemantics {
                contentDescription = tubeContentDescription
                role = Role.Button
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(tubeHeight)
                .drawWithCache {
                    val density = this
                    val bodyLeft = with(density) { 3.dp.toPx() }
                    val bodyRight = size.width - bodyLeft
                    val bodyTop = with(density) { 8.dp.toPx() }
                    val bodyBottom = size.height - with(density) { 2.dp.toPx() }
                    val bottomRadius = (bodyRight - bodyLeft) / 2f
                    val topRadius = with(density) { 3.dp.toPx() }
                    val bodyPath = Path().apply {
                        moveTo(bodyLeft + topRadius, bodyTop)
                        lineTo(bodyRight - topRadius, bodyTop)
                        quadraticTo(bodyRight, bodyTop, bodyRight, bodyTop + topRadius)
                        lineTo(bodyRight, bodyBottom - bottomRadius)
                        quadraticTo(bodyRight, bodyBottom, bodyRight - bottomRadius, bodyBottom)
                        lineTo(bodyLeft + bottomRadius, bodyBottom)
                        quadraticTo(bodyLeft, bodyBottom, bodyLeft, bodyBottom - bottomRadius)
                        lineTo(bodyLeft, bodyTop + topRadius)
                        quadraticTo(bodyLeft, bodyTop, bodyLeft + topRadius, bodyTop)
                        close()
                    }
                    val glowBrush = (completedColor ?: highlightColor)?.let { glow ->
                        Brush.radialGradient(
                            colors = listOf(glow.copy(alpha = if (completed) 0.30f else 0.20f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = max(size.width, size.height) * 0.72f
                        )
                    }
                    val specular = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0f)),
                        startY = bodyTop,
                        endY = bodyBottom
                    )
                    val rimColor = Color.White.copy(alpha = 0.35f)
                    val borderWidth = with(density) { 1.5.dp.toPx() }
                    val glowWidth = with(density) { 8.dp.toPx() }
                    val lipTop = with(density) { 3.dp.toPx() }
                    val lipHeight = with(density) { 7.dp.toPx() }
                    val lipRadius = with(density) { 4.dp.toPx() }
                    val specularWidth = with(density) { 4.dp.toPx() }
                    val innerTop = with(density) { 11.dp.toPx() }
                    val innerBottom = size.height - with(density) { 4.dp.toPx() }
                    val meniscusY = innerBottom -
                        (innerBottom - innerTop) * (visibleFill / board.capacity.toFloat())
                    val meniscusStart = with(density) { 7.dp.toPx() }
                    val meniscusEnd = size.width - meniscusStart

                    onDrawWithContent {
                        glowBrush?.let {
                            drawRoundRect(
                                brush = it,
                                topLeft = Offset(bodyLeft - glowWidth / 2f, bodyTop),
                                size = Size(bodyRight - bodyLeft + glowWidth, bodyBottom - bodyTop),
                                cornerRadius = CornerRadius(bottomRadius, bottomRadius)
                            )
                        }
                        highlightColor?.let {
                            drawPath(
                                path = bodyPath,
                                color = it.copy(alpha = 0.24f),
                                style = Stroke(width = glowWidth)
                            )
                        }
                        drawPath(bodyPath, Color.White.copy(alpha = 0.07f))
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.12f),
                            topLeft = Offset(0f, lipTop),
                            size = Size(size.width, lipHeight),
                            cornerRadius = CornerRadius(lipRadius, lipRadius)
                        )
                        drawContent()
                        if (visibleFill > 0f) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.52f),
                                start = Offset(meniscusStart, meniscusY),
                                end = Offset(meniscusEnd, meniscusY),
                                strokeWidth = with(density) { 1.dp.toPx() },
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        }
                        drawRoundRect(
                            brush = specular,
                            topLeft = Offset(bodyLeft + (bodyRight - bodyLeft) * 0.25f, bodyTop),
                            size = Size(specularWidth, bodyBottom - bodyTop),
                            cornerRadius = CornerRadius(specularWidth / 2f, specularWidth / 2f)
                        )
                        if (rimShadowColor.alpha > 0f) {
                            drawPath(bodyPath, rimShadowColor, style = Stroke(width = borderWidth * 2f))
                        }
                        drawPath(bodyPath, rimColor, style = Stroke(width = borderWidth))
                        drawRoundRect(
                            color = rimShadowColor,
                            topLeft = Offset(0f, lipTop),
                            size = Size(size.width, lipHeight),
                            cornerRadius = CornerRadius(lipRadius, lipRadius),
                            style = Stroke(width = borderWidth * 2f)
                        )
                        drawRoundRect(
                            color = rimColor,
                            topLeft = Offset(0f, lipTop),
                            size = Size(size.width, lipHeight),
                            cornerRadius = CornerRadius(lipRadius, lipRadius),
                            style = Stroke(width = borderWidth)
                        )
                        if (completed && sparkle.value < 1f) {
                            val progress = sparkle.value
                            sparkleSpecs.forEach { spec ->
                                val localProgress = ((progress - spec.phase * 0.18f) / (1f - spec.phase * 0.18f))
                                    .coerceIn(0f, 1f)
                                val alpha = (1f - localProgress).coerceIn(0f, 1f)
                                val center = Offset(
                                    size.width * spec.x,
                                    size.height * spec.y - with(density) { 7.dp.toPx() } * localProgress
                                )
                                val radius = with(density) { spec.size.dp.toPx() } * (0.7f + localProgress * 0.6f)
                                val color = Color.White.copy(alpha = alpha)
                                drawCircle(color, radius, center)
                                drawLine(
                                    color,
                                    Offset(center.x - radius * 1.8f, center.y),
                                    Offset(center.x + radius * 1.8f, center.y),
                                    strokeWidth = max(1f, radius * 0.45f)
                                )
                                drawLine(
                                    color,
                                    Offset(center.x, center.y - radius * 1.8f),
                                    Offset(center.x, center.y + radius * 1.8f),
                                    strokeWidth = max(1f, radius * 0.45f)
                                )
                            }
                        }
                    }
                }
                .then(
                    Modifier
                        .graphicsLayer {
                            translationY = lift
                            rotationZ = rotationDegrees
                        }
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 11.dp, bottom = 4.dp, start = 5.dp, end = 5.dp)
                    .clip(innerShape),
                verticalArrangement = Arrangement.Bottom
            ) {
                if (emptyWeight > 0.001f) {
                    Spacer(Modifier.fillMaxWidth().weight(emptyWeight))
                }
                visibleBlocks.asReversed().forEach { block ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(block.count)
                            .background(liquidGradientBrushes[block.colorId % liquidGradientBrushes.size]),
                        contentAlignment = Alignment.Center
                    ) {
                        if (colorblindSymbols) {
                            Text(
                                text = colorSymbols[block.colorId % colorSymbols.size],
                                color = if (
                                    block.colorId % liquidColors.size == 2 ||
                                    block.colorId % liquidColors.size == 11
                                ) {
                                    Color(0xFF182033)
                                } else {
                                    Color.White
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
        if (showLabel) {
            Text(
                text = if (completed) "✓" else "${index + 1}",
                style = MaterialTheme.typography.labelSmall,
                color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (completed) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}
