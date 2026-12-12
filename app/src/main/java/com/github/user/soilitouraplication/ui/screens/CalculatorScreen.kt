package com.github.user.soilitouraplication.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.github.user.soilitouraplication.domain.PhActionType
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
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val QuickAreaPresets: List<Pair<Float, String>> = listOf(
    100f to "100 m²",
    1000f to "1000 m²",
    5000f to "0.5 ha",
    10_000f to "1 ha"
)

private val CopyActionIcon: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "CalcCopy",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(9f, 9f)
            horizontalLineTo(18.5f)
            curveTo(19.3f, 9f, 20f, 9.7f, 20f, 10.5f)
            verticalLineTo(18.5f)
            curveTo(20f, 19.3f, 19.3f, 20f, 18.5f, 20f)
            horizontalLineTo(10.5f)
            curveTo(9.7f, 20f, 9f, 19.3f, 9f, 18.5f)
            verticalLineTo(9f)
            close()
            moveTo(6f, 15f)
            horizontalLineTo(5.5f)
            curveTo(4.7f, 15f, 4f, 14.3f, 4f, 13.5f)
            verticalLineTo(5.5f)
            curveTo(4f, 4.7f, 4.7f, 4f, 5.5f, 4f)
            horizontalLineTo(13.5f)
            curveTo(14.3f, 4f, 15f, 4.7f, 15f, 5.5f)
            verticalLineTo(6f)
        }
    }.build()
}

private val ShareActionIcon: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "CalcShare",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(12f, 3.5f)
            verticalLineTo(14.5f)
            moveTo(8f, 7.5f)
            lineTo(12f, 3.5f)
            lineTo(16f, 7.5f)
            moveTo(5.5f, 11.5f)
            verticalLineTo(18.5f)
            curveTo(5.5f, 19.3f, 6.2f, 20f, 7f, 20f)
            horizontalLineTo(17f)
            curveTo(17.8f, 20f, 18.5f, 19.3f, 18.5f, 18.5f)
            verticalLineTo(11.5f)
        }
    }.build()
}

@Composable
fun CalculatorScreen(
    preselectedSoilKey: String,
    latestIot: IotReading
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val haptics = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var soilKey by remember { mutableStateOf(preselectedSoilKey) }
    var selectedCropId by remember { mutableStateOf(AgronomicCalculator.cropPresets.first().id) }
    var areaM2 by remember { mutableFloatStateOf(1000f) }

    val soil = remember(soilKey) { SoilCatalog.findByKey(soilKey) }
    val crop = remember(selectedCropId) { AgronomicCalculator.findCropById(selectedCropId) }

    // Keep stable MutableState holders so IosSlider pointerInput closures stay bound across soil/crop switches
    var currentPh by remember { mutableFloatStateOf(soil.phMidpoint) }
    var targetPh by remember { mutableFloatStateOf(6.5f) }
    var moisturePct by remember { mutableFloatStateOf(latestIot.moisturePercent) }
    var tempC by remember { mutableFloatStateOf(latestIot.temperatureCelsius) }
    var rowSpacingCm by remember { mutableIntStateOf(crop.defaultRowSpacingCm) }
    var plantSpacingCm by remember { mutableIntStateOf(crop.defaultPlantSpacingCm) }

    LaunchedEffect(preselectedSoilKey) { soilKey = preselectedSoilKey }
    LaunchedEffect(soilKey) {
        currentPh = SoilCatalog.findByKey(soilKey).phMidpoint
    }
    LaunchedEffect(selectedCropId) {
        val nextCrop = AgronomicCalculator.findCropById(selectedCropId)
        rowSpacingCm = nextCrop.defaultRowSpacingCm
        plantSpacingCm = nextCrop.defaultPlantSpacingCm
    }

    val tabs = remember(strings) {
        listOf(
            strings.calcTabFertilizer,
            strings.calcTabPh,
            strings.calcTabIrrigation,
            strings.calcTabSpacing
        )
    }

    val areaInt = areaM2.roundToInt()
    val areaHaText = formatDecimals2(areaM2 / 10_000.0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(key = "calc_header", contentType = "header") {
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
                    onSelected = { idx ->
                        if (idx != selectedTab) {
                            selectedTab = idx
                        }
                    }
                )
            }
        }

        if (selectedTab != 3) {
            item(key = "soil_picker", contentType = "picker_row") {
                Column {
                    Text(
                        text = strings.selectSoilLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp
                        ),
                        color = ios.tertiaryLabel,
                        modifier = Modifier.padding(start = 30.dp, bottom = 8.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = SoilCatalog.allSoils,
                            key = { it.key },
                            contentType = { "soil_pill" }
                        ) { itemSoil ->
                            IosPillTag(
                                text = itemSoil.name.get(lang).removePrefix("Tanah "),
                                selected = itemSoil.key == soil.key,
                                onClick = {
                                    if (soilKey != itemSoil.key) {
                                        soilKey = itemSoil.key
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (selectedTab != 1) {
            item(key = "crop_picker", contentType = "picker_row") {
                Column {
                    Text(
                        text = strings.selectCropLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp
                        ),
                        color = ios.tertiaryLabel,
                        modifier = Modifier.padding(start = 30.dp, bottom = 8.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = AgronomicCalculator.cropPresets,
                            key = { it.id },
                            contentType = { "crop_pill" }
                        ) { preset ->
                            IosPillTag(
                                text = preset.name.get(lang),
                                selected = preset.id == crop.id,
                                onClick = {
                                    if (selectedCropId != preset.id) {
                                        selectedCropId = preset.id
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Land Area Input Card (iOS Slider + Haptic Quick Presets)
        item(key = "area_input", contentType = "area_input") {
            IosGroupedSection(header = strings.landAreaLabel) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$areaInt m²",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = ios.label
                        )
                        Text(
                            text = "$areaHaText ha",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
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
                        QuickAreaPresets.forEach { (presetArea, lbl) ->
                            val active = areaInt == presetArea.roundToInt()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) ios.accentSoft else ios.fill.copy(alpha = 0.7f))
                                    .border(
                                        width = 0.5.dp,
                                        color = if (active) ios.accent.copy(alpha = 0.28f) else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        areaM2 = presetArea
                                    }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (active) ios.accent else ios.secondaryLabel,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Smooth directional AnimatedContent across all 4 precision calculators
        item(key = "tab_panel", contentType = "tab_panel") {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val forward = targetState > initialState
                    val slideIn = slideInHorizontally(
                        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
                    ) { width -> if (forward) width / 8 else -width / 8 }
                    val slideOut = slideOutHorizontally(
                        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
                    ) { width -> if (forward) -width / 10 else width / 10 }
                    (fadeIn(tween(180)) + slideIn)
                        .togetherWith(fadeOut(tween(130)) + slideOut)
                        .using(SizeTransform(clip = false))
                },
                label = "calcTabContent"
            ) { tab ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    when (tab) {
                        0 -> {
                            val fertilizer = remember(soil, crop, areaM2) {
                                AgronomicCalculator.calculateFertilizer(soil, crop, areaM2.toDouble())
                            }
                            val ureaText = "${formatDecimals1(fertilizer.ureaKg)} kg"
                            val sp36Text = "${formatDecimals1(fertilizer.sp36Kg)} kg"
                            val kclText = "${formatDecimals1(fertilizer.kclKg)} kg"
                            val compostText = "${formatDecimals0(fertilizer.compostKg)} kg"
                            val header = if (lang == AppLanguage.INDONESIAN) "Dosis Pupuk NPK" else "NPK Fertilizer Plan"
                            val footer = if (lang == AppLanguage.INDONESIAN) {
                                "Jadwal N: ${fertilizer.basalNPercent}% dasar • ${fertilizer.topDress1NPercent}% susulan 1 (HST 21) • ${fertilizer.topDress2NPercent}% susulan 2 (HST 42)."
                            } else {
                                "Nitrogen split: ${fertilizer.basalNPercent}% basal • ${fertilizer.topDress1NPercent}% top-dress 1 (DAP 21) • ${fertilizer.topDress2NPercent}% top-dress 2 (DAP 42)."
                            }
                            val buildShareText = {
                                buildFertilizerShareText(
                                    lang = lang,
                                    soilName = soil.name.get(lang),
                                    cropName = crop.name.get(lang),
                                    areaInt = areaInt,
                                    areaHaText = areaHaText,
                                    ureaText = ureaText,
                                    sp36Text = sp36Text,
                                    kclText = kclText,
                                    compostText = compostText,
                                    footer = footer
                                )
                            }

                            ResultPlanSection(
                                header = header,
                                footer = footer,
                                lang = lang,
                                onCopy = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    clipboard.setText(AnnotatedString(buildShareText()))
                                },
                                onShare = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sharePlanToApps(context, header, buildShareText())
                                }
                            ) {
                                TwoColumnMetricGrid(
                                    topLeftLabel = "Urea (46% N)",
                                    topLeftValue = ureaText,
                                    topRightLabel = "SP-36 (P)",
                                    topRightValue = sp36Text,
                                    bottomLeftLabel = "KCl (60% K)",
                                    bottomLeftValue = kclText,
                                    bottomRightLabel = if (lang == AppLanguage.INDONESIAN) "Kompos Organik" else "Organic Compost",
                                    bottomRightValue = compostText
                                )
                            }
                        }

                        1 -> {
                            val phResult = remember(soil, currentPh, targetPh, areaM2) {
                                AgronomicCalculator.calculatePhAmendment(soil, currentPh, targetPh, areaM2.toDouble())
                            }
                            val currentPhText = "pH ${formatDecimals1(currentPh.toDouble())}"
                            val targetPhText = "pH ${formatDecimals1(targetPh.toDouble())}"
                            val totalKgText = "${formatDecimals1(phResult.totalKg)} kg"
                            val rateText = "${formatDecimals2(phResult.kgPerSquareMeter)} kg"
                            val deltaSign = if (phResult.deltaPh > 0f) "+" else ""
                            val deltaText = "${deltaSign}${formatDecimals1(phResult.deltaPh.toDouble())} pH"
                            val header = phResult.materialName.get(lang)
                            val footer = phResult.advice.get(lang)
                            val deltaColor = when (phResult.actionType) {
                                PhActionType.OPTIMAL_NO_CHANGE -> ios.accent
                                PhActionType.RAISE_WITH_DOLOMITE -> IosSystemBlue
                                PhActionType.LOWER_WITH_SULFUR -> IosSystemOrange
                            }
                            val buildShareText = {
                                buildPhShareText(
                                    lang = lang,
                                    soilName = soil.name.get(lang),
                                    areaInt = areaInt,
                                    areaHaText = areaHaText,
                                    currentPhText = currentPhText,
                                    targetPhText = targetPhText,
                                    deltaText = deltaText,
                                    materialName = header,
                                    totalKgText = totalKgText,
                                    rateText = rateText,
                                    advice = footer
                                )
                            }

                            IosGroupedSection(
                                header = if (lang == AppLanguage.INDONESIAN) "Parameter pH Tanah" else "pH Parameters"
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strings.currentPhLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                        Text(
                                            text = currentPhText,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            color = ios.label
                                        )
                                    }
                                    IosSlider(value = currentPh, valueRange = 3.5f..8.8f, onValueChange = { currentPh = it })
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strings.targetPhLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                        Text(
                                            text = targetPhText,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            color = ios.accent
                                        )
                                    }
                                    IosSlider(value = targetPh, valueRange = 5.0f..7.5f, onValueChange = { targetPh = it })
                                }
                            }

                            ResultPlanSection(
                                header = header,
                                footer = footer,
                                lang = lang,
                                onCopy = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    clipboard.setText(AnnotatedString(buildShareText()))
                                },
                                onShare = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sharePlanToApps(context, header, buildShareText())
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.INDONESIAN) "Penyesuaian pH" else "pH Adjustment",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ios.secondaryLabel
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(deltaColor.copy(alpha = 0.13f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = deltaText,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = deltaColor
                                        )
                                    }
                                }
                                IosHairline(startInset = 0.dp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MetricCell(
                                        label = if (lang == AppLanguage.INDONESIAN) "Total Kebutuhan" else "Total Required",
                                        value = totalKgText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    VerticalDivider(modifier = Modifier.height(54.dp), thickness = 0.5.dp, color = ios.hairline)
                                    MetricCell(
                                        label = if (lang == AppLanguage.INDONESIAN) "Dosis / m²" else "Rate / m²",
                                        value = rateText,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        2 -> {
                            val irrigation = remember(soil, crop, moisturePct, tempC, areaM2) {
                                AgronomicCalculator.calculateIrrigation(soil, crop, moisturePct, tempC, areaM2.toDouble())
                            }
                            val dailyWaterText = "${formatDecimals0(irrigation.dailyLitersTotal)} L"
                            val intervalText = "${irrigation.intervalDays} ${if (lang == AppLanguage.INDONESIAN) "hari" else "day(s)"}"
                            val etcText = "${formatDecimals1(irrigation.dailyMm)} mm"
                            val perEventText = "${formatDecimals0(irrigation.litersPerEvent)} L"
                            val header = if (lang == AppLanguage.INDONESIAN) "Irigasi Presisi" else "Irrigation Schedule"
                            val footer = irrigation.advice.get(lang)
                            val moistRounded = moisturePct.roundToInt()
                            val tempText = "${formatDecimals1(tempC.toDouble())}°C"
                            val buildShareText = {
                                buildIrrigationShareText(
                                    lang = lang,
                                    soilName = soil.name.get(lang),
                                    cropName = crop.name.get(lang),
                                    areaInt = areaInt,
                                    areaHaText = areaHaText,
                                    moistRounded = moistRounded,
                                    tempText = tempText,
                                    dailyWaterText = dailyWaterText,
                                    intervalText = intervalText,
                                    etcText = etcText,
                                    perEventText = perEventText,
                                    advice = footer
                                )
                            }

                            IosGroupedSection(header = if (lang == AppLanguage.INDONESIAN) "Kondisi Lahan" else "Field Conditions") {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ios.accentSoft)
                                            .border(0.5.dp, ios.accent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                                            text = "${strings.useLatestIotBtn} (${formatDecimals1(latestIot.temperatureCelsius.toDouble())}°C • ${latestIot.moisturePercent.roundToInt()}%)",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = ios.accent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strings.moistureInputLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                        Text(
                                            text = "$moistRounded%",
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            color = IosSystemBlue
                                        )
                                    }
                                    IosSlider(value = moisturePct, valueRange = 5f..95f, onValueChange = { moisturePct = it }, activeColor = IosSystemBlue)
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strings.temperatureInputLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                        Text(
                                            text = tempText,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            color = IosSystemOrange
                                        )
                                    }
                                    IosSlider(value = tempC, valueRange = 10f..42f, onValueChange = { tempC = it }, activeColor = IosSystemOrange)
                                }
                            }

                            ResultPlanSection(
                                header = header,
                                footer = footer,
                                lang = lang,
                                onCopy = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    clipboard.setText(AnnotatedString(buildShareText()))
                                },
                                onShare = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sharePlanToApps(context, header, buildShareText())
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(strings.conditionLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                    ConditionStatusPill(status = irrigation.urgency)
                                }
                                IosHairline(startInset = 0.dp)
                                TwoColumnMetricGrid(
                                    topLeftLabel = if (lang == AppLanguage.INDONESIAN) "Air / Hari" else "Daily Water",
                                    topLeftValue = dailyWaterText,
                                    topRightLabel = "Interval",
                                    topRightValue = intervalText,
                                    bottomLeftLabel = "ETc / Day",
                                    bottomLeftValue = etcText,
                                    bottomRightLabel = if (lang == AppLanguage.INDONESIAN) "Per Siram" else "Per Event",
                                    bottomRightValue = perEventText
                                )
                            }
                        }

                        else -> {
                            val spacing = remember(crop, areaM2, rowSpacingCm, plantSpacingCm) {
                                AgronomicCalculator.calculatePlanting(crop, areaM2.toDouble(), rowSpacingCm, plantSpacingCm)
                            }
                            val plantsText = spacing.totalPlants.toString()
                            val seedlingsText = spacing.seedlingsWithBuffer.toString()
                            val densityText = spacing.plantsPerHectare.toString()
                            val yieldText = "${formatDecimals0(spacing.estimatedYieldKg)} kg"
                            val header = if (lang == AppLanguage.INDONESIAN) "Populasi & Panen" else "Population & Yield"
                            val buildShareText = {
                                buildSpacingShareText(
                                    lang = lang,
                                    cropName = crop.name.get(lang),
                                    areaInt = areaInt,
                                    areaHaText = areaHaText,
                                    rowSpacingCm = rowSpacingCm,
                                    plantSpacingCm = plantSpacingCm,
                                    plantsText = plantsText,
                                    seedlingsText = seedlingsText,
                                    densityText = densityText,
                                    yieldText = yieldText
                                )
                            }

                            IosGroupedSection(header = if (lang == AppLanguage.INDONESIAN) "Jarak Tanam" else "Planting Geometry") {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strings.rowSpacingLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                        Text(
                                            text = "$rowSpacingCm cm",
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            color = ios.label
                                        )
                                    }
                                    IosSlider(value = rowSpacingCm.toFloat(), valueRange = 15f..300f, onValueChange = { rowSpacingCm = it.roundToInt() })
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strings.plantSpacingLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                                        Text(
                                            text = "$plantSpacingCm cm",
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            color = ios.label
                                        )
                                    }
                                    IosSlider(value = plantSpacingCm.toFloat(), valueRange = 15f..300f, onValueChange = { plantSpacingCm = it.roundToInt() })
                                }
                            }

                            ResultPlanSection(
                                header = header,
                                footer = null,
                                lang = lang,
                                onCopy = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    clipboard.setText(AnnotatedString(buildShareText()))
                                },
                                onShare = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sharePlanToApps(context, header, buildShareText())
                                }
                            ) {
                                TwoColumnMetricGrid(
                                    topLeftLabel = if (lang == AppLanguage.INDONESIAN) "Populasi" else "Plants",
                                    topLeftValue = plantsText,
                                    topRightLabel = if (lang == AppLanguage.INDONESIAN) "Bibit (+10%)" else "Seedlings (+10%)",
                                    topRightValue = seedlingsText,
                                    bottomLeftLabel = if (lang == AppLanguage.INDONESIAN) "Kepadatan / Ha" else "Density / Ha",
                                    bottomLeftValue = densityText,
                                    bottomRightLabel = if (lang == AppLanguage.INDONESIAN) "Est. Panen" else "Est. Yield",
                                    bottomRightValue = yieldText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Apple iOS Inset Grouped Section with integrated Copy & 1-Tap Share pill actions
 * neatly aligned inside the section header row.
 */
@Composable
private fun ResultPlanSection(
    header: String,
    footer: String?,
    lang: AppLanguage,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val ios = LocalIosColors.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1_800L)
            copied = false
        }
    }

    val copyBg by animateColorAsState(
        targetValue = if (copied) ios.accentSoft else ios.card,
        animationSpec = tween(160),
        label = "copyPillBg"
    )
    val copyFg by animateColorAsState(
        targetValue = if (copied) ios.accent else ios.secondaryLabel,
        animationSpec = tween(160),
        label = "copyPillFg"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = header.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                ),
                color = ios.tertiaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(copyBg)
                        .border(
                            width = 0.5.dp,
                            color = if (copied) ios.accent.copy(alpha = 0.3f) else ios.hairline.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(50)
                        )
                        .clickable {
                            onCopy()
                            copied = true
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (copied) IosIcons.Check else CopyActionIcon,
                        contentDescription = null,
                        tint = copyFg,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = when {
                            copied && lang == AppLanguage.INDONESIAN -> "Tersalin"
                            copied -> "Copied"
                            lang == AppLanguage.INDONESIAN -> "Salin"
                            else -> "Copy"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = copyFg,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ios.accentSoft)
                        .border(
                            width = 0.5.dp,
                            color = ios.accent.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(50)
                        )
                        .clickable(onClick = onShare)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ShareActionIcon,
                        contentDescription = null,
                        tint = ios.accent,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (lang == AppLanguage.INDONESIAN) "Bagikan" else "Share",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ios.accent,
                        maxLines = 1
                    )
                }
            }
        }

        val cardBorder = remember(ios.hairline, ios.isDark) {
            BorderStroke(0.5.dp, ios.hairline.copy(alpha = if (ios.isDark) 0.55f else 0.7f))
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = ios.card,
            border = cardBorder
        ) {
            Column(content = content)
        }

        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = ios.tertiaryLabel,
                modifier = Modifier.padding(start = 14.dp, top = 7.dp)
            )
        }
    }
}

@Composable
private fun TwoColumnMetricGrid(
    topLeftLabel: String,
    topLeftValue: String,
    topRightLabel: String,
    topRightValue: String,
    bottomLeftLabel: String,
    bottomLeftValue: String,
    bottomRightLabel: String,
    bottomRightValue: String
) {
    val ios = LocalIosColors.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MetricCell(topLeftLabel, topLeftValue, Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(54.dp), thickness = 0.5.dp, color = ios.hairline)
            MetricCell(topRightLabel, topRightValue, Modifier.weight(1f))
        }
        IosHairline(startInset = 0.dp)
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MetricCell(bottomLeftLabel, bottomLeftValue, Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(54.dp), thickness = 0.5.dp, color = ios.hairline)
            MetricCell(bottomRightLabel, bottomRightValue, Modifier.weight(1f))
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
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ios.secondaryLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun buildFertilizerShareText(
    lang: AppLanguage,
    soilName: String,
    cropName: String,
    areaInt: Int,
    areaHaText: String,
    ureaText: String,
    sp36Text: String,
    kclText: String,
    compostText: String,
    footer: String
): String = if (lang == AppLanguage.INDONESIAN) {
    """
    Rencana Pupuk NPK — SoilIt
    • Tanah: $soilName
    • Tanaman: $cropName
    • Luas Lahan: $areaInt m² ($areaHaText ha)

    Dosis Rekomendasi:
    • Urea (46% N): $ureaText
    • SP-36 (P): $sp36Text
    • KCl (60% K): $kclText
    • Kompos Organik: $compostText

    $footer
    """.trimIndent()
} else {
    """
    NPK Fertilizer Plan — SoilIt
    • Soil: $soilName
    • Crop: $cropName
    • Area: $areaInt m² ($areaHaText ha)

    Recommended Dosage:
    • Urea (46% N): $ureaText
    • SP-36 (P): $sp36Text
    • KCl (60% K): $kclText
    • Organic Compost: $compostText

    $footer
    """.trimIndent()
}

private fun buildPhShareText(
    lang: AppLanguage,
    soilName: String,
    areaInt: Int,
    areaHaText: String,
    currentPhText: String,
    targetPhText: String,
    deltaText: String,
    materialName: String,
    totalKgText: String,
    rateText: String,
    advice: String
): String = if (lang == AppLanguage.INDONESIAN) {
    """
    Rencana Koreksi pH Tanah — SoilIt
    • Tanah: $soilName
    • Luas Lahan: $areaInt m² ($areaHaText ha)
    • pH Saat Ini → Target: $currentPhText → $targetPhText ($deltaText)

    Rekomendasi Amelioran:
    • Bahan: $materialName
    • Total Kebutuhan: $totalKgText
    • Dosis per m²: $rateText

    Catatan: $advice
    """.trimIndent()
} else {
    """
    Soil pH Amendment Plan — SoilIt
    • Soil: $soilName
    • Area: $areaInt m² ($areaHaText ha)
    • Current → Target: $currentPhText → $targetPhText ($deltaText)

    Recommendation:
    • Material: $materialName
    • Total Required: $totalKgText
    • Rate / m²: $rateText

    Note: $advice
    """.trimIndent()
}

private fun buildIrrigationShareText(
    lang: AppLanguage,
    soilName: String,
    cropName: String,
    areaInt: Int,
    areaHaText: String,
    moistRounded: Int,
    tempText: String,
    dailyWaterText: String,
    intervalText: String,
    etcText: String,
    perEventText: String,
    advice: String
): String = if (lang == AppLanguage.INDONESIAN) {
    """
    Jadwal Irigasi Presisi — SoilIt
    • Tanah: $soilName
    • Tanaman: $cropName
    • Luas Lahan: $areaInt m² ($areaHaText ha)
    • Kondisi: Kelembaban $moistRounded% • Suhu $tempText

    Kebutuhan Air:
    • Air / Hari: $dailyWaterText
    • Interval Siram: $intervalText
    • ETc / Hari: $etcText
    • Volume Per Siram: $perEventText

    Saran: $advice
    """.trimIndent()
} else {
    """
    Precision Irrigation Schedule — SoilIt
    • Soil: $soilName
    • Crop: $cropName
    • Area: $areaInt m² ($areaHaText ha)
    • Conditions: Moisture $moistRounded% • Temp $tempText

    Water Requirements:
    • Daily Water: $dailyWaterText
    • Interval: $intervalText
    • ETc / Day: $etcText
    • Per Watering Event: $perEventText

    Advice: $advice
    """.trimIndent()
}

private fun buildSpacingShareText(
    lang: AppLanguage,
    cropName: String,
    areaInt: Int,
    areaHaText: String,
    rowSpacingCm: Int,
    plantSpacingCm: Int,
    plantsText: String,
    seedlingsText: String,
    densityText: String,
    yieldText: String
): String = if (lang == AppLanguage.INDONESIAN) {
    """
    Rencana Jarak Tanam — SoilIt
    • Tanaman: $cropName
    • Luas Lahan: $areaInt m² ($areaHaText ha)
    • Jarak Tanam: $rowSpacingCm cm × $plantSpacingCm cm

    Estimasi Populasi:
    • Total Populasi: $plantsText tanaman
    • Kebutuhan Bibit (+10%): $seedlingsText bibit
    • Kepadatan / Ha: $densityText tanaman/ha
    • Estimasi Panen: $yieldText
    """.trimIndent()
} else {
    """
    Planting Spacing Plan — SoilIt
    • Crop: $cropName
    • Area: $areaInt m² ($areaHaText ha)
    • Spacing: $rowSpacingCm cm × $plantSpacingCm cm

    Population Estimate:
    • Total Plants: $plantsText
    • Seedlings (+10% buffer): $seedlingsText
    • Density / Ha: $densityText plants/ha
    • Est. Harvest Yield: $yieldText
    """.trimIndent()
}

private fun sharePlanToApps(context: Context, title: String, planText: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, planText)
    }
    val chooser = Intent.createChooser(sendIntent, title).apply {
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    runCatching { context.startActivity(chooser) }
}

private fun formatDecimals0(value: Double): String = value.roundToLong().toString()

private fun formatDecimals1(value: Double): String {
    val scaled = (value * 10.0).roundToLong()
    val whole = scaled / 10L
    val frac = abs(scaled % 10L)
    return if (scaled < 0L && whole == 0L) "-0.$frac" else "$whole.$frac"
}

private fun formatDecimals2(value: Double): String {
    val scaled = (value * 100.0).roundToLong()
    val whole = scaled / 100L
    val frac = abs(scaled % 100L)
    val fracStr = if (frac < 10L) "0$frac" else "$frac"
    return if (scaled < 0L && whole == 0L) "-0.$fracStr" else "$whole.$fracStr"
}
