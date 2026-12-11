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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.FertilityTier
import com.github.user.soilitouraplication.data.model.SoilProfile
import com.github.user.soilitouraplication.ui.components.NutrientRatingChip
import com.github.user.soilitouraplication.ui.components.SoilHealthRing
import com.github.user.soilitouraplication.ui.components.SoilItCard
import com.github.user.soilitouraplication.ui.components.SoilStrataSwatch
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings

@Composable
fun EncyclopediaScreen(
    onOpenSoilDetail: (String) -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current

    var query by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf<FertilityTier?>(null) }

    val filtered = remember(query, selectedTier, lang) {
        SoilCatalog.allSoils.filter { soil ->
            val tierOk = selectedTier == null || soil.fertilityTier == selectedTier
            val qOk = query.isBlank() ||
                soil.name.id.contains(query, ignoreCase = true) ||
                soil.name.en.contains(query, ignoreCase = true) ||
                soil.scientificName.contains(query, ignoreCase = true) ||
                soil.crops.any {
                    it.nameId.contains(query, ignoreCase = true) ||
                        it.nameEn.contains(query, ignoreCase = true)
                }
            tierOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Text(
                    text = strings.atlasTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = strings.atlasSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text(strings.searchSoilsHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedTier == null,
                        onClick = { selectedTier = null },
                        label = { Text("${strings.filterAll} (11)") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTier == FertilityTier.HIGH,
                        onClick = { selectedTier = FertilityTier.HIGH },
                        label = { Text(strings.filterHighFertility) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTier == FertilityTier.MODERATE,
                        onClick = { selectedTier = FertilityTier.MODERATE },
                        label = { Text(strings.filterModerateFertility) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTier == FertilityTier.CHALLENGING,
                        onClick = { selectedTier = FertilityTier.CHALLENGING },
                        label = { Text(strings.filterChallenging) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        items(filtered, key = { it.key }) { soil ->
            SoilAtlasCard(
                soil = soil,
                onClick = { onOpenSoilDetail(soil.key) }
            )
        }
    }
}

@Composable
private fun SoilAtlasCard(
    soil: SoilProfile,
    onClick: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current

    SoilItCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoilStrataSwatch(
                primaryHex = soil.primarySwatchHex,
                secondaryHex = soil.secondarySwatchHex,
                size = 54.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = soil.name.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = soil.subtitle.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "pH ${soil.phMin}–${soil.phMax}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${soil.crops.size} ${strings.cropsCountSuffix}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            SoilHealthRing(
                score = soil.fertilityScore,
                label = strings.fertilityLabel,
                ringSize = 64.dp
            )
        }
    }
}

@Composable
fun SoilDetailScreen(
    soilKey: String,
    onBack: () -> Unit,
    onOpenCalculator: (String) -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val soil = SoilCatalog.findByKey(soilKey)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 42.dp)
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
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = soil.name.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = soil.scientificName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SoilStrataSwatch(
                    primaryHex = soil.primarySwatchHex,
                    secondaryHex = soil.secondarySwatchHex,
                    size = 44.dp
                )
                Spacer(Modifier.width(8.dp))
            }
        }

        item {
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(soil.subtitle.get(lang), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                            Text(soil.description.get(lang), style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.width(12.dp))
                        SoilHealthRing(score = soil.fertilityScore, label = strings.fertilityLabel)
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onOpenCalculator(soil.key) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.openInCalculator)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(14.dp))
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.npkBaselineTitle, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NutrientRatingChip("N", "Nitrogen", soil.nitrogen, Modifier.weight(1f))
                        NutrientRatingChip("P", "Phosphorus", soil.phosphorus, Modifier.weight(1f))
                        NutrientRatingChip("K", "Potassium", soil.potassium, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    SpecRow(strings.phRangeLabel, "${soil.phMin} – ${soil.phMax}")
                    SpecRow(strings.moistureBandLabel, "${soil.idealMoistureMin}% – ${soil.idealMoistureMax}%")
                    SpecRow(strings.textureLabel, soil.texture.get(lang))
                    SpecRow(strings.drainageLabel, soil.drainage.get(lang))
                    SpecRow(strings.organicMatterLabel, soil.organicMatter.get(lang))
                    SpecRow(strings.regionsLabel, soil.regions.get(lang))
                }
            }
        }

        item {
            Spacer(Modifier.height(14.dp))
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(strings.treatmentPlanTitle, style = MaterialTheme.typography.titleMedium)
                    soil.treatmentPlan.forEachIndexed { idx, step ->
                        Text("${idx + 1}. ${step.get(lang)}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(18.dp))
            Text(
                text = "${strings.cropRecommendationsTitle} (${soil.crops.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        items(soil.crops, key = { "${it.nameId}_${it.nameEn}" }) { crop ->
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(crop.displayName(lang), style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${crop.waterNeed.get(lang)} • ${crop.harvestCycle.get(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row {
                        repeat(crop.suitability) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFD99B26), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
