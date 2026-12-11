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
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.github.user.soilitouraplication.domain.PhActionType
import com.github.user.soilitouraplication.ui.components.ConditionStatusBadge
import com.github.user.soilitouraplication.ui.components.SoilItCard
import com.github.user.soilitouraplication.ui.theme.MoistureTertiary
import com.github.user.soilitouraplication.ui.theme.StatusGood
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

    LaunchedEffect(preselectedSoilKey) {
        soilKey = preselectedSoilKey
    }

    val tabs = listOf(
        strings.calcTabFertilizer,
        strings.calcTabPh,
        strings.calcTabIrrigation,
        strings.calcTabSpacing
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text(
                text = strings.calcTitle,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = if (lang == AppLanguage.INDONESIAN)
                    "Perhitungan presisi berdasarkan profil hara & penyangga tanah Anda"
                else
                    "Precision agronomy tuned to your soil's native NPK & buffer capacity",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Soil selector (used by NPK, pH, Irrigation)
            if (selectedTab != 3) {
                item {
                    Column {
                        Text(strings.selectSoilLabel, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SoilCatalog.allSoils, key = { it.key }) { itemSoil ->
                                FilterChip(
                                    selected = itemSoil.key == soil.key,
                                    onClick = { soilKey = itemSoil.key },
                                    label = { Text(itemSoil.name.get(lang).removePrefix("Tanah ")) }
                                )
                            }
                        }
                    }
                }
            }

            // Crop selector (used by NPK, Irrigation, Spacing)
            if (selectedTab != 1) {
                item {
                    Column {
                        Text(strings.selectCropLabel, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AgronomicCalculator.cropPresets, key = { it.id }) { preset ->
                                FilterChip(
                                    selected = preset.id == crop.id,
                                    onClick = { selectedCropId = preset.id },
                                    label = { Text(preset.name.get(lang)) }
                                )
                            }
                        }
                    }
                }
            }

            // Land Area Control (all tabs)
            item {
                SoilItCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.landAreaLabel, style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "${areaM2.roundToInt()} m² (${"%.2f".format(areaM2 / 10_000f)} ha)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = areaM2,
                            onValueChange = { areaM2 = (it / 50f).roundToInt() * 50f },
                            valueRange = 50f..20_000f
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(100f to "100m²", 1000f to "1000m²", 5000f to "0.5 ha", 10000f to "1 ha").forEach { (v, lbl) ->
                                FilterChip(
                                    selected = areaM2.roundToInt() == v.roundToInt(),
                                    onClick = { areaM2 = v },
                                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // NPK Fertilizer Result
                    val plan = AgronomicCalculator.calculateFertilizer(soil, crop, areaM2.toDouble())
                    item {
                        SoilItCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.INDONESIAN)
                                        "Rekomendasi Dosis Pupuk (${crop.name.id} • ${soil.name.id})"
                                    else
                                        "Fertilizer Dosage Plan (${crop.name.en} • ${soil.name.en})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CalcMetricBox("Urea (46% N)", "${"%.1f".format(plan.ureaKg)} kg", Modifier.weight(1f))
                                    CalcMetricBox("SP-36 (P)", "${"%.1f".format(plan.sp36Kg)} kg", Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CalcMetricBox("KCl (60% K)", "${"%.1f".format(plan.kclKg)} kg", Modifier.weight(1f))
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Kompos Organik" else "Organic Compost",
                                        "${"%.0f".format(plan.compostKg)} kg",
                                        Modifier.weight(1f)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.INDONESIAN)
                                            "Jadwal Pemupukan N: ${plan.basalNPercent}% dasar saat tanam • ${plan.topDress1NPercent}% susulan 1 (HST 21) • ${plan.topDress2NPercent}% susulan 2 (HST 42). Seluruh SP-36 & kompos diberikan saat olah tanah."
                                        else
                                            "Nitrogen Split Schedule: ${plan.basalNPercent}% basal at planting • ${plan.topDress1NPercent}% top-dress 1 (DAP 21) • ${plan.topDress2NPercent}% top-dress 2 (DAP 42). Incorporate all SP-36 & compost at bed prep.",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // pH Lime / Sulfur Calculator
                    item {
                        SoilItCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(strings.currentPhLabel, style = MaterialTheme.typography.labelLarge)
                                    Text("pH ${"%.1f".format(currentPh)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                }
                                Slider(value = currentPh, onValueChange = { currentPh = it }, valueRange = 3.5f..8.8f)

                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(strings.targetPhLabel, style = MaterialTheme.typography.labelLarge)
                                    Text("pH ${"%.1f".format(targetPh)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                }
                                Slider(value = targetPh, onValueChange = { targetPh = it }, valueRange = 5.0f..7.5f)
                            }
                        }
                    }
                    val phPlan = AgronomicCalculator.calculatePhAmendment(soil, currentPh, targetPh, areaM2.toDouble())
                    item {
                        SoilItCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = when (phPlan.actionType) {
                                PhActionType.OPTIMAL_NO_CHANGE -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                PhActionType.RAISE_WITH_DOLOMITE -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                PhActionType.LOWER_WITH_SULFUR -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = phPlan.materialName.get(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Total Kebutuhan" else "Total Required",
                                        "${"%.1f".format(phPlan.totalKg)} kg",
                                        Modifier.weight(1f)
                                    )
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Dosis per m²" else "Rate per m²",
                                        "${"%.2f".format(phPlan.kgPerSquareMeter)} kg/m²",
                                        Modifier.weight(1f)
                                    )
                                }
                                Text(phPlan.advice.get(lang), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                2 -> {
                    // Irrigation & Water Need Calculator
                    item {
                        SoilItCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        moisturePct = latestIot.moisturePercent
                                        tempC = latestIot.temperatureCelsius
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Sensors, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("${strings.useLatestIotBtn} (${"%.1f".format(latestIot.temperatureCelsius)}°C • ${latestIot.moisturePercent.toInt()}%)")
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(strings.moistureInputLabel, style = MaterialTheme.typography.labelLarge)
                                    Text("${moisturePct.roundToInt()}%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MoistureTertiary)
                                }
                                Slider(value = moisturePct, onValueChange = { moisturePct = it }, valueRange = 5f..95f)

                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(strings.temperatureInputLabel, style = MaterialTheme.typography.labelLarge)
                                    Text("${"%.1f".format(tempC)}°C", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFFD96B27))
                                }
                                Slider(value = tempC, onValueChange = { tempC = it }, valueRange = 10f..42f)
                            }
                        }
                    }
                    val irr = AgronomicCalculator.calculateIrrigation(soil, crop, moisturePct, tempC, areaM2.toDouble())
                    item {
                        SoilItCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (lang == AppLanguage.INDONESIAN) "Kebutuhan Irigasi Presisi" else "Precision Irrigation Plan",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    ConditionStatusBadge(status = irr.urgency)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Air / Hari" else "Daily Water",
                                        "${"%.0f".format(irr.dailyLitersTotal)} L",
                                        Modifier.weight(1f)
                                    )
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Interval Siram" else "Interval",
                                        "${irr.intervalDays} ${if (lang == AppLanguage.INDONESIAN) "hari" else "day(s)"}",
                                        Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CalcMetricBox(
                                        "ETc / Day",
                                        "${"%.1f".format(irr.dailyMm)} mm",
                                        Modifier.weight(1f)
                                    )
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Volume / Siram" else "Per Event",
                                        "${"%.0f".format(irr.litersPerEvent)} L",
                                        Modifier.weight(1f)
                                    )
                                }
                                Text(irr.advice.get(lang), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                else -> {
                    // Spacing & Yield Estimator
                    item {
                        SoilItCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(strings.rowSpacingLabel, style = MaterialTheme.typography.labelLarge)
                                    Text("$rowSpacingCm cm", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                }
                                Slider(
                                    value = rowSpacingCm.toFloat(),
                                    onValueChange = { rowSpacingCm = it.roundToInt() },
                                    valueRange = 15f..300f
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(strings.plantSpacingLabel, style = MaterialTheme.typography.labelLarge)
                                    Text("$plantSpacingCm cm", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                }
                                Slider(
                                    value = plantSpacingCm.toFloat(),
                                    onValueChange = { plantSpacingCm = it.roundToInt() },
                                    valueRange = 15f..300f
                                )
                            }
                        }
                    }
                    val plantPlan = AgronomicCalculator.calculatePlanting(crop, areaM2.toDouble(), rowSpacingCm, plantSpacingCm)
                    item {
                        SoilItCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.INDONESIAN) "Estimasi Populasi & Panen" else "Population & Yield Estimate",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Populasi Tanaman" else "Total Plants",
                                        "${plantPlan.totalPlants}",
                                        Modifier.weight(1f)
                                    )
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Bibit (+10% Sulam)" else "Seedlings (+10%)",
                                        "${plantPlan.seedlingsWithBuffer}",
                                        Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Kepadatan / Ha" else "Density / Ha",
                                        "${plantPlan.plantsPerHectare}",
                                        Modifier.weight(1f)
                                    )
                                    CalcMetricBox(
                                        if (lang == AppLanguage.INDONESIAN) "Potensi Panen" else "Est. Yield",
                                        "${"%.0f".format(plantPlan.estimatedYieldKg)} kg",
                                        Modifier.weight(1f),
                                        accent = StatusGood
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
        }
    }
}
