package com.github.user.soilitouraplication.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.ModelManifest
import com.github.user.soilitouraplication.data.model.ModelSource
import com.github.user.soilitouraplication.data.model.ModelUpdateStatus
import com.github.user.soilitouraplication.data.model.UpdateFrequency
import com.github.user.soilitouraplication.ui.components.SoilItCard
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                Column {
                    Text(
                        text = strings.modelHubTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = strings.modelHubSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 1. Active Model Hero Telemetry Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1A432D), Color(0xFF285C3F))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Memory, contentDescription = null, tint = Color(0xFFD5EBC4), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.activeModelCardTitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFD5EBC4)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            val sourceTag = when (active.source) {
                                ModelSource.BUNDLED -> "Bundled"
                                ModelSource.OTA_DOWNLOADED -> "OTA Active"
                                ModelSource.LOCAL_IMPORTED -> "Local File"
                            }
                            Text(
                                text = sourceTag,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = "${active.modelName}  v${active.version}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = active.architecture,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModelStatChip("${active.inputSize}×${active.inputSize} RGB")
                        ModelStatChip("${active.numClasses} classes")
                        ModelStatChip("${"%.1f".format(active.sizeBytes / (1024f * 1024f))} MB")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color(0xFFD5EBC4), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "SHA-256: ${active.sha256}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD5EBC4)
                        )
                    }
                }
            }
        }

        // 2. Inference Engine Selector (On-Device / Hybrid Auto / Cloud API)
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
                    Text(strings.inferenceModeTitle, style = MaterialTheme.typography.titleMedium)

                    InferenceModeOptionRow(
                        title = strings.modeOnDevice,
                        description = strings.modeOnDeviceDesc,
                        icon = Icons.Rounded.Smartphone,
                        selected = settings.inferenceMode == InferenceMode.ON_DEVICE_TFLITE,
                        onClick = { onSetInferenceMode(InferenceMode.ON_DEVICE_TFLITE) }
                    )
                    InferenceModeOptionRow(
                        title = strings.modeHybrid,
                        description = strings.modeHybridDesc,
                        icon = Icons.Rounded.AutoAwesome,
                        selected = settings.inferenceMode == InferenceMode.HYBRID_AUTO,
                        onClick = { onSetInferenceMode(InferenceMode.HYBRID_AUTO) }
                    )
                    InferenceModeOptionRow(
                        title = strings.modeCloud,
                        description = strings.modeCloudDesc,
                        icon = Icons.Rounded.CloudQueue,
                        selected = settings.inferenceMode == InferenceMode.CLOUD_API,
                        onClick = { onSetInferenceMode(InferenceMode.CLOUD_API) }
                    )

                    if (settings.inferenceMode == InferenceMode.HYBRID_AUTO) {
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = if (lang == AppLanguage.INDONESIAN) "Ambang Verifikasi Cloud" else "Cloud Escalation Threshold",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${(settings.hybridConfidenceThreshold * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = settings.hybridConfidenceThreshold,
                            onValueChange = onSetHybridThreshold,
                            valueRange = 0.50f..0.92f
                        )
                    }
                }
            }
        }

        // 3. OTA Model Update, Periodic WorkManager Schedule & Local .tflite Importer
        item {
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.otaUpdateSectionTitle, style = MaterialTheme.typography.titleMedium)

                    // Live OTA Status Box
                    when (updateStatus) {
                        is ModelUpdateStatus.Checking -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    if (lang == AppLanguage.INDONESIAN) "Memeriksa manifest model..." else "Checking model manifest...",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        is ModelUpdateStatus.UpToDate -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (lang == AppLanguage.INDONESIAN)
                                        "Model sudah paling mutakhir (v${updateStatus.currentVersion})"
                                    else
                                        "Model is up to date (v${updateStatus.currentVersion})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        is ModelUpdateStatus.UpdateAvailable -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "New Version v${updateStatus.manifest.version} (${updateStatus.manifest.accuracy})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    if (updateStatus.manifest.releaseNotes.isNotBlank()) {
                                        Text(updateStatus.manifest.releaseNotes, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Button(
                                        onClick = { onInstallUpdate(updateStatus.manifest) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(strings.installUpdateBtn)
                                    }
                                }
                            }
                        }

                        is ModelUpdateStatus.Downloading -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Downloading v${updateStatus.manifest.version} (${updateStatus.progressPercent}%)...", style = MaterialTheme.typography.bodySmall)
                                LinearProgressIndicator(
                                    progress = { updateStatus.progressPercent / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        is ModelUpdateStatus.Verifying -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Verifying SHA-256 & TFLite tensor schema...", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        is ModelUpdateStatus.Success -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Activated ${updateStatus.info.modelName} v${updateStatus.info.version}!",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        is ModelUpdateStatus.Error -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = updateStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        ModelUpdateStatus.Idle -> Unit
                    }

                    Button(
                        onClick = onCheckUpdate,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.checkUpdateBtn)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { tflitePicker.launch(arrayOf("application/octet-stream", "*/*")) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.importLocalModelBtn, maxLines = 1)
                        }
                    }

                    if (active.source != ModelSource.BUNDLED) {
                        OutlinedButton(
                            onClick = onRollbackBundled,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.rollbackBundledBtn)
                        }
                    }

                    // Periodic Auto-Update Schedule (WorkManager)
                    Text(strings.periodicScheduleTitle, style = MaterialTheme.typography.labelLarge)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val freqs = listOf(
                            UpdateFrequency.MANUAL to strings.scheduleManual,
                            UpdateFrequency.DAILY to strings.scheduleDaily,
                            UpdateFrequency.WEEKLY to strings.scheduleWeekly
                        )
                        freqs.forEachIndexed { idx, (freq, label) ->
                            SegmentedButton(
                                selected = settings.updateFrequency == freq,
                                onClick = { onUpdateSchedule(freq, settings.updateWifiOnly) },
                                shape = SegmentedButtonDefaults.itemShape(idx, freqs.size)
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.wifiOnlyLabel, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = settings.updateWifiOnly,
                            onCheckedChange = { onUpdateSchedule(settings.updateFrequency, it) }
                        )
                    }
                }
            }
        }

        // 4. Custom Endpoints Configuration (Manifest, Cloud Inference API, Backend API)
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
                    Text(strings.endpointsConfigTitle, style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = manifestUrl,
                        onValueChange = { manifestUrl = it },
                        label = { Text("OTA Model Manifest JSON URL") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = cloudUrl,
                        onValueChange = { cloudUrl = it },
                        label = { Text("Cloud Inference API URL (POST /predict)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = backendUrl,
                        onValueChange = { backendUrl = it },
                        label = { Text("SoilIt Backend Base URL") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = iotUrl,
                        onValueChange = { iotUrl = it },
                        label = { Text("IoT ESP32 Sensor URL") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = { onSaveEndpoints(backendUrl, cloudUrl, manifestUrl, iotUrl) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.saveEndpointsBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModelStatChip(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.Black.copy(alpha = 0.22f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun InferenceModeOptionRow(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = selected, onClick = onClick)
        }
    }
}
