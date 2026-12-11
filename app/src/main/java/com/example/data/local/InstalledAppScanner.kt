package com.example.data.local

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.example.data.model.ApkPackage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DeviceInstalledApp(
    val packageId: String,
    val label: String,
    val installedVersionName: String,
    val installedVersionCode: Long,
    val isSystemApp: Boolean
)

data class InstalledAppUpdateItem(
    val apkPackage: ApkPackage,
    val installedVersionName: String,
    val installedVersionCode: Long,
    val hasUpdate: Boolean
)

data class DeviceUpdateReport(
    val updatesAvailable: List<InstalledAppUpdateItem> = emptyList(),
    val upToDateApps: List<InstalledAppUpdateItem> = emptyList(),
    val unindexedDeviceApps: List<DeviceInstalledApp> = emptyList(),
    val totalInstalledScanned: Int = 0,
    val lastScannedAtMs: Long = 0L
)

class InstalledAppScanner(private val context: Context) {

    /**
     * Scans launchable apps installed on the device using standard PackageManager
     * <queries> visibility (zero QUERY_ALL_PACKAGES permission required) and compares
     * versions against matching DroidHub catalog entries.
     */
    suspend fun scanInstalledApps(
        catalogLookup: suspend (List<String>) -> List<ApkPackage>,
        extraKnownPackageIds: List<String> = emptyList()
    ): DeviceUpdateReport = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val discovered = LinkedHashMap<String, DeviceInstalledApp>()

        // 1. Query launchable apps via ACTION_MAIN + CATEGORY_LAUNCHER
        try {
            val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }

            for (ri in resolveInfos) {
                val pkgName = ri.activityInfo?.packageName ?: continue
                if (pkgName == context.packageName || discovered.containsKey(pkgName)) continue
                readPackageInfo(pm, pkgName)?.let { app ->
                    discovered[pkgName] = app
                }
            }
        } catch (_: Exception) {
            // Gracefully fall back to explicit package lookup below
        }

        // 2. Also probe explicit tracked package IDs declared in <queries> (e.g. synced repos & flagships)
        for (pkgId in extraKnownPackageIds) {
            if (pkgId == context.packageName || discovered.containsKey(pkgId)) continue
            readPackageInfo(pm, pkgId)?.let { app ->
                discovered[pkgId] = app
            }
        }

        if (discovered.isEmpty()) {
            return@withContext DeviceUpdateReport(
                totalInstalledScanned = 0,
                lastScannedAtMs = System.currentTimeMillis()
            )
        }

        // 3. Match discovered packages against Room catalog in chunks
        val matchedCatalog = mutableMapOf<String, ApkPackage>()
        discovered.keys.toList().chunked(400).forEach { chunk ->
            catalogLookup(chunk).forEach { pkg ->
                matchedCatalog[pkg.packageId] = pkg
            }
        }

        val updatesAvailable = mutableListOf<InstalledAppUpdateItem>()
        val upToDate = mutableListOf<InstalledAppUpdateItem>()
        val unindexed = mutableListOf<DeviceInstalledApp>()

        for ((pkgId, installed) in discovered) {
            val storePkg = matchedCatalog[pkgId]
            if (storePkg != null) {
                val isNewer = isStoreVersionNewer(
                    installedVersion = installed.installedVersionName,
                    storeVersion = storePkg.latestVersion
                )
                val item = InstalledAppUpdateItem(
                    apkPackage = storePkg,
                    installedVersionName = installed.installedVersionName,
                    installedVersionCode = installed.installedVersionCode,
                    hasUpdate = isNewer
                )
                if (isNewer) {
                    updatesAvailable.add(item)
                } else {
                    upToDate.add(item)
                }
            } else if (!installed.isSystemApp) {
                unindexed.add(installed)
            }
        }

        DeviceUpdateReport(
            updatesAvailable = updatesAvailable.sortedByDescending { it.apkPackage.downloadsCount },
            upToDateApps = upToDate.sortedBy { it.apkPackage.name.lowercase() },
            unindexedDeviceApps = unindexed.sortedBy { it.label.lowercase() }.take(30),
            totalInstalledScanned = discovered.size,
            lastScannedAtMs = System.currentTimeMillis()
        )
    }

    private fun readPackageInfo(pm: PackageManager, packageId: String): DeviceInstalledApp? {
        return try {
            val info: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageId, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageId, 0)
            }
            val appInfo = info.applicationInfo
            val label = appInfo?.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() }
                ?: packageId.substringAfterLast('.')
            val versionName = info.versionName?.takeIf { it.isNotBlank() } ?: "1.0"
            val versionCode = PackageInfoCompat.getLongVersionCode(info)
            val isSystem = appInfo != null &&
                ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) &&
                ((appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0)

            DeviceInstalledApp(
                packageId = packageId,
                label = label,
                installedVersionName = versionName,
                installedVersionCode = versionCode,
                isSystemApp = isSystem
            )
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        /**
         * Compares semantic version strings (e.g. "2.25.1" vs "2.26.4.18", "v1.4.2" vs "1.4.0").
         * Returns true when [storeVersion] is strictly newer than [installedVersion].
         */
        fun isStoreVersionNewer(installedVersion: String, storeVersion: String): Boolean {
            val installedParts = extractNumericSegments(installedVersion)
            val storeParts = extractNumericSegments(storeVersion)
            if (installedParts.isEmpty() || storeParts.isEmpty()) {
                return storeVersion.trim() != installedVersion.trim()
            }
            val maxLen = maxOf(installedParts.size, storeParts.size)
            for (i in 0 until maxLen) {
                val inst = installedParts.getOrElse(i) { 0L }
                val store = storeParts.getOrElse(i) { 0L }
                if (store > inst) return true
                if (store < inst) return false
            }
            return false
        }

        private fun extractNumericSegments(version: String): List<Long> {
            val cleaned = version.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('-')
                .substringBefore('+')
            return cleaned.split('.', '_')
                .mapNotNull { seg ->
                    val digits = seg.takeWhile { it.isDigit() }
                    digits.toLongOrNull()
                }
        }
    }
}
