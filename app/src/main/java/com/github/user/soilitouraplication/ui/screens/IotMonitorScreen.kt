package com.github.user.soilitouraplication.ui.screens

import android.os.SystemClock
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.IotPresetScenario
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.IotSourceMode
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.github.user.soilitouraplication.ui.components.ConditionStatusPill
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosNavigationBar
import com.github.user.soilitouraplication.ui.components.IosPillTag
import com.github.user.soilitouraplication.ui.components.IosSegmentedControl
import com.github.user.soilitouraplication.ui.components.IosSlider
import com.github.user.soilitouraplication.ui.components.IosTelemetryChart
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemGreen
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.IosSystemRed
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Immutable holder enabling Compose Strong Skipping for the live telemetry chart
 * without copying or rebuilding the backing history list inside composition.
 */
@Immutable
private data class TelemetryHistory(val readings: List<IotReading>)

private enum class LiveConnectionState {
    IDLE,
    CONNECTING,
    CONNECTED,
    ERROR,
    INVALID_URL
}

@Composable
fun IotMonitorScreen(
    iotMode: IotSourceMode,
    currentReading: IotReading,
    history: List<IotReading>,
    sensorUrl: String,
    isPolling: Boolean,
    onBack: () -> Unit,
    onSetStreamActive: (Boolean) -> Unit,
    onModeChange: (IotSourceMode) -> Unit,
    onSelectPreset: (IotPresetScenario) -> Unit,
    onUpdateSimValues: (Float, Float) -> Unit,
    onUpdateSensorUrl: (String) -> Unit,
    onPollNow: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val haptics = LocalHapticFeedback.current

    var urlInput by remember(sensorUrl) { mutableStateOf(sensorUrl) }
    var activePreset by remember { mutableStateOf<IotPresetScenario?>(null) }

    // Track live HTTP poll round-trip latency and reachability cleanly without modifying ViewModel
    var pollStartedAtMs by remember { mutableLongStateOf(0L) }
    var baselineLiveTimestampMs by remember { mutableLongStateOf(0L) }
    var lastLatencyMs by remember { mutableStateOf<Long?>(null) }
    var connectionState by remember { mutableStateOf(LiveConnectionState.IDLE) }

    val latestReadingState = rememberUpdatedState(currentReading)
    val latestOnUpdateSimValues = rememberUpdatedState(onUpdateSimValues)

    LaunchedEffect(isPolling) {
        if (isPolling) {
            val reading = latestReadingState.value
            pollStartedAtMs = SystemClock.elapsedRealtime()
            baselineLiveTimestampMs = if (reading.source == IotSourceMode.LIVE_HTTP) {
                reading.timestampMillis
            } else {
                0L
            }
            connectionState = LiveConnectionState.CONNECTING
        } else if (pollStartedAtMs > 0L) {
            val elapsed = (SystemClock.elapsedRealtime() - pollStartedAtMs).coerceAtLeast(1L)
            val reading = latestReadingState.value
            val reached = reading.source == IotSourceMode.LIVE_HTTP &&
                reading.timestampMillis > baselineLiveTimestampMs
            lastLatencyMs = elapsed
            connectionState = if (reached) LiveConnectionState.CONNECTED else LiveConnectionState.ERROR
            pollStartedAtMs = 0L
        }
    }

    // Runs simulation coroutine STRICTLY while IoT Monitor is visible (0% idle CPU/battery)
    DisposableEffect(Unit) {
        onSetStreamActive(true)
        onDispose { onSetStreamActive(false) }
    }

    val modeOptions = remember(strings) {
        listOf(strings.iotModeSimulator, strings.iotModeLive)
    }
    val stableHistory = remember(history) { TelemetryHistory(history) }
    val advice = remember(currentReading.temperatureCelsius, currentReading.moisturePercent) {
        AgronomicCalculator.iotFieldAdvice(
            currentReading.temperatureCelsius,
            currentReading.moisturePercent
        )
    }

    val moistureRounded = currentReading.moisturePercent.roundToInt()
    val tempFormatted = formatTenths(currentReading.temperatureCelsius)
    val moistureOptimal = currentReading.moisturePercent >= 20f && currentReading.moisturePercent <= 60f
    val tempOptimal = currentReading.temperatureCelsius >= 11f && currentReading.temperatureCelsius <= 30f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
    ) {
        IosNavigationBar(
            title = strings.iotTitle,
            onBack = onBack,
            trailing = { ConditionStatusPill(status = currentReading.condition) }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "iot_mode", contentType = "mode_selector") {
                IosSegmentedControl(
                    options = modeOptions,
                    selectedIndex = if (iotMode == IotSourceMode.SIMULATOR) 0 else 1,
                    onSelected = { idx ->
                        val nextMode = if (idx == 0) IotSourceMode.SIMULATOR else IotSourceMode.LIVE_HTTP
                        if (nextMode != iotMode) {
                            if (nextMode == IotSourceMode.LIVE_HTTP) activePreset = null
                            onModeChange(nextMode)
                        }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item(key = "iot_gauges", contentType = "gauge_pair") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WeatherTelemetryGaugeTile(
                        title = strings.moistureLabel,
                        valueText = "$moistureRounded%",
                        progress = currentReading.moisturePercent / 100f,
                        accent = IosSystemBlue,
                        icon = IosIcons.Droplet,
                        rangeHint = "Ideal 20–60%",
                        inIdealRange = moistureOptimal,
                        modifier = Modifier.weight(1f)
                    )
                    WeatherTelemetryGaugeTile(
                        title = strings.temperatureLabel,
                        valueText = "$tempFormatted°C",
                        progress = (currentReading.temperatureCelsius / 50f).coerceIn(0f, 1f),
                        accent = IosSystemOrange,
                        icon = IosIcons.Thermometer,
                        rangeHint = "Ideal 11–30°C",
                        inIdealRange = tempOptimal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "iot_advice", contentType = "advice_card") {
                IosGroupedSection(
                    header = if (lang == AppLanguage.INDONESIAN) "Analisis Mikroklimat" else "Microclimate Analysis"
                ) {
                    Text(
                        text = advice.get(lang),
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = ios.label,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            item(key = "iot_chart", contentType = "telemetry_chart") {
                TelemetryChartCard(
                    title = strings.trendChartTitle,
                    footer = currentReading.sensorLabel,
                    moistureLegend = "${strings.moistureLabel} (%)",
                    tempLegend = "${strings.temperatureLabel} (°C)",
                    history = stableHistory
                )
            }

            if (iotMode == IotSourceMode.SIMULATOR) {
                item(key = "sim_presets", contentType = "preset_row") {
                    Column {
                        Text(
                            text = strings.scenariosTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            ),
                            color = ios.tertiaryLabel,
                            modifier = Modifier.padding(start = 30.dp, bottom = 8.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = IotPresetScenario.entries,
                                key = { it.name },
                                contentType = { "iot_preset_pill" }
                            ) { preset ->
                                IosPillTag(
                                    text = if (lang == AppLanguage.INDONESIAN) preset.labelId else preset.labelEn,
                                    selected = activePreset == preset,
                                    onClick = {
                                        if (activePreset == preset) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        activePreset = preset
                                        onSelectPreset(preset)
                                    }
                                )
                            }
                        }
                    }
                }

                item(key = "sim_sliders", contentType = "calibration_sliders") {
                    IosGroupedSection(
                        header = if (lang == AppLanguage.INDONESIAN) "Kalibrasi Manual" else "Manual Calibration"
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.moistureLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text(
                                    text = "$moistureRounded%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    color = IosSystemBlue
                                )
                            }
                            IosSlider(
                                value = currentReading.moisturePercent,
                                valueRange = 2f..96f,
                                onValueChange = { nextMoisture ->
                                    activePreset = null
                                    latestOnUpdateSimValues.value(
                                        latestReadingState.value.temperatureCelsius,
                                        nextMoisture
                                    )
                                },
                                activeColor = IosSystemBlue
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.temperatureLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text(
                                    text = "$tempFormatted°C",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    color = IosSystemOrange
                                )
                            }
                            IosSlider(
                                value = currentReading.temperatureCelsius,
                                valueRange = 6f..42f,
                                onValueChange = { nextTemp ->
                                    activePreset = null
                                    latestOnUpdateSimValues.value(
                                        nextTemp,
                                        latestReadingState.value.moisturePercent
                                    )
                                },
                                activeColor = IosSystemOrange
                            )
                        }
                    }
                }
            } else {
                item(key = "live_endpoint", contentType = "live_endpoint_card") {
                    LiveEsp32EndpointCard(
                        header = strings.liveEndpointLabel,
                        pollButtonLabel = strings.pollNowBtn,
                        urlInput = urlInput,
                        onUrlChange = { updated ->
                            urlInput = updated
                            if (connectionState == LiveConnectionState.INVALID_URL) {
                                connectionState = LiveConnectionState.IDLE
                            }
                        },
                        isPolling = isPolling,
                        connectionState = connectionState,
                        lastLatencyMs = lastLatencyMs,
                        lang = lang,
                        onPollTrigger = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val trimmed = urlInput.trim()
                            val validScheme = trimmed.startsWith("http://", ignoreCase = true) ||
                                trimmed.startsWith("https://", ignoreCase = true)
                            if (!validScheme) {
                                connectionState = LiveConnectionState.INVALID_URL
                            } else {
                                urlInput = trimmed
                                onUpdateSensorUrl(trimmed)
                                onPollNow()
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Apple Weather / HomeKit inspired radial telemetry gauge tile:
 * - Zero per-frame Stroke allocation inside Canvas
 * - Tabular numerals ("tnum") prevent horizontal jitter during live sensor updates
 * - Crisp 0.5.dp hairline border & ideal-range status dot
 */
@Composable
private fun WeatherTelemetryGaugeTile(
    title: String,
    valueText: String,
    progress: Float,
    accent: Color,
    icon: ImageVector,
    rangeHint: String,
    inIdealRange: Boolean,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val density = LocalDensity.current
    val stroke = remember(density) {
        Stroke(width = with(density) { 7.dp.toPx() }, cap = StrokeCap.Round)
    }
    val padPx = remember(density) { with(density) { 5.dp.toPx() } }

    val animatedState = animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "weatherGaugeArc"
    )
    val cardBorder = remember(ios.hairline, ios.isDark) {
        BorderStroke(0.5.dp, ios.hairline.copy(alpha = if (ios.isDark) 0.55f else 0.7f))
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ios.card,
        border = cardBorder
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
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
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
                        style = stroke
                    )
                    drawArc(
                        color = accent,
                        startAngle = 140f,
                        sweepAngle = 260f * animatedState.value,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = ios.label,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (inIdealRange) IosSystemGreen else IosSystemOrange)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = rangeHint,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = ios.tertiaryLabel,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TelemetryChartCard(
    title: String,
    footer: String,
    moistureLegend: String,
    tempLegend: String,
    history: TelemetryHistory
) {
    IosGroupedSection(
        header = title,
        footer = footer
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                LegendPill(IosSystemBlue, moistureLegend)
                Spacer(Modifier.width(12.dp))
                LegendPill(IosSystemOrange, tempLegend)
            }
            Spacer(Modifier.height(10.dp))
            IosTelemetryChart(readings = history.readings)
        }
    }
}

@Composable
private fun LiveEsp32EndpointCard(
    header: String,
    pollButtonLabel: String,
    urlInput: String,
    onUrlChange: (String) -> Unit,
    isPolling: Boolean,
    connectionState: LiveConnectionState,
    lastLatencyMs: Long?,
    lang: AppLanguage,
    onPollTrigger: () -> Unit
) {
    val ios = LocalIosColors.current

    val statusColor = when (connectionState) {
        LiveConnectionState.CONNECTING -> IosSystemBlue
        LiveConnectionState.CONNECTED -> IosSystemGreen
        LiveConnectionState.ERROR, LiveConnectionState.INVALID_URL -> IosSystemRed
        LiveConnectionState.IDLE -> ios.tertiaryLabel
    }

    val statusText = when (connectionState) {
        LiveConnectionState.CONNECTING ->
            if (lang == AppLanguage.INDONESIAN) "Menghubungkan ke sensor..." else "Connecting to sensor..."
        LiveConnectionState.CONNECTED ->
            if (lang == AppLanguage.INDONESIAN) "Terhubung ke ESP32 / API" else "Connected to ESP32 / API"
        LiveConnectionState.ERROR ->
            if (lang == AppLanguage.INDONESIAN) "Sensor tidak terjangkau — periksa Wi-Fi / IP" else "Sensor unreachable — check Wi-Fi / IP"
        LiveConnectionState.INVALID_URL ->
            if (lang == AppLanguage.INDONESIAN) "URL harus diawali http:// atau https://" else "URL must start with http:// or https://"
        LiveConnectionState.IDLE ->
            if (lang == AppLanguage.INDONESIAN) "Siap membaca endpoint HTTP JSON" else "Ready to poll HTTP JSON endpoint"
    }

    val inputBorderColor = when (connectionState) {
        LiveConnectionState.INVALID_URL, LiveConnectionState.ERROR -> IosSystemRed.copy(alpha = 0.6f)
        LiveConnectionState.CONNECTED -> IosSystemGreen.copy(alpha = 0.55f)
        else -> ios.hairline
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = header.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            ),
            color = ios.tertiaryLabel,
            modifier = Modifier.padding(start = 14.dp, bottom = 7.dp)
        )

        val cardBorder = remember(ios.hairline, ios.isDark) {
            BorderStroke(0.5.dp, ios.hairline.copy(alpha = if (ios.isDark) 0.55f else 0.7f))
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = ios.card,
            border = cardBorder
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Connection status & latency banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor.copy(alpha = 0.10f))
                        .border(0.5.dp, statusColor.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (connectionState == LiveConnectionState.IDLE) ios.secondaryLabel else statusColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (lastLatencyMs != null &&
                        (connectionState == LiveConnectionState.CONNECTED || connectionState == LiveConnectionState.ERROR)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ios.card)
                                .border(0.5.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "$lastLatencyMs ms",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = statusColor,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Crisp 0.5.dp bordered URL input field
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ios.fill.copy(alpha = 0.7f))
                        .border(0.5.dp, inputBorderColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (urlInput.isEmpty()) {
                        Text(
                            text = "http://192.168.4.1/sensor",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ios.tertiaryLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = urlInput,
                        onValueChange = onUrlChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = ios.label),
                        cursorBrush = SolidColor(ios.accent),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (!isPolling) onPollTrigger() }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = onPollTrigger,
                    enabled = !isPolling,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ios.accent,
                        contentColor = Color.White
                    )
                ) {
                    if (isPolling) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(IosIcons.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(pollButtonLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Text(
            text = "Expected JSON: {\"temperature\": 26.5, \"moisture\": 48}",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = ios.tertiaryLabel,
            modifier = Modifier.padding(start = 14.dp, top = 7.dp)
        )
    }
}

@Composable
private fun LegendPill(color: Color, label: String) {
    val ios = LocalIosColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = ios.secondaryLabel)
    }
}

private fun formatTenths(value: Float): String {
    val scaled = (value * 10f).roundToInt()
    val whole = scaled / 10
    val frac = abs(scaled % 10)
    return if (scaled < 0 && whole == 0) "-0.$frac" else "$whole.$frac"
}
