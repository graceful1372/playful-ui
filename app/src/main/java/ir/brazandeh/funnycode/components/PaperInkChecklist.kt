package ir.brazandeh.funnycode.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Immutable
data class InkPalette(
    val name: String,
    val primary: Color,
    val wash: Color
)

@Immutable
data class PaperNoteItem(
    val id: Int,
    val text: String,
    val isChecked: Boolean = false
)

private val InkPalettes = listOf(
    InkPalette("Royal Blue", Color(0xFF1D5BFF), Color(0xFF1D5BFF).copy(alpha = 0.11f)),
    InkPalette("Emerald", Color(0xFF0E9F6E), Color(0xFF0E9F6E).copy(alpha = 0.11f)),
    InkPalette("Crimson", Color(0xFFE03152), Color(0xFFE03152).copy(alpha = 0.11f)),
    InkPalette("Sepia", Color(0xFFC2640E), Color(0xFFC2640E).copy(alpha = 0.11f))
)

private val DefaultNotes = listOf(
    PaperNoteItem(1, "Sketch tactile pen-on-paper physics"),
    PaperNoteItem(2, "Add paper dent & groove trail"),
    PaperNoteItem(3, "Bloom ink color on completion"),
    PaperNoteItem(4, "Animate hand-drawn checkmark"),
    PaperNoteItem(5, "Ship Playful UI Episode 07")
)

private data class InkDroplet(
    val angle: Float,
    val distance: Float,
    val radius: Float
)

/**
 * Episode 07: Paper & Ink Checklist
 * Pressing & dragging across a note depresses the paper, leaves a physical pen groove,
 * blooms with rich ink color, settles into a crisp strikethrough, and draws a checkmark.
 */
@Composable
fun PaperInkChecklist(
    modifier: Modifier = Modifier
) {
    var notes by remember { mutableStateOf(DefaultNotes) }
    var selectedInk by remember { mutableStateOf(InkPalettes[0]) }
    var soundEnabled by remember { mutableStateOf(true) }
    val soundEngine = remember { PaperSoundEngine() }

    val completedCount = notes.count { it.isChecked }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF13151B),
                        Color(0xFF1A1D24),
                        Color(0xFF121419)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Ink selector & controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "INK",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    InkPalettes.forEach { palette ->
                        val isSelected = palette == selectedInk
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 26.dp else 22.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { selectedInk = palette }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { soundEnabled = !soundEnabled },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                            contentDescription = "Toggle sound",
                            tint = Color(0xFFD1D5DB),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            notes = notes.map { it.copy(isChecked = false) }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Reset notes",
                            tint = Color(0xFFD1D5DB),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Physical Notebook Sheet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = Color.Black.copy(alpha = 0.55f),
                        spotColor = Color.Black.copy(alpha = 0.65f)
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFFAF5E8))
            ) {
                // Notebook ruled lines & red margin line
                NotebookPaperBackground(
                    modifier = Modifier.matchParentSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp, bottom = 22.dp)
                ) {
                    // Notebook Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 52.dp, end = 20.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "NOTEBOOK · 07",
                                color = Color(0xFF9C8E78),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Daily Checklist",
                                color = Color(0xFF26211B),
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Serif
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(selectedInk.primary.copy(alpha = 0.12f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "$completedCount / ${notes.size}",
                                color = selectedInk.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Divider under header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(Color(0xFFD8CEB8))
                    )

                    // Note Rows
                    notes.forEachIndexed { index, note ->
                        PaperNoteRow(
                            note = note,
                            inkPalette = selectedInk,
                            soundEnabled = soundEnabled,
                            soundEngine = soundEngine,
                            onToggleChecked = { checked ->
                                notes = notes.map {
                                    if (it.id == note.id) it.copy(isChecked = checked) else it
                                }
                            }
                        )
                        if (index < notes.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Color(0xFFE7DFCB))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Subtle footer hint
                    Text(
                        text = "Press & drag across a note to ink it — or tap to toggle",
                        color = Color(0xFF8C806C),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier.padding(start = 52.dp, end = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NotebookPaperBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val marginX = 40.dp.toPx()

        // Subtle warm paper gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFCF8EE),
                    Color(0xFFF8F2E2),
                    Color(0xFFF4ECDA)
                )
            )
        )

        // Subtle horizontal paper grain lines
        val step = 18.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color(0xFFE8DFC9).copy(alpha = 0.35f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.7f
            )
            y += step
        }

        // Classic double red notebook margin line
        drawLine(
            color = Color(0xFFE28A8A).copy(alpha = 0.65f),
            start = Offset(marginX, 0f),
            end = Offset(marginX, size.height),
            strokeWidth = 1.2.dp.toPx()
        )
        drawLine(
            color = Color(0xFFE28A8A).copy(alpha = 0.35f),
            start = Offset(marginX + 3.dp.toPx(), 0f),
            end = Offset(marginX + 3.dp.toPx(), size.height),
            strokeWidth = 0.8.dp.toPx()
        )
    }
}

@Composable
private fun PaperNoteRow(
    note: PaperNoteItem,
    inkPalette: InkPalette,
    soundEnabled: Boolean,
    soundEngine: PaperSoundEngine,
    onToggleChecked: (Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var isPressed by remember { mutableStateOf(false) }
    var fingerPos by remember { mutableStateOf(Offset.Zero) }

    // Live finger trail points ("رد خودکار")
    val trailPoints = remember { mutableStateListOf<Offset>() }

    // Physical animations
    val paperDepression = remember { Animatable(0f) }
    val trailAlpha = remember { Animatable(0f) }
    val inkBloom = remember { Animatable(if (note.isChecked) 1f else 0f) }
    val strikeProgress = remember { Animatable(if (note.isChecked) 1f else 0f) }
    val checkProgress = remember { Animatable(if (note.isChecked) 1f else 0f) }
    val dropletBurst = remember { Animatable(0f) }

    var lastScratchX by remember { mutableFloatStateOf(0f) }

    val droplets = remember(note.id) {
        List(6) { idx ->
            val angle = (idx * 60f + Random.nextFloat() * 25f) * (PI.toFloat() / 180f)
            InkDroplet(
                angle = angle,
                distance = 14f + Random.nextFloat() * 12f,
                radius = 1.8f + Random.nextFloat() * 1.6f
            )
        }
    }

    // Sync external reset or toggle
    LaunchedEffect(note.isChecked) {
        if (note.isChecked) {
            launch {
                inkBloom.animateTo(1f, tween(460, easing = FastOutSlowInEasing))
            }
            launch {
                strikeProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
            }
            launch {
                delay(70)
                checkProgress.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                dropletBurst.snapTo(0f)
                dropletBurst.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            }
        } else {
            launch { inkBloom.animateTo(0f, tween(240)) }
            launch { strikeProgress.animateTo(0f, tween(220)) }
            launch { checkProgress.animateTo(0f, tween(180)) }
            launch { trailAlpha.animateTo(0f, tween(200)) }
            trailPoints.clear()
        }
    }

    val textColor by animateColorAsState(
        targetValue = if (note.isChecked) Color(0xFF7D7465) else Color(0xFF231F1A),
        animationSpec = tween(320),
        label = "noteTextColor"
    )

    fun triggerAutoCompleteAnimation(centerY: Float) {
        scope.launch {
            // Brief pen press into paper
            paperDepression.animateTo(1f, tween(90))
            if (soundEnabled) soundEngine.playPenTap()
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

            if (!note.isChecked) {
                // Draw a quick organic trail across the text
                trailPoints.clear()
                trailAlpha.snapTo(1f)
                val startX = with(density) { 54.dp.toPx() }
                val endX = (rowSize.width - with(density) { 26.dp.toPx() }).coerceAtLeast(startX + 60f)
                val steps = 14
                for (i in 0..steps) {
                    val t = i / steps.toFloat()
                    val x = startX + (endX - startX) * t
                    val wobble = sin(t * PI.toFloat() * 2.5f) * 3f
                    trailPoints.add(Offset(x, centerY + wobble))
                    fingerPos = Offset(x, centerY + wobble)
                    delay(12)
                }
                if (soundEnabled) soundEngine.playInkBloom()
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggleChecked(true)
            } else {
                if (soundEnabled) soundEngine.playPenTap()
                onToggleChecked(false)
            }
            paperDepression.animateTo(
                0f,
                spring(dampingRatio = 0.55f, stiffness = 420f)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { rowSize = it }
            .graphicsLayer {
                val dep = paperDepression.value
                scaleX = 1f - 0.012f * dep
                scaleY = 1f - 0.025f * dep
                translationY = 2.5.dp.toPx() * dep
            }
            .pointerInput(note.id, note.isChecked) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downPos = down.position
                    isPressed = true
                    fingerPos = downPos
                    lastScratchX = downPos.x

                    if (!note.isChecked) {
                        trailPoints.clear()
                        trailPoints.add(downPos)
                    }

                    scope.launch {
                        paperDepression.animateTo(1f, tween(80))
                        if (!note.isChecked) {
                            trailAlpha.snapTo(1f)
                        }
                    }
                    if (soundEnabled) soundEngine.playPenTap()
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                    var minX = downPos.x
                    var maxX = downPos.x
                    var totalDrag = 0f
                    var prevPos = downPos

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }

                        val current = change.position
                        val clamped = Offset(
                            x = current.x.coerceIn(8f, size.width.toFloat() - 8f),
                            y = current.y.coerceIn(6f, size.height.toFloat() - 6f)
                        )
                        val dist = hypot(clamped.x - prevPos.x, clamped.y - prevPos.y)
                        if (dist > 3f) {
                            totalDrag += dist
                            minX = minOf(minX, clamped.x)
                            maxX = maxOf(maxX, clamped.x)
                            fingerPos = clamped

                            if (!note.isChecked) {
                                trailPoints.add(clamped)
                            }

                            if (abs(clamped.x - lastScratchX) > 36f) {
                                lastScratchX = clamped.x
                                if (soundEnabled) soundEngine.playPenScratch()
                            }
                            prevPos = clamped
                        }
                        change.consume()
                    }

                    isPressed = false
                    scope.launch {
                        paperDepression.animateTo(
                            0f,
                            spring(dampingRatio = 0.52f, stiffness = 440f)
                        )
                    }

                    val horizontalSpan = maxX - minX
                    val threshold = size.width * 0.32f
                    val isTap = totalDrag < 18f

                    if (!note.isChecked) {
                        if (horizontalSpan >= threshold) {
                            // Dragged across note -> bloom ink & check!
                            if (soundEnabled) soundEngine.playInkBloom()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleChecked(true)
                        } else if (isTap) {
                            // Tapped -> animate quick pen stroke & check
                            triggerAutoCompleteAnimation(size.height / 2f)
                        } else {
                            // Short accidental drag -> fade groove away
                            scope.launch {
                                trailAlpha.animateTo(0f, tween(320))
                                trailPoints.clear()
                            }
                        }
                    } else {
                        // Already checked: tap or swipe back to uncheck
                        if (isTap || horizontalSpan >= threshold * 0.7f) {
                            if (soundEnabled) soundEngine.playPenTap()
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleChecked(false)
                        }
                    }
                }
            }
    ) {
        // Canvas layer: Paper depression dent, ink wash bloom, pen groove trail, & strikethrough
        Canvas(modifier = Modifier.matchParentSize()) {
            val dep = paperDepression.value
            val bloom = inkBloom.value

            // 1. Ink color wash sweeping left-to-right when completed
            if (bloom > 0f) {
                drawRect(
                    color = inkPalette.wash.copy(alpha = inkPalette.wash.alpha * bloom),
                    topLeft = Offset.Zero,
                    size = Size(size.width * bloom, size.height)
                )
            }

            // 2. Physical paper dent shadow under finger while pressing
            if (dep > 0.01f && fingerPos != Offset.Zero) {
                val dentRadius = 56.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF9E9077).copy(alpha = 0.24f * dep),
                            Color(0xFFB5A890).copy(alpha = 0.10f * dep),
                            Color.Transparent
                        ),
                        center = fingerPos,
                        radius = dentRadius
                    ),
                    radius = dentRadius,
                    center = fingerPos
                )
            }

            // 3. Hand-drawn pen groove + ink trail ("رد خودکار" + "بعد رنگه میاد")
            if (trailPoints.size >= 2 && trailAlpha.value > 0.01f) {
                val path = Path().apply {
                    moveTo(trailPoints.first().x, trailPoints.first().y)
                    for (i in 1 until trailPoints.size) {
                        val p0 = trailPoints[i - 1]
                        val p1 = trailPoints[i]
                        val mid = Offset((p0.x + p1.x) / 2f, (p0.y + p1.y) / 2f)
                        quadraticTo(p0.x, p0.y, mid.x, mid.y)
                    }
                    lineTo(trailPoints.last().x, trailPoints.last().y)
                }

                // Fade raw trail slightly once clean strikethrough settles
                val trailPersistence = if (note.isChecked) {
                    (1f - strikeProgress.value * 0.65f) * trailAlpha.value
                } else {
                    trailAlpha.value
                }

                // Paper indentation shadow (debossed groove)
                drawPath(
                    path = path,
                    color = Color(0xFFB5A78C).copy(alpha = 0.55f * trailPersistence),
                    style = Stroke(
                        width = 4.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Graphite/pen core trace transitioning into selected ink color on bloom
                val strokeColor = if (bloom > 0f) {
                    Color(
                        red = lerp(0.22f, inkPalette.primary.red, bloom),
                        green = lerp(0.20f, inkPalette.primary.green, bloom),
                        blue = lerp(0.18f, inkPalette.primary.blue, bloom),
                        alpha = (0.55f + 0.45f * bloom) * trailPersistence
                    )
                } else {
                    Color(0xFF38332C).copy(alpha = 0.58f * trailPersistence)
                }

                drawPath(
                    path = path,
                    color = strokeColor,
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // 4. Clean organic strikethrough line ("بعد اون خطه بیاد که این کار تیک خورد")
            val strike = strikeProgress.value
            if (strike > 0.01f) {
                val startX = 54.dp.toPx()
                val endX = size.width - 22.dp.toPx()
                val currentEndX = startX + (endX - startX) * strike
                val centerY = size.height / 2f + 1.dp.toPx()

                val strikePath = Path().apply {
                    moveTo(startX, centerY + 1.2f)
                    val segments = 12
                    for (i in 1..segments) {
                        val t = i / segments.toFloat()
                        if (t > strike) break
                        val x = startX + (endX - startX) * t
                        val subtleWave = sin(t * PI.toFloat() * 3f) * 1.4f
                        lineTo(x, centerY + subtleWave)
                    }
                    lineTo(currentEndX, centerY - 0.8f)
                }

                // Soft ink glow behind strikethrough
                drawPath(
                    path = strikePath,
                    color = inkPalette.primary.copy(alpha = 0.22f * bloom),
                    style = Stroke(
                        width = 5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Crisp inked strikethrough
                drawPath(
                    path = strikePath,
                    color = inkPalette.primary,
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Row Content: Checkbox + Note Text
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox area (left of red margin line)
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        triggerAutoCompleteAnimation(rowSize.height / 2f)
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val boxSize = 20.dp.toPx()
                    val topLeft = Offset(
                        (size.width - boxSize) / 2f,
                        (size.height - boxSize) / 2f
                    )
                    val radius = 6.dp.toPx()
                    val bloom = inkBloom.value

                    // Box fill on check
                    if (bloom > 0f) {
                        drawRoundRect(
                            color = inkPalette.primary.copy(alpha = 0.14f * bloom),
                            topLeft = topLeft,
                            size = Size(boxSize, boxSize),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    }

                    // Box border
                    val borderColor = Color(
                        red = lerp(0.55f, inkPalette.primary.red, bloom),
                        green = lerp(0.50f, inkPalette.primary.green, bloom),
                        blue = lerp(0.42f, inkPalette.primary.blue, bloom),
                        alpha = 1f
                    )
                    drawRoundRect(
                        color = borderColor,
                        topLeft = topLeft,
                        size = Size(boxSize, boxSize),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = 1.8.dp.toPx())
                    )

                    // Hand-drawn Checkmark ("حالا تیک هم زدیم")
                    val check = checkProgress.value
                    if (check > 0.01f) {
                        val p1 = Offset(topLeft.x + boxSize * 0.22f, topLeft.y + boxSize * 0.52f)
                        val p2 = Offset(topLeft.x + boxSize * 0.43f, topLeft.y + boxSize * 0.74f)
                        val p3 = Offset(topLeft.x + boxSize * 0.82f, topLeft.y + boxSize * 0.27f)

                        val checkPath = Path().apply {
                            moveTo(p1.x, p1.y)
                            if (check <= 0.4f) {
                                val t = (check / 0.4f).coerceIn(0f, 1f)
                                lineTo(
                                    lerp(p1.x, p2.x, t),
                                    lerp(p1.y, p2.y, t)
                                )
                            } else {
                                lineTo(p2.x, p2.y)
                                val t = ((check - 0.4f) / 0.6f).coerceIn(0f, 1f)
                                lineTo(
                                    lerp(p2.x, p3.x, t),
                                    lerp(p2.y, p3.y, t)
                                )
                            }
                        }

                        drawPath(
                            path = checkPath,
                            color = inkPalette.primary,
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Tiny ink droplet splash on completion
                    val burst = dropletBurst.value
                    if (burst > 0f && burst < 1f && note.isChecked) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val alpha = (1f - burst) * 0.85f
                        droplets.forEach { d ->
                            val r = d.distance * burst
                            val dx = center.x + cos(d.angle) * r
                            val dy = center.y + sin(d.angle) * r
                            drawCircle(
                                color = inkPalette.primary.copy(alpha = alpha),
                                radius = d.radius * (1f - burst * 0.5f),
                                center = Offset(dx, dy)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            Text(
                text = note.text,
                color = textColor,
                fontSize = 15.5.sp,
                fontWeight = if (note.isChecked) FontWeight.Normal else FontWeight.Medium,
                fontFamily = FontFamily.Serif,
                lineHeight = 22.sp
            )
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}

/**
 * Synthesizes subtle pen-on-paper tactile sounds using AudioTrack.
 */
private class PaperSoundEngine {
    private val sampleRate = 22050
    private var lastScratchTime = 0L

    fun playPenTap() {
        playTone(
            durationMs = 28,
            startFreq = 320f,
            endFreq = 140f,
            volume = 0.16f,
            noiseMix = 0.35f
        )
    }

    fun playPenScratch() {
        val now = System.currentTimeMillis()
        if (now - lastScratchTime < 55) return
        lastScratchTime = now
        playTone(
            durationMs = 18,
            startFreq = 900f,
            endFreq = 650f,
            volume = 0.07f,
            noiseMix = 0.75f
        )
    }

    fun playInkBloom() {
        playTone(
            durationMs = 85,
            startFreq = 420f,
            endFreq = 760f,
            volume = 0.20f,
            noiseMix = 0.10f
        )
    }

    private fun playTone(
        durationMs: Int,
        startFreq: Float,
        endFreq: Float,
        volume: Float,
        noiseMix: Float
    ) {
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            try {
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)
                var phase = 0f

                for (i in 0 until numSamples) {
                    val t = i / numSamples.toFloat()
                    val freq = startFreq + (endFreq - startFreq) * t
                    phase += (2.0 * PI * freq / sampleRate).toFloat()
                    val sine = sin(phase)
                    val noise = (Random.nextFloat() * 2f - 1f)
                    val env = (1f - t) * (1f - t)
                    val sample = ((sine * (1f - noiseMix) + noise * noiseMix) * env * volume * Short.MAX_VALUE)
                    buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                delay(durationMs.toLong() + 40L)
                track.release()
            } catch (_: Throwable) {
                // Ignore audio errors on restricted devices
            }
        }
    }
}
