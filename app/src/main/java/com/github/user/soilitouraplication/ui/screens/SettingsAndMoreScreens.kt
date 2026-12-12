package com.github.user.soilitouraplication.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.github.user.soilitouraplication.R
import com.github.user.soilitouraplication.data.catalog.AgronomyContent
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.CampaignArticle
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIconSquircle
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosListRow
import com.github.user.soilitouraplication.ui.components.IosNavigationBar
import com.github.user.soilitouraplication.ui.components.IosSegmentedControl
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemIndigo
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.IosSystemTeal
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val FaqCardSingleShape = RoundedCornerShape(16.dp)
private val FaqCardTopShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
private val FaqCardBottomShape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)

@Composable
fun SettingsScreen(
    settings: AppSettings,
    isLowRamDevice: Boolean,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onOpenModelHub: () -> Unit,
    onOpenIot: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenFaq: () -> Unit
) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showProfileDialog by remember { mutableStateOf(false) }

    var heapUsedMb by remember { mutableIntStateOf(currentHeapUsedMb()) }
    var heapMaxMb by remember { mutableIntStateOf(currentHeapMaxMb()) }
    var cacheSizeText by remember { mutableStateOf<String?>(null) }
    var isClearingCache by remember { mutableStateOf(false) }
    var cacheClearedNotice by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val measuredCache = withContext(Dispatchers.IO) { readImageCacheSizeText(context) }
        cacheSizeText = measuredCache
        heapUsedMb = currentHeapUsedMb()
        heapMaxMb = currentHeapMaxMb()
    }

    LaunchedEffect(cacheClearedNotice) {
        if (cacheClearedNotice) {
            delay(2_200L)
            cacheClearedNotice = false
        }
    }

    val languageOptions = remember { AppLanguage.entries.map { it.label } }
    val themeValues = remember { listOf(ThemePreference.SYSTEM, ThemePreference.LIGHT, ThemePreference.DARK) }
    val themeOptions = remember(strings) {
        listOf(strings.themeSystem, strings.themeLight, strings.themeDark)
    }

    if (showProfileDialog) {
        var nameInput by remember { mutableStateOf(settings.userDisplayName) }
        var emailInput by remember { mutableStateOf(settings.userEmail) }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text(strings.editProfileBtn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(if (lang == AppLanguage.INDONESIAN) "Nama" else "Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onUpdateProfile(nameInput, emailInput)
                    showProfileDialog = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item(key = "settings_title", contentType = "large_title") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 14.dp)
            ) {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.displayLarge,
                    color = ios.label
                )
            }
        }

        // Apple Account Profile Card
        item(key = "profile", contentType = "profile_card") {
            IosGroupedSection {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showProfileDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(ios.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IosIcons.Person,
                            contentDescription = null,
                            tint = ios.accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = settings.userDisplayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = ios.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = settings.userEmail.ifBlank { "Offline-First Agronomist" },
                            style = MaterialTheme.typography.bodySmall,
                            color = ios.secondaryLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = IosIcons.ChevronRight,
                        contentDescription = null,
                        tint = ios.tertiaryLabel.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Language & Appearance (Apple Segmented Controls)
        item(key = "preferences", contentType = "preferences_card") {
            IosGroupedSection(header = "${strings.languageLabel} & ${strings.themeLabel}") {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                    IosSegmentedControl(
                        options = languageOptions,
                        selectedIndex = AppLanguage.entries.indexOf(settings.language).coerceAtLeast(0),
                        onSelected = { idx ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetLanguage(AppLanguage.entries[idx])
                        }
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(strings.themeLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                    IosSegmentedControl(
                        options = themeOptions,
                        selectedIndex = themeValues.indexOf(settings.theme).coerceAtLeast(0),
                        onSelected = { idx ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetTheme(themeValues[idx])
                        }
                    )
                }
            }
        }

        // Modules & Agronomy Tools
        item(key = "modules", contentType = "module_links") {
            IosGroupedSection(
                header = if (lang == AppLanguage.INDONESIAN) "Sistem & Modul" else "System & Modules"
            ) {
                IosListRow(
                    title = strings.modelHubTitle,
                    trailingText = "v${settings.activeModel.version.removeSuffix("-bundled")}",
                    icon = IosIcons.Cpu,
                    iconBg = ios.accent,
                    onClick = onOpenModelHub
                )
                IosHairline(startInset = 59.dp)
                IosListRow(
                    title = strings.iotTitle,
                    icon = IosIcons.Sensor,
                    iconBg = IosSystemBlue,
                    onClick = onOpenIot
                )
                IosHairline(startInset = 59.dp)
                IosListRow(
                    title = strings.historyTitle,
                    icon = IosIcons.Clock,
                    iconBg = IosSystemOrange,
                    onClick = onOpenHistory
                )
                IosHairline(startInset = 59.dp)
                IosListRow(
                    title = strings.faqTitle,
                    icon = IosIcons.Help,
                    iconBg = IosSystemTeal,
                    onClick = onOpenFaq
                )
            }
        }

        // Device Storage & Memory Health (2 GB RAM Diagnostics & 1-Tap Cache Clear)
        item(key = "device_health", contentType = "device_health") {
            IosGroupedSection(
                header = if (lang == AppLanguage.INDONESIAN) {
                    "Memori & Penyimpanan"
                } else {
                    "Device Storage & Memory Health"
                },
                footer = if (isLowRamDevice) {
                    if (lang == AppLanguage.INDONESIAN) {
                        "Mode Hemat RAM Aktif • Auto-unload TFLite • RGB_565 • 2 Thread"
                    } else {
                        "Low-RAM Optimization Active • Auto TFLite Unload • RGB_565 • 2 Threads"
                    }
                } else {
                    if (lang == AppLanguage.INDONESIAN) {
                        "Mode Performa • Lazy TFLite • XNNPACK Multi-Thread"
                    } else {
                        "Performance Mode • Lazy TFLite • XNNPACK Multi-Thread"
                    }
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IosIconSquircle(
                        icon = IosIcons.Bolt,
                        backgroundColor = if (isLowRamDevice) IosSystemOrange else IosSystemIndigo
                    )
                    Spacer(Modifier.width(13.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.INDONESIAN) "Memori Java Heap" else "Java Heap Memory",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                            color = ios.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isLowRamDevice) {
                                if (lang == AppLanguage.INDONESIAN) "Profil Perangkat Hemat RAM" else "Low-RAM Device Profile"
                            } else {
                                if (lang == AppLanguage.INDONESIAN) "Profil Performa Standar" else "Standard Performance Profile"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ios.secondaryLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$heapUsedMb / $heapMaxMb MB",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = ios.secondaryLabel,
                        maxLines = 1
                    )
                }

                IosHairline(startInset = 59.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isClearingCache) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch {
                                isClearingCache = true
                                context.imageLoader.memoryCache?.clear()
                                withContext(Dispatchers.IO) { clearCoilDiskCache(context) }
                                val refreshed = withContext(Dispatchers.IO) { readImageCacheSizeText(context) }
                                cacheSizeText = refreshed
                                heapUsedMb = currentHeapUsedMb()
                                heapMaxMb = currentHeapMaxMb()
                                isClearingCache = false
                                cacheClearedNotice = true
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IosIconSquircle(icon = IosIcons.Trash, backgroundColor = IosSystemBlue)
                    Spacer(Modifier.width(13.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.INDONESIAN) {
                                "Bersihkan Cache Gambar"
                            } else {
                                "Clear Image Cache"
                            },
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                            color = ios.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (cacheClearedNotice) {
                                if (lang == AppLanguage.INDONESIAN) {
                                    "Cache memori & disk dibersihkan"
                                } else {
                                    "Memory & disk cache cleared"
                                }
                            } else {
                                if (lang == AppLanguage.INDONESIAN) {
                                    "Kosongkan thumbnail RAM & disk"
                                } else {
                                    "Free Coil RAM & disk thumbnails"
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (cacheClearedNotice) ios.accent else ios.secondaryLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    when {
                        isClearingCache -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ios.accent
                            )
                        }
                        cacheClearedNotice -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = IosIcons.Check,
                                    contentDescription = null,
                                    tint = ios.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (lang == AppLanguage.INDONESIAN) "Bersih" else "Cleared",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ios.accent
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = cacheSizeText ?: "—",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = ios.secondaryLabel,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // About SoilIt Team
        item(key = "about", contentType = "about_card") {
            IosGroupedSection(
                header = strings.aboutTeamTitle,
                footer = "Plus Jakarta Sans • Apple iOS HIG • Low-RAM Engine"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "SoilIt",
                            modifier = Modifier.size(38.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SoilIt v2.2",
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = ios.label
                            )
                            Text(
                                text = strings.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = ios.secondaryLabel
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Aisy Al Fawwaz • Hany Yesica Sihombing • Viony Elizabeth • Rama Dwiyantara Perkasa • Adiva Veronia • Naily Syarifah",
                        style = MaterialTheme.typography.bodySmall,
                        color = ios.secondaryLabel
                    )
                }
            }
        }
    }
}

@Composable
fun FaqScreen(onBack: () -> Unit) {
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current
    val faqs = AgronomyContent.faqs
    var expandedId by remember { mutableStateOf<String?>(faqs.firstOrNull()?.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
    ) {
        IosNavigationBar(title = strings.faqTitle, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp)
        ) {
            itemsIndexed(
                items = faqs,
                key = { _, faq -> faq.id },
                contentType = { _, _ -> "faq_item" }
            ) { idx, faq ->
                val open = expandedId == faq.id
                val isFirst = idx == 0
                val isLast = idx == faqs.lastIndex
                val cardShape = when {
                    isFirst && isLast -> FaqCardSingleShape
                    isFirst -> FaqCardTopShape
                    isLast -> FaqCardBottomShape
                    else -> RectangleShape
                }
                val chevronRotation by animateFloatAsState(
                    targetValue = if (open) 180f else 0f,
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                    label = "faqChevron"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(cardShape)
                        .background(ios.card)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                expandedId = if (open) null else faq.id
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = faq.category.get(lang).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = ios.accent
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = faq.question.get(lang),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = ios.label
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                imageVector = IosIcons.ChevronDown,
                                contentDescription = null,
                                tint = ios.tertiaryLabel,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = chevronRotation }
                            )
                        }
                        AnimatedVisibility(
                            visible = open,
                            enter = expandVertically(
                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                            ) + fadeIn(
                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                            ),
                            exit = shrinkVertically(
                                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                            ) + fadeOut(
                                animationSpec = tween(durationMillis = 120)
                            )
                        ) {
                            Text(
                                text = faq.answer.get(lang),
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                color = ios.secondaryLabel,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                    if (!isLast) {
                        IosHairline()
                    }
                }
            }
        }
    }
}

@Composable
fun ArticleDetailScreen(
    article: CampaignArticle?,
    onBack: () -> Unit
) {
    val lang = LocalLanguage.current
    val ios = LocalIosColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.groupedBackground)
    ) {
        IosNavigationBar(
            title = article?.category?.get(lang) ?: "",
            onBack = onBack
        )
        if (article == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Article not found", color = ios.secondaryLabel)
            }
            return
        }

        val paragraphs = remember(article.id, lang) {
            article.body.get(lang)
                .split("\n\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        }
        val summaryText = remember(article.id, lang) { article.summary.get(lang) }
        val accentColor = remember(article.accentHex) { Color(article.accentHex) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 18.dp, bottom = 52.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "article_header", contentType = "article_header") {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                        Text(
                            text = "${article.category.get(lang).uppercase()} • ${article.readTimeMinutes} MIN READ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = accentColor
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = article.title.get(lang),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ios.label
                    )
                    if (summaryText.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = summaryText,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                            color = ios.secondaryLabel
                        )
                    }
                }
            }
            item(key = "article_body", contentType = "article_body") {
                IosGroupedSection {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        paragraphs.forEach { paragraph ->
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                                color = ios.label
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun currentHeapUsedMb(): Int {
    val runtime = Runtime.getRuntime()
    val usedBytes = (runtime.totalMemory() - runtime.freeMemory()).coerceAtLeast(0L)
    return (usedBytes / (1024L * 1024L)).toInt()
}

private fun currentHeapMaxMb(): Int {
    val maxBytes = Runtime.getRuntime().maxMemory().coerceAtLeast(1L)
    return (maxBytes / (1024L * 1024L)).toInt()
}

@OptIn(ExperimentalCoilApi::class)
private fun readImageCacheSizeText(context: Context): String {
    val loader = context.imageLoader
    val memBytes = loader.memoryCache?.size?.toLong() ?: 0L
    val diskBytes = runCatching { loader.diskCache?.size ?: 0L }.getOrDefault(0L)
    val totalMb = (memBytes + diskBytes) / (1024f * 1024f)
    return if (totalMb < 0.1f) "<0.1 MB" else String.format(Locale.US, "%.1f MB", totalMb)
}

@OptIn(ExperimentalCoilApi::class)
private fun clearCoilDiskCache(context: Context) {
    runCatching { context.imageLoader.diskCache?.clear() }
}
