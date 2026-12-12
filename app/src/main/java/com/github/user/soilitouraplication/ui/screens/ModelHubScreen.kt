package com.github.user.soilitouraplication.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.delay
import java.util.Locale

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
    val haptic = LocalHapticFeedback.current

    var backendUrl by remember(settings.backendBaseUrl) { mutableStateOf(settings.backendBaseUrl) }
    var cloudUrl by remember(settings.cloudInferenceUrl) { mutableStateOf(settings.cloudInferenceUrl) }
    var manifestUrl by remember(settings.modelManifestUrl) { mutableStateOf(settings.modelManifestUrl) }
    var iotUrl by remember(settings.iotSensorUrl) { mutableStateOf(settings.iotSensorUrl) }
    var endpointsSavedNotice by remember { mutableStateOf(false) }

    LaunchedEffect(endpointsSavedNotice) {
        if (endpointsSavedNotice) {
            delay(2_400L)
            endpointsSavedNotice = false
        }
    }

    val hasUnsavedEndpoints = remember(
        backendUrl,
        cloudUrl,
        manifestUrl,
        iotUrl,
        settings.backendBaseUrl,
        settings.cloudInferenceUrl,
        settings.modelManifestUrl,
        settings.iotSensorUrl
    ) {
        backendUrl.trim() != settings.backendBaseUrl ||
            cloudUrl.trim() != settings.cloudInferenceUrl ||
            manifestUrl.trim() != settings.modelManifestUrl ||
            iotUrl.trim() != settings.iotSensorUrl
    }

    val tflitePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "custom_soil_model.tflite"
            onImportLocalModel(uri, name)
        }
    }

    val active = settings.activeModel
    val modelSizeText = remember(active.sizeBytes) {
        String.format(Locale.US, "%.1f MB", active.sizeBytes / (1024f * 1024f))
    }
    val sha256Prefix = remember(active.sha256) {
        val prefix = active.sha256.take(16)
        if (prefix.isBlank()) "—" else "$prefix…"
    }
    val tensorSpecText = remember(active.inputSize, active.numClasses, lang) {
        if (lang == AppLanguage.INDONESIAN) {
            "${active.inputSize}×${active.inputSize} RGB (${active.numClasses} kelas)"
        } else {
            "${active.inputSize}×${active.inputSize} RGB (${active.numClasses} classes)"
        }
    }
    val sourceLabel = remember(active.source, lang) {
        when (active.source) {
            ModelSource.BUNDLED -> if (lang == AppLanguage.INDONESIAN) "Bawaan Perangkat" else "Bundled On-Device"
            ModelSource.OTA_DOWNLOADED -> if (lang == AppLanguage.INDONESIAN) "Unduhan OTA" else "OTA Downloaded"
            ModelSource.LOCAL_IMPORTED -> if (lang == AppLanguage.INDONESIAN) "Impor Lokal" else "Local Import"
        }
    }
    val updateFrequencies = remember {
        listOf(UpdateFrequency.MANUAL, UpdateFrequency.DAILY, UpdateFrequency.WEEKLY)
    }
    val scheduleOptions = remember(strings) {
        listOf(strings.scheduleManual, strings.scheduleDaily, strings.scheduleWeekly)
    }
    val isUpdateBusy = updateStatus is ModelUpdateStatus.Checking ||
        updateStatus is ModelUpdateStatus.Downloading ||
        updateStatus is ModelUpdateStatus.Verifying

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
            item(key = "active_model", contentType = "active_model_card") {
                IosGroupedSection(header = strings.activeModelCardTitle) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IosIconSquircle(icon = IosIcons.Cpu, backgroundColor = ios.accent, size = 44.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = active.modelName,
                                style = MaterialTheme.typography.titleLarge,
                                color = ios.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "v${active.version} • ${active.architecture}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = ios.secondaryLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ios.accentSoft)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.INDONESIAN) "Aktif" else "Active",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ios.accent
                            )
                        }
                    }
                    IosHairline()
                    ModelSpecRow(
                        label = if (lang == AppLanguage.INDONESIAN) "Sumber" else "Source",
                        value = sourceLabel
                    )
                    IosHairline()
                    ModelSpecRow(
                        label = "Tensor Input",
                        value = tensorSpecText,
                        tabular = true
                    )
                    IosHairline()
                    ModelSpecRow(
                        label = if (lang == AppLanguage.INDONESIAN) "Ukuran Model" else "Model Size",
                        value = modelSizeText,
                        tabular = true
                    )
                    IosHairline()
                    ModelSpecRow(
                        label = "SHA-256",
                        value = sha256Prefix,
                        tabular = true
                    )
                }
            }

            // 2. Inference Engine Mode (Apple Checkmark List)
            item(key = "inference_mode", contentType = "inference_mode_card") {
                IosGroupedSection(header = strings.inferenceModeTitle) {
                    IosCheckmarkRow(
                        title = strings.modeOnDevice,
                        subtitle = strings.modeOnDeviceDesc,
                        selected = settings.inferenceMode == InferenceMode.ON_DEVICE_TFLITE,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetInferenceMode(InferenceMode.ON_DEVICE_TFLITE)
                        }
                    )
                    IosHairline()
                    IosCheckmarkRow(
                        title = strings.modeHybrid,
                        subtitle = strings.modeHybridDesc,
                        selected = settings.inferenceMode == InferenceMode.HYBRID_AUTO,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetInferenceMode(InferenceMode.HYBRID_AUTO)
                        }
                    )
                    IosHairline()
                    IosCheckmarkRow(
                        title = strings.modeCloud,
                        subtitle = strings.modeCloudDesc,
                        selected = settings.inferenceMode == InferenceMode.CLOUD_API,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetInferenceMode(InferenceMode.CLOUD_API)
                        }
                    )
                    AnimatedVisibility(
                        visible = settings.inferenceMode == InferenceMode.HYBRID_AUTO,
                        enter = expandVertically(
                            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                        ) + fadeIn(animationSpec = tween(durationMillis = 180)),
                        exit = shrinkVertically(
                            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                        ) + fadeOut(animationSpec = tween(durationMillis = 120))
                    ) {
                        Column {
                            IosHairline()
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.INDONESIAN) {
                                            "Ambang Verifikasi Cloud"
                                        } else {
                                            "Cloud Escalation Threshold"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ios.secondaryLabel
                                    )
                                    Text(
                                        text = "${(settings.hybridConfidenceThreshold * 100f).toInt()}%",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = ios.accent
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                IosSlider(
                                    value = settings.hybridConfidenceThreshold,
                                    valueRange = 0.50f..0.92f,
                                    onValueChange = onSetHybridThreshold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "50%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = ios.tertiaryLabel
                                    )
                                    Text(
                                        text = "92%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = ios.tertiaryLabel
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Periodic OTA Model Updates & Local Import
            item(key = "ota_section", contentType = "ota_updates_card") {
                IosGroupedSection(
                    header = strings.otaUpdateSectionTitle,
                    footer = if (lang == AppLanguage.INDONESIAN) {
                        "WorkManager otomatis memeriksa manifest JSON, memverifikasi SHA-256 & tensor TFLite sebelum mengaktifkan model baru."
                    } else {
                        "WorkManager automatically checks your JSON manifest, verifies SHA-256 & tensor shapes, and swaps models atomically."
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (updateStatus) {
                            is ModelUpdateStatus.Checking -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = ios.accent
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = if (lang == AppLanguage.INDONESIAN) {
                                            "Memeriksa manifest model..."
                                        } else {
                                            "Checking manifest..."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ios.secondaryLabel
                                    )
                                }
                            }
                            is ModelUpdateStatus.UpToDate -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = IosIcons.ShieldCheck,
                                        contentDescription = null,
                                        tint = ios.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (lang == AppLanguage.INDONESIAN) {
                                            "Model sudah terbaru (v${updateStatus.currentVersion})"
                                        } else {
                                            "Up to date (v${updateStatus.currentVersion})"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = ios.accent
                                    )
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
                                    Text(
                                        text = "Update v${updateStatus.manifest.version} (${updateStatus.manifest.accuracy})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                        color = ios.accent
                                    )
                                    if (updateStatus.manifest.releaseNotes.isNotBlank()) {
                                        Text(
                                            text = updateStatus.manifest.releaseNotes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ios.label
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onInstallUpdate(updateStatus.manifest)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ios.accent,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(strings.installUpdateBtn, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                            is ModelUpdateStatus.Downloading -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (lang == AppLanguage.INDONESIAN) {
                                                "Mengunduh v${updateStatus.manifest.version}..."
                                            } else {
                                                "Downloading v${updateStatus.manifest.version}..."
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = ios.secondaryLabel
                                        )
                                        Text(
                                            text = "${updateStatus.progressPercent}%",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = ios.accent
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { updateStatus.progressPercent / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(CircleShape),
                                        color = ios.accent,
                                        trackColor = ios.fill
                                    )
                                }
                            }
                            is ModelUpdateStatus.Verifying -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = ios.accent
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = if (lang == AppLanguage.INDONESIAN) {
                                            "Memverifikasi SHA-256 & skema TFLite..."
                                        } else {
                                            "Verifying SHA-256 & TFLite schema..."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ios.secondaryLabel
                                    )
                                }
                            }
                            is ModelUpdateStatus.Success -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = IosIcons.ShieldCheck,
                                        contentDescription = null,
                                        tint = ios.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Activated ${updateStatus.info.modelName} v${updateStatus.info.version}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = ios.accent
                                    )
                                }
                            }
                            is ModelUpdateStatus.Error -> {
                                Text(
                                    text = updateStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IosSystemRed
                                )
                            }
                            ModelUpdateStatus.Idle -> Unit
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCheckUpdate()
                            },
                            enabled = !isUpdateBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ios.accent,
                                contentColor = Color.White,
                                disabledContainerColor = ios.accent.copy(alpha = 0.45f),
                                disabledContentColor = Color.White.copy(alpha = 0.85f)
                            )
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
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    tflitePicker.launch(arrayOf("application/octet-stream", "*/*"))
                                },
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
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onRollbackBundled()
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.rollbackBundledBtn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IosSystemRed
                                )
                            }
                        }
                    }

                    IosHairline()

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.periodicScheduleTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ios.secondaryLabel
                        )
                        IosSegmentedControl(
                            options = scheduleOptions,
                            selectedIndex = updateFrequencies.indexOf(settings.updateFrequency).coerceAtLeast(0),
                            onSelected = { idx ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateSchedule(updateFrequencies[idx], settings.updateWifiOnly)
                            }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.wifiOnlyLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ios.label
                            )
                            IosSwitch(
                                checked = settings.updateWifiOnly,
                                onCheckedChange = { wifiOnly ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateSchedule(settings.updateFrequency, wifiOnly)
                                }
                            )
                        }
                    }
                }
            }

            // 4. Cloud & Endpoint Configuration
            item(key = "endpoints", contentType = "endpoints_config_card") {
                IosGroupedSection(
                    header = strings.endpointsConfigTitle,
                    footer = if (lang == AppLanguage.INDONESIAN) {
                        "Endpoint digunakan untuk memeriksa manifest OTA, verifikasi Cloud API pada mode Hybrid/Cloud, sinkronisasi backend, dan telemetri sensor ESP32 lokal."
                    } else {
                        "Endpoints power OTA manifest checks, Cloud API verification in Hybrid or Cloud modes, backend sync, and local ESP32 sensor telemetry."
                    }
                ) {
                    IosInlineField(
                        label = "OTA Manifest JSON URL",
                        value = manifestUrl,
                        placeholder = "https://.../manifest.json",
                        imeAction = ImeAction.Next,
                        onValueChange = {
                            manifestUrl = it
                            endpointsSavedNotice = false
                        }
                    )
                    IosHairline(startInset = 16.dp)
                    IosInlineField(
                        label = "Cloud Inference API (/predict)",
                        value = cloudUrl,
                        placeholder = "https://.../predict",
                        imeAction = ImeAction.Next,
                        onValueChange = {
                            cloudUrl = it
                            endpointsSavedNotice = false
                        }
                    )
                    IosHairline(startInset = 16.dp)
                    IosInlineField(
                        label = "SoilIt Backend Base URL",
                        value = backendUrl,
                        placeholder = "https://.../",
                        imeAction = ImeAction.Next,
                        onValueChange = {
                            backendUrl = it
                            endpointsSavedNotice = false
                        }
                    )
                    IosHairline(startInset = 16.dp)
                    IosInlineField(
                        label = "IoT ESP32 Sensor URL",
                        value = iotUrl,
                        placeholder = "http://192.168.0.9/sensor",
                        imeAction = ImeAction.Done,
                        onValueChange = {
                            iotUrl = it
                            endpointsSavedNotice = false
                        }
                    )
                    IosHairline(startInset = 16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSaveEndpoints(
                                    backendUrl.trim(),
                                    cloudUrl.trim(),
                                    manifestUrl.trim(),
                                    iotUrl.trim()
                                )
                                endpointsSavedNotice = true
                            }
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (endpointsSavedNotice) {
                            Icon(
                                imageVector = IosIcons.Check,
                                contentDescription = null,
                                tint = ios.accent,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (lang == AppLanguage.INDONESIAN) {
                                    "Konfigurasi Tersimpan"
                                } else {
                                    "Configuration Saved"
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = ios.accent
                            )
                        } else {
                            if (hasUnsavedEndpoints) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(IosSystemBlue)
                                )
                                Spacer(Modifier.width(8.dp))
                            }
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
}

@Composable
private fun ModelSpecRow(
    label: String,
    value: String,
    tabular: Boolean = false
) {
    val ios = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ios.secondaryLabel,
            maxLines = 1,
            modifier = Modifier.weight(0.40f)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = if (tabular) "tnum" else null
            ),
            color = ios.label,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.60f)
        )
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
    placeholder: String,
    imeAction: ImeAction = ImeAction.Next,
    onValueChange: (String) -> Unit
) {
    val ios = LocalIosColors.current
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = ios.tertiaryLabel
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = ios.tertiaryLabel.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    autoCorrectEnabled = false,
                    imeAction = imeAction
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = ios.label,
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(ios.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
