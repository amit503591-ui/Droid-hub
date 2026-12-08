package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ApkPackage
import com.example.data.model.ApkVersionBuild
import com.example.data.model.DownloadLogEntity
import com.example.data.model.MirrorHealthStatus
import com.example.data.model.SyncSourceEntity
import com.example.ui.components.AppThumbnailBadge

@Composable
fun UpstreamSyncScreen(
    syncSources: List<SyncSourceEntity>,
    syncedPackages: List<ApkPackage>,
    recentDownloads: List<DownloadLogEntity>,
    isSyncing: Boolean,
    onSyncAll: () -> Unit,
    onAddCustomSource: (input: String, kind: String) -> Unit,
    onInspectPackage: (ApkPackage) -> Unit,
    onDirectDownload: (ApkPackage, ApkVersionBuild) -> Unit,
    modifier: Modifier = Modifier
) {
    var sourceInput by remember { mutableStateOf("") }
    var selectedKind by remember { mutableStateOf("GITHUB") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("upstream_sync_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "sync_header_card") {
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
                                imageVector = Icons.Filled.CloudSync,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "GitHub Releases & F-Droid Sync",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Text(
                        text = "Pull latest signed APKs directly from GitHub repositories (github.com/owner/repo) or F-Droid API v1 without login.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedKind == "GITHUB",
                            onClick = { selectedKind = "GITHUB" },
                            label = { Text("GitHub Repo") }
                        )
                        FilterChip(
                            selected = selectedKind == "FDROID",
                            onClick = { selectedKind = "FDROID" },
                            label = { Text("F-Droid Package") }
                        )
                    }

                    OutlinedTextField(
                        value = sourceInput,
                        onValueChange = { sourceInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_sync_input"),
                        placeholder = {
                            Text(
                                if (selectedKind == "GITHUB") {
                                    "https://github.com/owner/repo"
                                } else {
                                    "e.g. org.schabi.newpipe"
                                }
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (sourceInput.isNotBlank()) {
                                    onAddCustomSource(sourceInput, selectedKind)
                                    sourceInput = ""
                                }
                            },
                            enabled = !isSyncing && sourceInput.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_custom_sync_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AddLink, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add & Sync")
                        }
                        OutlinedButton(
                            onClick = onSyncAll,
                            enabled = !isSyncing,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sync_all_sources_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSyncing) "Syncing…" else "Sync All (${syncSources.size})")
                        }
                    }
                }
            }
        }

        item(key = "configured_sources_title") {
            Text(
                text = "Configured Upstream Repositories",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(syncSources, key = { it.id }) { source ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (source.isHealthy) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = if (source.isHealthy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = source.label,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = source.sourceKind,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = source.urlOrPackage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = source.lastStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (syncedPackages.isNotEmpty()) {
            item(key = "synced_apps_title") {
                Text(
                    text = "Synced & Requested Releases (${syncedPackages.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(syncedPackages.take(12), key = { "sync_pkg_${it.packageId}" }) { pkg ->
                AppCatalogRowCard(
                    pkg = pkg,
                    onInspect = { onInspectPackage(pkg) },
                    onDirectDownload = { onDirectDownload(pkg, pkg.parsedVersions().first()) }
                )
            }
        }

        if (recentDownloads.isNotEmpty()) {
            item(key = "recent_downloads_title") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Recent Direct Downloads",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            items(recentDownloads.take(8), key = { "dl_${it.id}" }) { log ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${log.appName} v${log.versionName}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = log.packageId,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${log.format} • ${log.sizeMb} MB",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MirrorHealthScreen(
    packages: List<ApkPackage>,
    isScanningAll: Boolean,
    scanningPackageId: String?,
    onScanAll: () -> Unit,
    onScanSingle: (ApkPackage) -> Unit,
    onUpdateMirrorUrl: (packageId: String, newUrl: String) -> Unit,
    onInspectPackage: (ApkPackage) -> Unit,
    modifier: Modifier = Modifier
) {
    val healthyCount = packages.count { it.healthEnum() == MirrorHealthStatus.HEALTHY }
    val unreachableCount = packages.count { it.healthEnum() == MirrorHealthStatus.UNREACHABLE }
    val uncheckedCount = packages.size - healthyCount - unreachableCount

    var editingPackage by remember { mutableStateOf<ApkPackage?>(null) }
    var editedUrl by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("mirror_health_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "mirror_dashboard") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Radar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "External Mirror Health Checker",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "Scans external CDN mirror URLs and GitHub/F-Droid endpoints with real HTTP HEAD/Range checks to detect healthy vs. unreachable links.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MirrorStatPill("Healthy", healthyCount, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        MirrorStatPill("Unreachable", unreachableCount, MaterialTheme.colorScheme.error, Modifier.weight(1f))
                        MirrorStatPill("Unchecked", uncheckedCount, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                    }

                    Button(
                        onClick = onScanAll,
                        enabled = !isScanningAll,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("scan_all_mirrors_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isScanningAll) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scanning CDN Mirrors…")
                        } else {
                            Icon(Icons.Filled.HealthAndSafety, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan All External Mirrors Now")
                        }
                    }
                }
            }
        }

        items(packages, key = { "mirror_${it.packageId}" }) { pkg ->
            val health = pkg.healthEnum()
            val isScanningThis = scanningPackageId == pkg.packageId
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    when (health) {
                        MirrorHealthStatus.HEALTHY -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        MirrorHealthStatus.UNREACHABLE -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppThumbnailBadge(pkg = pkg, size = 44.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pkg.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pkg.mirrorUrl.ifBlank { pkg.primaryDownloadUrl },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when {
                                isScanningThis -> "Checking endpoint…"
                                health == MirrorHealthStatus.HEALTHY -> "HEALTHY • HTTP ${pkg.mirrorHttpCode} • ${pkg.mirrorLatencyMs}ms"
                                health == MirrorHealthStatus.UNREACHABLE -> "UNREACHABLE • HTTP ${pkg.mirrorHttpCode}"
                                else -> "UNCHECKED • Tap Ping"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                isScanningThis -> MaterialTheme.colorScheme.secondary
                                health == MirrorHealthStatus.HEALTHY -> MaterialTheme.colorScheme.primary
                                health == MirrorHealthStatus.UNREACHABLE -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    IconButton(
                        onClick = {
                            editingPackage = pkg
                            editedUrl = pkg.mirrorUrl.ifBlank { pkg.primaryDownloadUrl }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit mirror URL",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { onScanSingle(pkg) },
                        enabled = !isScanningThis && !isScanningAll,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isScanningThis) "…" else "Ping")
                    }
                }
            }
        }
    }

    editingPackage?.let { target ->
        AlertDialog(
            onDismissRequest = { editingPackage = null },
            title = { Text("Attach Custom Mirror URL") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter an external HTTPS CDN mirror URL for ${target.name}:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = editedUrl,
                        onValueChange = { editedUrl = it },
                        singleLine = true,
                        placeholder = { Text("https://cdn.example.org/app.apk") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateMirrorUrl(target.packageId, editedUrl)
                        editingPackage = null
                    }
                ) {
                    Text("Save Mirror")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPackage = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MirrorStatPill(
    label: String,
    count: Int,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
