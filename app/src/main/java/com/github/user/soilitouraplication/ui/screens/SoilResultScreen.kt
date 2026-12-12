package com.github.user.soilitouraplication.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.github.user.soilitouraplication.data.model.CropCategory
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
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import java.io.File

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

    if (record == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ios.groupedBackground),
            contentAlignment = Alignment.Center
        ) {
            Text("Scan not found", color = ios.secondaryLabel)
        }
        return
    }

    val profile = SoilCatalog.findByKey(record.soilKey)
    var selectedCategory by remember { mutableStateOf(CropCategory.ALL) }
    var cropQuery by remember { mutableStateOf("") }

    val filteredCrops = remember(profile.crops, selectedCategory, cropQuery, lang) {
        profile.crops.filter { crop ->
            val catOk = selectedCategory == CropCategory.ALL || crop.category == selectedCategory
            val qOk = cropQuery.isBlank() ||
                crop.nameId.contains(cropQuery, ignoreCase = true) ||
                crop.nameEn.contains(cropQuery, ignoreCase = true)
            catOk && qOk
        }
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
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onExportPdf(record) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(IosIcons.Document, contentDescription = strings.exportPdfReport, tint = ios.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF", style = MaterialTheme.typography.labelLarge, color = ios.accent)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Clean Apple Health Summary Card
            item(key = "result_hero") {
                IosGroupedSection {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val imgFile = remember(record.imagePath) { File(record.imagePath) }
                            if (imgFile.exists()) {
                                AsyncImage(
                                    model = imgFile,
                                    contentDescription = profile.name.get(lang),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            } else {
                                SoilStrataSwatch(profile.primarySwatchHex, profile.secondarySwatchHex, 72.dp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${strings.confidenceLabel} ${(record.confidence * 100).toInt()}% • ${record.inferenceLatencyMs}ms",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = ios.accent
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = profile.name.get(lang),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ios.label
                                )
                                Text(
                                    text = profile.scientificName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ios.secondaryLabel
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            IosRingGauge(score = profile.fertilityScore, ringSize = 62.dp, activeColor = ios.accent)
                        }

                        if (record.notes.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = record.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = ios.secondaryLabel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ios.fill.copy(alpha = 0.7f))
                                    .padding(10.dp)
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Button(
                            onClick = { onOpenCalculator(record.soilKey) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ios.accent, contentColor = Color.White)
                        ) {
                            Icon(IosIcons.Calculator, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.openInCalculator, style = MaterialTheme.typography.labelLarge)
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactSecondaryBtn(
                                icon = IosIcons.Sensor,
                                label = strings.attachIotReading,
                                onClick = { onAttachIot(record.id) },
                                modifier = Modifier.weight(1f)
                            )
                            CompactSecondaryBtn(
                                icon = IosIcons.Cloud,
                                label = if (record.syncedToCloud) strings.syncedBadge else strings.syncToCloud,
                                onClick = { onSyncCloud(record.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. Attached IoT Telemetry Strip
            item(key = "iot_attached") {
                IosGroupedSection(header = strings.actionIotMonitor) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(IosIcons.Thermometer, contentDescription = null, tint = IosSystemOrange, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = record.temperatureCelsius?.let { "${"%.1f".format(it)}°C" } ?: "—",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ios.label
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(IosIcons.Droplet, contentDescription = null, tint = IosSystemBlue, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = record.moisturePercent?.let { "${it.toInt()}%" } ?: "—",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ios.label
                                )
                            }
                        }
                        ConditionStatusPill(status = SoilConditionStatus.fromLabel(record.soilCondition))
                    }
                }
            }

            // 3. Top-5 AI Probability Distribution
            if (predictions.isNotEmpty()) {
                item(key = "top_predictions") {
                    IosGroupedSection(
                        header = strings.topPredictionsTitle,
                        footer = "${record.inferenceEngine} • ${record.modelVersion}"
                    ) {
                        val top5 = predictions.take(5)
                        top5.forEachIndexed { idx, pred ->
                            val p = SoilCatalog.findByKey(pred.soilKey)
                            ProbabilityRow(
                                soilName = p.name.get(lang),
                                swatchHex = p.primarySwatchHex,
                                confidence = pred.confidence,
                                isPrimary = idx == 0
                            )
                            if (idx < top5.lastIndex) IosHairline()
                        }
                    }
                }
            }

            // 4. Scientific Soil Profile & N-P-K
            item(key = "soil_specs") {
                IosGroupedSection(header = strings.soilSpecsTitle) {
                    Text(
                        text = profile.description.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ios.secondaryLabel,
                        modifier = Modifier.padding(16.dp)
                    )
                    IosHairline()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NutrientColumn("N", "Nitrogen", profile.nitrogen, Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(44.dp), thickness = 0.5.dp, color = ios.hairline)
                        NutrientColumn("P", "Phosphorus", profile.phosphorus, Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(44.dp), thickness = 0.5.dp, color = ios.hairline)
                        NutrientColumn("K", "Potassium", profile.potassium, Modifier.weight(1f))
                    }
                    IosHairline()
                    SpecKeyValueRow(strings.phRangeLabel, "${profile.phMin} – ${profile.phMax}")
                    IosHairline()
                    SpecKeyValueRow(strings.moistureBandLabel, "${profile.idealMoistureMin}% – ${profile.idealMoistureMax}%")
                    IosHairline()
                    SpecKeyValueRow(strings.textureLabel, profile.texture.get(lang))
                    IosHairline()
                    SpecKeyValueRow(strings.drainageLabel, profile.drainage.get(lang))
                    IosHairline()
                    SpecKeyValueRow(strings.organicMatterLabel, profile.organicMatter.get(lang))
                    IosHairline()
                    SpecKeyValueRow(strings.regionsLabel, profile.regions.get(lang))
                }
            }

            // 5. 4-Step Soil Conditioning Plan
            item(key = "treatment_plan") {
                IosGroupedSection(header = strings.treatmentPlanTitle) {
                    profile.treatmentPlan.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(ios.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ios.accent
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = step.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ios.label,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (idx < profile.treatmentPlan.lastIndex) IosHairline(startInset = 50.dp)
                    }
                }
            }

            // 6. 20 Curated Crop Recommendations
            item(key = "crops_header") {
                Column {
                    Text(
                        text = "${strings.cropRecommendationsTitle.uppercase()} (${profile.crops.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = ios.tertiaryLabel,
                        modifier = Modifier.padding(start = 30.dp, bottom = 8.dp)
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
                        val cats = listOf(
                            CropCategory.ALL to strings.catAll,
                            CropCategory.VEGETABLE to strings.catVegetable,
                            CropCategory.FRUIT to strings.catFruit,
                            CropCategory.GRAIN_STAPLE to strings.catGrain,
                            CropCategory.PLANTATION to strings.catPlantation,
                            CropCategory.HERB_ORNAMENTAL to strings.catHerb
                        )
                        items(cats) { (cat, label) ->
                            IosPillTag(
                                text = label,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
            }

            item(key = "crops_list") {
                IosGroupedSection {
                    filteredCrops.forEachIndexed { idx, crop ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = crop.displayName(lang),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = ios.label
                                )
                                Text(
                                    text = "${crop.waterNeed.get(lang)} • ${crop.harvestCycle.get(lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ios.secondaryLabel
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                repeat(crop.suitability.coerceIn(1, 5)) {
                                    Icon(
                                        imageVector = IosIcons.Star,
                                        contentDescription = null,
                                        tint = IosSystemOrange,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        if (idx < filteredCrops.lastIndex) IosHairline()
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSecondaryBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(ios.fill)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ios.label, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = ios.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SpecKeyValueRow(label: String, value: String) {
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
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = ios.label,
            modifier = Modifier.weight(0.58f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
