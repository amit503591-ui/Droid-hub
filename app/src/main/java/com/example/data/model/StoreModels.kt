package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

enum class GdprConsent(val storageValue: String) {
    UNDECIDED("undecided"),
    ACCEPT_ALL("accept_all"),
    ESSENTIAL_ONLY("essential_only");

    companion object {
        fun fromValue(value: String?): GdprConsent =
            entries.firstOrNull { it.storageValue == value } ?: UNDECIDED
    }
}

enum class AppAccentPalette(
    val storageKey: String,
    val displayName: String,
    val swatchLightHex: Long,
    val swatchDarkHex: Long
) {
    EMERALD("emerald", "Emerald", 0xFF00875A, 0xFF00E599),
    OCEAN("ocean", "Ocean Blue", 0xFF0284C7, 0xFF38BDF8),
    VIOLET("violet", "Royal Violet", 0xFF7C3AED, 0xFFA78BFA),
    CORAL("coral", "Sunset Coral", 0xFFEA580C, 0xFFFB923C),
    AMBER("amber", "Amber Gold", 0xFFD97706, 0xFFFBBF24),
    CRIMSON("crimson", "Crimson Rose", 0xFFE11D48, 0xFFFB7185);

    companion object {
        fun fromKey(key: String?): AppAccentPalette =
            entries.firstOrNull { it.storageKey == key } ?: EMERALD
    }
}

enum class MirrorHealthStatus {
    UNCHECKED,
    CHECKING,
    HEALTHY,
    UNREACHABLE
}

data class ApkVersionBuild(
    val versionName: String,
    val versionCode: Int,
    val minAndroid: String,
    val sizeMb: Double,
    val format: String,
    val releaseDate: String,
    val downloadUrl: String,
    val sha256Short: String
)

@Entity(
    tableName = "apk_packages",
    indices = [
        Index(value = ["name"]),
        Index(value = ["category"]),
        Index(value = ["sourceType"]),
        Index(value = ["isPopular"])
    ]
)
data class ApkPackage(
    @PrimaryKey val packageId: String,
    val name: String,
    val developer: String,
    val category: String,
    val description: String,
    val latestVersion: String,
    val sizeMb: Double,
    val minAndroidLabel: String,
    val format: String, // "APK" or "XAPK + OBB"
    val iconUrl: String,
    val primaryDownloadUrl: String,
    val mirrorUrl: String,
    val sourceType: String, // FLAGSHIP, GITHUB, FDROID, FOSS, CLASSIC, REQUESTED
    val repoUrl: String,
    val downloadsCount: Long,
    val rating: Float,
    val isPopular: Boolean,
    val accentStartHex: Long,
    val accentEndHex: Long,
    val updatedAtEpochMs: Long,
    val mirrorStatus: String = MirrorHealthStatus.UNCHECKED.name,
    val mirrorLatencyMs: Int = 0,
    val mirrorHttpCode: Int = 0,
    val mirrorCheckedAtMs: Long = 0L,
    val versionsJson: String = "[]"
) {
    fun parsedVersions(): List<ApkVersionBuild> {
        return try {
            val arr = JSONArray(versionsJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        ApkVersionBuild(
                            versionName = obj.optString("versionName", latestVersion),
                            versionCode = obj.optInt("versionCode", 100),
                            minAndroid = obj.optString("minAndroid", minAndroidLabel),
                            sizeMb = obj.optDouble("sizeMb", sizeMb),
                            format = obj.optString("format", format),
                            releaseDate = obj.optString("releaseDate", "2025-11"),
                            downloadUrl = obj.optString("downloadUrl", primaryDownloadUrl),
                            sha256Short = obj.optString("sha256Short", "9f4b…c2a1")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            listOf(
                ApkVersionBuild(
                    versionName = latestVersion,
                    versionCode = 100,
                    minAndroid = minAndroidLabel,
                    sizeMb = sizeMb,
                    format = format,
                    releaseDate = "2026-01",
                    downloadUrl = primaryDownloadUrl,
                    sha256Short = "a8c2…7e1f"
                )
            )
        }
    }

    fun healthEnum(): MirrorHealthStatus =
        MirrorHealthStatus.entries.firstOrNull { it.name == mirrorStatus } ?: MirrorHealthStatus.UNCHECKED
}

fun List<ApkVersionBuild>.toVersionsJson(): String {
    val arr = JSONArray()
    forEach { build ->
        arr.put(
            JSONObject().apply {
                put("versionName", build.versionName)
                put("versionCode", build.versionCode)
                put("minAndroid", build.minAndroid)
                put("sizeMb", build.sizeMb)
                put("format", build.format)
                put("releaseDate", build.releaseDate)
                put("downloadUrl", build.downloadUrl)
                put("sha256Short", build.sha256Short)
            }
        )
    }
    return arr.toString()
}

@Entity(tableName = "sync_sources")
data class SyncSourceEntity(
    @PrimaryKey val id: String,
    val sourceKind: String, // "GITHUB" or "FDROID"
    val label: String,
    val urlOrPackage: String,
    val lastSyncedAtMs: Long = 0L,
    val lastStatus: String = "Ready to sync",
    val isHealthy: Boolean = true
)

@Entity(tableName = "download_logs")
data class DownloadLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packageId: String,
    val appName: String,
    val versionName: String,
    val sizeMb: Double,
    val format: String,
    val targetUrl: String,
    val downloadedAtMs: Long = System.currentTimeMillis()
)

enum class StandardPage(
    val querySlug: String,
    val title: String,
    val subtitle: String
) {
    DONATE("?page=donate", "Donate & Support", "Support DroidHub via PayPal"),
    ABOUT("?page=about", "About DroidHub", "Zero-login Android APK & XAPK Archive"),
    PRIVACY("?page=privacy", "GDPR & Privacy Policy", "Consent controls & local-first privacy"),
    TERMS("?page=terms", "Terms of Service", "Usage terms & package verification"),
    DMCA("?page=dmca", "DMCA Takedown Policy", "Copyright compliance & rapid removal"),
    CONTACT("?page=contact", "Contact Us", "Developer submissions & support"),
    SITEMAP("?sitemap=1", "SEO & Dynamic XML Sitemap", "WebSite JSON-LD & search indexing")
}
