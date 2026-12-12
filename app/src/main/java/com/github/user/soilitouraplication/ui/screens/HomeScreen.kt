package com.github.user.soilitouraplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.github.user.soilitouraplication.R
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.CampaignArticle
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.ui.components.ConditionStatusPill
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosLanguageCapsule
import com.github.user.soilitouraplication.ui.components.IosListRow
import com.github.user.soilitouraplication.ui.components.IosRingGauge
import com.github.user.soilitouraplication.ui.components.SoilStrataSwatch
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemIndigo
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.IosSystemTeal
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val EditorialCardShape = RoundedCornerShape(18.dp)
private val ThumbnailShape = RoundedCornerShape(14.dp)
private val SecondaryActionShape = RoundedCornerShape(12.dp)

@Composable
fun HomeScreen(
    settings: AppSettings,
    latestScan: ScanRecord?,
    totalScansCount: Int,
    iotReading: IotReading,
    campaigns: List<CampaignArticle>,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenAtlas: () -> Unit,
    onOpenCalculator: (String?) -> Unit,
    onOpenIot: () -> Unit,
    onOpenModelHub: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenScanResult: (String) -> Unit,
    onOpenArticle: (String) -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val haptics = LocalHapticFeedback.current

    val cardBorder = remember(ios.hairline) {
        BorderStroke(0.5.dp, ios.hairline.copy(alpha = 0.62f))
    }

    val dateFormatter = remember(lang) {
        val locale = if (lang == AppLanguage.INDONESIAN) Locale.forLanguageTag("id-ID") else Locale.US
        SimpleDateFormat("dd MMM • HH:mm", locale)
    }

    val modelBadge = remember(settings.inferenceMode, settings.activeModel.version) {
        val engine = when (settings.inferenceMode) {
            InferenceMode.ON_DEVICE_TFLITE -> "On-Device"
            InferenceMode.HYBRID_AUTO -> "Hybrid AI"
            InferenceMode.CLOUD_API -> "Cloud API"
        }
        "$engine • ${settings.activeModel.version.removeSuffix("-bundled")}"
    }

    val greetingText = remember(strings.greetingPrefix, settings.userDisplayName) {
        "${strings.greetingPrefix.uppercase()} ${settings.userDisplayName.uppercase()}"
    }

    val onToggleLanguagePress = remember(onToggleLanguage, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleLanguage()
        }
    }
    val onCycleThemePress = remember(onCycleTheme, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCycleTheme()
        }
    }
    val onOpenScannerPress = remember(onOpenScanner, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenScanner()
        }
    }
    val onOpenIotPress = remember(onOpenIot, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenIot()
        }
    }
    val onOpenModelHubPress = remember(onOpenModelHub, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenModelHub()
        }
    }
    val onOpenCalculatorWorkspace = remember(onOpenCalculator, latestScan?.soilKey) {
        { onOpenCalculator(latestScan?.soilKey) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Crisp Apple iOS Large Title Navigation Header
        item(key = "header", contentType = "home_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = greetingText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = ios.tertiaryLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IosLanguageCapsule(
                            language = settings.language,
                            onToggle = onToggleLanguagePress
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(ios.fill)
                                .border(0.5.dp, ios.hairline.copy(alpha = 0.45f), CircleShape)
                                .clickable(onClick = onCycleThemePress),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (settings.theme == ThemePreference.DARK || ios.isDark) {
                                    IosIcons.Sun
                                } else {
                                    IosIcons.Moon
                                },
                                contentDescription = "Toggle Theme",
                                tint = ios.label,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "SoilIt",
                        modifier = Modifier.size(34.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.displayLarge,
                        color = ios.label
                    )
                }
            }
        }

        // 2. Editorial Summary Card (Apple Health / Weather Style)
        item(
            key = "hero_summary",
            contentType = if (latestScan != null) "latest_soil_summary" else "empty_hero_card"
        ) {
            if (latestScan != null) {
                val latestDateLabel = remember(latestScan.createdAtMillis, dateFormatter) {
                    dateFormatter.format(Date(latestScan.createdAtMillis))
                }
                val onViewReport = remember(onOpenScanResult, latestScan.id, haptics) {
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenScanResult(latestScan.id)
                    }
                }
                val onCalcForLatest = remember(onOpenCalculator, latestScan.soilKey, haptics) {
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenCalculator(latestScan.soilKey)
                    }
                }
                LatestSoilSummaryCard(
                    record = latestScan,
                    dateLabel = latestDateLabel,
                    cardBorder = cardBorder,
                    onViewReport = onViewReport,
                    onOpenCalculator = onCalcForLatest,
                    onScanAgain = onOpenScannerPress
                )
            } else {
                EmptyHeroCard(
                    modelBadge = modelBadge,
                    cardBorder = cardBorder,
                    onScanClick = onOpenScannerPress,
                    onModelHubClick = onOpenModelHubPress
                )
            }
        }

        // 3. Apple Health Style Live Sensor Vitals Card
        item(key = "iot_vitals", contentType = "iot_live_card") {
            IotLiveCard(
                iotReading = iotReading,
                cardBorder = cardBorder,
                onClick = onOpenIotPress
            )
        }

        // 4. Clean iOS Inset Grouped Workspace List
        item(key = "workspace_list", contentType = "workspace_grouped_list") {
            IosGroupedSection(
                header = if (lang == AppLanguage.INDONESIAN) "Alat & Kecerdasan AI" else "Agronomy & AI"
            ) {
                IosListRow(
                    title = strings.actionModelHub,
                    subtitle = strings.actionModelHubSub,
                    trailingText = modelBadge,
                    icon = IosIcons.Cpu,
                    iconBg = ios.accent,
                    onClick = onOpenModelHub
                )
                IosHairline(startInset = 59.dp)
                IosListRow(
                    title = strings.actionSoilAtlas,
                    subtitle = strings.actionSoilAtlasSub,
                    trailingText = "11",
                    icon = IosIcons.Leaf,
                    iconBg = ios.earth,
                    onClick = onOpenAtlas
                )
                IosHairline(startInset = 59.dp)
                IosListRow(
                    title = strings.actionCalculator,
                    subtitle = strings.actionCalculatorSub,
                    icon = IosIcons.Calculator,
                    iconBg = IosSystemIndigo,
                    onClick = onOpenCalculatorWorkspace
                )
                IosHairline(startInset = 59.dp)
                IosListRow(
                    title = strings.actionHistory,
                    subtitle = strings.actionHistorySub,
                    trailingText = if (totalScansCount > 0) "$totalScansCount" else null,
                    icon = IosIcons.Clock,
                    iconBg = IosSystemOrange,
                    onClick = onOpenHistory
                )
                IosHairline(startInset = 59.dp)
                IosListRow(
                    title = strings.faqBannerTitle,
                    subtitle = strings.faqBannerDesc,
                    icon = IosIcons.Help,
                    iconBg = IosSystemTeal,
                    onClick = onOpenFaq
                )
            }
        }

        // 5. Editorial Agronomy Insights Carousel (Apple Health Highlights Style)
        item(key = "insights", contentType = "insights_carousel") {
            Column {
                Text(
                    text = strings.campaignsTitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    ),
                    color = ios.tertiaryLabel,
                    modifier = Modifier.padding(start = 30.dp, bottom = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = campaigns,
                        key = { it.id },
                        contentType = { "editorial_insight_card" }
                    ) { article ->
                        val onArticlePress = remember(onOpenArticle, article.id, haptics) {
                            {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenArticle(article.id)
                            }
                        }
                        IosEditorialInsightCard(
                            article = article,
                            cardBorder = cardBorder,
                            onClick = onArticlePress
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHeroCard(
    modelBadge: String,
    cardBorder: BorderStroke,
    onScanClick: () -> Unit,
    onModelHubClick: () -> Unit
) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = EditorialCardShape,
            color = ios.card,
            border = cardBorder
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.15.sp
                        ),
                        color = ios.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(PillShape)
                            .background(ios.accentSoft)
                            .border(0.5.dp, ios.accent.copy(alpha = 0.22f), PillShape)
                            .clickable(onClick = onModelHubClick)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = modelBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ios.accent,
                            maxLines = 1
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = strings.noScansYetTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 26.sp
                    ),
                    color = ios.label
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.noScansYetDesc,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                    color = ios.secondaryLabel
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onScanClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = PillShape,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ios.accent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = IosIcons.Camera,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.scanNowCta,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}

@Composable
private fun LatestSoilSummaryCard(
    record: ScanRecord,
    dateLabel: String,
    cardBorder: BorderStroke,
    onViewReport: () -> Unit,
    onOpenCalculator: () -> Unit,
    onScanAgain: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current

    val profile = remember(record.soilKey) { SoilCatalog.findByKey(record.soilKey) }
    val topCropNames = remember(profile, lang) {
        profile.crops.take(3).map { it.displayName(lang) }
    }
    val imgFile = remember(record.imagePath) {
        if (record.imagePath.isNotBlank()) {
            File(record.imagePath).takeIf { it.exists() }
        } else {
            null
        }
    }
    val confidenceText = remember(record.confidence) { "${(record.confidence * 100).toInt()}%" }
    val phRangeText = remember(profile) { "${profile.phMin}–${profile.phMax}" }
    val fertilityText = remember(profile) { "${profile.fertilityScore}/100" }
    val cropsCaption = if (lang == AppLanguage.INDONESIAN) "Tanaman Unggulan" else "Top Recommended Crops"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = strings.latestSoilTitle.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            ),
            color = ios.tertiaryLabel,
            modifier = Modifier.padding(start = 14.dp, bottom = 7.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = EditorialCardShape,
            color = ios.card,
            border = cardBorder
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onViewReport)
                    .padding(16.dp)
            ) {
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
                                .size(58.dp)
                                .clip(ThumbnailShape)
                                .border(0.5.dp, ios.hairline.copy(alpha = 0.5f), ThumbnailShape)
                        )
                    } else {
                        SoilStrataSwatch(profile.primarySwatchHex, profile.secondarySwatchHex, 58.dp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name.get(lang),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = ios.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${profile.scientificName} • $dateLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = ios.secondaryLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    IosRingGauge(
                        score = profile.fertilityScore,
                        ringSize = 58.dp,
                        activeColor = ios.accent
                    )
                }

                Spacer(Modifier.height(14.dp))
                IosHairline(startInset = 0.dp)
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniStat(
                        label = strings.confidenceLabel,
                        value = confidenceText,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(28.dp)
                            .padding(horizontal = 10.dp),
                        thickness = 0.5.dp,
                        color = ios.hairline.copy(alpha = 0.65f)
                    )
                    MiniStat(
                        label = strings.phRangeLabel,
                        value = phRangeText,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(28.dp)
                            .padding(horizontal = 10.dp),
                        thickness = 0.5.dp,
                        color = ios.hairline.copy(alpha = 0.65f)
                    )
                    MiniStat(
                        label = strings.fertilityLabel,
                        value = fertilityText,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (topCropNames.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    IosHairline(startInset = 0.dp)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = IosIcons.Leaf,
                            contentDescription = null,
                            tint = ios.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = cropsCaption,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = ios.tertiaryLabel
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        topCropNames.forEach { cropName ->
                            Box(
                                modifier = Modifier
                                    .clip(PillShape)
                                    .background(ios.accentSoft)
                                    .border(0.5.dp, ios.accent.copy(alpha = 0.2f), PillShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cropName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.sp
                                    ),
                                    color = ios.accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onViewReport,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = PillShape,
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ios.accent,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = strings.viewLabReport,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(SecondaryActionShape)
                            .background(ios.fill)
                            .clickable(onClick = onOpenCalculator)
                            .padding(horizontal = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.openInCalculator,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = ios.label,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(SecondaryActionShape)
                            .background(ios.accentSoft)
                            .border(0.5.dp, ios.accent.copy(alpha = 0.2f), SecondaryActionShape)
                            .clickable(onClick = onScanAgain),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IosIcons.Camera,
                            contentDescription = strings.navScan,
                            tint = ios.accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IotLiveCard(
    iotReading: IotReading,
    cardBorder: BorderStroke,
    onClick: () -> Unit
) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current

    val formattedTemp = remember(iotReading.temperatureCelsius) {
        String.format(Locale.US, "%.1f°C", iotReading.temperatureCelsius)
    }
    val formattedMoisture = remember(iotReading.moisturePercent) {
        "${iotReading.moisturePercent.toInt()}%"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = strings.actionIotMonitor.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            ),
            color = ios.tertiaryLabel,
            modifier = Modifier.padding(start = 14.dp, bottom = 7.dp)
        )
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = EditorialCardShape,
            color = ios.card,
            border = cardBorder
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = IosIcons.Sensor,
                            contentDescription = null,
                            tint = IosSystemBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = iotReading.sensorLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = ios.secondaryLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ConditionStatusPill(status = iotReading.condition)
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = IosIcons.ChevronRight,
                            contentDescription = null,
                            tint = ios.tertiaryLabel.copy(alpha = 0.72f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = IosIcons.Thermometer,
                                contentDescription = null,
                                tint = IosSystemOrange,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.temperatureLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = ios.secondaryLabel
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = formattedTemp,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = ios.label
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier
                            .height(42.dp)
                            .padding(horizontal = 14.dp),
                        thickness = 0.5.dp,
                        color = ios.hairline.copy(alpha = 0.72f)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = IosIcons.Droplet,
                                contentDescription = null,
                                tint = IosSystemBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.moistureLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = ios.secondaryLabel
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = formattedMoisture,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = ios.label
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ios.tertiaryLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = ios.label,
            maxLines = 1
        )
    }
}

@Composable
private fun IosEditorialInsightCard(
    article: CampaignArticle,
    cardBorder: BorderStroke,
    onClick: () -> Unit
) {
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current

    val (pillBg, pillFg) = remember(article.accentHex, ios.isDark) {
        val raw = Color(article.accentHex)
        if (ios.isDark) {
            raw.copy(alpha = 0.24f) to lerp(raw, Color.White, 0.52f)
        } else {
            raw.copy(alpha = 0.11f) to raw
        }
    }
    val readTimeText = remember(article.readTimeMinutes) { "${article.readTimeMinutes} min" }

    Surface(
        onClick = onClick,
        modifier = Modifier.width(276.dp),
        shape = EditorialCardShape,
        color = ios.card,
        border = cardBorder
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(PillShape)
                        .background(pillBg)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(pillFg)
                    )
                    Text(
                        text = article.category.get(lang),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.1.sp
                        ),
                        color = pillFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = IosIcons.Clock,
                        contentDescription = null,
                        tint = ios.tertiaryLabel,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = readTimeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = ios.tertiaryLabel,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = article.title.get(lang),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 22.sp
                ),
                color = ios.label,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = article.summary.get(lang),
                style = MaterialTheme.typography.bodySmall.copy(
                    lineHeight = 21.sp
                ),
                color = ios.secondaryLabel,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
