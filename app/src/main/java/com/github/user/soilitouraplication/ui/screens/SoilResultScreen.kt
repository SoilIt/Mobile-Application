package com.github.user.soilitouraplication.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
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
import androidx.compose.ui.graphics.Brush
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
import com.github.user.soilitouraplication.ui.components.ConditionStatusBadge
import com.github.user.soilitouraplication.ui.components.ConfidenceProbabilityBar
import com.github.user.soilitouraplication.ui.components.NutrientRatingChip
import com.github.user.soilitouraplication.ui.components.SoilHealthRing
import com.github.user.soilitouraplication.ui.components.SoilItCard
import com.github.user.soilitouraplication.ui.theme.MoistureTertiary
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

@Composable
fun SoilResultScreen(
    record: ScanRecord?,
    onBack: () -> Unit,
    onOpenCalculator: (String) -> Unit,
    onAttachIot: (String) -> Unit,
    onExportPdf: (ScanRecord) -> Unit,
    onSyncCloud: (String) -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current

    if (record == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Scan record not found")
        }
        return
    }

    val profile = SoilCatalog.findByKey(record.soilKey)
    val predictions = remember(record.topPredictionsJson) {
        runCatching {
            val type = object : TypeToken<List<SoilPrediction>>() {}.type
            Gson().fromJson<List<SoilPrediction>>(record.topPredictionsJson, type)
        }.getOrNull().orEmpty()
    }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 48.dp)
        ) {
        // 1. Hero Soil Photo Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
            ) {
                val imgFile = File(record.imagePath)
                if (imgFile.exists()) {
                    AsyncImage(
                        model = imgFile,
                        contentDescription = profile.name.get(lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(profile.primarySwatchHex), Color(profile.secondarySwatchHex))
                                )
                            )
                    )
                }

                // Scrim for legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Top Nav Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back,
                            tint = Color.White
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.48f)
                    ) {
                        Text(
                            text = "${record.modelVersion} • ${record.inferenceLatencyMs}ms",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFD5EBC4),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = { onExportPdf(record) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = strings.exportPdfReport,
                            tint = Color.White
                        )
                    }
                }

                // Bottom Hero Soil Title + Fertility Ring
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFD5EBC4)
                        ) {
                            Text(
                                text = "${strings.confidenceLabel}: ${(record.confidence * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF133322),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = profile.name.get(lang),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = profile.scientificName,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    SoilHealthRing(
                        score = profile.fertilityScore,
                        label = strings.fertilityLabel,
                        ringSize = 78.dp,
                        activeColor = Color(0xFFD5EBC4),
                        trackColor = Color.White.copy(alpha = 0.25f),
                        textColor = Color.White
                    )
                }
            }
        }

        // Optional Fallback / Engine Note
        if (record.notes.isNotBlank()) {
            item {
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = record.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // 2. Primary Action Strip
        item {
            Spacer(Modifier.height(14.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    ResultActionChip(
                        icon = Icons.Rounded.Calculate,
                        label = strings.openInCalculator,
                        primary = true,
                        onClick = { onOpenCalculator(record.soilKey) }
                    )
                }
                item {
                    ResultActionChip(
                        icon = Icons.Rounded.PictureAsPdf,
                        label = strings.exportPdfReport,
                        primary = false,
                        onClick = { onExportPdf(record) }
                    )
                }
                item {
                    ResultActionChip(
                        icon = Icons.Rounded.Sensors,
                        label = strings.attachIotReading,
                        primary = false,
                        onClick = { onAttachIot(record.id) }
                    )
                }
                item {
                    ResultActionChip(
                        icon = if (record.syncedToCloud) Icons.Rounded.CloudDone else Icons.Rounded.CloudUpload,
                        label = if (record.syncedToCloud) strings.syncedBadge else strings.syncToCloud,
                        primary = false,
                        onClick = { onSyncCloud(record.id) }
                    )
                }
            }
        }

        // 3. Attached IoT Telemetry Card
        item {
            Spacer(Modifier.height(14.dp))
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Thermostat,
                                contentDescription = null,
                                tint = Color(0xFFD96B27),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Column {
                                Text(strings.temperatureLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = record.temperatureCelsius?.let { "${"%.1f".format(it)}°C" } ?: "—",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = MoistureTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Column {
                                Text(strings.moistureLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = record.moisturePercent?.let { "${it.toInt()}%" } ?: "—",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                    ConditionStatusBadge(status = SoilConditionStatus.fromLabel(record.soilCondition))
                }
            }
        }

        // 4. AI Probability Breakdown (Top-5)
        if (predictions.isNotEmpty()) {
            item {
                Spacer(Modifier.height(16.dp))
                SoilItCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.topPredictionsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        predictions.take(5).forEachIndexed { idx, pred ->
                            val p = SoilCatalog.findByKey(pred.soilKey)
                            ConfidenceProbabilityBar(
                                soilName = p.name.get(lang),
                                swatchHex = p.primarySwatchHex,
                                confidence = pred.confidence,
                                isPrimary = idx == 0
                            )
                        }
                    }
                }
            }
        }

        // 5. Scientific Soil Profile & NPK Baseline
        item {
            Spacer(Modifier.height(16.dp))
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.soilSpecsTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = profile.description.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))

                    // NPK Row
                    Text(
                        text = strings.npkBaselineTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NutrientRatingChip("N", "Nitrogen", profile.nitrogen, Modifier.weight(1f))
                        NutrientRatingChip("P", "Phosphorus", profile.phosphorus, Modifier.weight(1f))
                        NutrientRatingChip("K", "Potassium", profile.potassium, Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(14.dp))
                    SpecRow(strings.phRangeLabel, "${profile.phMin} – ${profile.phMax}")
                    SpecRow(strings.moistureBandLabel, "${profile.idealMoistureMin}% – ${profile.idealMoistureMax}%")
                    SpecRow(strings.textureLabel, profile.texture.get(lang))
                    SpecRow(strings.drainageLabel, profile.drainage.get(lang))
                    SpecRow(strings.organicMatterLabel, profile.organicMatter.get(lang))
                    SpecRow(strings.regionsLabel, profile.regions.get(lang))
                }
            }
        }

        // 6. 4-Step Soil Conditioning Plan
        item {
            Spacer(Modifier.height(16.dp))
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.treatmentPlanTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    profile.treatmentPlan.forEachIndexed { idx, step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = step.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 7. 20 Curated Crop Recommendations (Search + Category Filters)
        item {
            Spacer(Modifier.height(20.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "${strings.cropRecommendationsTitle} (${profile.crops.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = cropQuery,
                    onValueChange = { cropQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text(strings.searchCropsHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val categories = listOf(
                    CropCategory.ALL to strings.catAll,
                    CropCategory.VEGETABLE to strings.catVegetable,
                    CropCategory.FRUIT to strings.catFruit,
                    CropCategory.GRAIN_STAPLE to strings.catGrain,
                    CropCategory.PLANTATION to strings.catPlantation,
                    CropCategory.HERB_ORNAMENTAL to strings.catHerb
                )
                items(categories) { (cat, label) ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        items(filteredCrops, key = { "${it.nameId}_${it.nameEn}" }) { crop ->
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = crop.displayName(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${crop.waterNeed.get(lang)} • ${crop.harvestCycle.get(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(crop.suitability.coerceIn(1, 5)) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFD99B26),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

        // Top subtle status-bar backdrop scrim so scrolled text stays crisp behind clock/icons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
private fun ResultActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    primary: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (primary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (primary) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (primary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (primary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
