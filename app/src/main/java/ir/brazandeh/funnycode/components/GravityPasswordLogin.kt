package ir.brazandeh.funnycode.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private const val CORRECT_PASSWORD = "playful"

// Custom Obsidian / Indigo-Slate Palette
private object PlayfulLoginColors {
    val Background = Color(0xFF07090E)
    val CardBg = Color(0xFF111520)
    val CardBorder = Color(0x18FFFFFF)
    val InputBg = Color(0xFF0A0D14)
    val InputBorder = Color(0xFF232A3B)
    val InputFocus = Color(0xFF818CF8)
    val Error = Color(0xFFF43F5E)
    val Success = Color(0xFF10B981)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
    val PrimaryBtnBg = Color(0xFFF8FAFC)
    val PrimaryBtnText = Color(0xFF090B10)
    val SecondaryBtnBg = Color(0xFF171C2A)
    val SecondaryBtnBorder = Color(0xFF283044)
    val AccentIndigo = Color(0xFF818CF8)
}

private data class DropParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    var alpha: Float = 1f,
    var bounces: Int = 0,
    var ledgeHit: Boolean = false,
    var ageSec: Float = 0f,
    var delaySec: Float = 0f
)

private data class MergeDot(
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    val radius: Float
)

private data class ColliderRect(
    val rect: Rect,
    val isLedge: Boolean = false
)

private data class InvoiceItem(
    val client: String,
    val statusText: String,
    val amount: String,
    val isPaid: Boolean
)

/**
 * Pure-Kotlin PCM sound synthesizer using Android's built-in AudioTrack.
 * Requires no external audio files or third-party dependencies.
 */
private class PlayfulSoundPlayer(private val scope: CoroutineScope) {
    private val sampleRate = 22050

    fun playPop(impactSpeedDp: Float, pitchOffset: Float = 0f) {
        scope.launch(Dispatchers.Default) {
            try {
                val durationSec = 0.068f
                val numSamples = (sampleRate * durationSec).toInt()
                val samples = ShortArray(numSamples)
                val baseFreq = 260f + min(impactSpeedDp * 0.45f, 320f) + pitchOffset
                val volume = min(0.28f, max(0.06f, impactSpeedDp / 1800f))

                var phase = 0.0
                for (i in 0 until numSamples) {
                    val t = i.toFloat() / sampleRate
                    val progress = i.toFloat() / numSamples
                    val freq = baseFreq * 1.45f.pow(progress)
                    phase += 2.0 * Math.PI * freq / sampleRate
                    val envelope = exp(-progress * 5.2f)
                    val sample = (sin(phase) * envelope * volume * Short.MAX_VALUE).toInt()
                    samples[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playBuffer(samples)
            } catch (_: Throwable) {
                // Ignore audio hardware restrictions
            }
        }
    }

    fun playSuccessChime() {
        scope.launch(Dispatchers.Default) {
            try {
                val notes = floatArrayOf(523.25f, 659.25f, 783.99f)
                val noteOffsetSec = 0.065f
                val noteDurationSec = 0.22f
                val totalSec = noteOffsetSec * (notes.size - 1) + noteDurationSec
                val numSamples = (sampleRate * totalSec).toInt()
                val mix = FloatArray(numSamples)

                notes.forEachIndexed { idx, freq ->
                    val startSample = (idx * noteOffsetSec * sampleRate).toInt()
                    val noteSamples = (noteDurationSec * sampleRate).toInt()
                    for (i in 0 until noteSamples) {
                        val pos = startSample + i
                        if (pos >= numSamples) break
                        val progress = i.toFloat() / noteSamples
                        val t = i.toFloat() / sampleRate
                        // Soft triangle-like harmonic blend
                        val wave = (sin(2.0 * Math.PI * freq * t) * 0.78 +
                            sin(2.0 * Math.PI * freq * 2.0 * t) * 0.14).toFloat()
                        val envelope = exp(-progress * 4.2f) * min(1f, i / 120f)
                        mix[pos] += wave * envelope * 0.22f
                    }
                }

                val samples = ShortArray(numSamples) { i ->
                    (mix[i] * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                playBuffer(samples)
            } catch (_: Throwable) {
                // Ignore audio hardware restrictions
            }
        }
    }

    private fun playBuffer(samples: ShortArray) {
        val byteCount = samples.size * 2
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
            .setBufferSizeInBytes(byteCount)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val waitMs = (samples.size * 1000L / sampleRate) + 40L
        Thread.sleep(waitMs)
        track.stop()
        track.release()
    }
}

@Composable
fun GravityPasswordLogin(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val soundPlayer = remember(scope) { PlayfulSoundPlayer(scope) }
    var soundEnabled by remember { mutableStateOf(true) }

    var isLoggedIn by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("mina@example.com") }
    var password by remember { mutableStateOf("wrongpassword") }
    var passwordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var isSuccessState by remember { mutableStateOf(false) }
    var hidePasswordText by remember { mutableStateOf(false) }
    var buttonLabel by remember { mutableStateOf("Log in") }

    // Root & element coordinates for accurate physics collisions
    var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var passwordBounds by remember { mutableStateOf<Rect?>(null) }
    var loginBtnBounds by remember { mutableStateOf<Rect?>(null) }
    var passkeyBtnBounds by remember { mutableStateOf<Rect?>(null) }
    var emailLinkBtnBounds by remember { mutableStateOf<Rect?>(null) }
    var cardBounds by remember { mutableStateOf<Rect?>(null) }

    // Physics state
    val particles = remember { mutableStateListOf<DropParticle>() }
    var isPhysicsRunning by remember { mutableStateOf(false) }
    var lastHapticMs by remember { mutableLongStateOf(0L) }

    // Merge animation state
    val mergeDots = remember { mutableStateListOf<MergeDot>() }
    val mergeProgress = remember { Animatable(0f) }
    var isMerging by remember { mutableStateOf(false) }

    fun LayoutCoordinates?.toRootRect(): Rect? {
        val root = rootCoords ?: return null
        val target = this ?: return null
        if (!root.isAttached || !target.isAttached) return null
        return root.localBoundingBoxOf(target, clipBounds = false)
    }

    fun buildDotPositions(count: Int, bounds: Rect): List<Offset> {
        val startPaddingPx = with(density) { 14.dp.toPx() }
        val endPaddingPx = with(density) { 44.dp.toPx() }
        val dotSpacingPx = with(density) { 8.5.dp.toPx() }
        val usableWidth = max(0f, bounds.width - startPaddingPx - endPaddingPx)
        val maxDots = min(count, max(1, (usableWidth / dotSpacingPx).toInt()))
        val cy = bounds.center.y
        return List(maxDots) { idx ->
            Offset(
                x = bounds.left + startPaddingPx + dotSpacingPx * (idx + 0.5f),
                y = cy
            )
        }
    }

    fun triggerGravityDrop(charCount: Int) {
        val pwRect = passwordBounds ?: return
        val positions = buildDotPositions(charCount, pwRect)
        if (positions.isEmpty()) return

        val radiusPx = with(density) { 4.2.dp.toPx() }
        val spreadVx = with(density) { 140.dp.toPx() }
        val upVyMin = with(density) { 55.dp.toPx() }
        val upVyRange = with(density) { 85.dp.toPx() }

        particles.clear()
        positions.forEachIndexed { idx, pos ->
            particles.add(
                DropParticle(
                    x = pos.x,
                    y = pos.y,
                    vx = (Random.nextFloat() - 0.5f) * spreadVx + (idx - positions.size / 2f) * with(density) { 10.dp.toPx() },
                    vy = -(upVyMin + Random.nextFloat() * upVyRange),
                    radius = radiusPx,
                    alpha = 1f,
                    bounces = 0,
                    ledgeHit = false,
                    ageSec = 0f,
                    delaySec = idx * 0.012f
                )
            )
        }
        isPhysicsRunning = true
    }

    fun submitLogin() {
        if (isLoading || isMerging) return
        focusManager.clearFocus()

        if (password.isEmpty()) {
            authError = "Please enter your password."
            return
        }

        scope.launch {
            isLoading = true
            buttonLabel = "Logging in"
            delay(420)

            if (password == CORRECT_PASSWORD) {
                authError = null
                isSuccessState = true
                hidePasswordText = true
                buttonLabel = "Welcome back"
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                if (soundEnabled) soundPlayer.playSuccessChime()

                val pwRect = passwordBounds
                if (pwRect != null && !passwordVisible) {
                    val positions = buildDotPositions(password.length, pwRect)
                    val radiusPx = with(density) { 4.2.dp.toPx() }
                    mergeDots.clear()
                    positions.forEach { pos ->
                        mergeDots.add(
                            MergeDot(
                                startX = pos.x,
                                startY = pos.y,
                                targetX = pwRect.center.x,
                                targetY = pwRect.center.y,
                                radius = radiusPx
                            )
                        )
                    }
                    isMerging = true
                    mergeProgress.snapTo(0f)
                    mergeProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                    )
                    delay(240)
                    isMerging = false
                    mergeDots.clear()
                } else {
                    delay(350)
                }

                isLoggedIn = true
                isLoading = false
                isSuccessState = false
                hidePasswordText = false
                buttonLabel = "Log in"
            } else {
                val droppedLen = password.length
                password = ""
                authError = "Wrong password. Try again."
                isLoading = false
                buttonLabel = "Log in"
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                triggerGravityDrop(droppedLen)
            }
        }
    }

    // 60/120fps physics loop
    LaunchedEffect(isPhysicsRunning) {
        if (!isPhysicsRunning) return@LaunchedEffect
        val gravity = with(density) { 1550.dp.toPx() }
        val minSlideVx = with(density) { 145.dp.toPx() }
        val slideRangeVx = with(density) { 65.dp.toPx() }
        val minBounceVy = with(density) { 95.dp.toPx() }
        val minImpactSpeed = with(density) { 75.dp.toPx() }
        val dropFadeOffset = with(density) { 10.dp.toPx() }
        val screenFloor = with(density) { 900.dp.toPx() }

        var lastNanos = 0L
        while (isPhysicsRunning && particles.isNotEmpty()) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    return@withFrameNanos
                }
                val dt = min(0.032f, (now - lastNanos) / 1_000_000_000f)
                lastNanos = now

                val colliders = buildList {
                    loginBtnBounds?.let { add(ColliderRect(it)) }
                    passkeyBtnBounds?.let { add(ColliderRect(it)) }
                    emailLinkBtnBounds?.let { add(ColliderRect(it)) }
                    cardBounds?.let { card ->
                        add(
                            ColliderRect(
                                rect = Rect(
                                    left = card.left + with(density) { 12.dp.toPx() },
                                    top = card.bottom - with(density) { 2.dp.toPx() },
                                    right = card.right - with(density) { 12.dp.toPx() },
                                    bottom = card.bottom + with(density) { 14.dp.toPx() }
                                ),
                                isLedge = true
                            )
                        )
                    }
                }
                val cardBottom = cardBounds?.bottom ?: screenFloor

                val iterator = particles.listIterator()
                while (iterator.hasNext()) {
                    val idx = iterator.nextIndex()
                    val p = iterator.next()

                    if (p.delaySec > 0f) {
                        particles[idx] = p.copy(delaySec = p.delaySec - dt)
                        continue
                    }

                    var nAge = p.ageSec + dt
                    var nxPos = p.x + p.vx * dt
                    var nyPos = p.y + (p.vy + gravity * dt) * dt
                    var nvx = p.vx
                    var nvy = p.vy + gravity * dt
                    var nbounces = p.bounces
                    var nLedgeHit = p.ledgeHit

                    for (col in colliders) {
                        if (col.isLedge && nLedgeHit) continue

                        val rect = col.rect
                        val closestX = max(rect.left, min(nxPos, rect.right))
                        val closestY = max(rect.top, min(nyPos, rect.bottom))
                        val dx = nxPos - closestX
                        val dy = nyPos - closestY
                        val distSq = dx * dx + dy * dy

                        if (distSq < p.radius * p.radius) {
                            val dist = sqrt(distSq).coerceAtLeast(0.001f)
                            val nx = dx / dist
                            val ny = dy / dist

                            nxPos = closestX + nx * (p.radius + 0.5f)
                            nyPos = closestY + ny * (p.radius + 0.5f)

                            val dot = nvx * nx + nvy * ny
                            if (dot < 0f) {
                                val restitution = if (col.isLedge) 0.38f else 0.58f
                                nvx -= (1f + restitution) * dot * nx
                                nvy -= (1f + restitution) * dot * ny

                                if (col.isLedge) {
                                    nLedgeHit = true
                                    nvy = min(nvy, -minBounceVy)
                                } else if (ny < -0.5f) {
                                    // Push dots outward toward the nearest edge so they never stall or jitter on top
                                    val dir = if (nxPos < rect.center.x) -1f else 1f
                                    val targetSlide = minSlideVx + Random.nextFloat() * slideRangeVx
                                    if (abs(nvx) < targetSlide || (nvx * dir) < 0f) {
                                        nvx = dir * targetSlide
                                    }
                                    if (nvy > -minBounceVy) {
                                        nvy = -(minBounceVy + Random.nextFloat() * with(density) { 45.dp.toPx() })
                                    }
                                }

                                if (abs(dot) > minImpactSpeed && nbounces < 4) {
                                    nbounces++
                                    val nowMs = System.currentTimeMillis()
                                    if (nowMs - lastHapticMs > 45L) {
                                        lastHapticMs = nowMs
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (soundEnabled) {
                                            val impactDp = with(density) { abs(dot).toDp().value }
                                            soundPlayer.playPop(impactDp, (idx % 6) * 28f)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    var nAlpha = p.alpha
                    if (nyPos > cardBottom + dropFadeOffset || nAge > 1.8f) {
                        nAlpha -= dt * 2.6f
                    }

                    if (nAlpha <= 0f || nyPos > cardBottom + with(density) { 180.dp.toPx() }) {
                        iterator.remove()
                    } else {
                        particles[idx] = p.copy(
                            x = nxPos,
                            y = nyPos,
                            vx = nvx,
                            vy = nvy,
                            alpha = nAlpha,
                            bounces = nbounces,
                            ledgeHit = nLedgeHit,
                            ageSec = nAge
                        )
                    }
                }

                if (particles.isEmpty()) {
                    isPhysicsRunning = false
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PlayfulLoginColors.Background)
            .onGloballyPositioned { rootCoords = it }
    ) {
        // Subtle ambient glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x226366F1), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 0.15f),
                    radius = size.width * 0.7f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1410B981), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.85f),
                    radius = size.width * 0.6f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedContent(
                targetState = isLoggedIn,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260)))
                        .togetherWith(fadeOut(tween(200)) + scaleOut(targetScale = 0.96f, animationSpec = tween(200)))
                },
                label = "LoginToDashboard"
            ) { loggedIn ->
                if (!loggedIn) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.widthIn(max = 420.dp)
                    ) {
                        Text(
                            text = "This login drops wrong passwords",
                            color = PlayfulLoginColors.TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Demo password: \"$CORRECT_PASSWORD\" — any other drops!",
                            color = PlayfulLoginColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Login Card
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { cardBounds = it.toRootRect() },
                            shape = RoundedCornerShape(22.dp),
                            color = PlayfulLoginColors.CardBg,
                            border = BorderStroke(1.dp, PlayfulLoginColors.CardBorder),
                            shadowElevation = 16.dp
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                // Brand header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1))
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "R",
                                                color = PlayfulLoginColors.PrimaryBtnText,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 20.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = "Log in to Tallyfold",
                                                color = PlayfulLoginColors.TextPrimary,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Send invoices and see who has paid.",
                                                color = PlayfulLoginColors.TextSecondary,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { soundEnabled = !soundEnabled },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .border(
                                                1.dp,
                                                PlayfulLoginColors.InputBorder,
                                                RoundedCornerShape(9.dp)
                                            )
                                    ) {
                                        Icon(
                                            imageVector = if (soundEnabled) {
                                                Icons.Outlined.VolumeUp
                                            } else {
                                                Icons.Outlined.VolumeOff
                                            },
                                            contentDescription = if (soundEnabled) "Mute sound" else "Unmute sound",
                                            tint = PlayfulLoginColors.TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                // Email Field
                                Text(
                                    text = "Email",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(7.dp))
                                BasicTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = PlayfulLoginColors.TextPrimary,
                                        fontSize = 15.sp
                                    ),
                                    cursorBrush = SolidColor(PlayfulLoginColors.InputFocus),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(PlayfulLoginColors.InputBg)
                                        .border(
                                            width = 1.5.dp,
                                            color = PlayfulLoginColors.InputBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 14.dp),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            innerTextField()
                                        }
                                    }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Password Field
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Password",
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Forgot password?",
                                        color = PlayfulLoginColors.TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(7.dp))

                                val pwBorderColor = when {
                                    isSuccessState -> PlayfulLoginColors.Success
                                    authError != null -> PlayfulLoginColors.Error
                                    else -> PlayfulLoginColors.InputBorder
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .onGloballyPositioned { passwordBounds = it.toRootRect() }
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(PlayfulLoginColors.InputBg)
                                        .border(
                                            width = 1.5.dp,
                                            color = pwBorderColor,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(start = 14.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BasicTextField(
                                        value = password,
                                        onValueChange = {
                                            password = it
                                            authError = null
                                            isSuccessState = false
                                        },
                                        singleLine = true,
                                        visualTransformation = if (passwordVisible) {
                                            VisualTransformation.None
                                        } else {
                                            PasswordVisualTransformation()
                                        },
                                        textStyle = TextStyle(
                                            color = if (hidePasswordText) Color.Transparent else PlayfulLoginColors.TextPrimary,
                                            fontSize = 15.sp,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        cursorBrush = SolidColor(
                                            if (hidePasswordText) Color.Transparent else PlayfulLoginColors.InputFocus
                                        ),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Password,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = { submitLogin() }
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) {
                                                Icons.Outlined.VisibilityOff
                                            } else {
                                                Icons.Outlined.Visibility
                                            },
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                            tint = PlayfulLoginColors.TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = authError != null) {
                                    Text(
                                        text = authError.orEmpty(),
                                        color = PlayfulLoginColors.Error,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(top = 7.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Log in Button
                                Button(
                                    onClick = { submitLogin() },
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PlayfulLoginColors.PrimaryBtnBg,
                                        contentColor = PlayfulLoginColors.PrimaryBtnText,
                                        disabledContainerColor = PlayfulLoginColors.PrimaryBtnBg.copy(alpha = 0.92f),
                                        disabledContentColor = PlayfulLoginColors.PrimaryBtnText
                                    ),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .onGloballyPositioned { loginBtnBounds = it.toRootRect() }
                                ) {
                                    if (isLoading && buttonLabel == "Logging in") {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = PlayfulLoginColors.PrimaryBtnText,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = buttonLabel,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                // Divider
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = Color(0x14FFFFFF)
                                    )
                                    Text(
                                        text = "or",
                                        color = PlayfulLoginColors.TextMuted,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = Color(0x14FFFFFF)
                                    )
                                }

                                // Passkey & Email link buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            password = CORRECT_PASSWORD
                                            submitLogin()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, PlayfulLoginColors.SecondaryBtnBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = PlayfulLoginColors.SecondaryBtnBg,
                                            contentColor = PlayfulLoginColors.TextPrimary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .onGloballyPositioned { passkeyBtnBounds = it.toRootRect() }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Key,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(7.dp))
                                        Text("Passkey", fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                    }

                                    OutlinedButton(
                                        onClick = { authError = null },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, PlayfulLoginColors.SecondaryBtnBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = PlayfulLoginColors.SecondaryBtnBg,
                                            contentColor = PlayfulLoginColors.TextPrimary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .onGloballyPositioned { emailLinkBtnBounds = it.toRootRect() }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Email,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(7.dp))
                                        Text("Email link", fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    DashboardCard(
                        onLogout = {
                            isLoggedIn = false
                            password = ""
                            authError = null
                        }
                    )
                }
            }
        }

        // Physics & Merge Dots Overlay Canvas
        if (particles.isNotEmpty() || isMerging) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (p in particles) {
                    drawCircle(
                        color = PlayfulLoginColors.TextPrimary.copy(alpha = p.alpha.coerceIn(0f, 1f)),
                        radius = p.radius,
                        center = Offset(p.x, p.y)
                    )
                }

                if (isMerging) {
                    val t = mergeProgress.value
                    for (d in mergeDots) {
                        val cx = d.startX + (d.targetX - d.startX) * t
                        val cy = d.startY + (d.targetY - d.startY) * t
                        val r = d.radius * (1f + 0.15f * sin(t * Math.PI.toFloat()))
                        drawCircle(
                            color = PlayfulLoginColors.TextPrimary,
                            radius = r,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardCard(onLogout: () -> Unit) {
    val invoices = remember {
        mutableStateListOf(
            InvoiceItem("Marlow Studio", "Due Dec 12", "$1,840", isPaid = false),
            InvoiceItem("Fern & Finch", "Due Dec 10", "$620", isPaid = false),
            InvoiceItem("Oakline Dental", "Paid Dec 5", "$2,150", isPaid = true)
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        shape = RoundedCornerShape(22.dp),
        color = PlayfulLoginColors.CardBg,
        border = BorderStroke(1.dp, PlayfulLoginColors.CardBorder),
        shadowElevation = 16.dp
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "R",
                            color = PlayfulLoginColors.PrimaryBtnText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tallyfold",
                        color = PlayfulLoginColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(PlayfulLoginColors.SecondaryBtnBg)
                        .border(1.dp, PlayfulLoginColors.SecondaryBtnBorder, RoundedCornerShape(9.dp))
                        .clickable(onClick = onLogout)
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Log out",
                        color = PlayfulLoginColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "Received in the last 30 days",
                color = PlayfulLoginColors.TextSecondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$10,095",
                color = PlayfulLoginColors.TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Sparkline Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
            ) {
                val points = listOf(0.88f, 0.78f, 0.80f, 0.65f, 0.60f, 0.42f, 0.39f, 0.20f, 0.12f)
                val stepX = size.width / (points.size - 1)
                val linePath = Path()
                val fillPath = Path()

                points.forEachIndexed { index, ratio ->
                    val x = index * stepX
                    val y = size.height * ratio
                    if (index == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, size.height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(
                            PlayfulLoginColors.AccentIndigo.copy(alpha = 0.32f),
                            Color.Transparent
                        )
                    )
                )
                drawPath(
                    path = linePath,
                    color = PlayfulLoginColors.AccentIndigo,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            HorizontalDivider(color = Color(0x12FFFFFF), modifier = Modifier.padding(vertical = 14.dp))

            Text(
                text = "Invoices",
                color = PlayfulLoginColors.TextSecondary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                invoices.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0x08FFFFFF))
                            .border(1.dp, Color(0x0AFFFFFF), RoundedCornerShape(11.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = item.client,
                                color = PlayfulLoginColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = item.statusText,
                                color = PlayfulLoginColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.amount,
                                color = PlayfulLoginColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            if (item.isPaid) {
                                Text(
                                    text = "Paid",
                                    color = PlayfulLoginColors.Success,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PlayfulLoginColors.SecondaryBtnBg)
                                        .border(1.dp, PlayfulLoginColors.SecondaryBtnBorder, RoundedCornerShape(8.dp))
                                        .clickable {
                                            invoices[index] = item.copy(isPaid = true, statusText = "Paid today")
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "Mark paid",
                                        color = PlayfulLoginColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GravityPasswordLoginPreview() {
    GravityPasswordLogin()
}
