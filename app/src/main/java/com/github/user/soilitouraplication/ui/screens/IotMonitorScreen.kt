package com.github.user.soilitouraplication.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.IotPresetScenario
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.IotSourceMode
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.github.user.soilitouraplication.ui.components.ConditionStatusBadge
import com.github.user.soilitouraplication.ui.components.SoilItCard
import com.github.user.soilitouraplication.ui.components.TelemetryGaugeCard
import com.github.user.soilitouraplication.ui.components.TelemetrySparklineChart
import com.github.user.soilitouraplication.ui.theme.MoistureTertiary
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import kotlin.math.roundToInt

@Composable
fun IotMonitorScreen(
    iotMode: IotSourceMode,
    currentReading: IotReading,
    history: List<IotReading>,
    sensorUrl: String,
    isPolling: Boolean,
    onBack: () -> Unit,
    onModeChange: (IotSourceMode) -> Unit,
    onSelectPreset: (IotPresetScenario) -> Unit,
    onUpdateSimValues: (Float, Float) -> Unit,
    onUpdateSensorUrl: (String) -> Unit,
    onPollNow: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    var urlInput by remember(sensorUrl) { mutableStateOf(sensorUrl) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 48.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.iotTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = currentReading.sensorLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ConditionStatusBadge(status = currentReading.condition)
                Spacer(Modifier.width(8.dp))
            }
        }

        // Mode Switcher (Simulator vs Live ESP32)
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                SegmentedButton(
                    selected = iotMode == IotSourceMode.SIMULATOR,
                    onClick = { onModeChange(IotSourceMode.SIMULATOR) },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) {
                    Text(strings.iotModeSimulator)
                }
                SegmentedButton(
                    selected = iotMode == IotSourceMode.LIVE_HTTP,
                    onClick = { onModeChange(IotSourceMode.LIVE_HTTP) },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Text(strings.iotModeLive)
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // Dual Telemetry Arc Gauges
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TelemetryGaugeCard(
                    title = strings.moistureLabel,
                    valueText = "${currentReading.moisturePercent.roundToInt()}%",
                    progress = currentReading.moisturePercent / 100f,
                    accentColor = MoistureTertiary,
                    icon = Icons.Rounded.WaterDrop,
                    rangeHint = "Ideal: 20–60%",
                    modifier = Modifier.weight(1f)
                )
                TelemetryGaugeCard(
                    title = strings.temperatureLabel,
                    valueText = "${"%.1f".format(currentReading.temperatureCelsius)}°C",
                    progress = (currentReading.temperatureCelsius / 50f).coerceIn(0f, 1f),
                    accentColor = Color(0xFFD96B27),
                    icon = Icons.Rounded.Thermostat,
                    rangeHint = "Ideal: 11–30°C",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        // Smart Agronomic Field Advice Banner
        item {
            val advice = AgronomicCalculator.iotFieldAdvice(
                currentReading.temperatureCelsius,
                currentReading.moisturePercent
            )
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (lang == AppLanguage.INDONESIAN) "Analisis Mikroklimat Tanah" else "Root-Zone Microclimate Advice",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = advice.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // Real-Time Dual Sparkline Trend Chart
        item {
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.trendChartTitle, style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendDot(MoistureTertiary, "%")
                            LegendDot(Color(0xFFD96B27), "°C")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    TelemetrySparklineChart(readings = history)
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // Mode-Specific Controls
        if (iotMode == IotSourceMode.SIMULATOR) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(strings.scenariosTitle, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(IotPresetScenario.entries) { preset ->
                        FilterChip(
                            selected = false,
                            onClick = { onSelectPreset(preset) },
                            label = {
                                Text(
                                    if (lang == AppLanguage.INDONESIAN) preset.labelId else preset.labelEn
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                SoilItCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.moistureLabel, style = MaterialTheme.typography.labelLarge)
                            Text("${currentReading.moisturePercent.roundToInt()}%", fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = currentReading.moisturePercent,
                            onValueChange = { onUpdateSimValues(currentReading.temperatureCelsius, it) },
                            valueRange = 2f..96f
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.temperatureLabel, style = MaterialTheme.typography.labelLarge)
                            Text("${"%.1f".format(currentReading.temperatureCelsius)}°C", fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = currentReading.temperatureCelsius,
                            onValueChange = { onUpdateSimValues(it, currentReading.moisturePercent) },
                            valueRange = 6f..42f
                        )
                    }
                }
            }
        } else {
            item {
                SoilItCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(strings.liveEndpointLabel, style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            placeholder = { Text("http://192.168.0.9/sensor") }
                        )
                        Text(
                            text = "JSON: {\"temperature\": 26.5, \"moisture\": 48, \"condition\": \"Good\"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                onUpdateSensorUrl(urlInput)
                                onPollNow()
                            },
                            enabled = !isPolling,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isPolling) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(strings.pollNowBtn)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
