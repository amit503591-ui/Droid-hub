package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppAccentPalette
import com.example.data.model.GdprConsent
import com.example.data.model.StandardPage
import com.example.ui.components.AdMobInlineBannerSlot

const val PAYPAL_DONATION_ID = "mobitricksin@gmail.com"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PagesAndSeoHubScreen(
    totalIndexedCount: Int,
    isDarkMode: Boolean,
    accentPalette: AppAccentPalette,
    gdprConsent: GdprConsent,
    onToggleTheme: () -> Unit,
    onSelectPalette: (AppAccentPalette) -> Unit,
    onOpenPage: (StandardPage) -> Unit,
    onUpdateGdpr: (GdprConsent) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("pages_seo_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Multi-Color Appearance Settings Card
        item(key = "appearance_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Appearance & Multi-Color Theme",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleTheme,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isDarkMode) "Dark Mode" else "Light Mode")
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppAccentPalette.entries.forEach { palette ->
                            val swatch = Color(if (isDarkMode) palette.swatchDarkHex else palette.swatchLightHex)
                            val selected = palette == accentPalette
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectPalette(palette) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = palette.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Donation Callout Card
        item(key = "donate_highlight_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenPage(StandardPage.DONATE) }
                    .testTag("pages_donate_highlight_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolunteerActivism,
                        contentDescription = null,
                        tint = Color(0xFFE11D48),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Support DroidHub via PayPal",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "PayPal ID: $PAYPAL_DONATION_ID",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Donation Page"
                    )
                }
            }
        }

        item(key = "compliance_overview") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Compliance, SEO & Built-In Pages",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "Built-in policy routes (?page=donate, ?page=about, ?page=privacy, ?page=terms, ?page=dmca, ?page=contact), WebSite JSON-LD structured data, dynamic XML Sitemap (?sitemap=1), and GitHub Actions R8/v2/v3 signing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onUpdateGdpr(GdprConsent.ESSENTIAL_ONLY) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (gdprConsent == GdprConsent.ESSENTIAL_ONLY) "Essential ✓" else "Essential Only")
                        }
                        Button(
                            onClick = { onUpdateGdpr(GdprConsent.ACCEPT_ALL) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (gdprConsent == GdprConsent.ACCEPT_ALL) "Accept All ✓" else "Accept All")
                        }
                    }
                }
            }
        }

        items(StandardPage.entries, key = { it.name }) { page ->
            val icon = when (page) {
                StandardPage.DONATE -> Icons.Filled.Favorite
                StandardPage.ABOUT -> Icons.Filled.Info
                StandardPage.PRIVACY -> Icons.Filled.Policy
                StandardPage.TERMS -> Icons.Filled.Description
                StandardPage.DMCA -> Icons.Filled.Gavel
                StandardPage.CONTACT -> Icons.Filled.Mail
                StandardPage.SITEMAP -> Icons.Filled.Code
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .clickable { onOpenPage(page) }
                    .testTag("page_card_${page.name.lowercase()}"),
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (page == StandardPage.DONATE) Color(0xFFE11D48) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = page.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${page.querySlug} • ${page.subtitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open ${page.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "pages_ad_slot") {
            AdMobInlineBannerSlot(
                slotLabel = "Pages Inline Banner",
                gdprConsent = gdprConsent
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StandardPageReaderModal(
    page: StandardPage,
    totalIndexedCount: Int,
    gdprConsent: GdprConsent,
    seoJsonLd: String,
    xmlSitemap: String,
    onDismiss: () -> Unit,
    onUpdateGdpr: (GdprConsent) -> Unit,
    onDonatePayPal: (amountUsd: String) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("standard_page_reader_${page.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close page")
                }
                Column {
                    Text(text = page.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Route: ${page.querySlug}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            when (page) {
                StandardPage.DONATE -> {
                    var selectedAmount by remember { mutableStateOf("5") }
                    var customAmount by remember { mutableStateOf("") }
                    val effectiveAmount = customAmount.trim().ifBlank { selectedAmount }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.VolunteerActivism,
                                    contentDescription = null,
                                    tint = Color(0xFFE11D48),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Keep DroidHub Fast & Zero-Login",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = "Your support helps cover CDN mirror bandwidth, Android 4.4–15 legacy archive hosting, and live GitHub/F-Droid indexing.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // PayPal ID Box with One-Tap Copy
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "OFFICIAL PAYPAL ID",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = PAYPAL_DONATION_ID,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("paypal_id_text")
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(PAYPAL_DONATION_ID))
                                    onNotify("Copied PayPal ID: $PAYPAL_DONATION_ID")
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("copy_paypal_id_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Copy ID")
                            }
                        }
                    }

                    Text(
                        text = "Choose Donation Amount (USD)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("3", "5", "10", "25", "50").forEach { amt ->
                            FilterChip(
                                selected = customAmount.isBlank() && selectedAmount == amt,
                                onClick = {
                                    selectedAmount = amt
                                    customAmount = ""
                                },
                                label = { Text("$$amt USD") }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { input ->
                            customAmount = input.filter { it.isDigit() || it == '.' }
                        },
                        label = { Text("Or enter custom amount (USD)") },
                        placeholder = { Text("e.g. 15") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { onDonatePayPal(effectiveAmount) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("donate_paypal_cta"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0070BA),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (effectiveAmount.isNotBlank()) {
                                "Donate $$effectiveAmount via PayPal"
                            } else {
                                "Donate via PayPal ($PAYPAL_DONATION_ID)"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                StandardPage.ABOUT -> {
                    Text(
                        text = "DroidHub is a fast, zero-login Android APK & XAPK (+ OBB) archive indexing $totalIndexedCount+ Android apps, games, FOSS packages, and legacy Android 4.4–15 builds.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "• Live GitHub Releases & F-Droid Sync: Pulls official APKs straight from developer repositories including amit503591-ui/Tripper-pod-, pulse-score, Divya-Bhakti, and wallpapers.\n" +
                            "• Pure Binary Streaming & Zero-Login: Direct downloads via Android DownloadManager and ApkBinaryStreamer endpoints with no accounts or sign-ins.\n" +
                            "• Google Play Protect Compliant CI Signing: Configured with GitHub Actions (.github/workflows/android-release.yml) using encrypted keystore secrets, R8/ProGuard shrinking, and v2/v3 APK signature verification.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                StandardPage.PRIVACY -> {
                    Text(
                        text = "GDPR & Privacy Policy",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "DroidHub operates without user accounts, sign-in tracking, or server-side personal profiles. Your theme choice, local catalog cache, and download log stay strictly on your device.\n\n" +
                            "Advertising & Cookies: When 'Accept All' is selected, DroidHub renders Google AdMob inline banners to fund bandwidth and mirror indexing. Choosing 'Essential Only' switches AdMob to non-personalized ad requests (npa=1).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onUpdateGdpr(GdprConsent.ESSENTIAL_ONLY) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (gdprConsent == GdprConsent.ESSENTIAL_ONLY) "Essential Active" else "Essential Only")
                        }
                        Button(
                            onClick = { onUpdateGdpr(GdprConsent.ACCEPT_ALL) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (gdprConsent == GdprConsent.ACCEPT_ALL) "All Accepted" else "Accept All")
                        }
                    }
                }

                StandardPage.TERMS -> {
                    Text(
                        text = "Terms of Service",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "1. Package Integrity: DroidHub indexes official GitHub Releases, F-Droid signed APKs, and verified legacy Android 4.4–15 archives.\n" +
                            "2. No Modification: DroidHub does not tamper with developer APK signatures or execute dynamic remote code.\n" +
                            "3. External Mirrors: Mirror URLs are periodically checked via our External Mirror Health Checker; availability depends on upstream CDNs.\n" +
                            "4. Acceptable Use: Automated scraping or abuse of direct download endpoints is prohibited.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                StandardPage.DMCA -> {
                    Text(
                        text = "DMCA Takedown Policy",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "DroidHub respects intellectual property rights and complies with the Digital Millennium Copyright Act (17 U.S.C. § 512).\n\n" +
                            "To submit a takedown request, provide:\n" +
                            "• The exact Android Package ID and version listing URL\n" +
                            "• Proof of copyright ownership or authorized agency\n" +
                            "• Contact email and good-faith statement\n\n" +
                            "Verified notices are processed and removed within 24 hours.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                StandardPage.CONTACT -> {
                    var senderName by remember { mutableStateOf("") }
                    var senderEmail by remember { mutableStateOf("") }
                    var message by remember { mutableStateOf("") }
                    Text(
                        text = "Contact DroidHub Support or submit a developer repo / DMCA inquiry:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = senderName,
                        onValueChange = { senderName = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = senderEmail,
                        onValueChange = { senderEmail = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message / Package ID") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onNotify("Message received — DroidHub team will respond to ${senderEmail.ifBlank { "your inquiry" }}")
                            onDismiss()
                        },
                        enabled = message.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Send Message")
                    }
                }

                StandardPage.SITEMAP -> {
                    Text(
                        text = "WebSite JSON-LD Structured Data",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = seoJsonLd,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(seoJsonLd))
                            onNotify("Copied WebSite JSON-LD structured data")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy JSON-LD")
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dynamic XML Sitemap (?sitemap=1)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = xmlSitemap.take(2200) + if (xmlSitemap.length > 2200) "\n… (${xmlSitemap.lines().size} XML lines total)" else "",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(xmlSitemap))
                            onNotify("Copied full dynamic XML Sitemap (?sitemap=1)")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Dynamic XML Sitemap")
                    }
                }
            }
        }
    }
}
