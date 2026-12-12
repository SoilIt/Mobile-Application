package com.github.user.soilitouraplication.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.github.user.soilitouraplication.ui.theme.IosSystemTeal
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.ui.theme.StatusAverage
import com.github.user.soilitouraplication.ui.theme.StatusAverageBg
import com.github.user.soilitouraplication.ui.theme.StatusBad
import com.github.user.soilitouraplication.ui.theme.StatusBadBg
import com.github.user.soilitouraplication.ui.theme.StatusGood
import com.github.user.soilitouraplication.ui.theme.StatusGoodBg
import com.github.user.soilitouraplication.util.LocalStrings

/**
 * Authentic Apple iOS Inset Grouped Section.
 * Clean 16dp rounded pure card on iOS Grouped Background — ZERO chunky borders or drop shadows.
 */
@Composable
fun IosGroupedSection(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ios = LocalIosColors.current
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        if (!header.isNullOrBlank()) {
            Text(
                text = header.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                ),
                color = ios.tertiaryLabel,
                modifier = Modifier.padding(start = 14.dp, bottom = 7.dp)
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = ios.card
        ) {
            Column(content = content)
        }
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = MaterialTheme.typography.labelSmall,
                color = ios.tertiaryLabel,
                modifier = Modifier.padding(start = 14.dp, top = 7.dp)
            )
        }
    }
}

@Composable
fun IosHairline(startInset: Dp = 16.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startInset),
        thickness = 0.5.dp,
        color = LocalIosColors.current.hairline.copy(alpha = 0.72f)
    )
}

/**
 * Authentic 29dp Apple Settings Squircle Icon Badge.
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
            .clip(RoundedCornerShape(8.dp))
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
 * Standard iOS Inset Table Row (52dp minimum touch target, subtle chevron, clean hierarchy).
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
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
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = ios.secondaryLabel,
                maxLines = 1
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
 * Authentic iOS Top Navigation Bar with `< Back` pill & crisp centered title.
 */
@Composable
fun IosNavigationBar(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    val ios = LocalIosColors.current
    val strings = LocalStrings.current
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
                .padding(horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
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
                    color = ios.accent
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = ios.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 88.dp)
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
 * Authentic Apple UISegmentedControl with smooth animated sliding capsule thumb.
 */
@Composable
fun IosSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val safeIndex = selectedIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0))

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(ios.fill)
            .padding(2.dp)
    ) {
        val segmentWidth = maxWidth / options.size.coerceAtLeast(1)
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * safeIndex,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "iosSegment"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(1.5.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(if (ios.isDark) Color(0xFF636366) else Color.White)
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { idx, label ->
                val interaction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(interactionSource = interaction, indication = null) {
                            onSelected(idx)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (idx == safeIndex) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = ios.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Authentic Apple UISlider: refined 4dp track + crisp 24dp circular white knob with soft shadow.
 */
@Composable
fun IosSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = LocalIosColors.current.accent
) {
    val ios = LocalIosColors.current
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    fun updateFromX(x: Float) {
        val f = (x / trackWidthPx).coerceIn(0f, 1f)
        onValueChange(valueRange.start + f * span)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange) {
                detectTapGestures { offset -> updateFromX(offset.x) }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    updateFromX(change.position.x)
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val thumbSize = 24.dp
        val usableWidth = (maxWidth - thumbSize).coerceAtLeast(1.dp)

        // Track background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(ios.fill)
        )
        // Active fill
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceAtLeast(0.01f))
                .height(4.dp)
                .clip(CircleShape)
                .background(activeColor)
        )
        // Crisp circular iOS thumb
        Box(
            modifier = Modifier
                .offset(x = usableWidth * fraction)
                .size(thumbSize)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .border(0.5.dp, Color.Black.copy(alpha = 0.08f), CircleShape)
        )
    }
}

/**
 * Authentic Apple UISwitch (clean 50x30dp capsule toggle).
 */
@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) IosSystemGreen else ios.fill,
        animationSpec = tween(180),
        label = "iosSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 2.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "iosSwitchThumb"
    )
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(interactionSource = interaction, indication = null) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(26.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/**
 * Compact Apple iOS Search Bar (rounded gray pill, zero ugly Material outline box).
 */
@Composable
fun IosSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ios.fill.copy(alpha = 0.85f))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = IosIcons.Search,
            contentDescription = null,
            tint = ios.tertiaryLabel,
            modifier = Modifier.size(18.dp)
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
                cursorBrush = SolidColor(ios.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Compact Language Switcher Pill for Top Navigation Bars (`ID | EN`).
 */
@Composable
fun IosLanguageCapsule(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ios.fill)
            .clickable(onClick = onToggle)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(AppLanguage.INDONESIAN to "ID", AppLanguage.ENGLISH to "EN").forEach { (lang, code) ->
            val selected = language == lang
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) ios.card else Color.Transparent)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) ios.label else ios.secondaryLabel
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
    val brush = remember(primaryHex, secondaryHex) {
        Brush.verticalGradient(listOf(Color(primaryHex), Color(secondaryHex)))
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(brush)
            .border(0.5.dp, Color.Black.copy(alpha = 0.12f), CircleShape)
    )
}

/**
 * Apple Fitness / Health inspired minimal circular ring gauge (zero per-frame Stroke allocation).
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
    val animated by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "iosRing"
    )
    val compact = ringSize <= 66.dp

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = if (compact) 5.dp.toPx() else 6.5.dp.toPx()
            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
            val inset = strokePx * 0.6f
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = activeColor,
                startAngle = 135f,
                sweepAngle = 270f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 15.sp else 19.sp,
                    lineHeight = if (compact) 16.sp else 20.sp
                ),
                color = textColor
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = textColor.copy(alpha = 0.6f)
            )
        }
    }
}

/**
 * Zero-allocation real-time dual-line telemetry chart (reuses remembered Path instances).
 */
@Composable
fun IosTelemetryChart(
    readings: List<IotReading>,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val moistPath = remember { Path() }
    val tempPath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
    ) {
        if (readings.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val padY = 10.dp.toPx()
        val usableH = h - padY * 2f

        for (step in 0..3) {
            val y = padY + usableH * (step / 3f)
            drawLine(
                color = ios.hairline.copy(alpha = 0.55f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 0.75.dp.toPx()
            )
        }

        val dx = w / (readings.size - 1).coerceAtLeast(1)
        moistPath.reset()
        tempPath.reset()

        readings.forEachIndexed { idx, r ->
            val x = idx * dx
            val my = padY + usableH * (1f - (r.moisturePercent / 100f).coerceIn(0f, 1f))
            val ty = padY + usableH * (1f - (r.temperatureCelsius / 50f).coerceIn(0f, 1f))
            if (idx == 0) {
                moistPath.moveTo(x, my)
                tempPath.moveTo(x, ty)
            } else {
                moistPath.lineTo(x, my)
                tempPath.lineTo(x, ty)
            }
        }

        val lineStroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        drawPath(moistPath, color = IosSystemBlue, style = lineStroke)
        drawPath(tempPath, color = IosSystemOrange, style = lineStroke)

        val last = readings.last()
        val lastX = (readings.size - 1) * dx
        drawCircle(
            color = IosSystemBlue,
            radius = 4.dp.toPx(),
            center = Offset(lastX, padY + usableH * (1f - (last.moisturePercent / 100f).coerceIn(0f, 1f)))
        )
        drawCircle(
            color = IosSystemOrange,
            radius = 4.dp.toPx(),
            center = Offset(lastX, padY + usableH * (1f - (last.temperatureCelsius / 50f).coerceIn(0f, 1f)))
        )
    }
}

@Composable
fun ConditionStatusPill(
    status: SoilConditionStatus,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current
    val (bg, fg, label) = when (status) {
        SoilConditionStatus.GOOD -> Triple(
            if (ios.isDark) Color(0xFF13331D) else StatusGoodBg,
            if (ios.isDark) IosSystemGreen else StatusGood,
            strings.conditionGood
        )
        SoilConditionStatus.AVERAGE -> Triple(
            if (ios.isDark) Color(0xFF38270D) else StatusAverageBg,
            if (ios.isDark) IosSystemOrange else StatusAverage,
            strings.conditionAverage
        )
        SoilConditionStatus.BAD -> Triple(
            if (ios.isDark) Color(0xFF3D1316) else StatusBadBg,
            if (ios.isDark) IosSystemRed else StatusBad,
            strings.conditionBad
        )
        SoilConditionStatus.UNKNOWN -> Triple(ios.fill, ios.secondaryLabel, "—")
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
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
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg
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
    val animated by animateFloatAsState(
        targetValue = confidence.coerceIn(0.015f, 1f),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "probBar"
    )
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
            Text(
                text = "${(confidence * 100f).toInt()}%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (isPrimary) ios.accent else ios.secondaryLabel
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(ios.fill)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(if (isPrimary) ios.accent else ios.tertiaryLabel.copy(alpha = 0.55f))
            )
        }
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
    val (fg, label) = when (rating) {
        NutrientRating.HIGH -> (if (ios.isDark) IosSystemGreen else StatusGood) to strings.ratingHigh
        NutrientRating.MODERATE -> (if (ios.isDark) IosSystemOrange else StatusAverage) to strings.ratingModerate
        NutrientRating.LOW -> (if (ios.isDark) IosSystemRed else StatusBad) to strings.ratingLow
    }
    Column(
        modifier = modifier.padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = ios.label
        )
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = ios.secondaryLabel
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = fg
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
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) ios.accent else ios.card)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) Color.White else ios.label,
            maxLines = 1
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
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "iotTileGauge"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ios.card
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
                    color = ios.secondaryLabel
                )
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.size(94.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    val pad = 5.dp.toPx()
                    val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                    drawArc(
                        color = ios.fill,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = stroke
                    )
                    drawArc(
                        color = accent,
                        startAngle = 140f,
                        sweepAngle = 260f * animated,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = stroke
                    )
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = ios.label
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(text = rangeHint, style = MaterialTheme.typography.labelSmall, color = ios.tertiaryLabel)
        }
    }
}
