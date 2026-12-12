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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.github.user.soilitouraplication.ui.components.ConditionStatusPill
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosPillTag
import com.github.user.soilitouraplication.ui.components.IosSegmentedControl
import com.github.user.soilitouraplication.ui.components.IosSlider
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    preselectedSoilKey: String,
    latestIot: IotReading
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var soilKey by remember { mutableStateOf(preselectedSoilKey) }
    var selectedCropId by remember { mutableStateOf(AgronomicCalculator.cropPresets.first().id) }
    var areaM2 by remember { mutableFloatStateOf(1000f) }

    val soil = SoilCatalog.findByKey(soilKey)
    val crop = AgronomicCalculator.cropPresets.firstOrNull { it.id == selectedCropId }
        ?: AgronomicCalculator.cropPresets.first()

    var currentPh by remember(soilKey) { mutableFloatStateOf(soil.phMidpoint) }
    var targetPh by remember { mutableFloatStateOf(6.5f) }
    var moisturePct by remember { mutableFloatStateOf(latestIot.moisturePercent) }
    var tempC by remember { mutableFloatStateOf(latestIot.temperatureCelsius) }
    var rowSpacingCm by remember(selectedCropId) { mutableIntStateOf(crop.defaultRowSpacingCm) }
    var plantSpacingCm by remember(selectedCropId) { mutableIntStateOf(crop.defaultPlantSpacingCm) }

    LaunchedEffect(preselectedSoilKey) { soilKey = preselectedSoilKey }

    val tabs = remember(strings) {
        listOf(
            strings.calcTabFertilizer,
            strings.calcTabPh,
            strings.calcTabIrrigation,
            strings.calcTabSpacing
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(key = "calc_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 14.dp)
            ) {
                Text(
                    text = strings.calcTitle,
                    style = MaterialTheme.typography.displayLarge,
                    color = ios.label
                )
                Spacer(Modifier.height(14.dp))
                IosSegmentedControl(
                    options = tabs,
                    selectedIndex = selectedTab,
                    onSelected = { selectedTab = it }
                )
            }
        }

        if (selectedTab != 3) {
            item(key = "soil_picker") {
                Column {
                    Text(
                        text = strings.selectSoilLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = ios.tertiaryLabel,
                        modifier = Modifier.padding(start = 30.dp, bottom = 8.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SoilCatalog.allSoils, key = { it.key }) { itemSoil ->
                            IosPillTag(
                                text = itemSoil.name.get(lang).removePrefix("Tanah "),
                                selected = itemSoil.key == soil.key,
                                onClick = { soilKey = itemSoil.key }
                            )
                        }
                    }
                }
            }
        }

        if (selectedTab != 1) {
            item(key = "crop_picker") {
                Column {
                    Text(
                        text = strings.selectCropLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = ios.tertiaryLabel,
                        modifier = Modifier.padding(start = 30.dp, bottom = 8.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AgronomicCalculator.cropPresets, key = { it.id }) { preset ->
                            IosPillTag(
                                text = preset.name.get(lang),
                                selected = preset.id == crop.id,
                                onClick = { selectedCropId = preset.id }
                            )
                        }
                    }
                }
            }
        }

        // Land Area Input Card (iOS Slider)
        item(key = "area_input") {
            IosGroupedSection(header = strings.landAreaLabel) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${areaM2.roundToInt()} m²",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = ios.label
                        )
                        Text(
                            text = "${"%.2f".format(areaM2 / 10_000f)} ha",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ios.accent
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    IosSlider(
                        value = areaM2,
                        valueRange = 50f..20_000f,
                        onValueChange = { areaM2 = (it / 50f).roundToInt() * 50f }
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100f to "100 m²", 1000f to "1000 m²", 5000f to "0.5 ha", 10000f to "1 ha").forEach { (v, lbl) ->
                            val active = areaM2.roundToInt() == v.roundToInt()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) ios.accentSoft else ios.fill.copy(alpha = 0.7f))
                                    .clickable { areaM2 = v }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) ios.accent else ios.secondaryLabel
                                )
                            }
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                val plan = AgronomicCalculator.calculateFertilizer(soil, crop, areaM2.toDouble())
                item(key = "res_npk") {
                    IosGroupedSection(
                        header = if (lang == AppLanguage.INDONESIAN) "Rekomendasi Dosis Pupuk" else "Fertilizer Dosage Plan",
                        footer = if (lang == AppLanguage.INDONESIAN)
                            "Jadwal N: ${plan.basalNPercent}% dasar • ${plan.topDress1NPercent}% susulan 1 (HST 21) • ${plan.topDress2NPercent}% susulan 2 (HST 42)."
                        else
                            "Nitrogen split: ${plan.basalNPercent}% basal • ${plan.topDress1NPercent}% top-dress 1 (DAP 21) • ${plan.topDress2NPercent}% top-dress 2 (DAP 42)."
                    ) {
                        TwoColumnMetricGrid(
                            topLeft = "Urea (46% N)" to "${"%.1f".format(plan.ureaKg)} kg",
                            topRight = "SP-36 (P)" to "${"%.1f".format(plan.sp36Kg)} kg",
                            bottomLeft = "KCl (60% K)" to "${"%.1f".format(plan.kclKg)} kg",
                            bottomRight = (if (lang == AppLanguage.INDONESIAN) "Kompos Organik" else "Organic Compost") to "${"%.0f".format(plan.compostKg)} kg"
                        )
                    }
                }
            }

            1 -> {
                item(key = "input_ph") {
                    IosGroupedSection(header = "pH Parameters") {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.currentPhLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text("pH ${"%.1f".format(currentPh)}", style = MaterialTheme.typography.titleMedium, color = ios.label)
                            }
                            IosSlider(value = currentPh, valueRange = 3.5f..8.8f, onValueChange = { currentPh = it })
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.targetPhLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text("pH ${"%.1f".format(targetPh)}", style = MaterialTheme.typography.titleMedium, color = ios.accent)
                            }
                            IosSlider(value = targetPh, valueRange = 5.0f..7.5f, onValueChange = { targetPh = it })
                        }
                    }
                }
                val phPlan = AgronomicCalculator.calculatePhAmendment(soil, currentPh, targetPh, areaM2.toDouble())
                item(key = "res_ph") {
                    IosGroupedSection(
                        header = phPlan.materialName.get(lang),
                        footer = phPlan.advice.get(lang)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            MetricCell(
                                label = if (lang == AppLanguage.INDONESIAN) "Total Kebutuhan" else "Total Required",
                                value = "${"%.1f".format(phPlan.totalKg)} kg",
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(modifier = Modifier.height(54.dp), thickness = 0.5.dp, color = ios.hairline)
                            MetricCell(
                                label = if (lang == AppLanguage.INDONESIAN) "Dosis / m²" else "Rate / m²",
                                value = "${"%.2f".format(phPlan.kgPerSquareMeter)} kg",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            2 -> {
                item(key = "input_irr") {
                    IosGroupedSection(header = if (lang == AppLanguage.INDONESIAN) "Kondisi Lahan" else "Field Conditions") {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ios.accentSoft)
                                    .clickable {
                                        moisturePct = latestIot.moisturePercent
                                        tempC = latestIot.temperatureCelsius
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(IosIcons.Sensor, contentDescription = null, tint = ios.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "${strings.useLatestIotBtn} (${"%.1f".format(latestIot.temperatureCelsius)}°C • ${latestIot.moisturePercent.toInt()}%)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = ios.accent
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.moistureInputLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text("${moisturePct.roundToInt()}%", style = MaterialTheme.typography.titleMedium, color = IosSystemBlue)
                            }
                            IosSlider(value = moisturePct, valueRange = 5f..95f, onValueChange = { moisturePct = it }, activeColor = IosSystemBlue)
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.temperatureInputLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text("${"%.1f".format(tempC)}°C", style = MaterialTheme.typography.titleMedium, color = IosSystemOrange)
                            }
                            IosSlider(value = tempC, valueRange = 10f..42f, onValueChange = { tempC = it }, activeColor = IosSystemOrange)
                        }
                    }
                }
                val irr = AgronomicCalculator.calculateIrrigation(soil, crop, moisturePct, tempC, areaM2.toDouble())
                item(key = "res_irr") {
                    IosGroupedSection(
                        header = if (lang == AppLanguage.INDONESIAN) "Kebutuhan Irigasi Presisi" else "Irrigation Schedule",
                        footer = irr.advice.get(lang)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.conditionLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                            ConditionStatusPill(status = irr.urgency)
                        }
                        IosHairline()
                        TwoColumnMetricGrid(
                            topLeft = (if (lang == AppLanguage.INDONESIAN) "Air / Hari" else "Daily Water") to "${"%.0f".format(irr.dailyLitersTotal)} L",
                            topRight = (if (lang == AppLanguage.INDONESIAN) "Interval" else "Interval") to "${irr.intervalDays} ${if (lang == AppLanguage.INDONESIAN) "hari" else "day(s)"}",
                            bottomLeft = "ETc / Day" to "${"%.1f".format(irr.dailyMm)} mm",
                            bottomRight = (if (lang == AppLanguage.INDONESIAN) "Per Siram" else "Per Event") to "${"%.0f".format(irr.litersPerEvent)} L"
                        )
                    }
                }
            }

            else -> {
                item(key = "input_spacing") {
                    IosGroupedSection(header = if (lang == AppLanguage.INDONESIAN) "Jarak Tanam" else "Planting Geometry") {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.rowSpacingLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text("$rowSpacingCm cm", style = MaterialTheme.typography.titleMedium, color = ios.label)
                            }
                            IosSlider(value = rowSpacingCm.toFloat(), valueRange = 15f..300f, onValueChange = { rowSpacingCm = it.roundToInt() })
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.plantSpacingLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                Text("$plantSpacingCm cm", style = MaterialTheme.typography.titleMedium, color = ios.label)
                            }
                            IosSlider(value = plantSpacingCm.toFloat(), valueRange = 15f..300f, onValueChange = { plantSpacingCm = it.roundToInt() })
                        }
                    }
                }
                val plantPlan = AgronomicCalculator.calculatePlanting(crop, areaM2.toDouble(), rowSpacingCm, plantSpacingCm)
                item(key = "res_spacing") {
                    IosGroupedSection(header = if (lang == AppLanguage.INDONESIAN) "Estimasi Populasi & Panen" else "Population & Yield") {
                        TwoColumnMetricGrid(
                            topLeft = (if (lang == AppLanguage.INDONESIAN) "Populasi" else "Plants") to "${plantPlan.totalPlants}",
                            topRight = (if (lang == AppLanguage.INDONESIAN) "Bibit (+10%)" else "Seedlings (+10%)") to "${plantPlan.seedlingsWithBuffer}",
                            bottomLeft = (if (lang == AppLanguage.INDONESIAN) "Kepadatan / Ha" else "Density / Ha") to "${plantPlan.plantsPerHectare}",
                            bottomRight = (if (lang == AppLanguage.INDONESIAN) "Est. Panen" else "Est. Yield") to "${"%.0f".format(plantPlan.estimatedYieldKg)} kg"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TwoColumnMetricGrid(
    topLeft: Pair<String, String>,
    topRight: Pair<String, String>,
    bottomLeft: Pair<String, String>,
    bottomRight: Pair<String, String>
) {
    val ios = LocalIosColors.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MetricCell(topLeft.first, topLeft.second, Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(54.dp), thickness = 0.5.dp, color = ios.hairline)
            MetricCell(topRight.first, topRight.second, Modifier.weight(1f))
        }
        IosHairline(startInset = 0.dp)
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MetricCell(bottomLeft.first, bottomLeft.second, Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(54.dp), thickness = 0.5.dp, color = ios.hairline)
            MetricCell(bottomRight.first, bottomRight.second, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = LocalIosColors.current.accent
) {
    val ios = LocalIosColors.current
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = ios.secondaryLabel)
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}
