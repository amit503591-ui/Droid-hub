package com.example.ui.components

import android.os.Bundle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.ApkPackage
import com.example.data.model.AppAccentPalette
import com.example.data.model.GdprConsent
import com.example.data.model.StandardPage
import com.example.data.remote.UrlSafetyValidator
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import java.util.Locale

const val ADMOB_INLINE_BANNER_UNIT_ID = "ca-app-pub-5875917381642383/9328233554"

/**
 * Loads real upstream app icons with automatic on-error fallback to a crisp
 * programmatic gradient SVG-style vector monogram so no broken image ever appears.
 */
@Composable
fun AppThumbnailBadge(
    pkg: ApkPackage,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.26f)
    if (pkg.iconUrl.isNotBlank() && UrlSafetyValidator.isSafePublicUrl(pkg.iconUrl)) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(pkg.iconUrl)
                .crossfade(true)
                .build(),
            contentDescription = "${pkg.name} app icon",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(shape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
            loading = {
                GradientVectorFallbackIcon(
                    appName = pkg.name,
                    startColor = Color(pkg.accentStartHex),
                    endColor = Color(pkg.accentEndHex),
                    size = size
                )
            },
            error = {
                GradientVectorFallbackIcon(
                    appName = pkg.name,
                    startColor = Color(pkg.accentStartHex),
                    endColor = Color(pkg.accentEndHex),
                    size = size
                )
            }
        )
    } else {
        GradientVectorFallbackIcon(
            appName = pkg.name,
            startColor = Color(pkg.accentStartHex),
            endColor = Color(pkg.accentEndHex),
            size = size,
            modifier = modifier
        )
    }
}

@Composable
fun GradientVectorFallbackIcon(
    appName: String,
    startColor: Color,
    endColor: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.26f)
    val initials = appName.trim()
        .split(" ", "-", "_")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "AP" }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(startColor, endColor)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(this@Canvas.size.width, 0f)
                lineTo(this@Canvas.size.width * 0.42f, this@Canvas.size.height)
                lineTo(0f, this@Canvas.size.height)
                close()
            }
            drawPath(path = path, color = Color.White.copy(alpha = 0.13f))
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = this@Canvas.size.minDimension * 0.45f,
                center = Offset(this@Canvas.size.width * 0.85f, this@Canvas.size.height * 0.2f)
            )
        }
        Text(
            text = initials,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = (size.value * 0.34f).sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

/**
 * Google AdMob Inline Adaptive Banner slot rendered cleanly between content blocks.
 * Uses Banner Ad Unit ID ca-app-pub-5875917381642383/9328233554 and respects GDPR consent
 * (passes non-personalized npa=1 extras when Essential Only is selected).
 */
@Composable
fun AdMobInlineBannerSlot(
    slotLabel: String,
    gdprConsent: GdprConsent,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val nonPersonalized = gdprConsent == GdprConsent.ESSENTIAL_ONLY
    var adLoaded by remember(slotLabel, nonPersonalized) { mutableStateOf(false) }
    var adStatusLabel by remember(slotLabel, nonPersonalized) {
        mutableStateOf(if (nonPersonalized) "AdMob (Non-Personalized)" else "AdMob")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_slot_${slotLabel.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SPONSORED • $slotLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = adStatusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (adLoaded) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                contentAlignment = Alignment.Center
            ) {
                val adWidthDp = maxWidth.value.toInt().coerceAtLeast(300)
                val adView = remember(adWidthDp, nonPersonalized) {
                    AdView(context).apply {
                        adUnitId = ADMOB_INLINE_BANNER_UNIT_ID
                        setAdSize(
                            AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(
                                context,
                                adWidthDp
                            )
                        )
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                adLoaded = true
                                adStatusLabel = if (nonPersonalized) "AdMob • Non-Personalized" else "AdMob Live"
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                adLoaded = false
                                adStatusLabel = "AdMob Ready"
                            }
                        }
                        val requestBuilder = AdRequest.Builder()
                        if (nonPersonalized) {
                            val extras = Bundle().apply { putString("npa", "1") }
                            requestBuilder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
                        }
                        try {
                            loadAd(requestBuilder.build())
                        } catch (_: Exception) {
                            adStatusLabel = "AdMob Ready"
                        }
                    }
                }

                DisposableEffect(adView) {
                    onDispose {
                        try {
                            adView.destroy()
                        } catch (_: Exception) {
                        }
                    }
                }

                AndroidView(
                    factory = { adView },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun DroidHubHeader(
    totalIndexedCount: Int,
    isDarkMode: Boolean,
    accentPalette: AppAccentPalette,
    isRefreshing: Boolean,
    onToggleTheme: () -> Unit,
    onSelectPalette: (AppAccentPalette) -> Unit,
    onRefreshSync: () -> Unit,
    onRequestApk: () -> Unit,
    onOpenDonate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showColorPicker by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = R.drawable.ic_droidhub_logo_1796744821150),
                        contentDescription = "DroidHub emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                RoundedCornerShape(10.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "DroidHub",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = formatCompactCount(totalIndexedCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Direct APK & XAPK Store",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenDonate,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("header_donate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Donate via PayPal",
                            tint = Color(0xFFE11D48),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = onRequestApk,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("header_request_apk_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = "Request and auto-add APK",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = { showColorPicker = !showColorPicker },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("header_color_palette_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = "Choose theme color",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = onRefreshSync,
                        enabled = !isRefreshing,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("header_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Sync GitHub and F-Droid releases",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("header_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showColorPicker) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("color_palette_picker_bar"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Theme Color",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppAccentPalette.entries.forEach { palette ->
                                val swatchColor = Color(
                                    if (isDarkMode) palette.swatchDarkHex else palette.swatchLightHex
                                )
                                val selected = palette == accentPalette
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.6f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            onSelectPalette(palette)
                                        }
                                        .testTag("palette_swatch_${palette.storageKey}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "${palette.displayName} selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DroidHubFooter(
    totalIndexedCount: Int,
    gdprConsent: GdprConsent,
    onOpenPage: (StandardPage) -> Unit,
    onRequestApk: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AdMobInlineBannerSlot(
                slotLabel = "Footer Banner",
                gdprConsent = gdprConsent
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "DroidHub Archive • $totalIndexedCount Packages",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(
                    onClick = onRequestApk,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("+ Request APK")
                }
            }

            // Quick PayPal Donation Callout in Footer
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenPage(StandardPage.DONATE) }
                    .testTag("footer_donate_banner"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFE11D48),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Support DroidHub via PayPal",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "mobitricksin@gmail.com • Keep downloads fast & free",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Donate →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = "Direct zero-login binary distribution via ApkBinaryStreamer, GitHub Releases, and F-Droid with Android 4.4–15 legacy archives.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StandardPage.entries.forEach { page ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenPage(page) }
                            .testTag("footer_page_${page.name.lowercase()}")
                    ) {
                        Text(
                            text = page.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Text(
                text = "© 2026 DroidHub APK Store • WebSite JSON-LD & Dynamic XML Sitemap (?sitemap=1) Ready",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun GdprConsentBottomBar(
    onAcceptAll: () -> Unit,
    onEssentialOnly: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("gdpr_consent_banner"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Cookie,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GDPR Cookie & Ad Consent",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onOpenPrivacyPolicy,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.testTag("gdpr_privacy_link_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Policy,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Privacy", style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                text = "DroidHub requires zero login. Choose Accept All for personalized AdMob banners or Essential Only for non-personalized ads & local preferences.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEssentialOnly,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gdpr_essential_only_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Essential Only", maxLines = 1)
                }
                Button(
                    onClick = onAcceptAll,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gdpr_accept_all_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Accept All", maxLines = 1)
                }
            }
        }
    }
}

fun formatCompactCount(count: Int): String = when {
    count >= 5000 -> "${String.format(Locale.US, "%,d", count)}+"
    else -> count.toString()
}

fun formatDownloads(downloads: Long): String = when {
    downloads >= 1_000_000 -> String.format(Locale.US, "%.1fM", downloads / 1_000_000.0)
    downloads >= 1_000 -> String.format(Locale.US, "%.1fK", downloads / 1_000.0)
    else -> downloads.toString()
}
