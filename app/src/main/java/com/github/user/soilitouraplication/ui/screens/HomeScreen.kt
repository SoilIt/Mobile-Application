package com.github.user.soilitouraplication.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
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

    val modelBadge = remember(settings.inferenceMode, settings.activeModel.version) {
        val engine = when (settings.inferenceMode) {
            InferenceMode.ON_DEVICE_TFLITE -> "On-Device"
            InferenceMode.HYBRID_AUTO -> "Hybrid AI"
            InferenceMode.CLOUD_API -> "Cloud API"
        }
        "$engine • ${settings.activeModel.version.removeSuffix("-bundled")}"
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
        item(key = "header") {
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
                        text = "${strings.greetingPrefix.uppercase()} ${settings.userDisplayName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = ios.tertiaryLabel
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IosLanguageCapsule(
                            language = settings.language,
                            onToggle = onToggleLanguage
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(ios.fill)
                                .clickable(onClick = onCycleTheme),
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
        item(key = "hero_summary") {
            if (latestScan != null) {
                LatestSoilSummaryCard(
                    record = latestScan,
                    onViewReport = { onOpenScanResult(latestScan.id) },
                    onOpenCalculator = { onOpenCalculator(latestScan.soilKey) },
                    onScanAgain = onOpenScanner
                )
            } else {
                EmptyWelcomeSummaryCard(
                    modelBadge = modelBadge,
                    onScanClick = onOpenScanner,
                    onModelHubClick = onOpenModelHub
                )
            }
        }

        // 3. Apple Health Style Live Sensor Vitals Card
        item(key = "iot_vitals") {
            IosGroupedSection(
                header = strings.actionIotMonitor
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenIot)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                                color = ios.secondaryLabel
                            )
                        }
                        ConditionStatusPill(status = iotReading.condition)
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
                                text = "${"%.1f".format(iotReading.temperatureCelsius)}°C",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ios.label
                            )
                        }

                        VerticalDivider(
                            modifier = Modifier
                                .height(42.dp)
                                .padding(horizontal = 14.dp),
                            thickness = 0.5.dp,
                            color = ios.hairline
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
                                text = "${iotReading.moisturePercent.toInt()}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ios.label
                            )
                        }
                    }
                }
            }
        }

        // 4. Clean iOS Inset Grouped Workspace List (Replaces AI-slop pastel bento soup!)
        item(key = "workspace_list") {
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
                    onClick = { onOpenCalculator(latestScan?.soilKey) }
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

        // 5. Editorial Agronomy Insights Carousel
        item(key = "insights") {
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
                    items(campaigns, key = { it.id }) { article ->
                        IosEditorialInsightCard(
                            article = article,
                            onClick = { onOpenArticle(article.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyWelcomeSummaryCard(
    modelBadge: String,
    onScanClick: () -> Unit,
    onModelHubClick: () -> Unit
) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current

    IosGroupedSection {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ios.accent
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ios.accentSoft)
                        .clickable(onClick = onModelHubClick)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = modelBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ios.accent
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.noScansYetTitle,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = ios.label
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.noScansYetDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = ios.secondaryLabel
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onScanClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ios.accent,
                    contentColor = Color.White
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

@Composable
private fun LatestSoilSummaryCard(
    record: ScanRecord,
    onViewReport: () -> Unit,
    onOpenCalculator: () -> Unit,
    onScanAgain: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val profile = SoilCatalog.findByKey(record.soilKey)
    val dateLabel = remember(record.createdAtMillis) {
        SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()).format(Date(record.createdAtMillis))
    }

    IosGroupedSection(header = strings.latestSoilTitle) {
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
                val imgFile = remember(record.imagePath) { File(record.imagePath) }
                if (imgFile.exists()) {
                    AsyncImage(
                        model = imgFile,
                        contentDescription = profile.name.get(lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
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

            Row(modifier = Modifier.fillMaxWidth()) {
                MiniStat(
                    label = strings.confidenceLabel,
                    value = "${(record.confidence * 100).toInt()}%",
                    modifier = Modifier.weight(1f)
                )
                MiniStat(
                    label = strings.phRangeLabel,
                    value = "${profile.phMin}–${profile.phMax}",
                    modifier = Modifier.weight(1f)
                )
                MiniStat(
                    label = strings.fertilityLabel,
                    value = "${profile.fertilityScore}/100",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onViewReport,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ios.accent,
                        contentColor = Color.White
                    )
                ) {
                    Text(strings.viewLabReport, style = MaterialTheme.typography.labelLarge)
                }
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ios.fill)
                        .clickable(onClick = onOpenCalculator)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.openInCalculator,
                        style = MaterialTheme.typography.labelLarge,
                        color = ios.label
                    )
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ios.accentSoft)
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
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ios.label
        )
    }
}

@Composable
private fun IosEditorialInsightCard(
    article: CampaignArticle,
    onClick: () -> Unit
) {
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    Surface(
        modifier = Modifier
            .width(268.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = ios.card
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(article.accentHex))
                )
                Text(
                    text = "${article.category.get(lang)} • ${article.readTimeMinutes} min",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ios.tertiaryLabel
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = article.title.get(lang),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ios.label,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = article.summary.get(lang),
                style = MaterialTheme.typography.bodySmall,
                color = ios.secondaryLabel,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
