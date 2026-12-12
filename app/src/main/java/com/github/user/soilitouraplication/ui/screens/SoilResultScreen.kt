package com.github.user.soilitouraplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.CropCategory
import com.github.user.soilitouraplication.data.model.CropRecommendation
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.data.model.SoilConditionStatus
import com.github.user.soilitouraplication.data.model.SoilPrediction
import com.github.user.soilitouraplication.ui.components.ConditionStatusPill
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosNavigationBar
import com.github.user.soilitouraplication.ui.components.IosPillTag
import com.github.user.soilitouraplication.ui.components.IosRingGauge
import com.github.user.soilitouraplication.ui.components.IosSearchBar
import com.github.user.soilitouraplication.ui.components.NutrientColumn
import com.github.user.soilitouraplication.ui.components.ProbabilityRow
import com.github.user.soilitouraplication.ui.components.SoilStrataSwatch
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.util.AppStrings
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal val HeroCardShape = RoundedCornerShape(18.dp)
internal val CardSingleShape = RoundedCornerShape(18.dp)
internal val CardTopShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
internal val CardBottomShape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)
internal val PrimaryButtonShape = RoundedCornerShape(14.dp)
internal val SecondaryButtonShape = RoundedCornerShape(12.dp)
internal val PillShape = RoundedCornerShape(50)
private val ThumbShape = RoundedCornerShape(16.dp)
private val NoteBoxShape = RoundedCornerShape(12.dp)
private val NavActionShape = RoundedCornerShape(10.dp)
private val CropStarModifier = Modifier.size(12.dp)

@Immutable
internal data class CropCategoryTab(
    val category: CropCategory,
    val label: String,
    val count: Int
)

@Immutable
internal data class IndexedCrop(
    val crop: CropRecommendation,
    val searchBlob: String
)

internal fun buildCropCategoryTabs(
    crops: List<CropRecommendation>,
    strings: AppStrings
): List<CropCategoryTab> {
    val counts = crops.groupingBy { it.category }.eachCount()
    return buildList(capacity = 6) {
        add(CropCategoryTab(CropCategory.ALL, strings.catAll, crops.size))
        val ordered = listOf(
            CropCategory.GRAIN_STAPLE to strings.catGrain,
            CropCategory.VEGETABLE to strings.catVegetable,
            CropCategory.PLANTATION to strings.catPlantation,
            CropCategory.FRUIT to strings.catFruit,
            CropCategory.HERB_ORNAMENTAL to strings.catHerb
        )
        ordered.forEach { (category, label) ->
            val count = counts[category] ?: 0
            if (count > 0) {
                add(CropCategoryTab(category, label, count))
            }
        }
    }
}

internal fun buildIndexedCrops(crops: List<CropRecommendation>): List<IndexedCrop> =
    crops.map { crop ->
        IndexedCrop(
            crop = crop,
            searchBlob = "${crop.nameId.lowercase(Locale.ROOT)}|${crop.nameEn.lowercase(Locale.ROOT)}"
        )
    }

internal fun filterIndexedCrops(
    indexed: List<IndexedCrop>,
    allCrops: List<CropRecommendation>,
    selectedCategory: CropCategory,
    query: String
): List<CropRecommendation> {
    val normalizedQuery = query.trim().lowercase(Locale.ROOT)
    if (selectedCategory == CropCategory.ALL && normalizedQuery.isEmpty()) {
        return allCrops
    }
    return indexed.mapNotNull { entry ->
        val catOk = selectedCategory == CropCategory.ALL || entry.crop.category == selectedCategory
        val qOk = normalizedQuery.isEmpty() || entry.searchBlob.contains(normalizedQuery)
        if (catOk && qOk) entry.crop else null
    }
}

@Composable
fun SoilResultScreen(
    record: ScanRecord?,
    predictions: List<SoilPrediction>,
    onBack: () -> Unit,
    onOpenCalculator: (String) -> Unit,
    onAttachIot: (String) -> Unit,
    onExportPdf: (ScanRecord) -> Unit,
    onSyncCloud: (String) -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current

    if (record == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ios.groupedBackground)
        ) {
            IosNavigationBar(title = strings.labReportTitle, onBack = onBack)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (lang == AppLanguage.INDONESIAN) "Data pemindaian tidak ditemukan" else "Scan record not found",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ios.secondaryLabel
                )
            }
        }
        return
    }

    val profile = remember(record.soilKey) { SoilCatalog.findByKey(record.soilKey) }
    val imgFile = remember(record.imagePath) {
        record.imagePath.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    }
    val dateFormatter = remember(lang) {
        val locale = if (lang == AppLanguage.INDONESIAN) {
            Locale.forLanguageTag("id-ID")
        } else {
            Locale.US
        }
        SimpleDateFormat("dd MMM yyyy • HH:mm", locale)
    }
    val formattedScanTime = remember(record.createdAtMillis, dateFormatter) {
        dateFormatter.format(Date(record.createdAtMillis))
    }
    val confidencePercent = remember(record.confidence) {
        (record.confidence * 100f).toInt().coerceIn(0, 100)
    }
    val confidenceLatencyBadge = remember(confidencePercent, record.inferenceLatencyMs) {
        if (record.inferenceLatencyMs > 0L) {
            "$confidencePercent% • ${record.inferenceLatencyMs} ms"
        } else {
            "$confidencePercent%"
        }
    }
    val tempText = remember(record.temperatureCelsius) {
        record.temperatureCelsius?.let { String.format(Locale.US, "%.1f°C", it) } ?: "—"
    }
    val moistureText = remember(record.moisturePercent) {
        record.moisturePercent?.let { "${it.toInt()}%" } ?: "—"
    }
    val conditionStatus = remember(record.soilCondition) {
        SoilConditionStatus.fromLabel(record.soilCondition)
    }
    val topPredictions = remember(predictions) {
        predictions
            .sortedByDescending { it.confidence }
            .take(5)
            .map { pred -> pred to SoilCatalog.findByKey(pred.soilKey) }
    }
    val engineFooter = remember(record.inferenceEngine, record.modelVersion) {
        "${record.inferenceEngine} • ${record.modelVersion}"
    }
    val phRangeText = remember(profile.phMin, profile.phMax) {
        "${profile.phMin} – ${profile.phMax}"
    }
    val moistureBandText = remember(profile.idealMoistureMin, profile.idealMoistureMax) {
        "${profile.idealMoistureMin}% – ${profile.idealMoistureMax}%"
    }
    val fertilityScoreText = remember(profile.fertilityScore) {
        "${profile.fertilityScore}/100"
    }

    var selectedCategory by remember(record.soilKey) { mutableStateOf(CropCategory.ALL) }
    var cropQuery by remember(record.soilKey) { mutableStateOf("") }

    val categoryTabs = remember(profile.crops, strings) {
        buildCropCategoryTabs(profile.crops, strings)
    }
    val indexedCrops = remember(profile.crops) {
        buildIndexedCrops(profile.crops)
    }
    val filteredCrops = remember(profile.crops, indexedCrops, selectedCategory, cropQuery) {
        filterIndexedCrops(indexedCrops, profile.crops, selectedCategory, cropQuery)
    }
    val heroCardBorder = remember(ios.hairline, ios.isDark) {
        BorderStroke(0.5.dp, ios.hairline.copy(alpha = if (ios.isDark) 0.55f else 0.7f))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
    ) {
        IosNavigationBar(
            title = strings.labReportTitle,
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(NavActionShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onExportPdf(record)
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = IosIcons.Document,
                        contentDescription = strings.exportPdfReport,
                        tint = ios.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("PDF", style = MaterialTheme.typography.labelLarge, color = ios.accent)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.Top
        ) {
            // 1. Apple Health Editorial Lab Report Hero Summary Card
            item(key = "result_hero", contentType = "hero_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = HeroCardShape,
                    color = ios.card,
                    border = heroCardBorder
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        // Top tabular confidence & latency badge + scan timestamp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(PillShape)
                                    .background(ios.accentSoft)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(ios.accent)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = confidenceLatencyBadge,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = ios.accent,
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formattedScanTime,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ios.tertiaryLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (imgFile != null) {
                                AsyncImage(
                                    model = imgFile,
                                    contentDescription = profile.name.get(lang),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(ThumbShape)
                                        .border(0.5.dp, ios.hairline.copy(alpha = 0.55f), ThumbShape)
                                )
                            } else {
                                SoilStrataSwatch(profile.primarySwatchHex, profile.secondarySwatchHex, 72.dp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.name.get(lang),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ios.label,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = profile.scientificName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ios.secondaryLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = profile.subtitle.get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ios.tertiaryLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            IosRingGauge(
                                score = profile.fertilityScore,
                                ringSize = 64.dp,
                                activeColor = ios.accent
                            )
                        }

                        if (record.notes.isNotBlank()) {
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = record.notes,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = ios.secondaryLabel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(NoteBoxShape)
                                    .background(ios.secondaryFill)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        IosHairline(startInset = 0.dp)
                        Spacer(Modifier.height(14.dp))

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenCalculator(record.soilKey)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = PrimaryButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ios.accent,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp
                            )
                        ) {
                            Icon(IosIcons.Calculator, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.openInCalculator,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CompactSecondaryBtn(
                                icon = IosIcons.Sensor,
                                label = strings.attachIotReading,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAttachIot(record.id)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            CompactSecondaryBtn(
                                icon = if (record.syncedToCloud) IosIcons.Check else IosIcons.Cloud,
                                label = if (record.syncedToCloud) strings.syncedBadge else strings.syncToCloud,
                                highlighted = record.syncedToCloud,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSyncCloud(record.id)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. Attached IoT Telemetry Strip
            item(key = "iot_attached", contentType = "iot_strip") {
                IosGroupedSection(
                    header = strings.actionIotMonitor,
                    modifier = Modifier.padding(top = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = IosIcons.Thermometer,
                                    contentDescription = null,
                                    tint = IosSystemOrange,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tempText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = ios.label
                                )
                            }
                            VerticalDivider(
                                modifier = Modifier.height(20.dp),
                                thickness = 0.5.dp,
                                color = ios.hairline.copy(alpha = 0.72f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = IosIcons.Droplet,
                                    contentDescription = null,
                                    tint = IosSystemBlue,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = moistureText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = ios.label
                                )
                            }
                        }
                        ConditionStatusPill(status = conditionStatus)
                    }
                }
            }

            // 3. Top-5 AI Probability Distribution
            if (topPredictions.isNotEmpty()) {
                item(key = "top_predictions", contentType = "predictions_card") {
                    IosGroupedSection(
                        header = strings.topPredictionsTitle,
                        footer = engineFooter,
                        modifier = Modifier.padding(top = 20.dp)
                    ) {
                        topPredictions.forEachIndexed { idx, (pred, predProfile) ->
                            ProbabilityRow(
                                soilName = predProfile.name.get(lang),
                                swatchHex = predProfile.primarySwatchHex,
                                confidence = pred.confidence,
                                isPrimary = idx == 0
                            )
                            if (idx < topPredictions.lastIndex) IosHairline()
                        }
                    }
                }
            }

            // 4. Scientific Soil Profile & N-P-K Baseline
            item(key = "soil_specs", contentType = "specs_card") {
                IosGroupedSection(
                    header = strings.soilSpecsTitle,
                    modifier = Modifier.padding(top = 20.dp)
                ) {
                    Text(
                        text = profile.description.get(lang),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                        color = ios.secondaryLabel,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                    IosHairline(startInset = 0.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NutrientColumn("N", "Nitrogen", profile.nitrogen, Modifier.weight(1f))
                        VerticalDivider(
                            modifier = Modifier.height(44.dp),
                            thickness = 0.5.dp,
                            color = ios.hairline.copy(alpha = 0.72f)
                        )
                        NutrientColumn("P", "Phosphorus", profile.phosphorus, Modifier.weight(1f))
                        VerticalDivider(
                            modifier = Modifier.height(44.dp),
                            thickness = 0.5.dp,
                            color = ios.hairline.copy(alpha = 0.72f)
                        )
                        NutrientColumn("K", "Potassium", profile.potassium, Modifier.weight(1f))
                    }
                    IosHairline(startInset = 0.dp)
                    SpecKeyValueRow(strings.fertilityLabel, fertilityScoreText, tabularValue = true)
                    IosHairline()
                    SpecKeyValueRow(strings.phRangeLabel, phRangeText, tabularValue = true)
                    IosHairline()
                    SpecKeyValueRow(strings.moistureBandLabel, moistureBandText, tabularValue = true)
                    IosHairline()
                    SpecKeyValueRow(strings.textureLabel, profile.texture.get(lang), tabularValue = false)
                    IosHairline()
                    SpecKeyValueRow(strings.drainageLabel, profile.drainage.get(lang), tabularValue = false)
                    IosHairline()
                    SpecKeyValueRow(strings.organicMatterLabel, profile.organicMatter.get(lang), tabularValue = true)
                    IosHairline()
                    SpecKeyValueRow(strings.regionsLabel, profile.regions.get(lang), tabularValue = false)
                }
            }

            // 5. 4-Step Soil Conditioning Plan
            item(key = "treatment_plan", contentType = "treatment_card") {
                IosGroupedSection(
                    header = strings.treatmentPlanTitle,
                    modifier = Modifier.padding(top = 20.dp)
                ) {
                    profile.treatmentPlan.forEachIndexed { idx, step ->
                        ConditioningStepRow(
                            stepNumber = idx + 1,
                            text = step.get(lang),
                            showDivider = idx < profile.treatmentPlan.lastIndex
                        )
                    }
                }
            }

            // 6. Curated Crop Recommendations Header + Search + Category Pills
            item(key = "crops_header", contentType = "crops_header") {
                Column(modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)) {
                    val countSuffix = if (filteredCrops.size == profile.crops.size) {
                        "(${profile.crops.size})"
                    } else {
                        "(${filteredCrops.size}/${profile.crops.size})"
                    }
                    Text(
                        text = "${strings.cropRecommendationsTitle.uppercase()} $countSuffix",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.7.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = ios.tertiaryLabel,
                        modifier = Modifier.padding(start = 32.dp, end = 32.dp, bottom = 8.dp)
                    )
                    IosSearchBar(
                        query = cropQuery,
                        placeholder = strings.searchCropsHint,
                        onQueryChange = { cropQuery = it },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = categoryTabs,
                            key = { it.category.name },
                            contentType = { "crop_category_pill" }
                        ) { tab ->
                            IosPillTag(
                                text = "${tab.label} (${tab.count})",
                                selected = selectedCategory == tab.category,
                                onClick = { selectedCategory = tab.category }
                            )
                        }
                    }
                }
            }

            // 7. Virtualized Crop Rows (Zero-Jank 60 FPS node reuse) or Empty Filter State
            if (filteredCrops.isEmpty()) {
                item(key = "crops_empty", contentType = "crops_empty") {
                    EmptySearchStateCard(
                        title = if (lang == AppLanguage.INDONESIAN) "Tanaman tidak ditemukan" else "No matching crops",
                        subtitle = if (lang == AppLanguage.INDONESIAN) {
                            "Coba ubah kata kunci atau pilih kategori lain."
                        } else {
                            "Try another keyword or reset your category filter."
                        },
                        resetLabel = if (lang == AppLanguage.INDONESIAN) "Atur Ulang Filter" else "Reset Filters",
                        onReset = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            cropQuery = ""
                            selectedCategory = CropCategory.ALL
                        }
                    )
                }
            } else {
                itemsIndexed(
                    items = filteredCrops,
                    key = { _, crop -> "crop_${profile.key}_${crop.nameId}" },
                    contentType = { _, _ -> "crop_row" }
                ) { idx, crop ->
                    GroupedCropSliceRow(
                        crop = crop,
                        lang = lang,
                        isFirst = idx == 0,
                        isLast = idx == filteredCrops.lastIndex
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactSecondaryBtn(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val ios = LocalIosColors.current
    val bgColor = if (highlighted) ios.accentSoft else ios.secondaryFill
    val contentColor = if (highlighted) ios.accent else ios.label
    val borderColor = if (highlighted) {
        ios.accent.copy(alpha = 0.25f)
    } else {
        ios.hairline.copy(alpha = 0.5f)
    }
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(SecondaryButtonShape)
            .background(bgColor)
            .border(0.5.dp, borderColor, SecondaryButtonShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun ConditioningStepRow(
    stepNumber: Int,
    text: String,
    showDivider: Boolean
) {
    val ios = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(26.dp)
                .clip(CircleShape)
                .background(ios.accentSoft)
                .border(0.5.dp, ios.accent.copy(alpha = 0.22f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$stepNumber",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = ios.accent
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
            color = ios.label,
            modifier = Modifier.weight(1f)
        )
    }
    if (showDivider) IosHairline(startInset = 54.dp)
}

@Composable
internal fun GroupedCropSliceRow(
    crop: CropRecommendation,
    lang: AppLanguage,
    isFirst: Boolean,
    isLast: Boolean
) {
    val ios = LocalIosColors.current
    val shape = when {
        isFirst && isLast -> CardSingleShape
        isFirst -> CardTopShape
        isLast -> CardBottomShape
        else -> RectangleShape
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = shape,
        color = ios.card
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = crop.displayName(lang),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = ios.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                        repeat(crop.suitability.coerceIn(1, 5)) {
                            Icon(
                                imageVector = IosIcons.Star,
                                contentDescription = null,
                                tint = IosSystemOrange,
                                modifier = CropStarModifier
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = IosIcons.Droplet,
                        contentDescription = null,
                        tint = IosSystemBlue,
                        modifier = CropStarModifier
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = crop.waterNeed.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = ios.secondaryLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "  •  ",
                        style = MaterialTheme.typography.bodySmall,
                        color = ios.tertiaryLabel
                    )
                    Icon(
                        imageVector = IosIcons.Clock,
                        contentDescription = null,
                        tint = ios.tertiaryLabel,
                        modifier = CropStarModifier
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = crop.harvestCycle.get(lang),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = ios.secondaryLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
            if (!isLast) IosHairline(startInset = 16.dp)
        }
    }
}

@Composable
internal fun EmptySearchStateCard(
    title: String,
    subtitle: String,
    resetLabel: String,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val cardBorder = remember(ios.hairline, ios.isDark) {
        BorderStroke(0.5.dp, ios.hairline.copy(alpha = if (ios.isDark) 0.55f else 0.7f))
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = CardSingleShape,
        color = ios.card,
        border = cardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ios.secondaryFill),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IosIcons.Search,
                    contentDescription = null,
                    tint = ios.tertiaryLabel,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ios.label,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = ios.secondaryLabel,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .clip(SecondaryButtonShape)
                    .background(ios.accentSoft)
                    .clickable(onClick = onReset)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = IosIcons.Refresh,
                    contentDescription = null,
                    tint = ios.accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = resetLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ios.accent
                )
            }
        }
    }
}

@Composable
fun SpecKeyValueRow(
    label: String,
    value: String,
    tabularValue: Boolean = true
) {
    val ios = LocalIosColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ios.secondaryLabel,
            modifier = Modifier.weight(0.42f)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = if (tabularValue) "tnum" else null
            ),
            color = ios.label,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
