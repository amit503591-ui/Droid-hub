package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DeviceInstalledApp
import com.example.data.local.DeviceUpdateReport
import com.example.data.local.DroidHubDatabase
import com.example.data.local.InstalledAppUpdateItem
import com.example.data.local.PreferencesStore
import com.example.data.model.ApkPackage
import com.example.data.model.ApkVersionBuild
import com.example.data.model.AppAccentPalette
import com.example.data.model.DownloadLogEntity
import com.example.data.model.GdprConsent
import com.example.data.model.StandardPage
import com.example.data.model.SyncSourceEntity
import com.example.data.remote.UpstreamSyncService
import com.example.data.repository.DroidHubRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StoreTab {
    STORE,
    UPDATES,
    SYNC,
    MIRRORS,
    PAGES
}

@OptIn(ExperimentalCoroutinesApi::class)
class DroidHubViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DroidHubRepository = DroidHubRepository(
        context = application.applicationContext,
        dao = DroidHubDatabase.getInstance(application).dao(),
        prefs = PreferencesStore(application),
        syncService = UpstreamSyncService()
    )

    private val _activeTab = MutableStateFlow(StoreTab.STORE)
    val activeTab: StateFlow<StoreTab> = _activeTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _pageLimit = MutableStateFlow(60)
    val pageLimit: StateFlow<Int> = _pageLimit.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isScanningMirrors = MutableStateFlow(false)
    val isScanningMirrors: StateFlow<Boolean> = _isScanningMirrors.asStateFlow()

    private val _scanningPackageId = MutableStateFlow<String?>(null)
    val scanningPackageId: StateFlow<String?> = _scanningPackageId.asStateFlow()

    private val _inspectedPackage = MutableStateFlow<ApkPackage?>(null)
    val inspectedPackage: StateFlow<ApkPackage?> = _inspectedPackage.asStateFlow()

    private val _showRequestSheet = MutableStateFlow(false)
    val showRequestSheet: StateFlow<Boolean> = _showRequestSheet.asStateFlow()

    private val _activeStandardPage = MutableStateFlow<StandardPage?>(null)
    val activeStandardPage: StateFlow<StandardPage?> = _activeStandardPage.asStateFlow()

    private val _seoJsonLd = MutableStateFlow("")
    val seoJsonLd: StateFlow<String> = _seoJsonLd.asStateFlow()

    private val _xmlSitemap = MutableStateFlow("")
    val xmlSitemap: StateFlow<String> = _xmlSitemap.asStateFlow()

    private val _updateReport = MutableStateFlow(DeviceUpdateReport())
    val updateReport: StateFlow<DeviceUpdateReport> = _updateReport.asStateFlow()

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    val installedStatusByPackageId: StateFlow<Map<String, InstalledAppUpdateItem>> =
        _updateReport.map { report ->
            (report.updatesAvailable + report.upToDateApps).associateBy { it.apkPackage.packageId }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val isDarkMode: StateFlow<Boolean> = repository.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val accentPalette: StateFlow<AppAccentPalette> = repository.accentPalette
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppAccentPalette.EMERALD)

    val gdprConsent: StateFlow<GdprConsent> = repository.gdprConsent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GdprConsent.UNDECIDED)

    val lastSyncEpochMs: StateFlow<Long> = repository.lastSyncEpochMs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val totalIndexedCount: StateFlow<Int> = repository.totalCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5048)

    val popularPackages: StateFlow<List<ApkPackage>> = repository.popularPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncedAndRequestedPackages: StateFlow<List<ApkPackage>> = repository.syncedAndRequestedPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mirrorTrackedPackages: StateFlow<List<ApkPackage>> = repository.mirrorTrackedPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncSources: StateFlow<List<SyncSourceEntity>> = repository.syncSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentDownloads: StateFlow<List<DownloadLogEntity>> = repository.recentDownloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val catalogPackages: StateFlow<List<ApkPackage>> = combine(
        _searchQuery,
        _selectedCategory,
        _pageLimit
    ) { query, cat, limit ->
        Triple(query, cat, limit)
    }.flatMapLatest { (query, cat, limit) ->
        repository.searchPackages(query, cat, limit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshSeoArtifacts()
            // Initial fast local scan of installed apps on device
            _updateReport.value = repository.checkInstalledAppUpdates(syncUpstreamFirst = false)
            // Non-blocking live sync of user's GitHub repos & F-Droid on launch, then re-check updates
            repository.syncAllUpstreamSources()
            _updateReport.value = repository.checkInstalledAppUpdates(syncUpstreamFirst = false)
        }
    }

    fun selectTab(tab: StoreTab) {
        _activeTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        _pageLimit.value = 60
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        _pageLimit.value = 60
    }

    fun loadMorePackages() {
        _pageLimit.value = (_pageLimit.value + 60).coerceAtMost(500)
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.setDarkMode(!isDarkMode.value)
        }
    }

    fun selectAccentPalette(palette: AppAccentPalette) {
        viewModelScope.launch {
            repository.setAccentPalette(palette)
            _snackbarEvents.tryEmit("Theme color set to ${palette.displayName}")
        }
    }

    fun donateViaPayPal(amountUsd: String) {
        val status = repository.openPayPalDonation(amountUsd)
        _snackbarEvents.tryEmit(status)
    }

    fun setGdprConsent(consent: GdprConsent) {
        viewModelScope.launch {
            repository.setGdprConsent(consent)
            val msg = if (consent == GdprConsent.ACCEPT_ALL) {
                "GDPR preference saved: Personalized Google AdMob banners enabled"
            } else {
                "GDPR preference saved: Non-personalized AdMob & essential storage only"
            }
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun pullToRefreshSync() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            val summary = repository.syncAllUpstreamSources()
            _updateReport.value = repository.checkInstalledAppUpdates(syncUpstreamFirst = false)
            refreshSeoArtifacts()
            _isRefreshing.value = false
            _snackbarEvents.tryEmit(summary)
        }
    }

    fun checkForDeviceUpdates(syncUpstreamFirst: Boolean = true) {
        if (_isCheckingUpdates.value) return
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            val report = repository.checkInstalledAppUpdates(syncUpstreamFirst = syncUpstreamFirst)
            _updateReport.value = report
            _isCheckingUpdates.value = false
            val msg = when {
                report.updatesAvailable.isNotEmpty() ->
                    "Found ${report.updatesAvailable.size} update(s) across ${report.totalInstalledScanned} installed apps"
                report.totalInstalledScanned > 0 ->
                    "All ${report.upToDateApps.size} tracked apps are up to date (${report.totalInstalledScanned} scanned)"
                else ->
                    "Device scan completed"
            }
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun indexDeviceApp(deviceApp: DeviceInstalledApp) {
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            val (added, message) = repository.indexInstalledDeviceApp(deviceApp)
            _updateReport.value = repository.checkInstalledAppUpdates(syncUpstreamFirst = false)
            _isCheckingUpdates.value = false
            _snackbarEvents.tryEmit(message)
            if (added != null) {
                _inspectedPackage.value = added
            }
        }
    }

    fun addAndSyncCustomSource(input: String, kind: String) {
        viewModelScope.launch {
            _isRefreshing.value = true
            val (_, msg) = repository.syncCustomSource(input, kind)
            _isRefreshing.value = false
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun openInspector(pkg: ApkPackage) {
        _inspectedPackage.value = pkg
    }

    fun closeInspector() {
        _inspectedPackage.value = null
    }

    fun openRequestSheet() {
        _showRequestSheet.value = true
    }

    fun closeRequestSheet() {
        _showRequestSheet.value = false
    }

    fun openStandardPage(page: StandardPage) {
        _activeStandardPage.value = page
        if (page == StandardPage.SITEMAP) {
            viewModelScope.launch { refreshSeoArtifacts() }
        }
    }

    fun closeStandardPage() {
        _activeStandardPage.value = null
    }

    fun submitApkRequest(
        appName: String,
        packageId: String,
        category: String,
        format: String,
        repoOrMirrorUrl: String,
        notes: String
    ) {
        viewModelScope.launch {
            _isRefreshing.value = true
            val (added, message) = repository.submitAndAutoAddApkRequest(
                appName = appName,
                packageIdInput = packageId,
                category = category,
                format = format,
                repoOrMirrorInput = repoOrMirrorUrl,
                notes = notes
            )
            _isRefreshing.value = false
            _snackbarEvents.tryEmit(message)
            if (added != null) {
                _showRequestSheet.value = false
                _activeTab.value = StoreTab.STORE
                _selectedCategory.value = "All"
                _searchQuery.value = ""
                _inspectedPackage.value = added
            }
        }
    }

    fun downloadBuild(pkg: ApkPackage, build: ApkVersionBuild) {
        viewModelScope.launch {
            val status = repository.triggerDirectDownload(pkg, build)
            _snackbarEvents.tryEmit(status)
        }
    }

    fun scanSingleMirror(pkg: ApkPackage) {
        viewModelScope.launch {
            _scanningPackageId.value = pkg.packageId
            val result = repository.scanMirrorForPackage(pkg)
            _scanningPackageId.value = null
            _snackbarEvents.tryEmit("${pkg.name}: ${result.message}")
            // Refresh inspected package if open
            if (_inspectedPackage.value?.packageId == pkg.packageId) {
                _inspectedPackage.value = _inspectedPackage.value?.copy(
                    mirrorStatus = result.status.name,
                    mirrorLatencyMs = result.latencyMs,
                    mirrorHttpCode = result.httpCode,
                    mirrorCheckedAtMs = System.currentTimeMillis()
                )
            }
        }
    }

    fun scanAllMirrors() {
        if (_isScanningMirrors.value) return
        viewModelScope.launch {
            _isScanningMirrors.value = true
            val targets = mirrorTrackedPackages.value.take(15)
            var healthy = 0
            for (pkg in targets) {
                _scanningPackageId.value = pkg.packageId
                val res = repository.scanMirrorForPackage(pkg)
                if (res.status.name == "HEALTHY") healthy++
            }
            _scanningPackageId.value = null
            _isScanningMirrors.value = false
            _snackbarEvents.tryEmit("Mirror scan complete: $healthy/${targets.size} healthy mirrors")
        }
    }

    fun updateMirrorUrl(packageId: String, newUrl: String) {
        viewModelScope.launch {
            val ok = repository.updatePackageMirrorUrl(packageId, newUrl)
            if (ok) {
                _snackbarEvents.tryEmit("Updated external mirror URL")
            } else {
                _snackbarEvents.tryEmit("Invalid mirror URL: must be a public https:// address")
            }
        }
    }

    fun notifyMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private suspend fun refreshSeoArtifacts() {
        _seoJsonLd.value = repository.generateWebsiteJsonLd()
        _xmlSitemap.value = repository.generateDynamicXmlSitemap()
    }
}
