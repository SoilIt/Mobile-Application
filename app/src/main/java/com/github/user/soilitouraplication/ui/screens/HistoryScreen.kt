package com.github.user.soilitouraplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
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

private val HistoryCardSingleShape = RoundedCornerShape(16.dp)
private val HistoryCardTopShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
private val HistoryCardBottomShape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
private val HistoryThumbShape = RoundedCornerShape(12.dp)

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
    val haptic = LocalHapticFeedback.current

    var query by remember { mutableStateOf("") }
    var filterKey by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember(lang) {
        val locale = if (lang == AppLanguage.INDONESIAN) {
            Locale.forLanguageTag("id-ID")
        } else {
            Locale.US
        }
        SimpleDateFormat("dd MMM • HH:mm", locale)
    }

    val uniqueSoilKeys = remember(scans) { scans.map { it.soilKey }.distinct() }
    val filtered = remember(scans, query, filterKey) {
        val trimmed = query.trim()
        scans.filter { rec ->
            val p = SoilCatalog.findByKey(rec.soilKey)
            val soilOk = filterKey == null || rec.soilKey == filterKey
            val qOk = trimmed.isEmpty() ||
                p.name.id.contains(trimmed, ignoreCase = true) ||
                p.name.en.contains(trimmed, ignoreCase = true)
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
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp)
        ) {
            // 1. Cohesive 3-Column Field Analytics Summary Card
            item(key = "history_kpis", contentType = "kpi_summary") {
                IosGroupedSection(modifier = Modifier.padding(bottom = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HistoryKpi(
                            label = strings.totalScansLabel,
                            value = "${scans.size}",
                            valueColor = ios.label,
                            tabular = true,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(40.dp),
                            thickness = 0.5.dp,
                            color = ios.hairline.copy(alpha = 0.72f)
                        )
                        HistoryKpi(
                            label = strings.avgHealthLabel,
                            value = if (scans.isEmpty()) "—" else "$avgFertility",
                            valueColor = ios.accent,
                            tabular = true,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(40.dp),
                            thickness = 0.5.dp,
                            color = ios.hairline.copy(alpha = 0.72f)
                        )
                        HistoryKpi(
                            label = strings.dominantSoilLabel,
                            value = dominantSoilName,
                            valueColor = ios.label,
                            tabular = false,
                            modifier = Modifier.weight(1.25f)
                        )
                    }
                }
            }

            // 2. Search Bar & Soil Filter Pills
            if (scans.isNotEmpty()) {
                item(key = "history_search", contentType = "search_filters") {
                    Column(
                        modifier = Modifier.padding(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                            item(key = "filter_all", contentType = "filter_pill") {
                                IosPillTag(strings.filterAll, filterKey == null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    filterKey = null
                                }
                            }
                            items(
                                items = uniqueSoilKeys,
                                key = { it },
                                contentType = { "filter_pill" }
                            ) { key ->
                                val p = SoilCatalog.findByKey(key)
                                IosPillTag(
                                    text = p.name.get(lang).removePrefix("Tanah "),
                                    selected = filterKey == key,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        filterKey = key
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 3. Empty State or Virtualized Inset-Grouped Scan List
            if (filtered.isEmpty()) {
                item(key = "history_empty", contentType = "empty_state") {
                    IosGroupedSection {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val hasActiveFilter = scans.isNotEmpty()
                            Text(
                                text = if (hasActiveFilter) {
                                    if (lang == AppLanguage.INDONESIAN) "Tidak Ada Hasil Cocok" else "No Matching Scans"
                                } else {
                                    strings.noScansYetTitle
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = ios.label
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (hasActiveFilter) {
                                    if (lang == AppLanguage.INDONESIAN) {
                                        "Coba ubah kata kunci atau reset filter jenis tanah."
                                    } else {
                                        "Try adjusting your search query or clearing the soil filter."
                                    }
                                } else {
                                    strings.emptyHistoryDesc
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ios.secondaryLabel
                            )
                            Spacer(Modifier.height(16.dp))
                            if (hasActiveFilter) {
                                TextButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        query = ""
                                        filterKey = null
                                    }
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.INDONESIAN) "Reset Filter" else "Reset Filter",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ios.accent
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenScanner()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ios.accent,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(IosIcons.Camera, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.scanNowCta)
                                }
                            }
                        }
                    }
                }
            } else {
                item(key = "history_list_header", contentType = "section_header") {
                    Text(
                        text = if (lang == AppLanguage.INDONESIAN) {
                            "RIWAYAT PEMINDAIAN (${filtered.size})"
                        } else {
                            "FIELD RECORDS (${filtered.size})"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = ios.tertiaryLabel,
                        modifier = Modifier.padding(start = 30.dp, end = 30.dp, bottom = 7.dp)
                    )
                }

                itemsIndexed(
                    items = filtered,
                    key = { _, record -> record.id },
                    contentType = { _, _ -> "scan_row" }
                ) { idx, record ->
                    ScanHistoryRow(
                        record = record,
                        isFirst = idx == 0,
                        isLast = idx == filtered.lastIndex,
                        dateFormatter = dateFormatter,
                        onOpen = { onOpenScan(record.id) },
                        onExportPdf = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onExportPdf(record)
                        },
                        onDelete = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDeleteScan(record.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanHistoryRow(
    record: ScanRecord,
    isFirst: Boolean,
    isLast: Boolean,
    dateFormatter: SimpleDateFormat,
    onOpen: () -> Unit,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val context = LocalContext.current

    val profile = remember(record.soilKey) { SoilCatalog.findByKey(record.soilKey) }
    val dateText = remember(record.createdAtMillis, dateFormatter) {
        dateFormatter.format(Date(record.createdAtMillis))
    }
    val thumbRequest = remember(record.imagePath) {
        if (record.imagePath.isNotBlank()) {
            val file = File(record.imagePath)
            if (file.exists()) {
                ImageRequest.Builder(context)
                    .data(file)
                    .size(128)
                    .crossfade(false)
                    .build()
            } else {
                null
            }
        } else {
            null
        }
    }

    val containerShape = when {
        isFirst && isLast -> HistoryCardSingleShape
        isFirst -> HistoryCardTopShape
        isLast -> HistoryCardBottomShape
        else -> RectangleShape
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(containerShape)
            .background(ios.card)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (thumbRequest != null) {
                AsyncImage(
                    model = thumbRequest,
                    contentDescription = profile.name.get(lang),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(HistoryThumbShape)
                        .border(0.5.dp, ios.hairline.copy(alpha = 0.45f), HistoryThumbShape)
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
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${(record.confidence * 100f).toInt()}% • $dateText",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = ios.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onExportPdf, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = IosIcons.Document,
                    contentDescription = strings.exportPdfReport,
                    tint = ios.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = IosIcons.Trash,
                    contentDescription = strings.deleteScan,
                    tint = IosSystemRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (!isLast) {
            IosHairline(startInset = 76.dp)
        }
    }
}

@Composable
private fun HistoryKpi(
    label: String,
    value: String,
    valueColor: Color,
    tabular: Boolean,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    Column(
        modifier = modifier.padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = if (tabular) "tnum" else null
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ios.secondaryLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
