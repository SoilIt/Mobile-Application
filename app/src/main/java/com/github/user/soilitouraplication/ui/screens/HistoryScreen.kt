package com.github.user.soilitouraplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.ui.components.SoilItCard
import com.github.user.soilitouraplication.ui.components.SoilStrataSwatch
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    scans: List<ScanRecord>,
    onBack: () -> Unit,
    onOpenScan: (String) -> Unit,
    onExportPdf: (ScanRecord) -> Unit,
    onDeleteScan: (String) -> Unit,
    onOpenScanner: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current

    var query by remember { mutableStateOf("") }
    var filterKey by remember { mutableStateOf<String?>(null) }

    val uniqueSoilKeys = remember(scans) { scans.map { it.soilKey }.distinct() }
    val filtered = remember(scans, query, filterKey, lang) {
        scans.filter { rec ->
            val p = SoilCatalog.findByKey(rec.soilKey)
            val soilOk = filterKey == null || rec.soilKey == filterKey
            val qOk = query.isBlank() ||
                p.name.id.contains(query, ignoreCase = true) ||
                p.name.en.contains(query, ignoreCase = true)
            soilOk && qOk
        }
    }

    val avgFertility = remember(scans) {
        if (scans.isEmpty()) 0
        else scans.map { SoilCatalog.findByKey(it.soilKey).fertilityScore }.average().toInt()
    }
    val dominantSoilName = remember(scans, lang) {
        val topKey = scans.groupingBy { it.soilKey }.eachCount().maxByOrNull { it.value }?.key
        if (topKey != null) SoilCatalog.findByKey(topKey).name.get(lang).removePrefix("Tanah ") else "—"
    }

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
                Text(
                    text = strings.historyTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        // Field Analytics KPI Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryKpiCard(strings.totalScansLabel, "${scans.size}", Modifier.weight(1f))
                HistoryKpiCard(strings.avgHealthLabel, if (scans.isEmpty()) "—" else "$avgFertility/100", Modifier.weight(1f))
                HistoryKpiCard(strings.dominantSoilLabel, dominantSoilName, Modifier.weight(1.2f))
            }
            Spacer(Modifier.height(12.dp))
        }

        if (scans.isNotEmpty()) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text(strings.historySearchHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filterKey == null,
                            onClick = { filterKey = null },
                            label = { Text(strings.filterAll) }
                        )
                    }
                    items(uniqueSoilKeys) { key ->
                        val p = SoilCatalog.findByKey(key)
                        FilterChip(
                            selected = filterKey == key,
                            onClick = { filterKey = key },
                            label = { Text(p.name.get(lang).removePrefix("Tanah ")) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        if (filtered.isEmpty()) {
            item {
                SoilItCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(strings.noScansYetTitle, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.emptyHistoryDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onOpenScanner, shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.scanNowCta)
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { record ->
                val profile = SoilCatalog.findByKey(record.soilKey)
                val dateText = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())
                    .format(Date(record.createdAtMillis))

                SoilItCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    onClick = { onOpenScan(record.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val imgFile = File(record.imagePath)
                        if (imgFile.exists()) {
                            AsyncImage(
                                model = imgFile,
                                contentDescription = profile.name.get(lang),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            SoilStrataSwatch(profile.primarySwatchHex, profile.secondarySwatchHex, 58.dp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name.get(lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${(record.confidence * 100).toInt()}% • ${record.modelVersion}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onExportPdf(record) }) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = strings.exportPdfReport,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDeleteScan(record.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.deleteScan,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
