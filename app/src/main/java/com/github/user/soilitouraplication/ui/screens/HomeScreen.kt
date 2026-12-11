package com.github.user.soilitouraplication.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.github.user.soilitouraplication.R
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.CampaignArticle
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.data.model.SoilConditionStatus
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.ui.components.BentoFeatureTile
import com.github.user.soilitouraplication.ui.components.ConditionStatusBadge
import com.github.user.soilitouraplication.ui.components.LanguageTogglePill
import com.github.user.soilitouraplication.ui.components.SectionHeader
import com.github.user.soilitouraplication.ui.components.SoilHealthRing
import com.github.user.soilitouraplication.ui.components.SoilItCard
import com.github.user.soilitouraplication.ui.components.SoilStrataSwatch
import com.github.user.soilitouraplication.ui.theme.EarthSecondary
import com.github.user.soilitouraplication.ui.theme.EarthSecondaryContainer
import com.github.user.soilitouraplication.ui.theme.ForestPrimary
import com.github.user.soilitouraplication.ui.theme.ForestPrimaryContainer
import com.github.user.soilitouraplication.ui.theme.MoistureTertiary
import com.github.user.soilitouraplication.ui.theme.MoistureTertiaryContainer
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        // 1. Flagship Botanical Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1A432D),
                                Color(0xFF285C3F),
                                Color(0xFF3E6F45)
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.92f))
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo),
                                    contentDescription = "SoilIt Logo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${strings.greetingPrefix} ${settings.userDisplayName}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.tagline,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFD5EBC4)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LanguageTogglePill(
                                language = settings.language,
                                onToggle = onToggleLanguage
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = onCycleTheme,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (settings.theme == ThemePreference.DARK) {
                                        Icons.Rounded.LightMode
                                    } else {
                                        Icons.Rounded.DarkMode
                                    },
                                    contentDescription = "Toggle Theme",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Active AI Engine Status Pill (clickable -> Model Hub)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenModelHub),
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFD5EBC4),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            val modeTag = when (settings.inferenceMode) {
                                InferenceMode.ON_DEVICE_TFLITE -> "On-Device TFLite"
                                InferenceMode.HYBRID_AUTO -> "Hybrid AI"
                                InferenceMode.CLOUD_API -> "Cloud API"
                            }
                            Text(
                                text = "$modeTag  •  ${settings.activeModel.version}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Latest Soil Card OR Welcome CTA inside Hero
                    if (latestScan != null) {
                        LatestScanHeroCard(
                            record = latestScan,
                            onViewReport = { onOpenScanResult(latestScan.id) },
                            onOpenCalc = { onOpenCalculator(latestScan.soilKey) }
                        )
                    } else {
                        EmptyHeroScanCard(onScanClick = onOpenScanner)
                    }
                }
            }
        }

        // 2. Live IoT Telemetry Strip
        item {
            Spacer(Modifier.height(18.dp))
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                onClick = onOpenIot
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MoistureTertiaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sensors,
                                contentDescription = null,
                                tint = MoistureTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.actionIotMonitor,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Thermostat,
                                    contentDescription = null,
                                    tint = Color(0xFFD96B27),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${"%.1f".format(iotReading.temperatureCelsius)}°C",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(10.dp))
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    tint = MoistureTertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${iotReading.moisturePercent.toInt()}%",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    ConditionStatusBadge(status = iotReading.condition)
                }
            }
        }

        // 3. Agritech Suite Bento Grid (2 x 3)
        item {
            Spacer(Modifier.height(22.dp))
            SectionHeader(
                title = strings.quickActionsTitle,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BentoFeatureTile(
                        title = strings.actionAiScanner,
                        subtitle = strings.actionAiScannerSub,
                        icon = Icons.Rounded.CameraAlt,
                        tint = ForestPrimary,
                        badgeBg = ForestPrimaryContainer,
                        onClick = onOpenScanner,
                        modifier = Modifier.weight(1f)
                    )
                    BentoFeatureTile(
                        title = strings.actionSoilAtlas,
                        subtitle = strings.actionSoilAtlasSub,
                        icon = Icons.Rounded.Eco,
                        tint = EarthSecondary,
                        badgeBg = EarthSecondaryContainer,
                        onClick = onOpenAtlas,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BentoFeatureTile(
                        title = strings.actionCalculator,
                        subtitle = strings.actionCalculatorSub,
                        icon = Icons.Rounded.Calculate,
                        tint = Color(0xFF6B4C9A),
                        badgeBg = Color(0xFFEDE4FA),
                        onClick = { onOpenCalculator(latestScan?.soilKey) },
                        modifier = Modifier.weight(1f)
                    )
                    BentoFeatureTile(
                        title = strings.actionIotMonitor,
                        subtitle = strings.actionIotMonitorSub,
                        icon = Icons.Rounded.Sensors,
                        tint = MoistureTertiary,
                        badgeBg = MoistureTertiaryContainer,
                        onClick = onOpenIot,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BentoFeatureTile(
                        title = strings.actionModelHub,
                        subtitle = strings.actionModelHubSub,
                        icon = Icons.Rounded.Memory,
                        tint = Color(0xFF1F6A4A),
                        badgeBg = Color(0xFFD6F3E4),
                        onClick = onOpenModelHub,
                        modifier = Modifier.weight(1f)
                    )
                    BentoFeatureTile(
                        title = strings.actionHistory,
                        subtitle = if (totalScansCount > 0) "$totalScansCount • ${strings.actionHistorySub}" else strings.actionHistorySub,
                        icon = Icons.Rounded.History,
                        tint = Color(0xFF965A1E),
                        badgeBg = Color(0xFFFCE9D5),
                        onClick = onOpenHistory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Agronomy Insights Horizontal Carousel
        item {
            Spacer(Modifier.height(24.dp))
            SectionHeader(
                title = strings.campaignsTitle,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(campaigns, key = { it.id }) { article ->
                    CampaignEditorialCard(
                        article = article,
                        onClick = { onOpenArticle(article.id) }
                    )
                }
            }
        }

        // 5. Smart FAQ Banner
        item {
            Spacer(Modifier.height(20.dp))
            SoilItCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                onClick = onOpenFaq
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.faqBannerTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = strings.faqBannerDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHeroScanCard(onScanClick: () -> Unit) {
    val strings = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = strings.noScansYetTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.noScansYetDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.86f)
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onScanClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD5EBC4),
                    contentColor = Color(0xFF143523)
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.scanNowCta,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun LatestScanHeroCard(
    record: ScanRecord,
    onViewReport: () -> Unit,
    onOpenCalc: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val profile = SoilCatalog.findByKey(record.soilKey)
    val dateLabel = SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault())
        .format(Date(record.createdAtMillis))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onViewReport),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.latestSoilTitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFD5EBC4)
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val imgFile = File(record.imagePath)
                if (imgFile.exists()) {
                    AsyncImage(
                        model = imgFile,
                        contentDescription = profile.name.get(lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    SoilStrataSwatch(
                        primaryHex = profile.primarySwatchHex,
                        secondaryHex = profile.secondarySwatchHex,
                        size = 64.dp
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${strings.confidenceLabel}: ${(record.confidence * 100).toInt()}% • pH ${profile.phMin}–${profile.phMax}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        record.temperatureCelsius?.let { temp ->
                            HeroMiniPill("${"%.1f".format(temp)}°C")
                        }
                        record.moisturePercent?.let { moist ->
                            HeroMiniPill("${moist.toInt()}% RH")
                        }
                        HeroMiniPill(SoilConditionStatus.fromLabel(record.soilCondition).apiLabel)
                    }
                }
                Spacer(Modifier.width(8.dp))
                SoilHealthRing(
                    score = profile.fertilityScore,
                    label = strings.fertilityLabel,
                    ringSize = 72.dp,
                    activeColor = Color(0xFFD5EBC4),
                    trackColor = Color.White.copy(alpha = 0.2f),
                    textColor = Color.White
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onViewReport,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD5EBC4),
                        contentColor = Color(0xFF143523)
                    )
                ) {
                    Text(
                        text = strings.viewLabReport,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenCalc),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = strings.openInCalculator,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMiniPill(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.Black.copy(alpha = 0.22f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun CampaignEditorialCard(
    article: CampaignArticle,
    onClick: () -> Unit
) {
    val lang = LocalLanguage.current
    SoilItCard(
        modifier = Modifier.width(264.dp),
        onClick = onClick
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(article.accentHex),
                                Color(article.accentHex).copy(alpha = 0.72f)
                            )
                        )
                    )
                    .padding(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "${article.category.get(lang)} • ${article.readTimeMinutes} min",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = article.title.get(lang),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = article.summary.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
