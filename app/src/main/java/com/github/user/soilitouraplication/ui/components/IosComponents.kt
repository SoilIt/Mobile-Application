package com.github.user.soilitouraplication.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.NutrientRating
import com.github.user.soilitouraplication.data.model.SoilConditionStatus
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemGreen
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.IosSystemRed
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.ui.theme.StatusAverage
import com.github.user.soilitouraplication.ui.theme.StatusAverageBg
import com.github.user.soilitouraplication.ui.theme.StatusBad
import com.github.user.soilitouraplication.ui.theme.StatusBadBg
import com.github.user.soilitouraplication.ui.theme.StatusGood
import com.github.user.soilitouraplication.ui.theme.StatusGoodBg
import com.github.user.soilitouraplication.util.LocalStrings
import kotlin.math.roundToInt

// Hoisted immutable shapes, colors & animation specs — zero per-recomposition allocations
private val GroupedCardShape = RoundedCornerShape(18.dp)
private val SquircleShape = RoundedCornerShape(8.dp)
private val NavBackShape = RoundedCornerShape(10.dp)
private val SegmentTrackShape = RoundedCornerShape(11.dp)
private val SegmentPillShape = RoundedCornerShape(9.dp)
private val SearchBarShape = RoundedCornerShape(12.dp)
private val CapsuleShape = RoundedCornerShape(50)

private val SegmentThumbSpring = spring<Dp>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)
private val SwitchThumbSpring = spring<Dp>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium
)
private val SwitchTrackSpec = tween<Color>(durationMillis = 180)
private val SliderThumbScaleSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium
)
private val RingSweepSpec = tween<Float>(durationMillis = 650, easing = FastOutSlowInEasing)
private val ProbBarSweepSpec = tween<Float>(durationMillis = 550, easing = FastOutSlowInEasing)
private val TileGaugeSweepSpec = tween<Float>(durationMillis = 500, easing = FastOutSlowInEasing)
private val PillColorSpec = tween<Color>(durationMillis = 160)

private val SearchClearEnter = fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.8f)
private val SearchClearExit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.8f)

private val LanguageOptions = listOf(
    AppLanguage.INDONESIAN to "ID",
    AppLanguage.ENGLISH to "EN"
)

private val DarkSegmentThumbColor = Color(0xFF636366)
private val DarkSegmentThumbBorder = Color.White.copy(alpha = 0.08f)
private val DarkLanguageThumbColor = Color(0xFF48484A)
private val DarkStatusGoodBg = Color(0xFF13331D)
private val DarkStatusAverageBg = Color(0xFF38270D)
private val DarkStatusBadBg = Color(0xFF3D1316)

private val MoistHaloColor = IosSystemBlue.copy(alpha = 0.20f)
private val TempHaloColor = IosSystemOrange.copy(alpha = 0.20f)
private val LightShadowAmbient = Color.Black.copy(alpha = 0.14f)
private val LightShadowSpot = Color.Black.copy(alpha = 0.18f)
private val SliderThumbBorderLight = Color.Black.copy(alpha = 0.12f)
private val SliderThumbBorderDark = Color.Black.copy(alpha = 0.24f)
private val SwitchThumbBorder = Color.Black.copy(alpha = 0.06f)

/**
 * Authentic Apple iOS Inset Grouped Section.
 * 18dp rounded card with a whisper-thin 0.5dp hairline border — crisp light-mode definition
 * and OLED dark-mode separation with zero drop-shadow GPU overdraw.
 */
@Composable
fun IosGroupedSection(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ios = LocalIosColors.current
    val cardBorder = remember(ios.hairline, ios.isDark) {
        BorderStroke(0.5.dp, ios.hairline.copy(alpha = if (ios.isDark) 0.55f else 0.7f))
    }
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        if (!header.isNullOrBlank()) {
            Text(
                text = header.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.7.sp
                ),
                color = ios.tertiaryLabel,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = GroupedCardShape,
            color = ios.card,
            border = cardBorder,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Column(content = content)
        }
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                color = ios.tertiaryLabel,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
        }
    }
}

@Composable
fun IosHairline(startInset: Dp = 16.dp) {
    val ios = LocalIosColors.current
    HorizontalDivider(
        modifier = Modifier.padding(start = startInset),
        thickness = 0.5.dp,
        color = ios.hairline.copy(alpha = if (ios.isDark) 0.6f else 0.72f)
    )
}

/**
 * Authentic 30dp Apple Settings Squircle Icon Badge.
 */
@Composable
fun IosIconSquircle(
    icon: ImageVector,
    backgroundColor: Color,
    iconTint: Color = Color.White,
    size: Dp = 30.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(SquircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

/**
 * Standard iOS Inset Table Row (52dp minimum touch target, bounded press feedback,
 * collision-safe trailing value + chevron layout for compact 360dp screens).
 */
@Composable
fun IosListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingText: String? = null,
    icon: ImageVector? = null,
    iconBg: Color = LocalIosColors.current.accent,
    showChevron: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val ios = LocalIosColors.current
    val clickableModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val rippleColor = remember(ios.label, ios.isDark) {
            ios.label.copy(alpha = if (ios.isDark) 0.16f else 0.08f)
        }
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = rippleColor),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(clickableModifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            IosIconSquircle(icon = icon, backgroundColor = iconBg)
            Spacer(Modifier.width(13.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                color = ios.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ios.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(10.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = ios.secondaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.widthIn(max = 132.dp)
            )
        }
        if (showChevron) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = IosIcons.ChevronRight,
                contentDescription = null,
                tint = ios.tertiaryLabel.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Authentic iOS Top Navigation Bar with generous 48dp `< Back` touch target,
 * optically centered ellipsizing title, and crisp 0.5dp bottom hairline.
 */
@Composable
fun IosNavigationBar(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    val ios = LocalIosColors.current
    val strings = LocalStrings.current
    val backInteraction = remember { MutableInteractionSource() }
    val backRippleColor = remember(ios.accent) { ios.accent.copy(alpha = 0.12f) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ios.groupedBackground)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(NavBackShape)
                    .clickable(
                        interactionSource = backInteraction,
                        indication = ripple(bounded = true, color = backRippleColor),
                        role = Role.Button,
                        onClick = onBack
                    )
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = IosIcons.ChevronLeft,
                    contentDescription = strings.back,
                    tint = ios.accent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = strings.back,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                    color = ios.accent,
                    maxLines = 1
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = ios.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 92.dp)
            )

            if (trailing != null) {
                Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp)) {
                    trailing()
                }
            }
        }
        IosHairline(startInset = 0.dp)
    }
}

/**
 * Authentic Apple UISegmentedControl with non-bouncy spring capsule thumb,
 * haptic tab feedback, and zero-recomposition placement-phase slide animation.
 */
@Composable
fun IosSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(SegmentTrackShape)
            .background(ios.fill)
            .padding(2.dp)
    ) {
        val segmentWidth = maxWidth / options.size
        val indicatorOffsetState = animateDpAsState(
            targetValue = segmentWidth * safeIndex,
            animationSpec = SegmentThumbSpring,
            label = "iosSegment"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(indicatorOffsetState.value.roundToPx(), 0) }
                .width(segmentWidth)
                .fillMaxHeight()
                .then(
                    if (!ios.isDark) {
                        Modifier.shadow(
                            elevation = 1.5.dp,
                            shape = SegmentPillShape,
                            ambientColor = LightShadowAmbient,
                            spotColor = LightShadowSpot
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(SegmentPillShape)
                .background(if (ios.isDark) DarkSegmentThumbColor else Color.White)
                .then(
                    if (ios.isDark) {
                        Modifier.border(0.5.dp, DarkSegmentThumbBorder, SegmentPillShape)
                    } else {
                        Modifier
                    }
                )
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { idx, label ->
                val isSelected = idx == safeIndex
                val interaction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (idx != safeIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelected(idx)
                            }
                        }
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = if (isSelected) ios.label else ios.secondaryLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Authentic Apple UISlider: 4dp precision track + 24dp circular white knob with crisp 0.5dp
 * hairline border, 1:1 fingertip drag alignment, and tactile min/max & step-detent haptics.
 */
@Composable
fun IosSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = LocalIosColors.current.accent,
    steps: Int = 0
) {
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val thumbSize = 24.dp
    val thumbRadiusPx = remember(density) { with(density) { 12.dp.toPx() } }

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentValueRange by rememberUpdatedState(valueRange)
    val currentSteps by rememberUpdatedState(steps)
    val currentFraction by rememberUpdatedState(fraction)

    var isDragging by remember { mutableStateOf(false) }
    var lastDetent by remember(valueRange, steps) { mutableIntStateOf(Int.MIN_VALUE) }

    val thumbScaleState = animateFloatAsState(
        targetValue = if (isDragging) 1.08f else 1f,
        animationSpec = SliderThumbScaleSpring,
        label = "iosSliderThumbScale"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val usableWidth = (maxWidth - thumbSize).coerceAtLeast(1.dp)
        val usableWidthPx = with(density) { usableWidth.toPx() }
        val currentUsableWidthPx by rememberUpdatedState(usableWidthPx)

        fun updateFromX(x: Float, isTap: Boolean) {
            val range = currentValueRange
            val activeSpan = (range.endInclusive - range.start).coerceAtLeast(0.0001f)
            val usablePx = currentUsableWidthPx.coerceAtLeast(1f)
            val rawFraction = ((x - thumbRadiusPx) / usablePx).coerceIn(0f, 1f)
            val stepCount = currentSteps
            val snappedFraction: Float
            val detentKey: Int
            if (stepCount > 0) {
                val idx = (rawFraction * stepCount).roundToInt().coerceIn(0, stepCount)
                snappedFraction = idx.toFloat() / stepCount.toFloat()
                detentKey = idx
                val prevIdx = if (lastDetent == Int.MIN_VALUE) {
                    (currentFraction * stepCount).roundToInt().coerceIn(0, stepCount)
                } else {
                    lastDetent
                }
                if (detentKey != prevIdx) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            } else {
                snappedFraction = rawFraction
                detentKey = when {
                    rawFraction <= 0.001f -> 0
                    rawFraction >= 0.999f -> 2
                    else -> 1
                }
                val isBoundary = detentKey == 0 || detentKey == 2
                if (isBoundary && (isTap || detentKey != lastDetent)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            lastDetent = detentKey
            currentOnValueChange(range.start + snappedFraction * activeSpan)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .pointerInput(Unit) {
                    detectTapGestures { offset -> updateFromX(offset.x, isTap = true) }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = true
                            val stepCount = currentSteps
                            lastDetent = if (stepCount > 0) {
                                (currentFraction * stepCount).roundToInt().coerceIn(0, stepCount)
                            } else {
                                when {
                                    currentFraction <= 0.001f -> 0
                                    currentFraction >= 0.999f -> 2
                                    else -> 1
                                }
                            }
                            updateFromX(startOffset.x, isTap = false)
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false }
                    ) { change, _ ->
                        change.consume()
                        updateFromX(change.position.x, isTap = false)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            // Refined 4dp track + thumb-aligned active fill (zero layout churn)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            ) {
                val halfH = size.height * 0.5f
                val corner = CornerRadius(halfH, halfH)
                drawRoundRect(
                    color = ios.fill,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = corner
                )
                if (fraction > 0f) {
                    val activeEnd = (thumbRadiusPx + (size.width - thumbRadiusPx * 2f).coerceAtLeast(0f) * fraction)
                        .coerceIn(size.height, size.width)
                    drawRoundRect(
                        color = activeColor,
                        topLeft = Offset.Zero,
                        size = Size(activeEnd, size.height),
                        cornerRadius = corner
                    )
                }
            }

            // Crisp 24dp circular white thumb with 0.5dp hairline definition on light cards
            Box(
                modifier = Modifier
                    .offset { IntOffset((usableWidthPx * fraction).roundToInt(), 0) }
                    .size(thumbSize)
                    .graphicsLayer {
                        val s = thumbScaleState.value
                        scaleX = s
                        scaleY = s
                    }
                    .shadow(
                        elevation = 3.dp,
                        shape = CircleShape,
                        ambientColor = LightShadowAmbient,
                        spotColor = LightShadowSpot
                    )
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(
                        width = 0.5.dp,
                        color = if (ios.isDark) SliderThumbBorderDark else SliderThumbBorderLight,
                        shape = CircleShape
                    )
            )
        }
    }
}

/**
 * Authentic Apple UISwitch (50x30dp capsule toggle) with tactile haptic feedback,
 * spring thumb glide, and zero-recomposition draw/layout animations.
 */
@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current
    val trackColorState = animateColorAsState(
        targetValue = if (checked) IosSystemGreen else ios.fill,
        animationSpec = SwitchTrackSpec,
        label = "iosSwitchTrack"
    )
    val thumbOffsetState = animateDpAsState(
        targetValue = if (checked) 21.dp else 2.dp,
        animationSpec = SwitchThumbSpring,
        label = "iosSwitchThumb"
    )
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(CircleShape)
            .drawBehind { drawRect(trackColorState.value) }
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Switch
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffsetState.value.roundToPx(), 0) }
                .size(26.dp)
                .shadow(
                    elevation = 2.dp,
                    shape = CircleShape,
                    ambientColor = LightShadowAmbient,
                    spotColor = LightShadowSpot
                )
                .clip(CircleShape)
                .background(Color.White)
                .border(0.5.dp, SwitchThumbBorder, CircleShape)
        )
    }
}

/**
 * Native Apple UISearchBar-inspired pill with smooth animated one-tap clear (`X`) button.
 */
@Composable
fun IosSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val strings = LocalStrings.current
    val haptic = LocalHapticFeedback.current
    val clearInteraction = remember { MutableInteractionSource() }
    val clearRippleColor = remember(ios.label) { ios.label.copy(alpha = 0.12f) }
    val borderColor = remember(ios.hairline, ios.isDark) {
        ios.hairline.copy(alpha = if (ios.isDark) 0.45f else 0.55f)
    }
    val cursorBrush = remember(ios.accent) { SolidColor(ios.accent) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(SearchBarShape)
            .background(ios.fill.copy(alpha = 0.85f))
            .border(0.5.dp, borderColor, SearchBarShape)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = IosIcons.Search,
            contentDescription = null,
            tint = ios.tertiaryLabel,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ios.tertiaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = ios.label),
                cursorBrush = cursorBrush,
                modifier = Modifier.fillMaxWidth()
            )
        }
        AnimatedVisibility(
            visible = query.isNotEmpty(),
            enter = SearchClearEnter,
            exit = SearchClearExit
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = clearInteraction,
                        indication = ripple(bounded = true, color = clearRippleColor),
                        role = Role.Button
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onQueryChange("")
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(ios.tertiaryLabel.copy(alpha = if (ios.isDark) 0.5f else 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IosIcons.Close,
                        contentDescription = strings.close,
                        tint = if (ios.isDark) ios.card else Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
        if (query.isEmpty()) {
            Spacer(Modifier.width(8.dp))
        }
    }
}

/**
 * Compact Language Switcher Pill for Top Navigation Bars (`ID | EN`) with tactile feedback,
 * crisp 0.5dp hairline border, and balanced optical symmetry.
 */
@Composable
fun IosLanguageCapsule(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val borderColor = remember(ios.hairline, ios.isDark) {
        ios.hairline.copy(alpha = if (ios.isDark) 0.6f else 0.75f)
    }

    Row(
        modifier = modifier
            .clip(CapsuleShape)
            .background(ios.fill)
            .border(0.5.dp, borderColor, CapsuleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggle()
            }
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LanguageOptions.forEach { (lang, code) ->
            val selected = language == lang
            Box(
                modifier = Modifier
                    .widthIn(min = 32.dp)
                    .then(
                        if (selected && !ios.isDark) {
                            Modifier.shadow(
                                elevation = 1.dp,
                                shape = CapsuleShape,
                                ambientColor = LightShadowAmbient,
                                spotColor = LightShadowSpot
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clip(CapsuleShape)
                    .background(
                        when {
                            !selected -> Color.Transparent
                            ios.isDark -> DarkLanguageThumbColor
                            else -> Color.White
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 0.2.sp
                    ),
                    color = if (selected) ios.label else ios.secondaryLabel,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SoilStrataSwatch(
    primaryHex: Long,
    secondaryHex: Long,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val brush = remember(primaryHex, secondaryHex) {
        Brush.verticalGradient(listOf(Color(primaryHex), Color(secondaryHex)))
    }
    val borderColor = remember(ios.isDark) {
        if (ios.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.12f)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(brush)
            .border(0.5.dp, borderColor, CircleShape)
    )
}

/**
 * Apple Fitness / Health inspired minimal circular ring gauge.
 * Features smooth 650ms entry sweep animation, tabular numerals, and cached Stroke
 * geometry (zero per-frame allocations and zero recompositions during sweep).
 */
@Composable
fun IosRingGauge(
    score: Int,
    ringSize: Dp = 62.dp,
    activeColor: Color = LocalIosColors.current.accent,
    trackColor: Color = LocalIosColors.current.fill,
    textColor: Color = LocalIosColors.current.label,
    subLabel: String = "/100",
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val compact = ringSize <= 66.dp
    val clampedScore = score.coerceIn(0, 100)

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val animatedProgressState = animateFloatAsState(
        targetValue = if (appeared) clampedScore / 100f else 0f,
        animationSpec = RingSweepSpec,
        label = "iosRing"
    )

    val strokePx = remember(compact, density) {
        with(density) { (if (compact) 5.dp else 6.5.dp).toPx() }
    }
    val ringStroke = remember(strokePx) {
        Stroke(width = strokePx, cap = StrokeCap.Round)
    }
    val inset = strokePx * 0.6f

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val arcSize = Size(
                width = (size.width - inset * 2f).coerceAtLeast(0f),
                height = (size.height - inset * 2f).coerceAtLeast(0f)
            )
            val topLeft = Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = ringStroke
            )
            drawArc(
                color = activeColor,
                startAngle = 135f,
                sweepAngle = 270f * animatedProgressState.value,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = ringStroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clampedScore",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 15.sp else 19.sp,
                    lineHeight = if (compact) 16.sp else 20.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor,
                maxLines = 1
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor.copy(alpha = 0.6f),
                maxLines = 1
            )
        }
    }
}

/**
 * Zero-allocation real-time dual-line telemetry chart.
 * Caches Path, Stroke, dashed PathEffect, colors, and pixel metrics outside onDraw
 * and clamps values inline without allocating temporary collections or iterators.
 */
@Composable
fun IosTelemetryChart(
    readings: List<IotReading>,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val density = LocalDensity.current

    val moistPath = remember { Path() }
    val tempPath = remember { Path() }
    val gridColor = remember(ios.hairline, ios.isDark) {
        ios.hairline.copy(alpha = if (ios.isDark) 0.45f else 0.6f)
    }
    val gridPathEffect = remember(density) {
        val dash = with(density) { 4.dp.toPx() }
        val gap = with(density) { 4.dp.toPx() }
        PathEffect.dashPathEffect(floatArrayOf(dash, gap), 0f)
    }
    val lineStroke = remember(density) {
        Stroke(
            width = with(density) { 2.4.dp.toPx() },
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    }
    val gridStrokePx = remember(density) { with(density) { 0.75.dp.toPx() } }
    val padYPx = remember(density) { with(density) { 10.dp.toPx() } }
    val dotRadiusPx = remember(density) { with(density) { 3.5.dp.toPx() } }
    val dotHaloRadiusPx = remember(density) { with(density) { 7.dp.toPx() } }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
    ) {
        val count = readings.size
        if (count < 2) return@Canvas

        val w = size.width
        val h = size.height
        val usableH = (h - padYPx * 2f).coerceAtLeast(1f)
        val startX = dotHaloRadiusPx
        val usableW = (w - dotHaloRadiusPx * 2f).coerceAtLeast(1f)

        for (step in 0..3) {
            val y = padYPx + usableH * (step / 3f)
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = gridStrokePx,
                pathEffect = gridPathEffect
            )
        }

        val dx = usableW / (count - 1)
        moistPath.reset()
        tempPath.reset()

        var lastX = startX
        var lastMoistY = padYPx + usableH
        var lastTempY = padYPx + usableH

        for (idx in 0 until count) {
            val r = readings[idx]
            val x = startX + idx * dx
            val mNorm = if (r.moisturePercent.isFinite()) {
                (r.moisturePercent / 100f).coerceIn(0f, 1f)
            } else {
                0f
            }
            val tNorm = if (r.temperatureCelsius.isFinite()) {
                (r.temperatureCelsius / 50f).coerceIn(0f, 1f)
            } else {
                0f
            }
            val my = padYPx + usableH * (1f - mNorm)
            val ty = padYPx + usableH * (1f - tNorm)

            if (idx == 0) {
                moistPath.moveTo(x, my)
                tempPath.moveTo(x, ty)
            } else {
                moistPath.lineTo(x, my)
                tempPath.lineTo(x, ty)
            }
            lastX = x
            lastMoistY = my
            lastTempY = ty
        }

        drawPath(path = moistPath, color = IosSystemBlue, style = lineStroke)
        drawPath(path = tempPath, color = IosSystemOrange, style = lineStroke)

        val moistEnd = Offset(lastX, lastMoistY)
        val tempEnd = Offset(lastX, lastTempY)
        drawCircle(color = MoistHaloColor, radius = dotHaloRadiusPx, center = moistEnd)
        drawCircle(color = IosSystemBlue, radius = dotRadiusPx, center = moistEnd)
        drawCircle(color = TempHaloColor, radius = dotHaloRadiusPx, center = tempEnd)
        drawCircle(color = IosSystemOrange, radius = dotRadiusPx, center = tempEnd)
    }
}

@Composable
fun ConditionStatusPill(
    status: SoilConditionStatus,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current
    val bg = when (status) {
        SoilConditionStatus.GOOD -> if (ios.isDark) DarkStatusGoodBg else StatusGoodBg
        SoilConditionStatus.AVERAGE -> if (ios.isDark) DarkStatusAverageBg else StatusAverageBg
        SoilConditionStatus.BAD -> if (ios.isDark) DarkStatusBadBg else StatusBadBg
        SoilConditionStatus.UNKNOWN -> ios.fill
    }
    val fg = when (status) {
        SoilConditionStatus.GOOD -> if (ios.isDark) IosSystemGreen else StatusGood
        SoilConditionStatus.AVERAGE -> if (ios.isDark) IosSystemOrange else StatusAverage
        SoilConditionStatus.BAD -> if (ios.isDark) IosSystemRed else StatusBad
        SoilConditionStatus.UNKNOWN -> ios.secondaryLabel
    }
    val label = when (status) {
        SoilConditionStatus.GOOD -> strings.conditionGood
        SoilConditionStatus.AVERAGE -> strings.conditionAverage
        SoilConditionStatus.BAD -> strings.conditionBad
        SoilConditionStatus.UNKNOWN -> "—"
    }
    val pillBorderColor = remember(fg, ios.isDark) {
        fg.copy(alpha = if (ios.isDark) 0.26f else 0.18f)
    }

    Row(
        modifier = modifier
            .clip(CapsuleShape)
            .background(bg)
            .border(0.5.dp, pillBorderColor, CapsuleShape)
            .padding(horizontal = 10.dp, vertical = 4.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(fg)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun ProbabilityRow(
    soilName: String,
    swatchHex: Long,
    confidence: Float,
    isPrimary: Boolean
) {
    val ios = LocalIosColors.current
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val targetProgress = confidence.coerceIn(0.015f, 1f)
    val animatedState = animateFloatAsState(
        targetValue = if (appeared) targetProgress else 0f,
        animationSpec = ProbBarSweepSpec,
        label = "probBar"
    )
    val barColor = if (isPrimary) ios.accent else ios.tertiaryLabel.copy(alpha = 0.55f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(Color(swatchHex))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = soilName,
                    style = if (isPrimary) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                    color = ios.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "${(confidence * 100f).toInt()}%",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = if (isPrimary) ios.accent else ios.secondaryLabel,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(ios.fill)
                .drawBehind {
                    val progress = animatedState.value
                    if (progress > 0f) {
                        val halfH = size.height * 0.5f
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset.Zero,
                            size = Size(size.width * progress, size.height),
                            cornerRadius = CornerRadius(halfH, halfH)
                        )
                    }
                }
        )
    }
}

@Composable
fun NutrientColumn(
    symbol: String,
    name: String,
    rating: NutrientRating,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current
    val fg = when (rating) {
        NutrientRating.HIGH -> if (ios.isDark) IosSystemGreen else StatusGood
        NutrientRating.MODERATE -> if (ios.isDark) IosSystemOrange else StatusAverage
        NutrientRating.LOW -> if (ios.isDark) IosSystemRed else StatusBad
    }
    val label = when (rating) {
        NutrientRating.HIGH -> strings.ratingHigh
        NutrientRating.MODERATE -> strings.ratingModerate
        NutrientRating.LOW -> strings.ratingLow
    }
    Column(
        modifier = modifier.padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = ios.label,
            maxLines = 1
        )
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = ios.secondaryLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IosPillTag(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) ios.accent else ios.card,
        animationSpec = PillColorSpec,
        label = "iosPillBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else ios.label,
        animationSpec = PillColorSpec,
        label = "iosPillFg"
    )
    val unselectedBorder = remember(ios.hairline, ios.isDark) {
        ios.hairline.copy(alpha = if (ios.isDark) 0.55f else 0.7f)
    }
    val pillRippleColor = remember(selected, ios.accent) {
        if (selected) Color.White.copy(alpha = 0.2f) else ios.accent.copy(alpha = 0.14f)
    }

    Box(
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(CapsuleShape)
            .background(bgColor)
            .then(
                if (!selected) {
                    Modifier.border(0.5.dp, unselectedBorder, CapsuleShape)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = true, color = pillRippleColor),
                role = Role.Button
            ) {
                if (!selected) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontFeatureSettings = "tnum"
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IosTelemetryGaugeTile(
    title: String,
    valueText: String,
    progress: Float,
    accent: Color,
    icon: ImageVector,
    rangeHint: String,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val density = LocalDensity.current
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val animatedState = animateFloatAsState(
        targetValue = if (appeared) progress.coerceIn(0f, 1f) else 0f,
        animationSpec = TileGaugeSweepSpec,
        label = "iotTileGauge"
    )
    val cardBorder = remember(ios.hairline, ios.isDark) {
        BorderStroke(0.5.dp, ios.hairline.copy(alpha = if (ios.isDark) 0.55f else 0.7f))
    }
    val gaugeStroke = remember(density) {
        Stroke(width = with(density) { 7.dp.toPx() }, cap = StrokeCap.Round)
    }
    val padPx = remember(density) { with(density) { 5.dp.toPx() } }

    Surface(
        modifier = modifier,
        shape = GroupedCardShape,
        color = ios.card,
        border = cardBorder,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ios.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.size(94.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val arcSize = Size(
                        width = (size.width - padPx * 2f).coerceAtLeast(0f),
                        height = (size.height - padPx * 2f).coerceAtLeast(0f)
                    )
                    val topLeft = Offset(padPx, padPx)
                    drawArc(
                        color = ios.fill,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = gaugeStroke
                    )
                    drawArc(
                        color = accent,
                        startAngle = 140f,
                        sweepAngle = 260f * animatedState.value,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = gaugeStroke
                    )
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = ios.label,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = rangeHint,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = ios.tertiaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
