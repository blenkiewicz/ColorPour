package com.colorpour.app.ui

import android.graphics.Color as AndroidColor
import android.graphics.Paint as NativePaint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorpour.app.domain.Board
import kotlin.math.max
import kotlin.random.Random

private data class BubbleSpec(
    val segment: Int,
    val x: Float,
    val restingY: Float,
    val radiusDp: Float,
    val phase: Float
)

private data class BubbleDrawSpec(
    val segment: Int,
    val x: Float,
    val restingY: Float,
    val radius: Float,
    val phase: Float
)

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
    )
    val bobState = rememberUpdatedState(liquidBob)
    val bubbleRise = remember(index) { Animatable(0f) }
    val bubbleSpecs = remember(index, tube) {
        if (tube.isEmpty()) {
            emptyList()
        } else {
            val bubbleCount = 6 + ((index * 31 + tube.size * 17) % 5)
            buildList {
                var bubble = 0
                while (bubble < bubbleCount) {
                    val segmentPicker = Random(index * 104729 + bubble * 97 + 17)
                    val segment = if (bubble % 3 == 0) {
                        segmentPicker.nextInt(tube.size)
                    } else {
                        tube.lastIndex
                    }
                    val random = Random(index * 104729 + segment * 13007 + bubble * 97 + 17)
                    add(
                        BubbleSpec(
                            segment = segment,
                            x = 0.16f + random.nextFloat() * 0.68f,
                            restingY = 0.08f + random.nextFloat() * 0.84f,
                            radiusDp = 2f + random.nextFloat() * 3f,
                            phase = random.nextFloat()
                        )
                    )
                    bubble++
                }
            }
        }
    }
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
    LaunchedEffect(animationsEnabled, tube.isNotEmpty()) {
        if (animationsEnabled && tube.isNotEmpty()) {
            while (true) {
                bubbleRise.snapTo(0f)
                bubbleRise.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 6_000, easing = LinearEasing)
                )
            }
        } else {
            bubbleRise.snapTo(0f)
        }
    }
    LaunchedEffect(completed, animationsEnabled) {
        if (completed && animationsEnabled) {
            sparkle.snapTo(0f)
            sparkle.animateTo(1f, tween(durationMillis = 600))
        } else {
            sparkle.snapTo(1f)
        }
    }

    val density = LocalDensity.current
    val lift = animateFloatAsState(
        targetValue = if (selected) with(density) { (-10).dp.toPx() } else 0f,
        animationSpec = if (animationsEnabled) tween(180) else snap(),
        label = "tubeLift$index"
    ).value
    val tubeContentDescription = buildString {
        append("Tube ${index + 1}: ")
        if (currentTube.isEmpty()) {
            append("empty")
        } else {
            append(
                currentTube.joinToString(", ") { colorId ->
                    val colorIndex = colorId % liquidColorNames.size
                    val colorName = liquidColorNames[colorIndex]
                    if (colorblindSymbols) {
                        "$colorName ${colorSymbolNames[colorIndex]}"
                    } else {
                        colorName
                    }
                }
            )
        }
        append(".")
        if (selected) append(" Selected.")
        if (completed) append(" Complete.")
        if (highlightedFrom || highlightedTo) append(" Suggested.")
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
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(tubeHeight)
                .graphicsLayer {
                    translationY = lift
                    rotationZ = rotationDegrees
                }
                .drawWithCache {
                    val densityScale = density
                    val bodyLeft = with(densityScale) { 4.dp.toPx() }
                    val bodyRight = size.width - bodyLeft
                    val bodyTop = with(densityScale) { 9.dp.toPx() }
                    val bodyBottom = size.height - with(densityScale) { 7.dp.toPx() }
                    val bodyWidth = bodyRight - bodyLeft
                    val bodyHeight = bodyBottom - bodyTop
                    val bodyRadius = bodyWidth / 2f
                    val topRadius = with(densityScale) { 2.dp.toPx() }
                    val innerInset = with(densityScale) { 3.dp.toPx() }
                    val innerLeft = bodyLeft + innerInset
                    val innerRight = bodyRight - innerInset
                    val innerTop = bodyTop + with(densityScale) { 8.dp.toPx() }
                    val innerBottom = bodyBottom - with(densityScale) { 4.dp.toPx() }
                    val innerWidth = innerRight - innerLeft
                    val segmentHeight = (innerBottom - innerTop) / board.capacity.toFloat()
                    val liquidSurfaceHeight = bodyWidth * 0.16f
                    val outerStroke = Stroke(
                        width = with(densityScale) { 2.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val innerStroke = Stroke(
                        width = with(densityScale) { 1.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val glowOuterStroke = Stroke(
                        width = with(densityScale) { 7.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val glowMiddleStroke = Stroke(
                        width = with(densityScale) { 4.5.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val glowInnerStroke = Stroke(
                        width = with(densityScale) { 2.5.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val glowCoreStroke = Stroke(
                        width = with(densityScale) { 1.5.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val liquidGlowOuterStroke = Stroke(
                        width = with(densityScale) { 10.5.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val liquidGlowMiddleStroke = Stroke(
                        width = with(densityScale) { 6.75.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val liquidGlowInnerStroke = Stroke(
                        width = with(densityScale) { 3.75.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val liquidGlowCoreStroke = Stroke(
                        width = with(densityScale) { 2.25.dp.toPx() },
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val liquidSurfaceRimStroke = Stroke(
                        width = with(densityScale) { 0.8.dp.toPx() },
                        cap = StrokeCap.Round
                    )
                    val liquidTopRimStroke = Stroke(
                        width = with(densityScale) { 0.8.dp.toPx() },
                        cap = StrokeCap.Round
                    )
                    val bubbleRimStroke = Stroke(
                        width = with(densityScale) { 0.8.dp.toPx() }
                    )
                    val lipHeight = bodyWidth * 0.22f
                    val lipLeft = bodyLeft - with(densityScale) { 2.dp.toPx() }
                    val lipWidth = bodyWidth + with(densityScale) { 4.dp.toPx() }
                    val lipTop = bodyTop - with(densityScale) { 3.dp.toPx() }
                    val lipSize = Size(lipWidth, lipHeight)
                    val bodyPath = Path().apply {
                        moveTo(bodyLeft + topRadius, bodyTop)
                        lineTo(bodyRight - topRadius, bodyTop)
                        quadraticTo(bodyRight, bodyTop, bodyRight, bodyTop + topRadius)
                        lineTo(bodyRight, bodyBottom - bodyRadius)
                        quadraticTo(bodyRight, bodyBottom, bodyRight - bodyRadius, bodyBottom)
                        lineTo(bodyLeft + bodyRadius, bodyBottom)
                        quadraticTo(bodyLeft, bodyBottom, bodyLeft, bodyBottom - bodyRadius)
                        lineTo(bodyLeft, bodyTop + topRadius)
                        quadraticTo(bodyLeft, bodyTop, bodyLeft + topRadius, bodyTop)
                        close()
                    }
                    val innerRadius = innerWidth / 2f
                    val innerPath = Path().apply {
                        moveTo(innerLeft + topRadius, innerTop)
                        lineTo(innerRight - topRadius, innerTop)
                        quadraticTo(innerRight, innerTop, innerRight, innerTop + topRadius)
                        lineTo(innerRight, innerBottom - innerRadius)
                        quadraticTo(innerRight, innerBottom, innerRight - innerRadius, innerBottom)
                        lineTo(innerLeft + innerRadius, innerBottom)
                        quadraticTo(innerLeft, innerBottom, innerLeft, innerBottom - innerRadius)
                        lineTo(innerLeft, innerTop + topRadius)
                        quadraticTo(innerLeft, innerTop, innerLeft + topRadius, innerTop)
                        close()
                    }
                    val liquidOutlinePath = Path()
                    val baseColor = tube.firstOrNull()?.let { liquidColors[it % liquidColors.size] }
                    val glowColor = completedColor ?: baseColor ?: highlightColor
                    val glowAlpha = when {
                        completedColor != null -> 0.55f
                        baseColor != null -> 0.50f
                        else -> 0.45f
                    }
                    val glowCenter = Offset(
                        size.width / 2f,
                        innerTop + (innerBottom - innerTop) * 0.70f
                    )
                    val glowRadius = size.width * 1.2f
                    val glowBrush = glowColor?.let { color ->
                        Brush.radialGradient(
                            colors = listOf(
                                color.copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            center = glowCenter,
                            radius = glowRadius
                        )
                    }
                    val floorHeight = with(densityScale) { 12.dp.toPx() }
                    val floorCenter = Offset(
                        size.width / 2f,
                        with(densityScale) { 6.dp.toPx() }
                    )
                    val floorRadius = bodyWidth * 0.9f
                    val floorShadow = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent),
                        center = floorCenter,
                        radius = floorRadius
                    )
                    val floorReflection = baseColor?.let { color ->
                        Brush.radialGradient(
                            colors = listOf(color.copy(alpha = 0.35f), Color.Transparent),
                            center = floorCenter,
                            radius = floorRadius
                        )
                    }
                    val glassBodyBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.22f)
                        )
                    )
                    val leftStreakBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.70f),
                            Color.White.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        startY = bodyTop,
                        endY = bodyBottom
                    )
                    val wideStreakLeft = bodyLeft + bodyWidth * 0.27f
                    val wideStreakWidth = bodyWidth * 0.25f
                    val wideStreakBrush = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            0.5f to Color.White.copy(alpha = 0.12f),
                            1f to Color.Transparent
                        ),
                        startX = wideStreakLeft,
                        endX = wideStreakLeft + wideStreakWidth
                    )
                    val rightStreakBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        startY = bodyTop,
                        endY = bodyBottom
                    )
                    val bubbleDrawSpecs = Array(bubbleSpecs.size) { bubbleIndex ->
                        val spec = bubbleSpecs[bubbleIndex]
                        BubbleDrawSpec(
                            segment = spec.segment,
                            x = spec.x,
                            restingY = spec.restingY,
                            radius = with(densityScale) { spec.radiusDp.dp.toPx() },
                            phase = spec.phase
                        )
                    }
                    val symbolTextSize = minOf(
                        with(densityScale) { 14.sp.toPx() },
                        size.width * 0.34f
                    )
                    val symbolPaint = if (colorblindSymbols) {
                        NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                            color = AndroidColor.WHITE
                            textAlign = NativePaint.Align.CENTER
                            textSize = symbolTextSize
                            typeface = Typeface.create("sans-serif", Typeface.BOLD)
                        }
                    } else {
                        null
                    }
                    val symbolShadowPaint = symbolPaint?.let { paint ->
                        NativePaint(paint).apply { color = AndroidColor.argb(150, 0, 0, 0) }
                    }
                    val symbolBaselineOffset = symbolPaint?.fontMetrics?.let {
                        (it.ascent + it.descent) / 2f
                    } ?: 0f
                    val symbolShadowOffset = with(densityScale) { 1.dp.toPx() }
                    val borderColor = Color.White.copy(alpha = 0.45f)
                    val innerBorderColor = Color.White.copy(alpha = 0.15f)
                    val sparkleRadiusScale = with(densityScale) { 1.dp.toPx() }

                    onDrawBehind {
                        val floorTop = size.height - floorHeight
                        drawOval(
                            brush = floorShadow,
                            topLeft = Offset(bodyLeft - bodyWidth * 0.30f, floorTop),
                            size = Size(bodyWidth * 1.60f, floorHeight)
                        )
                        floorReflection?.let {
                            drawOval(
                                brush = it,
                                topLeft = Offset(bodyLeft - bodyWidth * 0.30f, floorTop),
                                size = Size(bodyWidth * 1.60f, floorHeight)
                            )
                        }
                        glowBrush?.let {
                            drawCircle(
                                brush = it,
                                radius = glowRadius,
                                center = glowCenter
                            )
                        }
                        if (highlightColor != null) {
                            drawPath(bodyPath, highlightColor.copy(alpha = 0.08f), style = glowOuterStroke)
                            drawPath(bodyPath, highlightColor.copy(alpha = 0.15f), style = glowMiddleStroke)
                            drawPath(bodyPath, highlightColor.copy(alpha = 0.28f), style = glowInnerStroke)
                            drawPath(bodyPath, highlightColor.copy(alpha = 0.85f), style = glowCoreStroke)
                        }
                        if (completedColor != null) {
                            drawPath(bodyPath, completedColor.copy(alpha = 0.08f), style = glowOuterStroke)
                            drawPath(bodyPath, completedColor.copy(alpha = 0.15f), style = glowMiddleStroke)
                            drawPath(bodyPath, completedColor.copy(alpha = 0.28f), style = glowInnerStroke)
                            drawPath(bodyPath, completedColor.copy(alpha = 0.85f), style = glowCoreStroke)
                        }

                        drawPath(bodyPath, Color.White.copy(alpha = 0.025f))
                        drawPath(bodyPath, glassBodyBrush)
                        drawPath(innerPath, innerBorderColor, style = innerStroke)

                        val fill = (fillCount.value + bobState.value)
                            .coerceIn(0f, board.capacity.toFloat())
                        val segmentLimit = minOf(tube.size, board.capacity)
                        clipPath(innerPath) {
                            var segment = 0
                            while (segment < segmentLimit && segment.toFloat() < fill) {
                                val fraction = (fill - segment).coerceIn(0f, 1f)
                                val segmentBottom = innerBottom - segment * segmentHeight
                                val segmentTop = segmentBottom - fraction * segmentHeight
                                val colorId = tube[segment] % liquidColors.size
                                val segmentRect = Size(innerWidth, segmentBottom - segmentTop)
                                val segmentOffset = Offset(innerLeft, segmentTop)
                                drawRect(
                                    brush = liquidSideGradientBrushes[colorId],
                                    topLeft = segmentOffset,
                                    size = segmentRect
                                )
                                drawRect(
                                    brush = liquidVerticalShadeBrush,
                                    topLeft = segmentOffset,
                                    size = segmentRect
                                )
                                val edgeGlow = liquidColors[colorId].lightened(0.20f).copy(alpha = 0.40f)
                                val edgeWidth = with(densityScale) { 1.5.dp.toPx() }
                                drawRect(
                                    color = edgeGlow,
                                    topLeft = Offset(innerLeft + with(densityScale) { 0.5.dp.toPx() }, segmentTop),
                                    size = Size(edgeWidth, segmentBottom - segmentTop)
                                )
                                drawRect(
                                    color = edgeGlow,
                                    topLeft = Offset(innerRight - edgeWidth - with(densityScale) { 0.5.dp.toPx() }, segmentTop),
                                    size = Size(edgeWidth, segmentBottom - segmentTop)
                                )
                                if (symbolPaint != null && symbolShadowPaint != null) {
                                    val centerX = size.width / 2f
                                    val centerY = (segmentTop + segmentBottom) / 2f
                                    val symbol = colorSymbols[colorId % colorSymbols.size]
                                    val symbolColor = if (colorId == 2 || colorId == 11) {
                                        AndroidColor.rgb(24, 32, 51)
                                    } else {
                                        AndroidColor.WHITE
                                    }
                                    symbolPaint.color = symbolColor
                                    symbolShadowPaint.color = if (symbolColor == AndroidColor.WHITE) {
                                        AndroidColor.argb(150, 0, 0, 0)
                                    } else {
                                        AndroidColor.argb(110, 255, 255, 255)
                                    }
                                    val baseline = centerY - symbolBaselineOffset
                                    drawContext.canvas.nativeCanvas.drawText(
                                        symbol,
                                        centerX + symbolShadowOffset,
                                        baseline + symbolShadowOffset,
                                        symbolShadowPaint
                                    )
                                    drawContext.canvas.nativeCanvas.drawText(
                                        symbol,
                                        centerX,
                                        baseline,
                                        symbolPaint
                                    )
                                }
                                segment++
                            }

                            var boundary = 1
                            val fullSegments = fill.toInt().coerceAtMost(segmentLimit)
                            while (boundary < fullSegments) {
                                val boundaryY = innerBottom - boundary * segmentHeight
                                val segmentColor = liquidColors[tube[boundary - 1] % liquidColors.size]
                                val surfaceTop = boundaryY - liquidSurfaceHeight / 2f
                                drawOval(
                                    brush = liquidSurfaceBrushes[tube[boundary - 1] % liquidColors.size],
                                    topLeft = Offset(innerLeft, surfaceTop),
                                    size = Size(innerWidth, liquidSurfaceHeight)
                                )
                                drawArc(
                                    color = segmentColor.lightened(0.45f).copy(alpha = 0.60f),
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = Offset(innerLeft, surfaceTop),
                                    size = Size(innerWidth, liquidSurfaceHeight),
                                    style = liquidSurfaceRimStroke
                                )
                                boundary++
                            }

                            if (fill > 0f && segmentLimit > 0) {
                                val topIndex = minOf((fill - 0.001f).toInt(), segmentLimit - 1)
                                val topY = innerBottom - fill * segmentHeight
                                val topLeft = Offset(innerLeft, topY - liquidSurfaceHeight / 2f)
                                val capSize = Size(innerWidth, liquidSurfaceHeight)
                                val capColor = liquidColors[tube[topIndex] % liquidColors.size]
                                drawOval(
                                    color = capColor.lightened(0.30f),
                                    topLeft = topLeft,
                                    size = capSize
                                )
                                drawOval(
                                    color = Color.White.copy(alpha = 0.70f),
                                    topLeft = topLeft,
                                    size = capSize,
                                    style = liquidTopRimStroke
                                )
                                drawArc(
                                    color = capColor.lightened(0.42f).copy(alpha = 0.88f),
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = capSize,
                                    style = liquidSurfaceRimStroke
                                )
                            }

                            val bubbleProgress = if (animationsEnabled) bubbleRise.value else 0f
                            var bubbleIndex = 0
                            while (bubbleIndex < bubbleDrawSpecs.size) {
                                val bubble = bubbleDrawSpecs[bubbleIndex]
                                if (bubble.segment < fill) {
                                    val segmentBottom = innerBottom - bubble.segment * segmentHeight
                                    val filledHeight = segmentHeight *
                                        (fill - bubble.segment).coerceIn(0f, 1f)
                                    val cycle = if (animationsEnabled) {
                                        (bubble.restingY + bubbleProgress + bubble.phase) % 1f
                                    } else {
                                        bubble.restingY
                                    }
                                    val center = Offset(
                                        innerLeft + innerWidth * bubble.x,
                                        segmentBottom - filledHeight * cycle
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.12f),
                                        radius = bubble.radius,
                                        center = center
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.50f),
                                        radius = bubble.radius,
                                        center = center,
                                        style = bubbleRimStroke
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.90f),
                                        radius = bubble.radius * 0.30f,
                                        center = Offset(
                                            center.x - bubble.radius * 0.34f,
                                            center.y - bubble.radius * 0.34f
                                        )
                                    )
                                }
                                bubbleIndex++
                            }
                        }

                        liquidOutlinePath.reset()
                        if (fill > 0f && segmentLimit > 0) {
                            val topY = innerBottom - fill * segmentHeight
                            val innerRadius = innerWidth / 2f
                            liquidOutlinePath.moveTo(innerLeft, topY)
                            liquidOutlinePath.quadraticTo(
                                innerLeft + innerWidth / 2f,
                                topY - liquidSurfaceHeight,
                                innerRight,
                                topY
                            )
                            liquidOutlinePath.lineTo(innerRight, innerBottom - innerRadius)
                            liquidOutlinePath.quadraticTo(
                                innerRight,
                                innerBottom,
                                innerRight - innerRadius,
                                innerBottom
                            )
                            liquidOutlinePath.lineTo(innerLeft + innerRadius, innerBottom)
                            liquidOutlinePath.quadraticTo(
                                innerLeft,
                                innerBottom,
                                innerLeft,
                                innerBottom - innerRadius
                            )
                            liquidOutlinePath.lineTo(innerLeft, topY)
                            liquidOutlinePath.close()
                            val edgeColor = liquidColors[tube.first() % liquidColors.size]
                                .lightened(0.32f)
                            drawPath(
                                liquidOutlinePath,
                                edgeColor.copy(alpha = 0.112f),
                                style = liquidGlowOuterStroke
                            )
                            drawPath(
                                liquidOutlinePath,
                                edgeColor.copy(alpha = 0.21f),
                                style = liquidGlowMiddleStroke
                            )
                            drawPath(
                                liquidOutlinePath,
                                edgeColor.copy(alpha = 0.392f),
                                style = liquidGlowInnerStroke
                            )
                            drawPath(
                                liquidOutlinePath,
                                edgeColor.copy(alpha = 0.5f),
                                style = liquidGlowCoreStroke
                            )
                        }

                        drawRoundRect(
                            brush = leftStreakBrush,
                            topLeft = Offset(
                                bodyLeft + bodyWidth * 0.17f,
                                bodyTop + with(densityScale) { 8.dp.toPx() }
                            ),
                            size = Size(
                                bodyWidth * 0.10f,
                                bodyHeight * 0.74f
                            ),
                            cornerRadius = CornerRadius(bodyWidth * 0.05f, bodyWidth * 0.05f)
                        )
                        drawRoundRect(
                            brush = wideStreakBrush,
                            topLeft = Offset(
                                wideStreakLeft,
                                bodyTop + with(densityScale) { 10.dp.toPx() }
                            ),
                            size = Size(
                                wideStreakWidth,
                                bodyHeight * 0.70f
                            ),
                            cornerRadius = CornerRadius(bodyWidth * 0.12f, bodyWidth * 0.12f)
                        )
                        drawRoundRect(
                            brush = rightStreakBrush,
                            topLeft = Offset(
                                bodyRight - bodyWidth * 0.10f,
                                bodyTop + with(densityScale) { 12.dp.toPx() }
                            ),
                            size = Size(
                                bodyWidth * 0.04f,
                                bodyHeight * 0.68f
                            ),
                            cornerRadius = CornerRadius(bodyWidth * 0.02f, bodyWidth * 0.02f)
                        )
                        drawPath(bodyPath, borderColor, style = outerStroke)
                        if (baseColor != null && fill > 0f) {
                            val liquidTop = innerBottom - fill * segmentHeight
                            val liquidRimTint = baseColor.lightened(0.25f).copy(alpha = 0.35f)
                            val tintStrokeWidth = with(densityScale) { 1.4.dp.toPx() }
                            val wallBottom = bodyBottom - bodyRadius
                            drawLine(
                                color = liquidRimTint,
                                start = Offset(bodyLeft, liquidTop),
                                end = Offset(bodyLeft, wallBottom),
                                strokeWidth = tintStrokeWidth,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = liquidRimTint,
                                start = Offset(bodyRight, liquidTop),
                                end = Offset(bodyRight, wallBottom),
                                strokeWidth = tintStrokeWidth,
                                cap = StrokeCap.Round
                            )
                        }

                        val lipTopLeft = Offset(lipLeft, lipTop)
                        drawOval(
                            color = Color.White.copy(alpha = 0.10f),
                            topLeft = lipTopLeft,
                            size = lipSize
                        )
                        drawOval(
                            color = Color(0xFF101427).copy(alpha = 0.62f),
                            topLeft = Offset(
                                lipLeft + with(densityScale) { 4.dp.toPx() },
                                lipTop + with(densityScale) { 2.dp.toPx() }
                            ),
                            size = Size(
                                lipWidth - with(densityScale) { 8.dp.toPx() },
                                lipHeight - with(densityScale) { 4.dp.toPx() }
                            )
                        )
                        drawOval(
                            color = Color.White.copy(alpha = 0.72f),
                            topLeft = lipTopLeft,
                            size = lipSize,
                            style = outerStroke
                        )
                        drawOval(
                            color = Color.White.copy(alpha = 0.22f),
                            topLeft = Offset(
                                lipLeft + with(densityScale) { 5.dp.toPx() },
                                lipTop + with(densityScale) { 3.dp.toPx() }
                            ),
                            size = Size(
                                lipWidth - with(densityScale) { 10.dp.toPx() },
                                lipHeight - with(densityScale) { 6.dp.toPx() }
                            ),
                            style = innerStroke
                        )

                        if (completed && sparkle.value < 1f) {
                            val progress = sparkle.value
                            var sparkleIndex = 0
                            while (sparkleIndex < sparkleSpecs.size) {
                                val spec = sparkleSpecs[sparkleIndex]
                                val localProgress = (
                                    (progress - spec.phase * 0.18f) / (1f - spec.phase * 0.18f)
                                    ).coerceIn(0f, 1f)
                                val alpha = (1f - localProgress).coerceIn(0f, 1f)
                                val center = Offset(
                                    size.width * spec.x,
                                    size.height * spec.y -
                                        with(densityScale) { 7.dp.toPx() } * localProgress
                                )
                                val radius = spec.size * sparkleRadiusScale *
                                    (0.7f + localProgress * 0.6f)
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
                                sparkleIndex++
                            }
                        }
                    }
                }
        ) {}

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
