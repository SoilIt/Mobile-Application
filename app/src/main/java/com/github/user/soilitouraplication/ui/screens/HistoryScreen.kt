package com.github.user.soilitouraplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosNavigationBar
import com.github.user.soilitouraplication.ui.components.IosPillTag
import com.github.user.soilitouraplication.ui.components.IosSearchBar
import com.github.user.soilitouraplication.ui.components.SoilStrataSwatch
import com.github.user.soilitouraplication.ui.theme.IosSystemRed
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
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
    val ios = LocalIosColors.current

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
        if (scans.isEmpty()) 0 else scans.map { SoilCatalog.findByKey(it.soilKey).fertilityScore }.average().toInt()
    }
    val dominantSoilName = remember(scans, lang) {
        val topKey = scans.groupingBy { it.soilKey }.eachCount().maxByOrNull { it.value }?.key
        if (topKey != null) SoilCatalog.findByKey(topKey).name.get(lang).removePrefix("Tanah ") else "—"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
    ) {
        IosNavigationBar(title = strings.historyTitle, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Single cohesive KPI bar
            item(key = "history_kpis") {
                IosGroupedSection {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HistoryKpi(strings.totalScansLabel, "${scans.size}", Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(42.dp), thickness = 0.5.dp, color = ios.hairline)
                        HistoryKpi(strings.avgHealthLabel, if (scans.isEmpty()) "—" else "$avgFertility", Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(42.dp), thickness = 0.5.dp, color = ios.hairline)
                        HistoryKpi(strings.dominantSoilLabel, dominantSoilName, Modifier.weight(1.25f))
                    }
                }
            }

            if (scans.isNotEmpty()) {
                item(key = "history_search") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        IosSearchBar(
                            query = query,
                            placeholder = strings.historySearchHint,
                            onQueryChange = { query = it },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                IosPillTag(strings.filterAll, filterKey == null) { filterKey = null }
                            }
                            items(uniqueSoilKeys) { key ->
                                val p = SoilCatalog.findByKey(key)
                                IosPillTag(
                                    text = p.name.get(lang).removePrefix("Tanah "),
                                    selected = filterKey == key,
                                    onClick = { filterKey = key }
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "history_empty") {
                    IosGroupedSection {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(strings.noScansYetTitle, style = MaterialTheme.typography.titleMedium, color = ios.label)
                            Spacer(Modifier.height(6.dp))
                            Text(strings.emptyHistoryDesc, style = MaterialTheme.typography.bodySmall, color = ios.secondaryLabel)
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onOpenScanner,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ios.accent, contentColor = Color.White)
                            ) {
                                Icon(IosIcons.Camera, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.scanNowCta)
                            }
                        }
                    }
                }
            } else {
                item(key = "history_list") {
                    IosGroupedSection {
                        filtered.forEachIndexed { idx, record ->
                            val profile = SoilCatalog.findByKey(record.soilKey)
                            val dateText = remember(record.createdAtMillis) {
                                SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()).format(Date(record.createdAtMillis))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenScan(record.id) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val imgFile = remember(record.imagePath) { File(record.imagePath) }
                                if (imgFile.exists()) {
                                    AsyncImage(
                                        model = imgFile,
                                        contentDescription = profile.name.get(lang),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                } else {
                                    SoilStrataSwatch(profile.primarySwatchHex, profile.secondarySwatchHex, 50.dp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.name.get(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ios.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${(record.confidence * 100).toInt()}% • $dateText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ios.secondaryLabel
                                    )
                                }
                                IconButton(onClick = { onExportPdf(record) }, modifier = Modifier.size(36.dp)) {
                                    Icon(IosIcons.Document, contentDescription = strings.exportPdfReport, tint = ios.accent, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteScan(record.id) }, modifier = Modifier.size(36.dp)) {
                                    Icon(IosIcons.Trash, contentDescription = strings.deleteScan, tint = IosSystemRed, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < filtered.lastIndex) IosHairline(startInset = 76.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryKpi(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    Column(
        modifier = modifier.padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = ios.accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ios.secondaryLabel,
            maxLines = 1
        )
    }
}
