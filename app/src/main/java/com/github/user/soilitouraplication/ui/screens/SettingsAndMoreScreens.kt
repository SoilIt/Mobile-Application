package com.github.user.soilitouraplication.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.user.soilitouraplication.R
import com.github.user.soilitouraplication.data.catalog.AgronomyContent
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.CampaignArticle
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.ui.components.IosGroupedSection
import com.github.user.soilitouraplication.ui.components.IosHairline
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.components.IosListRow
import com.github.user.soilitouraplication.ui.components.IosNavigationBar
import com.github.user.soilitouraplication.ui.components.IosSegmentedControl
import com.github.user.soilitouraplication.ui.theme.IosSystemBlue
import com.github.user.soilitouraplication.ui.theme.IosSystemOrange
import com.github.user.soilitouraplication.ui.theme.IosSystemTeal
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings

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
    val ios = LocalIosColors.current
    var showProfileDialog by remember { mutableStateOf(false) }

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
                        label = { Text("Name") },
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
        item(key = "settings_title") {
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
        item(key = "profile") {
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
                            color = ios.label
                        )
                        Text(
                            text = settings.userEmail.ifBlank { "Offline-First Agronomist" },
                            style = MaterialTheme.typography.bodySmall,
                            color = ios.secondaryLabel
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
        item(key = "preferences") {
            IosGroupedSection(header = "${strings.languageLabel} & ${strings.themeLabel}") {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                    IosSegmentedControl(
                        options = AppLanguage.entries.map { it.label },
                        selectedIndex = AppLanguage.entries.indexOf(settings.language),
                        onSelected = { idx -> onSetLanguage(AppLanguage.entries[idx]) }
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(strings.themeLabel, style = MaterialTheme.typography.bodyMedium, color = ios.secondaryLabel)
                    val themeValues = listOf(ThemePreference.SYSTEM, ThemePreference.LIGHT, ThemePreference.DARK)
                    IosSegmentedControl(
                        options = listOf(strings.themeSystem, strings.themeLight, strings.themeDark),
                        selectedIndex = themeValues.indexOf(settings.theme).coerceAtLeast(0),
                        onSelected = { idx -> onSetTheme(themeValues[idx]) }
                    )
                }
            }
        }

        // Modules & Diagnostics
        item(key = "modules") {
            IosGroupedSection(
                header = "System & Modules",
                footer = if (isLowRamDevice)
                    "Low-RAM Optimization Active (Auto TFLite Unload • RGB_565 • 2 Threads)"
                else
                    "Performance Mode: Lazy TFLite + XNNPACK Multi-Thread"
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

        // About SoilIt Team
        item(key = "about") {
            IosGroupedSection(header = strings.aboutTeamTitle) {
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
                            Text("SoilIt v2.1", style = MaterialTheme.typography.titleMedium, color = ios.label)
                            Text("Precision Soil Intelligence", style = MaterialTheme.typography.bodySmall, color = ios.secondaryLabel)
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
    var expandedId by remember { mutableStateOf<String?>(AgronomyContent.faqs.first().id) }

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
            item {
                IosGroupedSection {
                    AgronomyContent.faqs.forEachIndexed { idx, faq ->
                        val open = expandedId == faq.id
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedId = if (open) null else faq.id }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = faq.category.get(lang).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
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
                                    imageVector = if (open) IosIcons.ChevronUp else IosIcons.ChevronDown,
                                    contentDescription = null,
                                    tint = ios.tertiaryLabel,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            AnimatedVisibility(visible = open) {
                                Text(
                                    text = faq.answer.get(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ios.secondaryLabel,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                        }
                        if (idx < AgronomyContent.faqs.lastIndex) IosHairline()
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "${article.category.get(lang).uppercase()} • ${article.readTimeMinutes} MIN READ",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(article.accentHex)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = article.title.get(lang),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ios.label
                    )
                }
            }
            item {
                IosGroupedSection {
                    Text(
                        text = article.body.get(lang),
                        style = MaterialTheme.typography.bodyLarge,
                        color = ios.label,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        }
    }
}
