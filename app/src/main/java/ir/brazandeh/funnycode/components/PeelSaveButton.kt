package ir.brazandeh.funnycode.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private val SaveBlueTop = Color(0xFF3B7BFF)
private val SaveBlueBottom = Color(0xFF2563EB)
private val Slate200 = Color(0xFFE2E8F0)
private val Slate300 = Color(0xFFCBD5E1)
private val Slate400 = Color(0xFF94A3B8)
private val Slate500 = Color(0xFF64748B)
private val Slate900 = Color(0xFF0F172A)

/**
 * A tactile "Save" button covered by a translucent protective film.
 * Dragging the right pull-tab to the left peels back the film; once removed,
 * tapping the button triggers [onSave] and morphs the label from "Save" to "Saved".
 */
@Composable
fun PeelSaveButton(
    modifier: Modifier = Modifier,
    onSave: () -> Unit = {}
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val btnWidthDp = 184.dp
    val btnHeightDp = 72.dp
    val btnWidthPx = with(density) { btnWidthDp.toPx() }
    val btnHeightPx = with(density) { btnHeightDp.toPx() }

    val tabWidthDp = 18.dp
    val tabHeightDp = 24.dp
    val tabTouchSizeDp = 48.dp

    var isDragging by remember { mutableStateOf(false) }
    var isPeeled by remember { mutableStateOf(false) }
    var isSaved by remember { mutableStateOf(false) }

    val tabX = remember { Animatable(btnWidthPx) }
    val filmAlpha = remember { Animatable(1f) }
    val filmOffsetX = remember { Animatable(0f) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val buttonScale by animateFloatAsState(
        targetValue = if (isPeeled && isPressed && !isSaved) 0.97f else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "buttonScale"
    )

    val saveLabelAlpha by animateFloatAsState(
        targetValue = if (isSaved) 0f else 1f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "saveLabelAlpha"
    )
    val saveLabelScale by animateFloatAsState(
        targetValue = if (isSaved) 0.94f else 1f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "saveLabelScale"
    )
    val savedLabelAlpha by animateFloatAsState(
        targetValue = if (isSaved) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "savedLabelAlpha"
    )
    val savedLabelScale by animateFloatAsState(
        targetValue = if (isSaved) 1f else 0.94f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "savedLabelScale"
    )

    fun completePeel() {
        if (isPeeled) return
        isPeeled = true
        isDragging = false
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            tabX.animateTo(
                targetValue = -btnWidthPx * 1.1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            launch {
                filmAlpha.animateTo(0f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
            }
            launch {
                val shiftPx = with(density) { -24.dp.toPx() }
                filmOffsetX.animateTo(shiftPx, tween(durationMillis = 220, easing = FastOutSlowInEasing))
            }
        }
    }

    fun resetFilm() {
        scope.launch {
            isPeeled = false
            isSaved = false
            isDragging = false
            filmAlpha.snapTo(1f)
            filmOffsetX.snapTo(0f)
            tabX.snapTo(btnWidthPx)
        }
    }

    val statusText = when {
        isSaved -> "Saved!"
        isPeeled -> "Film removed! Now tap Save"
        else -> "Drag the right tab to the left to peel off the film"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // Interactive Peelable Button Stage
        Box(
            modifier = Modifier.size(width = btnWidthDp, height = btnHeightDp),
            contentAlignment = Alignment.Center
        ) {
            // Save Pill Button
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = buttonScale
                        scaleY = buttonScale
                    }
                    .shadow(
                        elevation = if (isPeeled) 16.dp else 12.dp,
                        shape = CircleShape,
                        ambientColor = SaveBlueBottom.copy(alpha = 0.45f),
                        spotColor = SaveBlueBottom.copy(alpha = if (isPeeled) 0.55f else 0.45f)
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(SaveBlueTop, SaveBlueBottom)
                        )
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = isPeeled && !isSaved,
                        role = Role.Button
                    ) {
                        isSaved = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave()
                    },
                contentAlignment = Alignment.Center
            ) {
                // Subtle top inner highlight (fades out before center, matching CSS inset top highlight)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 1.dp.toPx()
                    val inset = strokeWidth / 2f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.35f),
                            0.45f to Color.Transparent,
                            startY = 0f,
                            endY = size.height
                        ),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                        style = Stroke(width = strokeWidth)
                    )
                }

                Text(
                    text = "Save",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = saveLabelAlpha
                        scaleX = saveLabelScale
                        scaleY = saveLabelScale
                    }
                )
                Text(
                    text = "Saved",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = savedLabelAlpha
                        scaleX = savedLabelScale
                        scaleY = savedLabelScale
                    }
                )
            }

            // Protective Film Layer (adhered surface + peeled flap + pull tab)
            if (filmAlpha.value > 0.01f) {
                val currentTabX = tabX.value
                val clampedTabX = currentTabX.coerceIn(-btnWidthPx * 1.15f, btnWidthPx)
                val draggedDist = btnWidthPx - clampedTabX
                val foldX = (btnWidthPx - draggedDist * 0.5f).coerceAtLeast(0f)
                val flapWidth = (foldX - clampedTabX).coerceAtLeast(0f)
                val isFlapVisible = draggedDist > with(density) { 2.dp.toPx() }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = filmAlpha.value
                            translationX = filmOffsetX.value
                        }
                ) {
                    // Adhered film surface & peeled-back flap drawn on Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cornerRadius = size.height / 2f
                        val pillPath = Path().apply {
                            addRoundRect(
                                RoundRect(
                                    left = 0f,
                                    top = 0f,
                                    right = size.width,
                                    bottom = size.height,
                                    cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                                )
                            )
                        }

                        // 1. Adhered translucent film clipped up to foldX
                        if (foldX > 0f) {
                            clipPath(pillPath) {
                                clipRect(left = 0f, top = 0f, right = foldX, bottom = size.height) {
                                    drawRect(
                                        brush = Brush.linearGradient(
                                            colorStops = arrayOf(
                                                0.00f to Color.White.copy(alpha = 0.14f),
                                                0.28f to Color.White.copy(alpha = 0.32f),
                                                0.44f to Color.White.copy(alpha = 0.08f),
                                                0.68f to Color.White.copy(alpha = 0.24f),
                                                1.00f to Color.White.copy(alpha = 0.06f)
                                            ),
                                            start = Offset.Zero,
                                            end = Offset(size.width, size.height * 0.65f)
                                        )
                                    )
                                    // Subtle top & bottom inner sheen
                                    drawRoundRect(
                                        color = Color.White.copy(alpha = 0.55f),
                                        cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                                        style = Stroke(width = 1.5.dp.toPx())
                                    )
                                }
                            }
                        }

                        // 2. Peeled-back translucent flap folding to the left
                        if (isFlapVisible && flapWidth > 1f) {
                            val flapLeft = foldX - flapWidth
                            val progress = (draggedDist / (btnWidthPx * 2f)).coerceIn(0f, 1f)
                            val subtleScaleY = 1f + sin(progress * PI).toFloat() * 0.04f
                            val flapHeight = size.height * subtleScaleY
                            val flapTop = (size.height - flapHeight) / 2f

                            val leftRadius = cornerRadius.coerceAtMost(flapWidth / 2f)
                            val rightRadius = with(density) { 4.dp.toPx() }.coerceAtMost(flapWidth / 2f)

                            val flapPath = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        left = flapLeft,
                                        top = flapTop,
                                        right = foldX,
                                        bottom = flapTop + flapHeight,
                                        topLeftCornerRadius = CornerRadius(leftRadius, leftRadius),
                                        bottomLeftCornerRadius = CornerRadius(leftRadius, leftRadius),
                                        topRightCornerRadius = CornerRadius(rightRadius, rightRadius),
                                        bottomRightCornerRadius = CornerRadius(rightRadius, rightRadius)
                                    )
                                )
                            }

                            // Soft shadow underneath the peeled flap
                            drawRoundRect(
                                color = Slate900.copy(alpha = 0.14f),
                                topLeft = Offset(flapLeft - 3.dp.toPx(), flapTop + 5.dp.toPx()),
                                size = Size(flapWidth, flapHeight),
                                cornerRadius = CornerRadius(leftRadius, leftRadius)
                            )

                            clipPath(flapPath) {
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.00f to Color.White.copy(alpha = 0.58f),
                                            0.35f to Color(0xFFF1F5F9).copy(alpha = 0.42f),
                                            0.78f to Color.White.copy(alpha = 0.72f),
                                            0.95f to Slate200.copy(alpha = 0.85f),
                                            1.00f to Color.White.copy(alpha = 0.95f)
                                        ),
                                        startX = flapLeft,
                                        endX = foldX
                                    ),
                                    topLeft = Offset(flapLeft, flapTop),
                                    size = Size(flapWidth, flapHeight)
                                )

                                // Fold crease highlight on right edge of flap
                                val creaseWidth = with(density) { 6.dp.toPx() }.coerceAtMost(flapWidth)
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.00f to Color.Transparent,
                                            0.55f to Color.White.copy(alpha = 0.85f),
                                            1.00f to Color(0xFF3B82F6).copy(alpha = 0.25f)
                                        ),
                                        startX = foldX - creaseWidth,
                                        endX = foldX
                                    ),
                                    topLeft = Offset(foldX - creaseWidth, flapTop),
                                    size = Size(creaseWidth, flapHeight)
                                )
                            }

                            drawPath(
                                path = flapPath,
                                color = Color.White.copy(alpha = 0.75f),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }

                    // 3. Draggable Pull Tab (with 48dp invisible touch target)
                    val tabVisualLeftPx = if (!isFlapVisible) {
                        btnWidthPx - with(density) { 2.dp.toPx() }
                    } else {
                        foldX - flapWidth - with(density) { 16.dp.toPx() }
                    }
                    val tabWidthPx = with(density) { tabWidthDp.toPx() }
                    val tabTouchSizePx = with(density) { tabTouchSizeDp.toPx() }
                    val touchOffsetX = (tabVisualLeftPx + tabWidthPx / 2f - tabTouchSizePx / 2f).roundToInt()
                    val touchOffsetY = ((btnHeightPx - tabTouchSizePx) / 2f).roundToInt()

                    val tabShape = if (!isFlapVisible) {
                        RoundedCornerShape(topEndPercent = 50, bottomEndPercent = 50)
                    } else {
                        RoundedCornerShape(topStartPercent = 50, bottomStartPercent = 50)
                    }

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(touchOffsetX, touchOffsetY) }
                            .size(tabTouchSizeDp)
                            .semantics {
                                contentDescription = "Peel protective film to unlock Save button"
                            }
                            .pointerInput(isPeeled) {
                                if (isPeeled) return@pointerInput
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        isDragging = true
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        if (!isDragging || isPeeled) return@detectHorizontalDragGestures
                                        val nextX = (tabX.value + dragAmount).coerceAtMost(btnWidthPx)
                                        scope.launch {
                                            tabX.snapTo(nextX)
                                        }
                                        if (btnWidthPx - nextX >= btnWidthPx * 1.75f) {
                                            completePeel()
                                        }
                                    },
                                    onDragEnd = {
                                        if (!isDragging || isPeeled) return@detectHorizontalDragGestures
                                        isDragging = false
                                        val pulled = btnWidthPx - tabX.value
                                        if (pulled >= btnWidthPx * 0.85f) {
                                            completePeel()
                                        } else {
                                            scope.launch {
                                                tabX.animateTo(
                                                    targetValue = btnWidthPx,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        if (!isDragging || isPeeled) return@detectHorizontalDragGestures
                                        isDragging = false
                                        scope.launch {
                                            tabX.animateTo(
                                                targetValue = btnWidthPx,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = tabWidthDp, height = tabHeightDp)
                                .shadow(
                                    elevation = 3.dp,
                                    shape = tabShape,
                                    ambientColor = Slate900.copy(alpha = 0.14f),
                                    spotColor = Slate900.copy(alpha = 0.14f)
                                )
                                .clip(tabShape)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color.White, Color(0xFFF1F5F9))
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    color = Slate300.copy(alpha = 0.9f),
                                    shape = tabShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 1.5.dp, height = 10.dp)
                                            .clip(CircleShape)
                                            .background(Slate300)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Subtle hint & reset control
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = statusText,
                color = Slate400,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .border(width = 1.dp, color = Slate200, shape = CircleShape)
                    .clickable(role = Role.Button) { resetFilm() }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Reset film",
                    color = Slate500,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
