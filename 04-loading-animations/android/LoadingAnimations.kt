package ir.brazandeh.funnycode.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class LoaderSurfaceTheme { DARK, LIGHT, YELLOW }

enum class LoadingAnimationType(
    val title: String,
    val defaultTheme: LoaderSurfaceTheme,
) {
    DUAL_RING("Dual Ring", LoaderSurfaceTheme.DARK),
    WAVE_DOTS("Wave Dots", LoaderSurfaceTheme.LIGHT),
    HOURGLASS("Hourglass", LoaderSurfaceTheme.DARK),
    PROGRESS_RING("Progress Ring", LoaderSurfaceTheme.LIGHT),
    STRIPED_BAR("Striped Bar", LoaderSurfaceTheme.DARK),
    HEARTBEAT("Heartbeat", LoaderSurfaceTheme.DARK),
    SQUARE_GRID("Square Grid", LoaderSurfaceTheme.LIGHT),
    NEWTON_CRADLE("Newton Cradle", LoaderSurfaceTheme.DARK),
    CLOCK_SPIN("Clock Spin", LoaderSurfaceTheme.YELLOW),
    TWIN_SQUARES("Twin Squares", LoaderSurfaceTheme.DARK),
    STACKING_BLOCKS("Stacking Blocks", LoaderSurfaceTheme.LIGHT),
    WIFI_SIGNAL("Wi-Fi Signal", LoaderSurfaceTheme.DARK),
    DOWNLOAD_ARROW("Download Arrow", LoaderSurfaceTheme.LIGHT),
    SNAKE_PATH("Snake Path", LoaderSurfaceTheme.DARK),
    SEARCH_LENS("Search Lens", LoaderSurfaceTheme.LIGHT),
    TRIANGLE_TRACE("Triangle Trace", LoaderSurfaceTheme.DARK),
    ELLIPSIS_TEXT("Ellipsis Text", LoaderSurfaceTheme.DARK),
    COUNTDOWN("Countdown", LoaderSurfaceTheme.YELLOW),
    CUBE_3D("3D Cube", LoaderSurfaceTheme.DARK),
    PROGRESS_STEPS("Progress Steps", LoaderSurfaceTheme.LIGHT),
}

@Composable
fun PlayfulLoader(
    type: LoadingAnimationType,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
    trackColor: Color = secondaryColor.copy(alpha = 0.16f),
    progress: Float? = null,
) {
    when (type) {
        LoadingAnimationType.DUAL_RING -> DualRingLoader(modifier, size, primaryColor, secondaryColor)
        LoadingAnimationType.WAVE_DOTS -> WaveDotsLoader(modifier, size, secondaryColor)
        LoadingAnimationType.HOURGLASS -> HourglassLoader(modifier, size, primaryColor, secondaryColor)
        LoadingAnimationType.PROGRESS_RING -> ProgressRingLoader(modifier, size, secondaryColor, trackColor, progress)
        LoadingAnimationType.STRIPED_BAR -> StripedBarLoader(modifier, size, primaryColor, trackColor)
        LoadingAnimationType.HEARTBEAT -> HeartbeatLoader(modifier, size, primaryColor, trackColor)
        LoadingAnimationType.SQUARE_GRID -> SquareGridLoader(modifier, size, primaryColor, secondaryColor)
        LoadingAnimationType.NEWTON_CRADLE -> NewtonCradleLoader(modifier, size, primaryColor, secondaryColor, trackColor)
        LoadingAnimationType.CLOCK_SPIN -> ClockSpinLoader(modifier, size, secondaryColor)
        LoadingAnimationType.TWIN_SQUARES -> TwinSquaresLoader(modifier, size, primaryColor, secondaryColor)
        LoadingAnimationType.STACKING_BLOCKS -> StackingBlocksLoader(modifier, size, primaryColor, secondaryColor)
        LoadingAnimationType.WIFI_SIGNAL -> WifiSignalLoader(modifier, size, primaryColor, trackColor)
        LoadingAnimationType.DOWNLOAD_ARROW -> DownloadArrowLoader(modifier, size, secondaryColor)
        LoadingAnimationType.SNAKE_PATH -> SnakePathLoader(modifier, size, primaryColor, secondaryColor, trackColor)
        LoadingAnimationType.SEARCH_LENS -> SearchLensLoader(modifier, size, primaryColor, secondaryColor)
        LoadingAnimationType.TRIANGLE_TRACE -> TriangleTraceLoader(modifier, size, primaryColor, trackColor)
        LoadingAnimationType.ELLIPSIS_TEXT -> EllipsisTextLoader(modifier, size, primaryColor, secondaryColor)
        LoadingAnimationType.COUNTDOWN -> CountdownLoader(modifier, size, secondaryColor, trackColor)
        LoadingAnimationType.CUBE_3D -> Cube3DLoader(modifier, size, primaryColor)
        LoadingAnimationType.PROGRESS_STEPS -> ProgressStepsLoader(modifier, size, primaryColor, secondaryColor, trackColor)
    }
}

/* 1. Dual Ring */
@Composable
fun DualRingLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "dual_ring")
    val outerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "outer"
    )
    val innerAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "inner"
    )

    Canvas(modifier = modifier.size(size)) {
        val stroke = this.size.minDimension * 0.085f
        val pad = stroke / 2f
        drawArc(
            color = secondaryColor,
            startAngle = outerAngle,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = Size(this.size.width - stroke, this.size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        val innerPad = this.size.minDimension * 0.22f
        drawArc(
            color = primaryColor,
            startAngle = innerAngle,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(innerPad, innerPad),
            size = Size(this.size.width - innerPad * 2f, this.size.height - innerPad * 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}

/* 2. Wave Dots */
@Composable
fun WaveDotsLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "wave_dots")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "phase"
    )

    Canvas(modifier = modifier.size(size)) {
        val count = 7
        val radius = this.size.minDimension * 0.055f
        val spacing = this.size.width / (count + 1)
        val centerY = this.size.height / 2f
        val amp = this.size.height * 0.14f

        for (i in 0 until count) {
            val y = centerY + sin(phase - i * 0.65f) * amp
            drawCircle(
                color = color,
                radius = radius,
                center = Offset(spacing * (i + 1), y)
            )
        }
    }
}

/* 3. Hourglass */
@Composable
fun HourglassLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "hourglass")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "hg"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val rotation = if (progress > 0.78f) ((progress - 0.78f) / 0.22f) * 180f else 0f
        val drain = (progress / 0.72f).coerceIn(0f, 1f)

        rotate(rotation, pivot = Offset(w / 2f, h / 2f)) {
            val left = w * 0.24f
            val right = w * 0.76f
            val top = h * 0.12f
            val bottom = h * 0.88f
            val midX = w * 0.5f
            val midY = h * 0.5f

            val stroke = w * 0.055f
            drawLine(secondaryColor, Offset(w * 0.18f, top), Offset(w * 0.82f, top), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(secondaryColor, Offset(w * 0.18f, bottom), Offset(w * 0.82f, bottom), strokeWidth = stroke, cap = StrokeCap.Round)

            val framePath = Path().apply {
                moveTo(left, top)
                lineTo(left, h * 0.26f)
                lineTo(midX - w * 0.03f, midY)
                lineTo(left, h * 0.74f)
                lineTo(left, bottom)
                moveTo(right, top)
                lineTo(right, h * 0.26f)
                lineTo(midX + w * 0.03f, midY)
                lineTo(right, h * 0.74f)
                lineTo(right, bottom)
            }
            drawPath(framePath, secondaryColor, style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Top sand
            val topSandScale = 1f - drain
            if (topSandScale > 0.05f) {
                val topY = midY - (midY - h * 0.20f) * topSandScale
                val halfW = (w * 0.20f) * topSandScale
                val sandTop = Path().apply {
                    moveTo(midX - halfW, topY)
                    lineTo(midX + halfW, topY)
                    lineTo(midX, midY - stroke * 0.4f)
                    close()
                }
                drawPath(sandTop, primaryColor)
            }

            // Stream
            if (drain < 0.96f) {
                drawLine(primaryColor, Offset(midX, midY), Offset(midX, bottom - stroke), strokeWidth = stroke * 0.45f)
            }

            // Bottom sand
            val botHeight = (h * 0.24f) * drain
            val botSand = Path().apply {
                moveTo(left + stroke, bottom - stroke * 0.5f)
                lineTo(right - stroke, bottom - stroke * 0.5f)
                lineTo(midX, bottom - stroke * 0.5f - botHeight)
                close()
            }
            drawPath(botSand, primaryColor)
        }
    }
}

/* 4. Progress Ring */
@Composable
fun ProgressRingLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = Color.White,
    trackColor: Color = color.copy(alpha = 0.16f),
    progress: Float? = null,
) {
    val transition = rememberInfiniteTransition(label = "progress_ring")
    val autoProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "pct"
    )
    val pct = (progress ?: autoProgress).coerceIn(0f, 1f)

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = this.size.minDimension * 0.09f
            val pad = stroke / 2f
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(width = stroke)
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * pct,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "${(pct * 100).toInt()}%",
            color = color,
            fontSize = (size.value * 0.22f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/* 5. Striped Bar */
@Composable
fun StripedBarLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    trackColor: Color = Color.White.copy(alpha = 0.16f),
) {
    val transition = rememberInfiniteTransition(label = "striped_bar")
    val stripeShift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing)),
        label = "shift"
    )
    val widthFrac by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "width"
    )

    Canvas(
        modifier = modifier
            .size(width = size, height = size * 0.26f)
    ) {
        val r = this.size.height / 2f
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(r, r)
        )
        val canvasHeight = this.size.height
        val fillW = this.size.width * widthFrac
        val fillPath = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 0f,
                    top = 0f,
                    right = fillW,
                    bottom = canvasHeight,
                    cornerRadius = CornerRadius(r, r)
                )
            )
        }
        clipPath(fillPath) {
            drawRect(color = primaryColor, size = Size(fillW, this.size.height))
            val stripeStep = this.size.height * 0.85f
            val offset = stripeShift * stripeStep
            var x = -this.size.height + offset
            while (x < fillW + this.size.height) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.25f),
                    start = Offset(x, this.size.height),
                    end = Offset(x + this.size.height * 0.7f, 0f),
                    strokeWidth = stripeStep * 0.38f
                )
                x += stripeStep
            }
        }
    }
}

/* 6. Heartbeat */
@Composable
fun HeartbeatLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    trackColor: Color = Color.White.copy(alpha = 0.18f),
) {
    val transition = rememberInfiniteTransition(label = "heartbeat")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "hb"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val baseY = h * 0.55f
        val path = Path().apply {
            moveTo(0f, baseY)
            lineTo(w * 0.28f, baseY)
            lineTo(w * 0.37f, h * 0.22f)
            lineTo(w * 0.46f, h * 0.84f)
            lineTo(w * 0.54f, h * 0.40f)
            lineTo(w * 0.60f, baseY)
            lineTo(w, baseY)
        }
        val stroke = w * 0.048f
        drawPath(path, trackColor, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val measure = PathMeasure()
        measure.setPath(path, false)
        val total = measure.length
        val segLen = total * 0.32f
        val start = (phase * (total + segLen)) - segLen
        val end = start + segLen
        val segment = Path()
        measure.getSegment(start.coerceAtLeast(0f), end.coerceAtMost(total), segment, true)
        drawPath(segment, primaryColor, style = Stroke(width = stroke * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/* 7. Square Grid */
@Composable
fun SquareGridLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "square_grid")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "grid"
    )
    val order = listOf(0, 1, 2, 5, 8, 7, 6, 3)

    Canvas(modifier = modifier.size(size)) {
        val grid = this.size.minDimension * 0.72f
        val startX = (this.size.width - grid) / 2f
        val startY = (this.size.height - grid) / 2f
        val gap = grid * 0.09f
        val cell = (grid - gap * 2f) / 3f
        val radius = CornerRadius(cell * 0.2f, cell * 0.2f)

        for (idx in 0 until 9) {
            val row = idx / 3
            val col = idx % 3
            val cx = startX + col * (cell + gap)
            val cy = startY + row * (cell + gap)
            if (idx == 4) {
                drawRoundRect(primaryColor, Offset(cx, cy), Size(cell, cell), radius)
            } else {
                val ringIdx = order.indexOf(idx)
                val dist = abs(((phase - ringIdx + 8f) % 8f))
                val scale = if (dist < 1.3f) 0.38f + 0.62f * (dist / 1.3f) else 1f
                val alpha = if (dist < 1.3f) 0.25f + 0.75f * (dist / 1.3f) else 1f
                val s = cell * scale
                val pad = (cell - s) / 2f
                drawRoundRect(
                    color = secondaryColor.copy(alpha = alpha),
                    topLeft = Offset(cx + pad, cy + pad),
                    size = Size(s, s),
                    cornerRadius = radius
                )
            }
        }
    }
}

/* 8. Newton Cradle */
@Composable
fun NewtonCradleLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
    trackColor: Color = secondaryColor.copy(alpha = 0.25f),
) {
    val transition = rememberInfiniteTransition(label = "newton")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "swing"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val topY = h * 0.14f
        val ropeLen = h * 0.56f
        val ballR = w * 0.068f
        val spacing = ballR * 2.1f
        val centerX = w / 2f

        drawLine(secondaryColor, Offset(w * 0.16f, topY), Offset(w * 0.84f, topY), strokeWidth = h * 0.045f, cap = StrokeCap.Round)

        val rawSin = sin(phase)
        val leftAngle = if (rawSin > 0f) rawSin * 0.55f else 0f
        val rightAngle = if (rawSin < 0f) rawSin * 0.55f else 0f

        for (i in 0 until 5) {
            val anchorX = centerX + (i - 2) * spacing
            val angle = when (i) {
                0 -> leftAngle
                4 -> rightAngle
                else -> 0f
            }
            val bx = anchorX - sin(angle) * ropeLen
            val by = topY + cos(angle) * ropeLen
            drawLine(trackColor, Offset(anchorX, topY), Offset(bx, by), strokeWidth = 2f)
            drawCircle(primaryColor, radius = ballR, center = Offset(bx, by))
        }
    }
}

/* 9. Clock Spin */
@Composable
fun ClockSpinLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "clock")
    val minuteAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "min"
    )
    val hourAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4800, easing = LinearEasing)),
        label = "hr"
    )

    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension * 0.39f
        val stroke = this.size.minDimension * 0.06f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color, radius = r, center = center, style = Stroke(width = stroke))

        rotate(minuteAngle, pivot = center) {
            drawLine(color, center, Offset(center.x, center.y - r * 0.68f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
        rotate(hourAngle, pivot = center) {
            drawLine(color, center, Offset(center.x, center.y - r * 0.45f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}

/* 10. Twin Squares */
@Composable
fun TwinSquaresLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "twin_squares")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "rot"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val outer = this.size.minDimension * 0.62f
        val inner = this.size.minDimension * 0.28f
        val stroke = this.size.minDimension * 0.075f

        rotate(angle, pivot = center) {
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(center.x - outer / 2f, center.y - outer / 2f),
                size = Size(outer, outer),
                cornerRadius = CornerRadius(outer * 0.16f, outer * 0.16f),
                style = Stroke(width = stroke)
            )
        }
        rotate(-angle, pivot = center) {
            drawRoundRect(
                color = secondaryColor,
                topLeft = Offset(center.x - inner / 2f, center.y - inner / 2f),
                size = Size(inner, inner),
                cornerRadius = CornerRadius(inner * 0.2f, inner * 0.2f)
            )
        }
    }
}

/* 11. Stacking Blocks */
@Composable
fun StackingBlocksLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "stacking_blocks")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "swap"
    )

    Canvas(modifier = modifier.size(size)) {
        val bw = this.size.width * 0.56f
        val bh = this.size.height * 0.16f
        val cx = (this.size.width - bw) / 2f
        val topY = this.size.height * 0.24f
        val botY = this.size.height * 0.62f
        val shiftX = this.size.width * 0.16f

        val (x1, y1, x2, y2) = when {
            t < 0.25f -> {
                val p = t / 0.25f
                listOf(cx + shiftX * p, topY, cx - shiftX * p, botY)
            }
            t < 0.50f -> {
                val p = (t - 0.25f) / 0.25f
                listOf(cx + shiftX, topY + (botY - topY) * p, cx - shiftX, botY - (botY - topY) * p)
            }
            t < 0.75f -> {
                val p = (t - 0.50f) / 0.25f
                listOf(cx + shiftX * (1f - p), botY, cx - shiftX * (1f - p), topY)
            }
            else -> listOf(cx, botY, cx, topY)
        }

        val r = CornerRadius(bh * 0.35f, bh * 0.35f)
        drawRoundRect(secondaryColor, Offset(x1, y1), Size(bw, bh), r)
        drawRoundRect(primaryColor, Offset(x2, y2), Size(bw, bh), r)
    }
}

/* 12. Wi-Fi Signal */
@Composable
fun WifiSignalLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    trackColor: Color = Color.White.copy(alpha = 0.2f),
) {
    val transition = rememberInfiniteTransition(label = "wifi")
    val step by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "arc"
    )

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height * 0.76f
        val stroke = this.size.minDimension * 0.065f

        drawCircle(primaryColor, radius = stroke * 0.85f, center = Offset(cx, cy))

        for (i in 1..3) {
            val r = this.size.minDimension * (0.18f * i)
            val active = step >= i
            drawArc(
                color = if (active) primaryColor else trackColor,
                startAngle = -135f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
    }
}

/* 13. Download Arrow */
@Composable
fun DownloadArrowLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "download")
    val offset by transition.animateFloat(
        initialValue = -0.07f,
        targetValue = 0.07f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "bounce"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.065f

        val tray = Path().apply {
            moveTo(w * 0.20f, h * 0.62f)
            lineTo(w * 0.20f, h * 0.80f)
            lineTo(w * 0.80f, h * 0.80f)
            lineTo(w * 0.80f, h * 0.62f)
        }
        drawPath(tray, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val dy = h * offset
        val cx = w * 0.5f
        drawLine(color, Offset(cx, h * 0.20f + dy), Offset(cx, h * 0.60f + dy), strokeWidth = stroke, cap = StrokeCap.Round)
        val arrowHead = Path().apply {
            moveTo(w * 0.34f, h * 0.46f + dy)
            lineTo(cx, h * 0.61f + dy)
            lineTo(w * 0.66f, h * 0.46f + dy)
        }
        drawPath(arrowHead, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/* 14. Snake Path */
@Composable
fun SnakePathLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
    trackColor: Color = secondaryColor.copy(alpha = 0.16f),
) {
    val pathOrder = listOf(0, 1, 2, 3, 7, 11, 15, 14, 13, 12, 8, 4, 5, 6, 10, 9)
    val transition = rememberInfiniteTransition(label = "snake")
    val headProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = pathOrder.size.toFloat(),
        animationSpec = infiniteRepeatable(tween(1700, easing = LinearEasing)),
        label = "head"
    )

    Canvas(modifier = modifier.size(size)) {
        val grid = this.size.minDimension * 0.76f
        val startX = (this.size.width - grid) / 2f
        val startY = (this.size.height - grid) / 2f
        val step = grid / 3f
        val r = this.size.minDimension * 0.055f
        val headIdx = headProgress.toInt() % pathOrder.size

        for (cell in 0 until 16) {
            val row = cell / 4
            val col = cell % 4
            val cx = startX + col * step
            val cy = startY + row * step

            val tailPos = (0..3).firstOrNull { t ->
                pathOrder[(headIdx - t + pathOrder.size) % pathOrder.size] == cell
            }
            val color = when (tailPos) {
                0 -> primaryColor
                1 -> secondaryColor.copy(alpha = 0.9f)
                2 -> secondaryColor.copy(alpha = 0.55f)
                3 -> secondaryColor.copy(alpha = 0.28f)
                else -> trackColor
            }
            drawCircle(color, radius = if (tailPos == 0) r * 1.18f else r, center = Offset(cx, cy))
        }
    }
}

/* 15. Search Lens */
@Composable
fun SearchLensLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "search")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "orbit"
    )

    Canvas(modifier = modifier.size(size)) {
        val ox = cos(angle) * this.size.width * 0.07f
        val oy = sin(angle) * this.size.height * 0.07f
        val cx = this.size.width * 0.43f + ox
        val cy = this.size.height * 0.43f + oy
        val r = this.size.minDimension * 0.21f
        val stroke = this.size.minDimension * 0.065f

        drawCircle(primaryColor.copy(alpha = 0.45f), radius = r, center = Offset(cx, cy))
        drawCircle(secondaryColor, radius = r, center = Offset(cx, cy), style = Stroke(width = stroke))
        val hStart = Offset(cx + r * 0.71f, cy + r * 0.71f)
        val hEnd = Offset(cx + r * 1.45f, cy + r * 1.45f)
        drawLine(secondaryColor, hStart, hEnd, strokeWidth = stroke * 1.15f, cap = StrokeCap.Round)
    }
}

/* 16. Triangle Trace */
@Composable
fun TriangleTraceLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    trackColor: Color = Color.White.copy(alpha = 0.18f),
) {
    val transition = rememberInfiniteTransition(label = "triangle")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "tri"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.16f)
            lineTo(w * 0.85f, h * 0.80f)
            lineTo(w * 0.15f, h * 0.80f)
            close()
        }
        val stroke = w * 0.065f
        drawPath(path, trackColor, style = Stroke(width = stroke, join = StrokeJoin.Round))

        val measure = PathMeasure()
        measure.setPath(path, true)
        val total = measure.length
        val segLen = total * 0.34f
        val start = phase * total
        val end = start + segLen
        val seg = Path()
        if (end <= total) {
            measure.getSegment(start, end, seg, true)
        } else {
            measure.getSegment(start, total, seg, true)
            measure.getSegment(0f, end - total, seg, true)
        }
        drawPath(seg, primaryColor, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/* 17. Ellipsis Text */
@Composable
fun EllipsisTextLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "ellipsis")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "dots"
    )

    Row(
        modifier = modifier.height(size),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = "Loading",
            color = secondaryColor,
            fontSize = (size.value * 0.24f).sp,
            fontWeight = FontWeight.Bold
        )
        for (i in 0 until 3) {
            val active = abs(phase - i) < 0.7f
            Box(
                modifier = Modifier
                    .size((size.value * 0.085f).dp)
                    .clip(RoundedCornerShape(50))
                    .background(primaryColor.copy(alpha = if (active) 1f else 0.35f))
            )
        }
    }
}

/* 18. Countdown */
@Composable
fun CountdownLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = Color.White,
    trackColor: Color = color.copy(alpha = 0.2f),
) {
    val transition = rememberInfiniteTransition(label = "countdown")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "cd"
    )
    val count = 3 - progress.toInt().coerceIn(0, 2)
    val angle = (progress % 1f) * 360f

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = this.size.minDimension * 0.085f
            val pad = stroke / 2f
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(width = stroke)
            )
            drawArc(
                color = color,
                startAngle = -90f + angle,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = count.toString(),
            color = color,
            fontSize = (size.value * 0.34f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

/* 19. 3D Cube */
@Composable
fun Cube3DLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = Color(0xFFFFE600),
) {
    val transition = rememberInfiniteTransition(label = "cube3d")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "rot"
    )

    val vertices = listOf(
        floatArrayOf(-1f, -1f, -1f), floatArrayOf(1f, -1f, -1f),
        floatArrayOf(1f, 1f, -1f), floatArrayOf(-1f, 1f, -1f),
        floatArrayOf(-1f, -1f, 1f), floatArrayOf(1f, -1f, 1f),
        floatArrayOf(1f, 1f, 1f), floatArrayOf(-1f, 1f, 1f),
    )
    val edges = listOf(
        0 to 1, 1 to 2, 2 to 3, 3 to 0,
        4 to 5, 5 to 6, 6 to 7, 7 to 4,
        0 to 4, 1 to 5, 2 to 6, 3 to 7
    )

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val cosY = cos(angle)
        val sinY = sin(angle)
        val cosX = cos(angle * 0.6f)
        val sinX = sin(angle * 0.6f)
        val scaleBase = this.size.minDimension * 0.24f

        val projected = vertices.map { (x, y, z) ->
            val x1 = x * cosY - z * sinY
            val z1 = x * sinY + z * cosY
            val y1 = y * cosX - z1 * sinX
            val z2 = y * sinX + z1 * cosX
            val perspective = 3.2f / (3.2f + z2 * 0.45f)
            Offset(cx + x1 * scaleBase * perspective, cy + y1 * scaleBase * perspective)
        }

        val stroke = this.size.minDimension * 0.045f
        edges.forEach { (a, b) ->
            drawLine(color, projected[a], projected[b], strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}

/* 20. Progress Steps */
@Composable
fun ProgressStepsLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color = Color(0xFFFFE600),
    secondaryColor: Color = Color.White,
    trackColor: Color = secondaryColor.copy(alpha = 0.2f),
) {
    val transition = rememberInfiniteTransition(label = "steps")
    val stepProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "step"
    )
    val activeStep = stepProgress.toInt().coerceIn(0, 3)

    Canvas(modifier = modifier.size(size)) {
        val cy = this.size.height / 2f
        val pad = this.size.width * 0.14f
        val usableW = this.size.width - pad * 2f
        val spacing = usableW / 3f
        val r = this.size.minDimension * 0.085f
        val stroke = this.size.minDimension * 0.045f

        for (i in 0 until 3) {
            val x1 = pad + i * spacing
            val x2 = pad + (i + 1) * spacing
            drawLine(
                color = if (i < activeStep) secondaryColor else trackColor,
                start = Offset(x1, cy),
                end = Offset(x2, cy),
                strokeWidth = stroke
            )
        }

        for (i in 0 until 4) {
            val cx = pad + i * spacing
            val isDoneOrActive = i <= activeStep
            if (isDoneOrActive) {
                drawCircle(primaryColor, radius = r, center = Offset(cx, cy))
            }
            drawCircle(
                color = secondaryColor,
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = stroke)
            )
        }
    }
}

/* Showcase Gallery */
@Composable
fun LoadingAnimationsGallery(
    modifier: Modifier = Modifier,
    onSelect: ((LoadingAnimationType) -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(LoadingAnimationType.entries) { index, type ->
            val bg: Color
            val primary: Color
            val secondary: Color
            val track: Color
            val labelColor: Color

            when (type.defaultTheme) {
                LoaderSurfaceTheme.DARK -> {
                    bg = Color(0xFF141416)
                    primary = Color(0xFFFFE600)
                    secondary = Color.White
                    track = Color.White.copy(alpha = 0.16f)
                    labelColor = Color.White.copy(alpha = 0.78f)
                }
                LoaderSurfaceTheme.LIGHT -> {
                    bg = Color(0xFFF5F3EC)
                    primary = Color(0xFFFFE600)
                    secondary = Color(0xFF141416)
                    track = Color(0xFF141416).copy(alpha = 0.14f)
                    labelColor = Color(0xFF141416).copy(alpha = 0.78f)
                }
                LoaderSurfaceTheme.YELLOW -> {
                    bg = Color(0xFFFFE600)
                    primary = Color(0xFF141416)
                    secondary = Color(0xFF141416)
                    track = Color(0xFF141416).copy(alpha = 0.2f)
                    labelColor = Color(0xFF141416).copy(alpha = 0.85f)
                }
            }

            Column(
                modifier = Modifier
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .clickable(enabled = onSelect != null) { onSelect?.invoke(type) }
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(2.dp))
                PlayfulLoader(
                    type = type,
                    size = 64.dp,
                    primaryColor = primary,
                    secondaryColor = secondary,
                    trackColor = track
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = type.title,
                        color = labelColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        color = labelColor.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0C0E)
@Composable
private fun LoadingAnimationsGalleryPreview() {
    LoadingAnimationsGallery()
}
