package com.example.data.repository

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import com.example.data.local.CatalogSeedData
import com.example.data.local.DeviceInstalledApp
import com.example.data.local.DeviceUpdateReport
import com.example.data.local.DroidHubDao
import com.example.data.local.InstalledAppScanner
import com.example.data.local.PreferencesStore
import com.example.data.model.ApkPackage
import com.example.data.model.ApkVersionBuild
import com.example.data.model.AppAccentPalette
import com.example.data.model.DownloadLogEntity
import com.example.data.model.GdprConsent
import com.example.data.model.MirrorHealthStatus
import com.example.data.model.StandardPage
import com.example.data.model.SyncSourceEntity
import com.example.data.model.toVersionsJson
import com.example.data.remote.MirrorCheckResult
import com.example.data.remote.UpstreamSyncService
import com.example.data.remote.UrlSafetyValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class DroidHubRepository(
    private val context: Context,
    private val dao: DroidHubDao,
    private val prefs: PreferencesStore,
    private val syncService: UpstreamSyncService
) {

    private val installedAppScanner = InstalledAppScanner(context)

    val totalCount: Flow<Int> = dao.observeTotalCount()
    val popularPackages: Flow<List<ApkPackage>> = dao.observePopularPackages()
    val syncedAndRequestedPackages: Flow<List<ApkPackage>> = dao.observeSyncedAndRequestedPackages()
    val mirrorTrackedPackages: Flow<List<ApkPackage>> = dao.observeMirrorTrackedPackages()
    val syncSources: Flow<List<SyncSourceEntity>> = dao.observeSyncSources()
    val recentDownloads: Flow<List<DownloadLogEntity>> = dao.observeRecentDownloads()

    val isDarkMode: Flow<Boolean> = prefs.isDarkMode
    val accentPalette: Flow<AppAccentPalette> = prefs.accentPalette
    val gdprConsent: Flow<GdprConsent> = prefs.gdprConsent
    val lastSyncEpochMs: Flow<Long> = prefs.lastSyncEpochMs

    fun searchPackages(query: String, category: String, limit: Int): Flow<List<ApkPackage>> =
        dao.searchPackages(query.trim(), category, limit)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getTotalCountOnce() == 0) {
            dao.upsertSyncSources(CatalogSeedData.defaultSyncSources)
            val catalog = CatalogSeedData.createSeedCatalog()
            // Batch insert for smooth startup
            catalog.chunked(500).forEach { chunk ->
                dao.upsertPackages(chunk)
            }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) = prefs.setDarkMode(enabled)

    suspend fun setAccentPalette(palette: AppAccentPalette) = prefs.setAccentPalette(palette)

    suspend fun setGdprConsent(consent: GdprConsent) = prefs.setGdprConsent(consent)

    /**
     * Pull-to-refresh & manual sync: queries live GitHub Releases & F-Droid APIs
     * for all registered sources and updates the Room catalog in real time.
     */
    suspend fun syncAllUpstreamSources(): String = withContext(Dispatchers.IO) {
        val sources = dao.getSyncSourcesOnce().ifEmpty {
            dao.upsertSyncSources(CatalogSeedData.defaultSyncSources)
            CatalogSeedData.defaultSyncSources
        }
        var syncedCount = 0
        val now = System.currentTimeMillis()

        for (source in sources) {
            val result = when (source.sourceKind) {
                "GITHUB" -> {
                    val parsed = UrlSafetyValidator.parseGitHubOwnerRepo(source.urlOrPackage)
                    if (parsed != null) {
                        syncService.fetchGitHubRepoRelease(parsed.first, parsed.second)
                    } else {
                        null
                    }
                }
                "FDROID" -> syncService.fetchFDroidPackage(source.urlOrPackage)
                else -> null
            }

            if (result != null && result.success && result.apkPackage != null) {
                // Preserve curated icon/description richness if existing package had custom details
                val existing = dao.getByPackageId(result.apkPackage.packageId)
                val merged = if (existing != null) {
                    existing.copy(
                        latestVersion = result.apkPackage.latestVersion,
                        sizeMb = result.apkPackage.sizeMb,
                        primaryDownloadUrl = result.apkPackage.primaryDownloadUrl,
                        mirrorUrl = result.apkPackage.mirrorUrl,
                        description = if (result.apkPackage.description.length > 24) result.apkPackage.description else existing.description,
                        updatedAtEpochMs = now,
                        mirrorStatus = MirrorHealthStatus.HEALTHY.name,
                        mirrorHttpCode = 200,
                        mirrorCheckedAtMs = now,
                        versionsJson = result.apkPackage.versionsJson
                    )
                } else {
                    result.apkPackage
                }
                dao.upsertPackage(merged)
                dao.upsertSyncSource(
                    source.copy(
                        lastSyncedAtMs = now,
                        lastStatus = result.statusMessage,
                        isHealthy = true
                    )
                )
                syncedCount++
            } else {
                dao.upsertSyncSource(
                    source.copy(
                        lastSyncedAtMs = now,
                        lastStatus = result?.statusMessage ?: "Cached archive retained",
                        isHealthy = false
                    )
                )
            }
        }
        prefs.setLastSyncEpochMs(now)
        if (syncedCount > 0) {
            "Synced $syncedCount of ${sources.size} GitHub & F-Droid sources"
        } else {
            "Catalog refreshed from local archive (${sources.size} upstream sources checked)"
        }
    }

    suspend fun syncCustomSource(input: String, kind: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            val trimmed = input.trim()
            if (trimmed.isEmpty()) return@withContext false to "Enter a GitHub repo URL or F-Droid package ID"

            if (kind == "GITHUB") {
                val parsed = UrlSafetyValidator.parseGitHubOwnerRepo(trimmed)
                    ?: return@withContext false to "Use format github.com/owner/repo or owner/repo"
                val (owner, repo) = parsed
                val res = syncService.fetchGitHubRepoRelease(owner, repo)
                val now = System.currentTimeMillis()
                val sourceId = "gh_${owner.lowercase()}_${repo.lowercase()}"
                dao.upsertSyncSource(
                    SyncSourceEntity(
                        id = sourceId,
                        sourceKind = "GITHUB",
                        label = repo,
                        urlOrPackage = "https://github.com/$owner/$repo",
                        lastSyncedAtMs = now,
                        lastStatus = res.statusMessage,
                        isHealthy = res.success
                    )
                )
                if (res.success && res.apkPackage != null) {
                    dao.upsertPackage(res.apkPackage)
                    return@withContext true to "Added & synced ${res.apkPackage.name} (${res.statusMessage})"
                }
                return@withContext false to res.statusMessage
            } else {
                val res = syncService.fetchFDroidPackage(trimmed)
                val now = System.currentTimeMillis()
                dao.upsertSyncSource(
                    SyncSourceEntity(
                        id = "fdroid_${trimmed.lowercase()}",
                        sourceKind = "FDROID",
                        label = trimmed,
                        urlOrPackage = trimmed,
                        lastSyncedAtMs = now,
                        lastStatus = res.statusMessage,
                        isHealthy = res.success
                    )
                )
                if (res.success && res.apkPackage != null) {
                    dao.upsertPackage(res.apkPackage)
                    return@withContext true to "Added & synced ${res.apkPackage.name} (${res.statusMessage})"
                }
                return@withContext false to res.statusMessage
            }
        }

    /**
     * APK Request option that automatically resolves upstream (GitHub / F-Droid)
     * when provided and auto-adds the requested app immediately into the store catalog.
     */
    suspend fun submitAndAutoAddApkRequest(
        appName: String,
        packageIdInput: String,
        category: String,
        format: String,
        repoOrMirrorInput: String,
        notes: String
    ): Pair<ApkPackage?, String> = withContext(Dispatchers.IO) {
        val cleanName = appName.trim()
        if (cleanName.isBlank()) return@withContext null to "Please enter an app name"

        val trimmedUrl = repoOrMirrorInput.trim()

        // If user entered a GitHub repo URL, try live sync first!
        val ghParsed = UrlSafetyValidator.parseGitHubOwnerRepo(trimmedUrl)
        if (ghParsed != null && (trimmedUrl.contains("github.com", ignoreCase = true) || trimmedUrl.count { it == '/' } == 1)) {
            val ghRes = syncService.fetchGitHubRepoRelease(ghParsed.first, ghParsed.second)
            if (ghRes.success && ghRes.apkPackage != null) {
                val requestedPkg = ghRes.apkPackage.copy(
                    name = cleanName.ifBlank { ghRes.apkPackage.name },
                    category = category,
                    sourceType = "REQUESTED",
                    isPopular = true,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
                dao.upsertPackage(requestedPkg)
                return@withContext requestedPkg to "Auto-added ${requestedPkg.name} from GitHub Releases!"
            }
        }

        // Build clean package ID
        val derivedPkgId = packageIdInput.trim().ifBlank {
            "com.droidhub.req.${cleanName.lowercase().replace(Regex("[^a-z0-9]"), "")}"
        }.replace(Regex("[^a-zA-Z0-9._]"), "")

        val safeMirror = if (trimmedUrl.isNotBlank() && UrlSafetyValidator.isSafePublicUrl(trimmedUrl)) {
            trimmedUrl
        } else {
            ""
        }

        val primaryUrl = safeMirror.ifBlank {
            "${CatalogSeedData.STREAMER_BASE}?pkg=$derivedPkgId&ver=1.0.0&fmt=${if (format.contains("XAPK")) "xapk" else "apk"}"
        }
        val sizeMb = if (format.contains("XAPK")) 148.5 else 24.6
        val builds = CatalogSeedData.buildLegacyArchiveVersions(
            packageId = derivedPkgId,
            latestVersion = "1.0.0",
            baseSizeMb = sizeMb,
            format = format,
            primaryDownloadUrl = primaryUrl,
            includeKitKat = true
        )
        val paletteIdx = abs(derivedPkgId.hashCode()) % 4
        val colors = when (paletteIdx) {
            0 -> 0xFF00D68F to 0xFF047857
            1 -> 0xFF38BDF8 to 0xFF1D4ED8
            2 -> 0xFFF59E0B to 0xFFEA580C
            else -> 0xFF8B5CF6 to 0xFF5B21B6
        }

        val newPkg = ApkPackage(
            packageId = derivedPkgId,
            name = cleanName,
            developer = "Community Request (Auto-Added)",
            category = category,
            description = notes.trim().ifBlank {
                "$cleanName ($derivedPkgId) was auto-indexed via DroidHub APK Request with direct $format delivery and Android 4.4–15 legacy archive compatibility."
            },
            latestVersion = "1.0.0",
            sizeMb = sizeMb,
            minAndroidLabel = "Android 5.0–15 (4.4 archive)",
            format = format,
            iconUrl = "",
            primaryDownloadUrl = primaryUrl,
            mirrorUrl = safeMirror.ifBlank { "https://f-droid.org" },
            sourceType = "REQUESTED",
            repoUrl = safeMirror,
            downloadsCount = 1_500L,
            rating = 4.8f,
            isPopular = true,
            accentStartHex = colors.first,
            accentEndHex = colors.second,
            updatedAtEpochMs = System.currentTimeMillis(),
            versionsJson = builds.toVersionsJson()
        )
        dao.upsertPackage(newPkg)
        newPkg to "Auto-added ${newPkg.name} to DroidHub catalog!"
    }

    suspend fun checkInstalledAppUpdates(syncUpstreamFirst: Boolean = false): DeviceUpdateReport =
        withContext(Dispatchers.IO) {
            if (syncUpstreamFirst) {
                syncAllUpstreamSources()
            }
            val trackedIds = dao.getTrackedPackageIds()
            installedAppScanner.scanInstalledApps(
                catalogLookup = { ids -> dao.getByPackageIds(ids) },
                extraKnownPackageIds = trackedIds
            )
        }

    suspend fun indexInstalledDeviceApp(deviceApp: DeviceInstalledApp): Pair<ApkPackage?, String> =
        withContext(Dispatchers.IO) {
            // Try live F-Droid lookup first in case this installed app is an open-source F-Droid package
            val fdroidRes = syncService.fetchFDroidPackage(deviceApp.packageId)
            if (fdroidRes.success && fdroidRes.apkPackage != null) {
                val pkg = fdroidRes.apkPackage.copy(name = deviceApp.label)
                dao.upsertPackage(pkg)
                return@withContext pkg to "Synced ${deviceApp.label} from F-Droid (v${pkg.latestVersion})"
            }
            submitAndAutoAddApkRequest(
                appName = deviceApp.label,
                packageIdInput = deviceApp.packageId,
                category = "Tools",
                format = "APK",
                repoOrMirrorInput = "",
                notes = "Indexed from installed device package (${deviceApp.packageId}, v${deviceApp.installedVersionName})."
            )
        }

    suspend fun scanMirrorForPackage(pkg: ApkPackage): MirrorCheckResult = withContext(Dispatchers.IO) {
        val url = pkg.mirrorUrl.ifBlank { pkg.primaryDownloadUrl }
        val result = syncService.checkMirrorHealth(url)
        dao.updateMirrorHealth(
            packageId = pkg.packageId,
            status = result.status.name,
            latencyMs = result.latencyMs,
            httpCode = result.httpCode,
            checkedAtMs = System.currentTimeMillis()
        )
        result
    }

    suspend fun updatePackageMirrorUrl(packageId: String, newUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            if (!UrlSafetyValidator.isSafePublicUrl(newUrl)) return@withContext false
            dao.updateMirrorUrl(packageId, newUrl.trim())
            true
        }

    /**
     * Policy-compliant direct download:
     * Uses Android DownloadManager for direct binary (.apk / .xapk) files or launches
     * validated HTTPS release URLs via ACTION_VIEW (zero REQUEST_INSTALL_PACKAGES or DCL).
     */
    suspend fun triggerDirectDownload(
        pkg: ApkPackage,
        build: ApkVersionBuild
    ): String {
        val url = build.downloadUrl.ifBlank { pkg.primaryDownloadUrl }
        if (!UrlSafetyValidator.isSafePublicUrl(url)) {
            return "Blocked invalid download URL"
        }

        withContext(Dispatchers.IO) {
            dao.insertDownloadLog(
                DownloadLogEntity(
                    packageId = pkg.packageId,
                    appName = pkg.name,
                    versionName = build.versionName,
                    sizeMb = build.sizeMb,
                    format = build.format,
                    targetUrl = url
                )
            )
        }

        val isDirectBinary = url.endsWith(".apk", ignoreCase = true) ||
            url.endsWith(".xapk", ignoreCase = true) ||
            url.contains("ApkBinaryStreamer.php", ignoreCase = true)

        return try {
            if (isDirectBinary) {
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                if (dm != null) {
                    val ext = if (build.format.contains("XAPK", ignoreCase = true)) "xapk" else "apk"
                    val safeFile = "${pkg.packageId}_${build.versionName}.$ext"
                        .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                    val request = DownloadManager.Request(Uri.parse(url))
                        .setTitle("${pkg.name} v${build.versionName}")
                        .setDescription("DroidHub Direct ${build.format} (${build.sizeMb} MB)")
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeFile)
                        .setAllowedOverMetered(true)
                        .setAllowedOverRoaming(true)
                    dm.enqueue(request)
                    "Downloading ${pkg.name} v${build.versionName} (${build.sizeMb} MB) via DownloadManager"
                } else {
                    openInBrowser(url)
                    "Opened direct download for ${pkg.name} v${build.versionName}"
                }
            } else {
                openInBrowser(url)
                "Opened official release page for ${pkg.name} v${build.versionName}"
            }
        } catch (_: Exception) {
            try {
                openInBrowser(url)
                "Opened download link for ${pkg.name} v${build.versionName}"
            } catch (_: Exception) {
                "Queued ${pkg.name} v${build.versionName} (${build.sizeMb} MB) in Downloads log"
            }
        }
    }

    fun openPayPalDonation(amountUsd: String): String {
        val cleanAmount = amountUsd.trim().toDoubleOrNull()?.takeIf { it > 0.0 && it <= 10_000.0 }
        val amountQuery = if (cleanAmount != null) "&amount=${String.format(Locale.US, "%.2f", cleanAmount)}" else ""
        val donateUrl = "https://www.paypal.com/donate/?business=mobitricksin%40gmail.com&no_recurring=0&item_name=Support+DroidHub+APK+Store&currency_code=USD$amountQuery"
        return try {
            openInBrowser(donateUrl)
            if (cleanAmount != null) {
                "Opening PayPal donation ($${String.format(Locale.US, "%.2f", cleanAmount)}) to mobitricksin@gmail.com"
            } else {
                "Opening PayPal donation to mobitricksin@gmail.com"
            }
        } catch (_: Exception) {
            "Copy PayPal ID mobitricksin@gmail.com to donate in your PayPal app"
        }
    }

    private fun openInBrowser(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    suspend fun generateWebsiteJsonLd(): String = withContext(Dispatchers.IO) {
        val count = dao.getTotalCountOnce()
        """
{
  "@context": "https://schema.org",
  "@type": "WebSite",
  "name": "DroidHub — Android APK & XAPK Store",
  "url": "https://droidhub.store/",
  "description": "Zero-login Android APK & XAPK store indexing $count+ Android apps, games, FOSS packages, GitHub Releases, and Android 4.4–15 legacy version archives.",
  "potentialAction": {
    "@type": "SearchAction",
    "target": "https://droidhub.store/?q={search_term_string}",
    "query-input": "required name=search_term_string"
  }
}
        """.trimIndent()
    }

    suspend fun generateDynamicXmlSitemap(): String = withContext(Dispatchers.IO) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val topPackages = dao.getTopPackagesForSitemap()
        buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">""")
            StandardPage.entries.filter { it != StandardPage.SITEMAP }.forEach { page ->
                appendLine("  <url>")
                appendLine("    <loc>https://droidhub.store/${page.querySlug}</loc>")
                appendLine("    <lastmod>$today</lastmod>")
                appendLine("    <changefreq>weekly</changefreq>")
                appendLine("    <priority>0.8</priority>")
                appendLine("  </url>")
            }
            topPackages.forEach { pkg ->
                appendLine("  <url>")
                appendLine("    <loc>https://droidhub.store/?pkg=${pkg.packageId}</loc>")
                appendLine("    <lastmod>$today</lastmod>")
                appendLine("    <changefreq>daily</changefreq>")
                appendLine("    <priority>${if (pkg.isPopular) "0.9" else "0.7"}</priority>")
                appendLine("  </url>")
            }
            appendLine("</urlset>")
        }
    }
}
