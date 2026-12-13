package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.GdprConsent
import com.example.data.model.StandardPage
import com.example.ui.components.ApkRequestModal
import com.example.ui.components.AppInspectorModal
import com.example.ui.components.DroidHubHeader
import com.example.ui.components.GdprConsentBottomBar
import com.example.ui.screens.MirrorHealthScreen
import com.example.ui.screens.PagesAndSeoHubScreen
import com.example.ui.screens.StandardPageReaderModal
import com.example.ui.screens.StoreHomeScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.screens.UpstreamSyncScreen
import com.example.ui.theme.DroidHubTheme
import com.example.ui.viewmodel.DroidHubViewModel
import com.example.ui.viewmodel.StoreTab
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                MobileAds.initialize(applicationContext) {}
            } catch (_: Exception) {
                // Keep app resilient if Play Services is unavailable
            }
        }
        setContent {
            val viewModel: DroidHubViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            val accentPalette by viewModel.accentPalette.collectAsStateWithLifecycle()
            DroidHubTheme(darkTheme = isDarkMode, accentPalette = accentPalette) {
                DroidHubAppShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun DroidHubAppShell(viewModel: DroidHubViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val accentPalette by viewModel.accentPalette.collectAsStateWithLifecycle()
    val gdprConsent by viewModel.gdprConsent.collectAsStateWithLifecycle()
    val totalIndexedCount by viewModel.totalIndexedCount.collectAsStateWithLifecycle()
    val popularPackages by viewModel.popularPackages.collectAsStateWithLifecycle()
    val catalogPackages by viewModel.catalogPackages.collectAsStateWithLifecycle()
    val syncedAndRequested by viewModel.syncedAndRequestedPackages.collectAsStateWithLifecycle()
    val mirrorTracked by viewModel.mirrorTrackedPackages.collectAsStateWithLifecycle()
    val syncSources by viewModel.syncSources.collectAsStateWithLifecycle()
    val recentDownloads by viewModel.recentDownloads.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val isScanningMirrors by viewModel.isScanningMirrors.collectAsStateWithLifecycle()
    val scanningPackageId by viewModel.scanningPackageId.collectAsStateWithLifecycle()
    val inspectedPackage by viewModel.inspectedPackage.collectAsStateWithLifecycle()
    val showRequestSheet by viewModel.showRequestSheet.collectAsStateWithLifecycle()
    val activeStandardPage by viewModel.activeStandardPage.collectAsStateWithLifecycle()
    val seoJsonLd by viewModel.seoJsonLd.collectAsStateWithLifecycle()
    val xmlSitemap by viewModel.xmlSitemap.collectAsStateWithLifecycle()
    val updateReport by viewModel.updateReport.collectAsStateWithLifecycle()
    val isCheckingUpdates by viewModel.isCheckingUpdates.collectAsStateWithLifecycle()
    val installedStatusByPackageId by viewModel.installedStatusByPackageId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val pendingUpdatesCount = updateReport.updatesAvailable.size

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // System back button returns to main Store tab from secondary tabs
    if (activeTab != StoreTab.STORE) {
        BackHandler {
            viewModel.selectTab(StoreTab.STORE)
        }
    }

    val navItems = remember {
        listOf(
            Triple(StoreTab.STORE, "Store", Icons.Filled.Storefront to Icons.Outlined.Storefront),
            Triple(StoreTab.UPDATES, "Updates", Icons.Filled.SystemUpdate to Icons.Outlined.SystemUpdate),
            Triple(StoreTab.SYNC, "Sync", Icons.Filled.CloudSync to Icons.Outlined.CloudSync),
            Triple(StoreTab.MIRRORS, "Mirrors", Icons.Filled.Radar to Icons.Outlined.Radar),
            Triple(StoreTab.PAGES, "Pages", Icons.Filled.Policy to Icons.Outlined.Policy)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                DroidHubHeader(
                    totalIndexedCount = totalIndexedCount,
                    isDarkMode = isDarkMode,
                    accentPalette = accentPalette,
                    isRefreshing = isRefreshing || isCheckingUpdates,
                    onToggleTheme = viewModel::toggleDarkMode,
                    onSelectPalette = viewModel::selectAccentPalette,
                    onRefreshSync = viewModel::pullToRefreshSync,
                    onRequestApk = viewModel::openRequestSheet,
                    onOpenDonate = { viewModel.openStandardPage(StandardPage.DONATE) },
                    modifier = Modifier.statusBarsPadding()
                )
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (gdprConsent == GdprConsent.UNDECIDED) {
                        GdprConsentBottomBar(
                            onAcceptAll = { viewModel.setGdprConsent(GdprConsent.ACCEPT_ALL) },
                            onEssentialOnly = { viewModel.setGdprConsent(GdprConsent.ESSENTIAL_ONLY) },
                            onOpenPrivacyPolicy = { viewModel.openStandardPage(StandardPage.PRIVACY) },
                            modifier = if (useNavigationRail) Modifier.navigationBarsPadding() else Modifier
                        )
                    }
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navItems.forEach { (tab, label, icons) ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        if (tab == StoreTab.UPDATES && pendingUpdatesCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge { Text(pendingUpdatesCount.toString()) }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) icons.first else icons.second,
                                                    contentDescription = label
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) icons.first else icons.second,
                                                contentDescription = label
                                            )
                                        }
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    if (tab == StoreTab.UPDATES && pendingUpdatesCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text(pendingUpdatesCount.toString()) }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) icons.first else icons.second,
                                                contentDescription = label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    }
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)

                    when (activeTab) {
                        StoreTab.STORE -> StoreHomeScreen(
                            totalIndexedCount = totalIndexedCount,
                            popularPackages = popularPackages,
                            catalogPackages = catalogPackages,
                            installedStatusByPackageId = installedStatusByPackageId,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            isRefreshing = isRefreshing,
                            gdprConsent = gdprConsent,
                            onRefresh = viewModel::pullToRefreshSync,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectCategory = viewModel::selectCategory,
                            onInspectPackage = viewModel::openInspector,
                            onDirectDownload = viewModel::downloadBuild,
                            onLoadMore = viewModel::loadMorePackages,
                            onRequestApk = viewModel::openRequestSheet,
                            onOpenPage = viewModel::openStandardPage,
                            modifier = contentModifier
                        )

                        StoreTab.UPDATES -> UpdatesScreen(
                            report = updateReport,
                            isChecking = isCheckingUpdates,
                            gdprConsent = gdprConsent,
                            onCheckForUpdates = { viewModel.checkForDeviceUpdates(syncUpstreamFirst = true) },
                            onInspectPackage = viewModel::openInspector,
                            onDirectDownload = viewModel::downloadBuild,
                            onIndexDeviceApp = viewModel::indexDeviceApp,
                            modifier = contentModifier
                        )

                        StoreTab.SYNC -> UpstreamSyncScreen(
                            syncSources = syncSources,
                            syncedPackages = syncedAndRequested,
                            recentDownloads = recentDownloads,
                            isSyncing = isRefreshing,
                            onSyncAll = viewModel::pullToRefreshSync,
                            onAddCustomSource = viewModel::addAndSyncCustomSource,
                            onInspectPackage = viewModel::openInspector,
                            onDirectDownload = viewModel::downloadBuild,
                            modifier = contentModifier
                        )

                        StoreTab.MIRRORS -> MirrorHealthScreen(
                            packages = mirrorTracked,
                            isScanningAll = isScanningMirrors,
                            scanningPackageId = scanningPackageId,
                            onScanAll = viewModel::scanAllMirrors,
                            onScanSingle = viewModel::scanSingleMirror,
                            onUpdateMirrorUrl = viewModel::updateMirrorUrl,
                            onInspectPackage = viewModel::openInspector,
                            modifier = contentModifier
                        )

                        StoreTab.PAGES -> PagesAndSeoHubScreen(
                            totalIndexedCount = totalIndexedCount,
                            isDarkMode = isDarkMode,
                            accentPalette = accentPalette,
                            gdprConsent = gdprConsent,
                            onToggleTheme = viewModel::toggleDarkMode,
                            onSelectPalette = viewModel::selectAccentPalette,
                            onOpenPage = viewModel::openStandardPage,
                            onUpdateGdpr = viewModel::setGdprConsent,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    inspectedPackage?.let { pkg ->
        AppInspectorModal(
            pkg = pkg,
            installedStatus = installedStatusByPackageId[pkg.packageId],
            gdprConsent = gdprConsent,
            isScanningThisMirror = scanningPackageId == pkg.packageId,
            onDismiss = viewModel::closeInspector,
            onDownloadBuild = viewModel::downloadBuild,
            onCheckMirror = viewModel::scanSingleMirror,
            onCopiedPackageId = viewModel::notifyMessage
        )
    }

    if (showRequestSheet) {
        ApkRequestModal(
            onDismiss = viewModel::closeRequestSheet,
            onSubmitRequest = viewModel::submitApkRequest
        )
    }

    activeStandardPage?.let { page ->
        StandardPageReaderModal(
            page = page,
            totalIndexedCount = totalIndexedCount,
            gdprConsent = gdprConsent,
            seoJsonLd = seoJsonLd,
            xmlSitemap = xmlSitemap,
            onDismiss = viewModel::closeStandardPage,
            onUpdateGdpr = viewModel::setGdprConsent,
            onDonatePayPal = viewModel::donateViaPayPal,
            onNotify = viewModel::notifyMessage
        )
    }
}
