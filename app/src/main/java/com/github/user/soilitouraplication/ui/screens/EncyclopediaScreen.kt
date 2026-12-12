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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.FertilityTier
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosNavigationBar
import com.github.user.soilitouraplication.ui.components.IosPillTag
import com.github.user.soilitouraplication.ui.components.IosRingGauge
import com.github.user.soilitouraplication.ui.components.IosSearchBar
import com.github.user.soilitouraplication.ui.components.NutrientColumn
import com.github.user.soilitouraplication.ui.components.SoilStrataSwatch
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings

@Composable
fun EncyclopediaScreen(
    onOpenSoilDetail: (String) -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current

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
            .background(ios.groupedBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "atlas_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 14.dp)
            ) {
                Text(
                    text = strings.atlasTitle,
                    style = MaterialTheme.typography.displayLarge,
                    color = ios.label
                )
                Text(
                    text = strings.atlasSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ios.secondaryLabel
                )
                Spacer(Modifier.height(14.dp))
                IosSearchBar(
                    query = query,
                    placeholder = strings.searchSoilsHint,
                    onQueryChange = { query = it }
                )
            }
        }

        item(key = "atlas_filters") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    IosPillTag(
                        text = "${strings.filterAll} (11)",
                        selected = selectedTier == null,
                        onClick = { selectedTier = null }
                    )
                }
                item {
                    IosPillTag(
                        text = strings.filterHighFertility,
                        selected = selectedTier == FertilityTier.HIGH,
                        onClick = { selectedTier = FertilityTier.HIGH }
                    )
                }
                item {
                    IosPillTag(
                        text = strings.filterModerateFertility,
                        selected = selectedTier == FertilityTier.MODERATE,
                        onClick = { selectedTier = FertilityTier.MODERATE }
                    )
                }
                item {
                    IosPillTag(
                        text = strings.filterChallenging,
                        selected = selectedTier == FertilityTier.CHALLENGING,
                        onClick = { selectedTier = FertilityTier.CHALLENGING }
                    )
                }
            }
        }

        item(key = "atlas_grouped_list") {
            IosGroupedSection {
                filtered.forEachIndexed { idx, soil ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSoilDetail(soil.key) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SoilStrataSwatch(soil.primarySwatchHex, soil.secondarySwatchHex, 44.dp)
                        Spacer(Modifier.width(13.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = soil.name.get(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = ios.label
                            )
                            Text(
                                text = "pH ${soil.phMin}–${soil.phMax} • ${soil.crops.size} ${strings.cropsCountSuffix}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ios.secondaryLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${soil.fertilityScore}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ios.accent
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = IosIcons.ChevronRight,
                            contentDescription = null,
                            tint = ios.tertiaryLabel.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (idx < filtered.lastIndex) IosHairline(startInset = 73.dp)
                }
            }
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
    val ios = LocalIosColors.current
    val soil = SoilCatalog.findByKey(soilKey)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
    ) {
        IosNavigationBar(
            title = soil.name.get(lang),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "detail_hero") {
                IosGroupedSection {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SoilStrataSwatch(soil.primarySwatchHex, soil.secondarySwatchHex, 56.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(soil.name.get(lang), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = ios.label)
                                Text(soil.scientificName, style = MaterialTheme.typography.bodySmall, color = ios.secondaryLabel)
                            }
                            IosRingGauge(score = soil.fertilityScore, ringSize = 58.dp, activeColor = ios.accent)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(soil.description.get(lang), style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { onOpenCalculator(soil.key) },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ios.accent, contentColor = Color.White)
                        ) {
                            Icon(IosIcons.Calculator, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.openInCalculator, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item(key = "detail_specs") {
                IosGroupedSection(header = strings.soilSpecsTitle) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        NutrientColumn("N", "Nitrogen", soil.nitrogen, Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(44.dp), thickness = 0.5.dp, color = ios.hairline)
                        NutrientColumn("P", "Phosphorus", soil.phosphorus, Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(44.dp), thickness = 0.5.dp, color = ios.hairline)
                        NutrientColumn("K", "Potassium", soil.potassium, Modifier.weight(1f))
                    }
                    IosHairline()
                    SpecKeyValueRow(strings.phRangeLabel, "${soil.phMin} – ${soil.phMax}")
                    IosHairline()
                    SpecKeyValueRow(strings.moistureBandLabel, "${soil.idealMoistureMin}% – ${soil.idealMoistureMax}%")
                    IosHairline()
                    SpecKeyValueRow(strings.textureLabel, soil.texture.get(lang))
                    IosHairline()
                    SpecKeyValueRow(strings.drainageLabel, soil.drainage.get(lang))
                    IosHairline()
                    SpecKeyValueRow(strings.organicMatterLabel, soil.organicMatter.get(lang))
                    IosHairline()
                    SpecKeyValueRow(strings.regionsLabel, soil.regions.get(lang))
                }
            }

            item(key = "detail_treatment") {
                IosGroupedSection(header = strings.treatmentPlanTitle) {
                    soil.treatmentPlan.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}.  ${step.get(lang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ios.label,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                        if (idx < soil.treatmentPlan.lastIndex) IosHairline()
                    }
                }
            }

            item(key = "detail_crops") {
                IosGroupedSection(header = "${strings.cropRecommendationsTitle} (${soil.crops.size})") {
                    soil.crops.forEachIndexed { idx, crop ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(crop.displayName(lang), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = ios.label)
                                Text("${crop.waterNeed.get(lang)} • ${crop.harvestCycle.get(lang)}", style = MaterialTheme.typography.bodySmall, color = ios.secondaryLabel)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                repeat(crop.suitability) {
                                    Icon(IosIcons.Star, contentDescription = null, tint = IosSystemOrange, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                        if (idx < soil.crops.lastIndex) IosHairline()
                    }
                }
            }
        }
    }
}
