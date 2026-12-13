package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.InstalledAppUpdateItem
import com.example.data.model.ApkPackage
import com.example.data.model.ApkVersionBuild
import com.example.data.model.GdprConsent
import com.example.data.model.StandardPage
import com.example.ui.components.AdMobInlineBannerSlot
import com.example.ui.components.AppThumbnailBadge
import com.example.ui.components.DroidHubFooter
import com.example.ui.components.formatDownloads
import java.util.Locale

private val StoreCategories = listOf(
    "All" to "All Apps",
    "Games" to "Games",
    "FOSS" to "FOSS",
    "GITHUB" to "GitHub Releases",
    "FDROID" to "F-Droid",
    "Social" to "Social",
    "Media" to "Media",
    "Tools" to "Tools",
    "Classic" to "Classic 4.4+",
    "REQUESTED" to "Requested"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreHomeScreen(
    totalIndexedCount: Int,
    popularPackages: List<ApkPackage>,
    catalogPackages: List<ApkPackage>,
    installedStatusByPackageId: Map<String, InstalledAppUpdateItem> = emptyMap(),
    searchQuery: String,
    selectedCategory: String,
    isRefreshing: Boolean,
    gdprConsent: GdprConsent,
    onRefresh: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onInspectPackage: (ApkPackage) -> Unit,
    onDirectDownload: (ApkPackage, ApkVersionBuild) -> Unit,
    onLoadMore: () -> Unit,
    onRequestApk: () -> Unit,
    onOpenPage: (StandardPage) -> Unit,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
            .fillMaxSize()
            .testTag("store_pull_to_refresh")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Most Downloaded & Popular Showcase directly below Header
            if (popularPackages.isNotEmpty()) {
                item(key = "popular_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Most Downloaded & Popular (${popularPackages.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            text = "Pull to sync ↓",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                item(key = "popular_carousel") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 8.dp),
                        modifier = Modifier.testTag("popular_apps_carousel")
                    ) {
                        items(popularPackages, key = { "pop_${it.packageId}" }) { pkg ->
                            PopularAppCard(
                                pkg = pkg,
                                onInspect = { onInspectPackage(pkg) },
                                onQuickDownload = {
                                    val latest = pkg.parsedVersions().first()
                                    onDirectDownload(pkg, latest)
                                }
                            )
                        }
                    }
                }
            }

            // 2. Inline AdMob Banner between Popular Apps and Hero Banner
            item(key = "between_popular_admob_slot") {
                AdMobInlineBannerSlot(
                    slotLabel = "Featured Inline Banner",
                    gdprConsent = gdprConsent
                )
            }

            // 3. Hero Editorial Showcase Banner with Request APK & Donate CTA
            item(key = "hero_banner") {
                StoreHeroBanner(
                    totalIndexedCount = totalIndexedCount,
                    onRequestApk = onRequestApk,
                    onOpenDonate = { onOpenPage(StandardPage.DONATE) }
                )
            }

            // 4. Live Search Bar
            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_search_input"),
                    placeholder = {
                        Text(
                            text = "Search 5,000+ apps, games, or package ID…",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search catalog",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }

            // 5. Category Chips
            item(key = "category_chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("category_chip_row")
                ) {
                    items(StoreCategories, key = { it.first }) { (key, label) ->
                        val selected = selectedCategory == key
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(key) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // 6. Catalog Results Count Header
            item(key = "catalog_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (searchQuery.isBlank() && selectedCategory == "All") {
                            "Indexed Archive (${String.format(Locale.US, "%,d", totalIndexedCount)} Apps)"
                        } else {
                            "Showing ${catalogPackages.size} matching packages"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Android 4.4–15",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // 7. Empty Search State with Auto-Add Request CTA
            if (catalogPackages.isEmpty()) {
                item(key = "empty_search_state") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "App not found in filter?",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Use Request APK to auto-add any Android app, GitHub Release, or F-Droid package immediately.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onRequestApk,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Request & Auto-Add APK")
                            }
                        }
                    }
                }
            } else {
                // 8. Indexed App Feed with Inline AdMob Banners Between Content
                itemsIndexed(
                    items = catalogPackages,
                    key = { _, pkg -> pkg.packageId }
                ) { index, pkg ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppCatalogRowCard(
                            pkg = pkg,
                            installedStatus = installedStatusByPackageId[pkg.packageId],
                            onInspect = { onInspectPackage(pkg) },
                            onDirectDownload = {
                                val latest = pkg.parsedVersions().first()
                                onDirectDownload(pkg, latest)
                            }
                        )
                        if (index == 2 || index == 8 || (index > 8 && (index - 8) % 10 == 0)) {
                            AdMobInlineBannerSlot(
                                slotLabel = "In-Feed Banner",
                                gdprConsent = gdprConsent
                            )
                        }
                    }
                }

                // 9. Load More Button
                if (catalogPackages.size >= 60) {
                    item(key = "load_more") {
                        OutlinedButton(
                            onClick = onLoadMore,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("load_more_packages_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Load More from ${String.format(Locale.US, "%,d", totalIndexedCount)} Indexed Apps")
                        }
                    }
                }
            }

            // 10. Footer with Standard Pages & Footer Ad Slot
            item(key = "store_footer") {
                Spacer(modifier = Modifier.height(6.dp))
                DroidHubFooter(
                    totalIndexedCount = totalIndexedCount,
                    gdprConsent = gdprConsent,
                    onOpenPage = onOpenPage,
                    onRequestApk = onRequestApk
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StoreHeroBanner(
    totalIndexedCount: Int,
    onRequestApk: () -> Unit,
    onOpenDonate: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_droidhub_hero_1796744822217),
            contentDescription = "DroidHub APK archive hero visual",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xEE090E14),
                            Color(0xBB0D1B2A),
                            Color(0x66090E14)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                ) {
                    Text(
                        text = "ZERO-LOGIN • DIRECT .APK & .XAPK (+ OBB)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2F8F0),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${String.format(Locale.US, "%,d", totalIndexedCount)}+ Indexed Apps & Legacy Archives",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "KitKat 4.4 to Android 15 • Live GitHub & F-Droid Sync",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRequestApk,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("hero_request_apk_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Request APK", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenDonate,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.testTag("hero_donate_button")
                ) {
                    Text("♥ Donate", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun PopularAppCard(
    pkg: ApkPackage,
    onInspect: () -> Unit,
    onQuickDownload: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(178.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onInspect)
            .testTag("popular_card_${pkg.packageId}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                AppThumbnailBadge(pkg = pkg, size = 50.dp)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (pkg.format.contains("XAPK")) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = if (pkg.format.contains("XAPK")) "XAPK" else "APK",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pkg.format.contains("XAPK")) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = pkg.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "v${pkg.latestVersion} • ${formatDownloads(pkg.downloadsCount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onQuickDownload,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${pkg.sizeMb} MB",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun AppCatalogRowCard(
    pkg: ApkPackage,
    onInspect: () -> Unit,
    onDirectDownload: () -> Unit,
    modifier: Modifier = Modifier,
    installedStatus: InstalledAppUpdateItem? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onInspect)
            .testTag("catalog_item_${pkg.packageId}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (installedStatus?.hasUpdate == true) 1.5.dp else 1.dp,
            color = if (installedStatus?.hasUpdate == true) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppThumbnailBadge(pkg = pkg, size = 54.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pkg.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    SourceTagPill(sourceType = pkg.sourceType)
                }

                Text(
                    text = if (installedStatus != null) {
                        if (installedStatus.hasUpdate) {
                            "Installed v${installedStatus.installedVersionName} → v${pkg.latestVersion}"
                        } else {
                            "Installed v${installedStatus.installedVersionName} • Up to date"
                        }
                    } else {
                        pkg.packageId
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (installedStatus?.hasUpdate == true) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "v${pkg.latestVersion}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "• ${pkg.minAndroidLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", pkg.rating),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = onDirectDownload,
                    shape = RoundedCornerShape(11.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("download_btn_${pkg.packageId}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = if (installedStatus?.hasUpdate == true) "Update ${pkg.name}" else "Download ${pkg.name}",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (installedStatus?.hasUpdate == true) "Update" else "${pkg.sizeMb} MB",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = if (installedStatus?.hasUpdate == true) "${pkg.sizeMb} MB" else pkg.format,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun SourceTagPill(sourceType: String) {
    val (label, bg, fg) = when (sourceType) {
        "GITHUB" -> Triple("GH", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
        "FDROID" -> Triple("F-DROID", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        "REQUESTED" -> Triple("NEW", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onSurface)
        "FLAGSHIP" -> Triple("TOP", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        "FOSS" -> Triple("FOSS", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
        else -> Triple("4.4+", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}
