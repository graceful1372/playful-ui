package ir.brazandeh.funnycode.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt

enum class BottomNavStyle(
    val number: Int,
    val title: String,
    val tag: String
) {
    BOUNCE(6, "Bounce", "Spring Pop"),
    NEON_WAVE(5, "Neon Wave", "Canvas Morph"),
    DARK_NEON_LENS(4, "Dark Neon Lens", "Sliding Orb"),
    FLOATING_BUTTON(3, "Floating Button", "Elevated FAB"),
    SPOTLIGHT(2, "Spotlight", "Conic Beam"),
    LIQUID_GLASS(1, "Liquid Glass", "Spring Overshoot")
}

data class NavTabItem(
    val label: String,
    val icon: ImageVector
)

private val DefaultNavTabs = listOf(
    NavTabItem("Home", Icons.Outlined.Home),
    NavTabItem("Likes", Icons.Outlined.FavoriteBorder),
    NavTabItem("Create", Icons.Outlined.AddCircleOutline),
    NavTabItem("Profile", Icons.Outlined.PersonOutline),
    NavTabItem("Alerts", Icons.Outlined.Notifications)
)

private val AccentTeal = Color(0xFF2EE6C5)
private val AccentBright = Color(0xFF6EFFE5)
private val BarDarkBg = Color(0xFF0C1A19)
private val BarBorder = Color(0x292EE6C5)
private val MutedText = Color(0xFF789994)
private val BadgeGold = Color(0xFFF5B942)

@Composable
fun BouncyBottomNavGallery(
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF040D0C),
                        Color(0xFF071614),
                        Color(0xFF030908)
                    )
                )
            )
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "PLAYFUL UI · 02",
                color = AccentTeal,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            Text(
                text = "Bouncy Bottom Navigation",
                color = Color(0xFFE8FFFB),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "6 tactile bottom navigation styles with spring physics, neon paths, and liquid glass.",
                color = MutedText,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }

        BottomNavStyle.entries.forEachIndexed { styleIdx, style ->
            var selectedTab by remember { mutableIntStateOf(styleIdx % DefaultNavTabs.size) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xA6081413))
                    .border(1.dp, Color(0x1C2EE6C5), RoundedCornerShape(24.dp))
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x1FF5B942))
                                .border(1.dp, Color(0x47F5B942), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.number.toString(),
                                color = BadgeGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = style.title,
                            color = Color(0xFFE8FFFB),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x142EE6C5))
                            .border(1.dp, Color(0x2E2EE6C5), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = style.tag,
                            color = AccentTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                BouncyBottomNavBar(
                    style = style,
                    selectedIndex = selectedTab,
                    onSelect = { index ->
                        selectedTab = index
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun BouncyBottomNavBar(
    style: BottomNavStyle,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tabs: List<NavTabItem> = DefaultNavTabs
) {
    val barHeight = 68.dp
    val topExtraSpace = if (
        style == BottomNavStyle.BOUNCE ||
        style == BottomNavStyle.FLOATING_BUTTON ||
        style == BottomNavStyle.NEON_WAVE
    ) 20.dp else 4.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight + topExtraSpace)
    ) {
        val density = LocalDensity.current
        val horizontalPadPx = with(density) { 8.dp.toPx() }
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val slotWidthPx = ((totalWidthPx - horizontalPadPx * 2f) / tabs.size).coerceAtLeast(1f)
        val targetCenterX = horizontalPadPx + slotWidthPx * (selectedIndex + 0.5f)

        val springSpec = when (style) {
            BottomNavStyle.BOUNCE, BottomNavStyle.FLOATING_BUTTON ->
                spring<Float>(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow)
            BottomNavStyle.LIQUID_GLASS, BottomNavStyle.DARK_NEON_LENS ->
                spring<Float>(dampingRatio = 0.64f, stiffness = Spring.StiffnessMediumLow)
            else ->
                spring<Float>(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium)
        }

        val animatedCenterX by animateFloatAsState(
            targetValue = targetCenterX,
            animationSpec = springSpec,
            label = "navCenterX"
        )

        // Liquid glass velocity-based squash & stretch
        val liquidAnim = remember { Animatable(targetCenterX) }
        LaunchedEffect(targetCenterX) {
            if (style == BottomNavStyle.LIQUID_GLASS) {
                liquidAnim.animateTo(
                    targetValue = targetCenterX,
                    animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
                )
            } else {
                liquidAnim.snapTo(targetCenterX)
            }
        }

        val barTopPx = with(density) { topExtraSpace.toPx() }
        val barHeightPx = with(density) { barHeight.toPx() }

        // Background bar container
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(barHeight)
                .then(
                    if (style == BottomNavStyle.NEON_WAVE) {
                        Modifier
                    } else {
                        Modifier
                            .shadow(14.dp, RoundedCornerShape(50), ambientColor = Color.Black, spotColor = Color.Black)
                            .clip(RoundedCornerShape(50))
                            .background(BarDarkBg)
                            .border(1.dp, BarBorder, RoundedCornerShape(50))
                    }
                )
        ) {
            // Style-specific inner indicators
            when (style) {
                BottomNavStyle.DARK_NEON_LENS -> {
                    val orbSize = 54.dp
                    val orbPx = with(density) { orbSize.toPx() }
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (animatedCenterX - orbPx / 2f).roundToInt(),
                                    y = ((barHeightPx - orbPx) / 2f).roundToInt()
                                )
                            }
                            .size(orbSize)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0x402EE6C5),
                                        Color(0xE00A2320)
                                    )
                                )
                            )
                            .border(1.5.dp, Color(0xC72EE6C5), CircleShape)
                    )
                }

                BottomNavStyle.SPOTLIGHT -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val beamHalfTop = 16.dp.toPx()
                        val beamHalfBot = 42.dp.toPx()
                        val cx = animatedCenterX

                        val conePath = Path().apply {
                            moveTo(cx - beamHalfTop, 0f)
                            lineTo(cx + beamHalfTop, 0f)
                            lineTo(cx + beamHalfBot, size.height)
                            lineTo(cx - beamHalfBot, size.height)
                            close()
                        }

                        drawPath(
                            path = conePath,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color(0x5C2EE6C5),
                                    Color(0x1E2EE6C5),
                                    Color.Transparent
                                )
                            )
                        )

                        drawRoundRect(
                            color = AccentBright,
                            topLeft = Offset(cx - beamHalfTop, 0f),
                            size = Size(beamHalfTop * 2f, 3.5.dp.toPx()),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }

                BottomNavStyle.LIQUID_GLASS -> {
                    val pillWidthPx = (slotWidthPx - with(density) { 4.dp.toPx() }).coerceAtLeast(with(density) { 62.dp.toPx() })
                    val pillHeight = barHeight - 14.dp
                    val stretch = (abs(liquidAnim.velocity) / 2600f).coerceIn(0f, 0.24f)

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (liquidAnim.value - pillWidthPx / 2f).roundToInt(),
                                    y = with(density) { 7.dp.toPx().roundToInt() }
                                )
                            }
                            .width(with(density) { pillWidthPx.toDp() })
                            .height(pillHeight)
                            .graphicsLayer {
                                scaleX = 1f + stretch
                                scaleY = 1f - stretch * 0.45f
                            }
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x2EFFFFFF),
                                        Color(0x242EE6C5),
                                        Color(0x12FFFFFF)
                                    )
                                )
                            )
                            .border(1.dp, Color(0x57BEFFF5), RoundedCornerShape(50))
                    )
                }

                else -> Unit
            }
        }

        // Neon Wave Canvas overlay (draws bar outline + wave crest)
        if (style == BottomNavStyle.NEON_WAVE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val topY = barTopPx
                val botY = size.height - 2.dp.toPx()
                val radius = (botY - topY) / 2f
                val waveWidth = 42.dp.toPx()
                val waveAmp = 14.dp.toPx()
                val cx = animatedCenterX.coerceIn(radius + 10f, size.width - radius - 10f)
                val leftX = (cx - waveWidth).coerceAtLeast(radius + 4f)
                val rightX = (cx + waveWidth).coerceAtMost(size.width - radius - 4f)

                val wavePath = Path().apply {
                    moveTo(radius, topY)
                    lineTo(leftX, topY)
                    cubicTo(
                        leftX + 16.dp.toPx(), topY,
                        cx - 18.dp.toPx(), topY - waveAmp,
                        cx, topY - waveAmp
                    )
                    cubicTo(
                        cx + 18.dp.toPx(), topY - waveAmp,
                        rightX - 16.dp.toPx(), topY,
                        rightX, topY
                    )
                    lineTo(size.width - radius, topY)
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = size.width - radius * 2f,
                            top = topY,
                            right = size.width,
                            bottom = botY
                        ),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    lineTo(radius, botY)
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = 0f,
                            top = topY,
                            right = radius * 2f,
                            bottom = botY
                        ),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    close()
                }

                drawPath(
                    path = wavePath,
                    color = Color(0xCC0B1B19)
                )
                drawPath(
                    path = wavePath,
                    color = Color(0x402EE6C5),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = wavePath,
                    color = AccentTeal,
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        // Elevated floating orbs for Bounce (#6) and Floating Button (#3)
        if (style == BottomNavStyle.BOUNCE || style == BottomNavStyle.FLOATING_BUTTON) {
            val orbSize = if (style == BottomNavStyle.BOUNCE) 44.dp else 48.dp
            val orbPx = with(density) { orbSize.toPx() }
            val orbTop = if (style == BottomNavStyle.BOUNCE) 0.dp else 2.dp

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (animatedCenterX - orbPx / 2f).roundToInt(),
                            y = with(density) { orbTop.toPx().roundToInt() }
                        )
                    }
                    .size(orbSize)
                    .shadow(12.dp, CircleShape, ambientColor = AccentTeal, spotColor = AccentTeal)
                    .clip(CircleShape)
                    .background(
                        if (style == BottomNavStyle.BOUNCE) {
                            Brush.radialGradient(listOf(Color(0xFF163D38), Color(0xFF091D1A)))
                        } else {
                            Brush.linearGradient(listOf(AccentBright, Color(0xFF24D9B8), Color(0xFF129C83)))
                        }
                    )
                    .then(
                        if (style == BottomNavStyle.BOUNCE) {
                            Modifier.border(1.5.dp, Color(0xB82EE6C5), CircleShape)
                        } else {
                            Modifier
                        }
                    )
            )
        }

        // Tab items row
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(barHeight)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val iconColor by animateColorAsState(
                    targetValue = when {
                        !isSelected -> MutedText
                        style == BottomNavStyle.FLOATING_BUTTON -> Color(0xFF031512)
                        style == BottomNavStyle.DARK_NEON_LENS || style == BottomNavStyle.LIQUID_GLASS -> Color.White
                        else -> AccentBright
                    },
                    animationSpec = tween(220),
                    label = "iconColor"
                )
                val labelColor by animateColorAsState(
                    targetValue = when {
                        !isSelected -> MutedText
                        style == BottomNavStyle.LIQUID_GLASS -> Color.White
                        else -> AccentBright
                    },
                    animationSpec = tween(220),
                    label = "labelColor"
                )

                val targetIconOffsetY: Dp = when {
                    !isSelected -> 0.dp
                    style == BottomNavStyle.BOUNCE -> (-24).dp
                    style == BottomNavStyle.FLOATING_BUTTON -> (-21).dp
                    style == BottomNavStyle.NEON_WAVE -> (-10).dp
                    style == BottomNavStyle.SPOTLIGHT -> (-2).dp
                    else -> 0.dp
                }

                val iconOffsetY by animateDpAsState(
                    targetValue = targetIconOffsetY,
                    animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
                    label = "iconOffsetY"
                )

                val dotScale by animateFloatAsState(
                    targetValue = if (isSelected && style == BottomNavStyle.BOUNCE) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
                    label = "dotScale"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (style == BottomNavStyle.BOUNCE) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .graphicsLayer {
                                            scaleX = dotScale
                                            scaleY = dotScale
                                            alpha = dotScale
                                        }
                                        .clip(CircleShape)
                                        .background(AccentTeal)
                                )
                            }
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = iconColor,
                                modifier = Modifier
                                    .size(21.dp)
                                    .offset(y = iconOffsetY)
                            )
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = item.label,
                            color = labelColor,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
