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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.CropCategory
import com.github.user.soilitouraplication.data.model.FertilityTier
import com.github.user.soilitouraplication.data.model.SoilProfile
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosNavigationBar
import com.github.user.soilitouraplication.ui.components.IosPillTag
import com.github.user.soilitouraplication.ui.components.IosRingGauge
import com.github.user.soilitouraplication.ui.components.IosSearchBar
import com.github.user.soilitouraplication.ui.components.NutrientColumn
import com.github.user.soilitouraplication.ui.components.SoilStrataSwatch
import com.github.user.soilitouraplication.ui.theme.IosSystemGreen
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.IosSystemRed
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.ui.theme.StatusAverage
import com.github.user.soilitouraplication.ui.theme.StatusAverageBg
import com.github.user.soilitouraplication.ui.theme.StatusBad
import com.github.user.soilitouraplication.ui.theme.StatusBadBg
import com.github.user.soilitouraplication.ui.theme.StatusGood
import com.github.user.soilitouraplication.ui.theme.StatusGoodBg
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import java.util.Locale

@Immutable
private data class IndexedSoil(
    val soil: SoilProfile,
    val searchBlob: String
)

@Immutable
private data class TierFilterOption(
    val tier: FertilityTier?,
    val label: String
)

@Composable
fun EncyclopediaScreen(
    onOpenSoilDetail: (String) -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current

    var query by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf<FertilityTier?>(null) }

    val indexedSoils = remember {
        SoilCatalog.allSoils.map { soil ->
            val blob = buildString {
                append(soil.name.id)
                append(' ')
                append(soil.name.en)
                append(' ')
                append(soil.scientificName)
                soil.crops.forEach { crop ->
                    append(' ')
                    append(crop.nameId)
                    append(' ')
                    append(crop.nameEn)
                }
            }.lowercase(Locale.ROOT)
            IndexedSoil(soil = soil, searchBlob = blob)
        }
    }

    val tierCounts = remember {
        val all = SoilCatalog.allSoils
        mapOf(
            null to all.size,
            FertilityTier.HIGH to all.count { it.fertilityTier == FertilityTier.HIGH },
            FertilityTier.MODERATE to all.count { it.fertilityTier == FertilityTier.MODERATE },
            FertilityTier.CHALLENGING to all.count { it.fertilityTier == FertilityTier.CHALLENGING }
        )
    }

    val filterOptions = remember(strings, tierCounts) {
        listOf(
            TierFilterOption(null, "${strings.filterAll} (${tierCounts[null] ?: 0})"),
            TierFilterOption(FertilityTier.HIGH, "${strings.filterHighFertility} (${tierCounts[FertilityTier.HIGH] ?: 0})"),
            TierFilterOption(FertilityTier.MODERATE, "${strings.filterModerateFertility} (${tierCounts[FertilityTier.MODERATE] ?: 0})"),
            TierFilterOption(FertilityTier.CHALLENGING, "${strings.filterChallenging} (${tierCounts[FertilityTier.CHALLENGING] ?: 0})")
        )
    }

    val filtered = remember(query, selectedTier) {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        if (selectedTier == null && normalizedQuery.isEmpty()) {
            SoilCatalog.allSoils
        } else {
            indexedSoils.mapNotNull { entry ->
                val tierOk = selectedTier == null || entry.soil.fertilityTier == selectedTier
                val qOk = normalizedQuery.isEmpty() || entry.searchBlob.contains(normalizedQuery)
                if (tierOk && qOk) entry.soil else null
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.Top
    ) {
        item(key = "atlas_header", contentType = "atlas_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)
            ) {
                Text(
                    text = strings.atlasTitle,
                    style = MaterialTheme.typography.displayLarge,
                    color = ios.label
                )
                Spacer(Modifier.height(2.dp))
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

        item(key = "atlas_filters", contentType = "atlas_filters") {
            LazyRow(
                modifier = Modifier.padding(bottom = 16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filterOptions,
                    key = { it.tier?.name ?: "ALL" },
                    contentType = { "tier_filter_pill" }
                ) { option ->
                    IosPillTag(
                        text = option.label,
                        selected = selectedTier == option.tier,
                        onClick = { selectedTier = option.tier }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "atlas_empty", contentType = "atlas_empty") {
                EmptySearchStateCard(
                    title = if (lang == AppLanguage.INDONESIAN) "Jenis tanah tidak ditemukan" else "No matching soil profiles",
                    subtitle = if (lang == AppLanguage.INDONESIAN) {
                        "Tidak ada tanah atau komoditas yang cocok dengan pencarian Anda."
                    } else {
                        "No soil types or crops match your current search or fertility filter."
                    },
                    resetLabel = if (lang == AppLanguage.INDONESIAN) "Atur Ulang Filter" else "Reset Filters",
                    onReset = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        query = ""
                        selectedTier = null
                    }
                )
            }
        } else {
            item(key = "atlas_section_header", contentType = "section_header") {
                val sectionLabel = if (lang == AppLanguage.INDONESIAN) {
                    "${filtered.size} PROFIL TANAH"
                } else {
                    "${filtered.size} SOIL PROFILES"
                }
                Text(
                    text = sectionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.7.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = ios.tertiaryLabel,
                    modifier = Modifier.padding(start = 32.dp, end = 32.dp, bottom = 8.dp)
                )
            }

            itemsIndexed(
                items = filtered,
                key = { _, soil -> soil.key },
                contentType = { _, _ -> "soil_row" }
            ) { idx, soil ->
                AtlasSoilSliceRow(
                    soil = soil,
                    lang = lang,
                    cropsCountSuffix = strings.cropsCountSuffix,
                    isFirst = idx == 0,
                    isLast = idx == filtered.lastIndex,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSoilDetail(soil.key)
                    }
                )
            }
        }
    }
}

@Composable
private fun AtlasSoilSliceRow(
    soil: SoilProfile,
    lang: AppLanguage,
    cropsCountSuffix: String,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SoilStrataSwatch(soil.primarySwatchHex, soil.secondarySwatchHex, 46.dp)
                Spacer(Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = soil.name.get(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = ios.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "pH ${soil.phMin}–${soil.phMax} • ${soil.crops.size} $cropsCountSuffix",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = ios.secondaryLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${soil.fertilityScore}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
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
            if (!isLast) IosHairline(startInset = 75.dp)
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
    val haptic = LocalHapticFeedback.current

    val soil = remember(soilKey) { SoilCatalog.findByKey(soilKey) }
    val phRangeText = remember(soil.phMin, soil.phMax) { "${soil.phMin} – ${soil.phMax}" }
    val moistureBandText = remember(soil.idealMoistureMin, soil.idealMoistureMax) {
        "${soil.idealMoistureMin}% – ${soil.idealMoistureMax}%"
    }
    val fertilityScoreText = remember(soil.fertilityScore) { "${soil.fertilityScore}/100" }

    var selectedCategory by remember(soilKey) { mutableStateOf(CropCategory.ALL) }
    var cropQuery by remember(soilKey) { mutableStateOf("") }

    val categoryTabs = remember(soil.crops, strings) {
        buildCropCategoryTabs(soil.crops, strings)
    }
    val indexedCrops = remember(soil.crops) {
        buildIndexedCrops(soil.crops)
    }
    val filteredCrops = remember(soil.crops, indexedCrops, selectedCategory, cropQuery) {
        filterIndexedCrops(indexedCrops, soil.crops, selectedCategory, cropQuery)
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
            title = soil.name.get(lang),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.Top
        ) {
            // 1. Apple Health Editorial Soil Detail Hero Card
            item(key = "detail_hero", contentType = "hero_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = HeroCardShape,
                    color = ios.card,
                    border = heroCardBorder
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FertilityTierBadge(tier = soil.fertilityTier)
                            Text(
                                text = "${soil.crops.size} ${strings.cropsCountSuffix}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ios.tertiaryLabel
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SoilStrataSwatch(soil.primarySwatchHex, soil.secondarySwatchHex, 60.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = soil.name.get(lang),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ios.label,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = soil.scientificName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ios.secondaryLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            IosRingGauge(
                                score = soil.fertilityScore,
                                ringSize = 62.dp,
                                activeColor = ios.accent
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = soil.description.get(lang),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                            color = ios.secondaryLabel
                        )

                        Spacer(Modifier.height(16.dp))
                        IosHairline(startInset = 0.dp)
                        Spacer(Modifier.height(14.dp))

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenCalculator(soil.key)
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
                    }
                }
            }

            // 2. Scientific Profile & N-P-K Baseline
            item(key = "detail_specs", contentType = "specs_card") {
                IosGroupedSection(
                    header = strings.soilSpecsTitle,
                    modifier = Modifier.padding(top = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NutrientColumn("N", "Nitrogen", soil.nitrogen, Modifier.weight(1f))
                        VerticalDivider(
                            modifier = Modifier.height(44.dp),
                            thickness = 0.5.dp,
                            color = ios.hairline.copy(alpha = 0.72f)
                        )
                        NutrientColumn("P", "Phosphorus", soil.phosphorus, Modifier.weight(1f))
                        VerticalDivider(
                            modifier = Modifier.height(44.dp),
                            thickness = 0.5.dp,
                            color = ios.hairline.copy(alpha = 0.72f)
                        )
                        NutrientColumn("K", "Potassium", soil.potassium, Modifier.weight(1f))
                    }
                    IosHairline(startInset = 0.dp)
                    SpecKeyValueRow(strings.fertilityLabel, fertilityScoreText, tabularValue = true)
                    IosHairline()
                    SpecKeyValueRow(strings.phRangeLabel, phRangeText, tabularValue = true)
                    IosHairline()
                    SpecKeyValueRow(strings.moistureBandLabel, moistureBandText, tabularValue = true)
                    IosHairline()
                    SpecKeyValueRow(strings.textureLabel, soil.texture.get(lang), tabularValue = false)
                    IosHairline()
                    SpecKeyValueRow(strings.drainageLabel, soil.drainage.get(lang), tabularValue = false)
                    IosHairline()
                    SpecKeyValueRow(strings.organicMatterLabel, soil.organicMatter.get(lang), tabularValue = true)
                    IosHairline()
                    SpecKeyValueRow(strings.regionsLabel, soil.regions.get(lang), tabularValue = false)
                }
            }

            // 3. 4-Step Soil Conditioning Plan
            item(key = "detail_treatment", contentType = "treatment_card") {
                IosGroupedSection(
                    header = strings.treatmentPlanTitle,
                    modifier = Modifier.padding(top = 20.dp)
                ) {
                    soil.treatmentPlan.forEachIndexed { idx, step ->
                        ConditioningStepRow(
                            stepNumber = idx + 1,
                            text = step.get(lang),
                            showDivider = idx < soil.treatmentPlan.lastIndex
                        )
                    }
                }
            }

            // 4. Smooth Crop Recommendations Search + Category Pills
            item(key = "detail_crops_header", contentType = "crops_header") {
                Column(modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)) {
                    val countSuffix = if (filteredCrops.size == soil.crops.size) {
                        "(${soil.crops.size})"
                    } else {
                        "(${filteredCrops.size}/${soil.crops.size})"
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

            // 5. Virtualized Crop Rows or Empty Filter State
            if (filteredCrops.isEmpty()) {
                item(key = "detail_crops_empty", contentType = "crops_empty") {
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
                    key = { _, crop -> "detail_crop_${soil.key}_${crop.nameId}" },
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
private fun FertilityTierBadge(tier: FertilityTier) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current
    val (bg, fg, label) = when (tier) {
        FertilityTier.HIGH -> Triple(
            if (ios.isDark) Color(0xFF13331D) else StatusGoodBg,
            if (ios.isDark) IosSystemGreen else StatusGood,
            strings.filterHighFertility
        )
        FertilityTier.MODERATE -> Triple(
            if (ios.isDark) Color(0xFF38270D) else StatusAverageBg,
            if (ios.isDark) IosSystemOrange else StatusAverage,
            strings.filterModerateFertility
        )
        FertilityTier.CHALLENGING -> Triple(
            if (ios.isDark) Color(0xFF3D1316) else StatusBadBg,
            if (ios.isDark) IosSystemRed else StatusBad,
            strings.filterChallenging
        )
    }
    Row(
        modifier = Modifier
            .clip(PillShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(fg)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1
        )
    }
}
