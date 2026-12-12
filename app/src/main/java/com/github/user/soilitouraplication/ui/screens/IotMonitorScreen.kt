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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.github.user.soilitouraplication.ui.components.IosTelemetryGaugeTile
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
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
    var urlInput by remember(sensorUrl) { mutableStateOf(sensorUrl) }

    // Runs simulation coroutine STRICTLY while IoT Monitor is visible (0% idle CPU/battery)
    DisposableEffect(Unit) {
        onSetStreamActive(true)
        onDispose { onSetStreamActive(false) }
    }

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
            item(key = "iot_mode") {
                IosSegmentedControl(
                    options = listOf(strings.iotModeSimulator, strings.iotModeLive),
                    selectedIndex = if (iotMode == IotSourceMode.SIMULATOR) 0 else 1,
                    onSelected = { idx ->
                        onModeChange(if (idx == 0) IotSourceMode.SIMULATOR else IotSourceMode.LIVE_HTTP)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item(key = "iot_gauges") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IosTelemetryGaugeTile(
                        title = strings.moistureLabel,
                        valueText = "${currentReading.moisturePercent.roundToInt()}%",
                        progress = currentReading.moisturePercent / 100f,
                        accent = IosSystemBlue,
                        icon = IosIcons.Droplet,
                        rangeHint = "Ideal 20–60%",
                        modifier = Modifier.weight(1f)
                    )
                    IosTelemetryGaugeTile(
                        title = strings.temperatureLabel,
                        valueText = "${"%.1f".format(currentReading.temperatureCelsius)}°C",
                        progress = (currentReading.temperatureCelsius / 50f).coerceIn(0f, 1f),
                        accent = IosSystemOrange,
                        icon = IosIcons.Thermometer,
                        rangeHint = "Ideal 11–30°C",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "iot_advice") {
                val advice = AgronomicCalculator.iotFieldAdvice(
                    currentReading.temperatureCelsius,
                    currentReading.moisturePercent
                )
                IosGroupedSection(
                    header = if (lang == AppLanguage.INDONESIAN) "Analisis Mikroklimat" else "Microclimate Analysis"
                ) {
                    Text(
                        text = advice.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ios.label,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            item(key = "iot_chart") {
                IosGroupedSection(
                    header = strings.trendChartTitle,
                    footer = currentReading.sensorLabel
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            LegendPill(IosSystemBlue, "${strings.moistureLabel} (%)")
                            Spacer(Modifier.width(12.dp))
                            LegendPill(IosSystemOrange, "${strings.temperatureLabel} (°C)")
                        }
                        Spacer(Modifier.height(10.dp))
                        IosTelemetryChart(readings = history)
                    }
                }
            }

            if (iotMode == IotSourceMode.SIMULATOR) {
                item(key = "sim_presets") {
                    Column {
                        Text(
                            text = strings.scenariosTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = ios.tertiaryLabel,
                            modifier = Modifier.padding(start = 30.dp, bottom = 8.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(IotPresetScenario.entries) { preset ->
                                IosPillTag(
                                    text = if (lang == AppLanguage.INDONESIAN) preset.labelId else preset.labelEn,
                                    selected = false,
                                    onClick = { onSelectPreset(preset) }
                                )
                            }
                        }
                    }
                }

                item(key = "sim_sliders") {
                    IosGroupedSection(header = "Manual Calibration") {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.moistureLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text("${currentReading.moisturePercent.roundToInt()}%", style = MaterialTheme.typography.titleMedium, color = IosSystemBlue)
                            }
                            IosSlider(
                                value = currentReading.moisturePercent,
                                valueRange = 2f..96f,
                                onValueChange = { onUpdateSimValues(currentReading.temperatureCelsius, it) },
                                activeColor = IosSystemBlue
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.temperatureLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text("${"%.1f".format(currentReading.temperatureCelsius)}°C", style = MaterialTheme.typography.titleMedium, color = IosSystemOrange)
                            }
                            IosSlider(
                                value = currentReading.temperatureCelsius,
                                valueRange = 6f..42f,
                                onValueChange = { onUpdateSimValues(it, currentReading.moisturePercent) },
                                activeColor = IosSystemOrange
                            )
                        }
                    }
                }
            } else {
                item(key = "live_endpoint") {
                    IosGroupedSection(
                        header = strings.liveEndpointLabel,
                        footer = "Expected JSON: {\"temperature\": 26.5, \"moisture\": 48}"
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ios.fill)
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                            ) {
                                BasicTextField(
                                    value = urlInput,
                                    onValueChange = { urlInput = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ios.label),
                                    cursorBrush = SolidColor(ios.accent),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Button(
                                onClick = {
                                    onUpdateSensorUrl(urlInput)
                                    onPollNow()
                                },
                                enabled = !isPolling,
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ios.accent, contentColor = Color.White)
                            ) {
                                if (isPolling) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                } else {
                                    Icon(IosIcons.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(strings.pollNowBtn, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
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
