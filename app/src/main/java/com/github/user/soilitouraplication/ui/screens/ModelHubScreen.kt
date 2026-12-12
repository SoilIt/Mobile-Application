package com.github.user.soilitouraplication.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.ModelManifest
import com.github.user.soilitouraplication.data.model.ModelSource
import com.github.user.soilitouraplication.data.model.ModelUpdateStatus
import com.github.user.soilitouraplication.data.model.UpdateFrequency
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIconSquircle
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosNavigationBar
import com.github.user.soilitouraplication.ui.components.IosSegmentedControl
import com.github.user.soilitouraplication.ui.components.IosSlider
import com.github.user.soilitouraplication.ui.components.IosSwitch
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemRed
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings

@Composable
fun ModelHubScreen(
    settings: AppSettings,
    updateStatus: ModelUpdateStatus,
    onBack: () -> Unit,
    onSetInferenceMode: (InferenceMode) -> Unit,
    onSetHybridThreshold: (Float) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (ModelManifest) -> Unit,
    onImportLocalModel: (Uri, String) -> Unit,
    onRollbackBundled: () -> Unit,
    onUpdateSchedule: (UpdateFrequency, Boolean) -> Unit,
    onSaveEndpoints: (String, String, String, String) -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current

    var backendUrl by remember(settings.backendBaseUrl) { mutableStateOf(settings.backendBaseUrl) }
    var cloudUrl by remember(settings.cloudInferenceUrl) { mutableStateOf(settings.cloudInferenceUrl) }
    var manifestUrl by remember(settings.modelManifestUrl) { mutableStateOf(settings.modelManifestUrl) }
    var iotUrl by remember(settings.iotSensorUrl) { mutableStateOf(settings.iotSensorUrl) }

    val tflitePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "custom_soil_model.tflite"
            onImportLocalModel(uri, name)
        }
    }

    val active = settings.activeModel

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
    ) {
        IosNavigationBar(title = strings.modelHubTitle, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Apple "About / Software Update" Active Model Card
            item(key = "active_model") {
                IosGroupedSection(header = strings.activeModelCardTitle) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IosIconSquircle(icon = IosIcons.Cpu, backgroundColor = ios.accent, size = 44.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = active.modelName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ios.label
                                )
                                Text(
                                    text = "v${active.version} • ${active.architecture}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ios.secondaryLabel
                                )
                            }
                        }
                    }
                    IosHairline()
                    SpecKeyValueRow("Source", when (active.source) {
                        ModelSource.BUNDLED -> "Bundled On-Device"
                        ModelSource.OTA_DOWNLOADED -> "OTA Downloaded"
                        ModelSource.LOCAL_IMPORTED -> "Local Import"
                    })
                    IosHairline()
                    SpecKeyValueRow("Tensor Input", "${active.inputSize}×${active.inputSize} RGB (${active.numClasses} classes)")
                    IosHairline()
                    SpecKeyValueRow("Model Size", "${"%.1f".format(active.sizeBytes / (1024f * 1024f))} MB")
                    IosHairline()
                    SpecKeyValueRow("SHA-256", "${active.sha256}...")
                }
            }

            // 2. Inference Engine Mode (Apple Checkmark List)
            item(key = "inference_mode") {
                IosGroupedSection(header = strings.inferenceModeTitle) {
                    IosCheckmarkRow(
                        title = strings.modeOnDevice,
                        subtitle = strings.modeOnDeviceDesc,
                        selected = settings.inferenceMode == InferenceMode.ON_DEVICE_TFLITE,
                        onClick = { onSetInferenceMode(InferenceMode.ON_DEVICE_TFLITE) }
                    )
                    IosHairline()
                    IosCheckmarkRow(
                        title = strings.modeHybrid,
                        subtitle = strings.modeHybridDesc,
                        selected = settings.inferenceMode == InferenceMode.HYBRID_AUTO,
                        onClick = { onSetInferenceMode(InferenceMode.HYBRID_AUTO) }
                    )
                    IosHairline()
                    IosCheckmarkRow(
                        title = strings.modeCloud,
                        subtitle = strings.modeCloudDesc,
                        selected = settings.inferenceMode == InferenceMode.CLOUD_API,
                        onClick = { onSetInferenceMode(InferenceMode.CLOUD_API) }
                    )
                    if (settings.inferenceMode == InferenceMode.HYBRID_AUTO) {
                        IosHairline()
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = if (lang == AppLanguage.INDONESIAN) "Ambang Verifikasi Cloud" else "Cloud Escalation Threshold",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ios.secondaryLabel
                                )
                                Text(
                                    text = "${(settings.hybridConfidenceThreshold * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ios.accent
                                )
                            }
                            IosSlider(
                                value = settings.hybridConfidenceThreshold,
                                valueRange = 0.50f..0.92f,
                                onValueChange = onSetHybridThreshold
                            )
                        }
                    }
                }
            }

            // 3. Periodic OTA Model Updates & Local Import
            item(key = "ota_section") {
                IosGroupedSection(
                    header = strings.otaUpdateSectionTitle,
                    footer = if (lang == AppLanguage.INDONESIAN)
                        "WorkManager otomatis memeriksa manifest JSON, memverifikasi SHA-256 & tensor TFLite sebelum mengaktifkan model baru."
                    else
                        "WorkManager automatically checks your JSON manifest, verifies SHA-256 & tensor shapes, and swaps models atomically."
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (updateStatus) {
                            is ModelUpdateStatus.Checking -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ios.accent)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        if (lang == AppLanguage.INDONESIAN) "Memeriksa manifest model..." else "Checking manifest...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ios.secondaryLabel
                                    )
                                }
                            }
                            is ModelUpdateStatus.UpToDate -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(IosIcons.ShieldCheck, contentDescription = null, tint = ios.accent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Up to date (v${updateStatus.currentVersion})", style = MaterialTheme.typography.bodySmall, color = ios.accent)
                                }
                            }
                            is ModelUpdateStatus.UpdateAvailable -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ios.accentSoft)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Update v${updateStatus.manifest.version} (${updateStatus.manifest.accuracy})", style = MaterialTheme.typography.titleSmall, color = ios.accent)
                                    if (updateStatus.manifest.releaseNotes.isNotBlank()) {
                                        Text(updateStatus.manifest.releaseNotes, style = MaterialTheme.typography.bodySmall, color = ios.label)
                                    }
                                    Button(
                                        onClick = { onInstallUpdate(updateStatus.manifest) },
                                        modifier = Modifier.fillMaxWidth().height(40.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ios.accent, contentColor = Color.White)
                                    ) {
                                        Text(strings.installUpdateBtn, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                            is ModelUpdateStatus.Downloading -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Downloading v${updateStatus.manifest.version} (${updateStatus.progressPercent}%)", style = MaterialTheme.typography.bodySmall, color = ios.secondaryLabel)
                                    LinearProgressIndicator(progress = { updateStatus.progressPercent / 100f }, modifier = Modifier.fillMaxWidth(), color = ios.accent)
                                }
                            }
                            is ModelUpdateStatus.Verifying -> {
                                Text("Verifying SHA-256 & TFLite schema...", style = MaterialTheme.typography.bodySmall, color = ios.secondaryLabel)
                            }
                            is ModelUpdateStatus.Success -> {
                                Text("Activated ${updateStatus.info.modelName} v${updateStatus.info.version}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = ios.accent)
                            }
                            is ModelUpdateStatus.Error -> {
                                Text(updateStatus.message, style = MaterialTheme.typography.bodySmall, color = IosSystemRed)
                            }
                            ModelUpdateStatus.Idle -> Unit
                        }

                        Button(
                            onClick = onCheckUpdate,
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ios.accent, contentColor = Color.White)
                        ) {
                            Icon(IosIcons.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.checkUpdateBtn, style = MaterialTheme.typography.labelLarge)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ios.fill)
                                .clickable { tflitePicker.launch(arrayOf("application/octet-stream", "*/*")) },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(IosIcons.Folder, contentDescription = null, tint = ios.label, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.importLocalModelBtn, style = MaterialTheme.typography.labelLarge, color = ios.label)
                        }

                        if (active.source != ModelSource.BUNDLED) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onRollbackBundled)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(strings.rollbackBundledBtn, style = MaterialTheme.typography.labelLarge, color = IosSystemRed)
                            }
                        }
                    }

                    IosHairline()

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(strings.periodicScheduleTitle, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                        val freqs = listOf(UpdateFrequency.MANUAL, UpdateFrequency.DAILY, UpdateFrequency.WEEKLY)
                        IosSegmentedControl(
                            options = listOf(strings.scheduleManual, strings.scheduleDaily, strings.scheduleWeekly),
                            selectedIndex = freqs.indexOf(settings.updateFrequency).coerceAtLeast(0),
                            onSelected = { idx -> onUpdateSchedule(freqs[idx], settings.updateWifiOnly) }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.wifiOnlyLabel, style = MaterialTheme.typography.bodyMedium, color = ios.label)
                            IosSwitch(
                                checked = settings.updateWifiOnly,
                                onCheckedChange = { onUpdateSchedule(settings.updateFrequency, it) }
                            )
                        }
                    }
                }
            }

            // 4. Endpoints Configuration
            item(key = "endpoints") {
                IosGroupedSection(header = strings.endpointsConfigTitle) {
                    IosInlineField("OTA Manifest JSON URL", manifestUrl) { manifestUrl = it }
                    IosHairline()
                    IosInlineField("Cloud Inference API (/predict)", cloudUrl) { cloudUrl = it }
                    IosHairline()
                    IosInlineField("SoilIt Backend Base URL", backendUrl) { backendUrl = it }
                    IosHairline()
                    IosInlineField("IoT ESP32 Sensor URL", iotUrl) { iotUrl = it }
                    IosHairline()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSaveEndpoints(backendUrl, cloudUrl, manifestUrl, iotUrl) }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.saveEndpointsBtn,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = IosSystemBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IosCheckmarkRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ios = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = ios.label)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ios.secondaryLabel)
        }
        Spacer(Modifier.width(12.dp))
        if (selected) {
            Icon(
                imageVector = IosIcons.Check,
                contentDescription = null,
                tint = ios.accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun IosInlineField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val ios = LocalIosColors.current
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = ios.tertiaryLabel)
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = ios.label),
            cursorBrush = SolidColor(ios.accent),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
