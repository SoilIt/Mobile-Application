package com.github.user.soilitouraplication.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.NutrientRating
import com.github.user.soilitouraplication.data.model.SoilConditionStatus
import com.github.user.soilitouraplication.ui.theme.MoistureTertiary
import com.github.user.soilitouraplication.ui.theme.StatusAverage
import com.github.user.soilitouraplication.ui.theme.StatusAverageBg
import com.github.user.soilitouraplication.ui.theme.StatusBad
import com.github.user.soilitouraplication.ui.theme.StatusBadBg
import com.github.user.soilitouraplication.ui.theme.StatusGood
import com.github.user.soilitouraplication.ui.theme.StatusGoodBg
import com.github.user.soilitouraplication.util.LocalStrings

@Composable
fun SoilItCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        content()
    }
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(AppLanguage.INDONESIAN to "ID", AppLanguage.ENGLISH to "EN").forEach { (lang, code) ->
                val selected = language == lang
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) Color.White else Color.Transparent)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) Color(0xFF1F4E35) else Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun SoilStrataSwatch(
    primaryHex: Long,
    secondaryHex: Long,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(primaryHex), Color(secondaryHex))
                )
            )
            .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
    )
}

@Composable
fun SoilHealthRing(
    score: Int,
    label: String,
    ringSize: Dp = 84.dp,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "soilHealthRing"
    )
    val isCompact = ringSize <= 74.dp
    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidthPx = if (isCompact) 6.dp.toPx() else 7.5.dp.toPx()
            val stroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            val pad = strokeWidthPx * 0.75f
            val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = activeColor,
                startAngle = 135f,
                sweepAngle = 270f * animatedProgress,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isCompact) 17.sp else 20.sp,
                    lineHeight = if (isCompact) 19.sp else 22.sp
                ),
                color = textColor
            )
            Text(
                text = "/100",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (isCompact) 9.sp else 10.sp
                ),
                color = textColor.copy(alpha = 0.72f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun TelemetryGaugeCard(
    title: String,
    valueText: String,
    progress: Float,
    accentColor: Color,
    icon: ImageVector,
    rangeHint: String,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "telemetryGauge"
    )
    SoilItCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier.size(104.dp),
                contentAlignment = Alignment.Center
            ) {
                val track = MaterialTheme.colorScheme.surfaceVariant
                Canvas(modifier = Modifier.matchParentSize()) {
                    val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    val pad = 8.dp.toPx()
                    val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                    drawArc(
                        color = track,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = stroke
                    )
                    drawArc(
                        color = accentColor,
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
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = rangeHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TelemetrySparklineChart(
    readings: List<IotReading>,
    modifier: Modifier = Modifier
) {
    val moistureColor = MoistureTertiary
    val tempColor = Color(0xFFD96B27)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
    ) {
        if (readings.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val padY = 12.dp.toPx()
        val usableH = h - padY * 2

        // Horizontal guide lines
        for (step in 0..3) {
            val y = padY + usableH * (step / 3f)
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val dx = w / (readings.size - 1).coerceAtLeast(1)

        // Moisture line (0..100%)
        val moistPath = Path()
        readings.forEachIndexed { idx, r ->
            val x = idx * dx
            val y = padY + usableH * (1f - (r.moisturePercent / 100f).coerceIn(0f, 1f))
            if (idx == 0) moistPath.moveTo(x, y) else moistPath.lineTo(x, y)
        }
        drawPath(
            path = moistPath,
            color = moistureColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Temperature line (0..50°C scaled)
        val tempPath = Path()
        readings.forEachIndexed { idx, r ->
            val x = idx * dx
            val y = padY + usableH * (1f - (r.temperatureCelsius / 50f).coerceIn(0f, 1f))
            if (idx == 0) tempPath.moveTo(x, y) else tempPath.lineTo(x, y)
        }
        drawPath(
            path = tempPath,
            color = tempColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Latest endpoint dots
        val last = readings.last()
        val lastX = (readings.size - 1) * dx
        drawCircle(
            color = moistureColor,
            radius = 5.dp.toPx(),
            center = Offset(lastX, padY + usableH * (1f - (last.moisturePercent / 100f).coerceIn(0f, 1f)))
        )
        drawCircle(
            color = tempColor,
            radius = 5.dp.toPx(),
            center = Offset(lastX, padY + usableH * (1f - (last.temperatureCelsius / 50f).coerceIn(0f, 1f)))
        )
    }
}

@Composable
fun ConditionStatusBadge(
    status: SoilConditionStatus,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val (bg, fg, label) = when (status) {
        SoilConditionStatus.GOOD -> Triple(StatusGoodBg, StatusGood, strings.conditionGood)
        SoilConditionStatus.AVERAGE -> Triple(StatusAverageBg, StatusAverage, strings.conditionAverage)
        SoilConditionStatus.BAD -> Triple(StatusBadBg, StatusBad, strings.conditionBad)
        SoilConditionStatus.UNKNOWN -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "—"
        )
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}

@Composable
fun ConfidenceProbabilityBar(
    soilName: String,
    swatchHex: Long,
    confidence: Float,
    isPrimary: Boolean,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(
        targetValue = confidence.coerceIn(0.02f, 1f),
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "confidenceBar"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(swatchHex))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = soilName,
                    style = if (isPrimary) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${(confidence * 100f).toInt()}%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isPrimary) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
                    )
            )
        }
    }
}

@Composable
fun NutrientRatingChip(
    symbol: String,
    name: String,
    rating: NutrientRating,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val (bg, fg, text) = when (rating) {
        NutrientRating.HIGH -> Triple(StatusGoodBg, StatusGood, strings.ratingHigh)
        NutrientRating.MODERATE -> Triple(StatusAverageBg, StatusAverage, strings.ratingModerate)
        NutrientRating.LOW -> Triple(StatusBadBg, StatusBad, strings.ratingLow)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = fg
                )
            }
        }
    }
}

@Composable
fun BentoFeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    badgeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SoilItCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
