package com.nuvio.app.features.settings

import com.nuvio.app.tvScrollContainer
import com.nuvio.app.LocalStudio
import com.nuvio.app.StudioWindow
import com.nuvio.app.ShieldTabs
import com.nuvio.app.settingsTabs
import com.nuvio.app.LocalSectionName
import com.nuvio.app.sidebar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.nuvio.app.StudioInspector
import com.nuvio.app.StudioEditor
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight

import com.nuvio.app.tvControl
import com.nuvio.app.tvCategory
import androidx.compose.ui.focus.focusRequester

import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.RectangleShape
import com.nuvio.app.core.ui.background.appGlassBackdrop
import com.nuvio.app.features.whatsnew.WhatsNewSettingsScreen
import com.nuvio.app.navigation.LocalUseNativeNavigation
import com.nuvio.app.core.build.AppFeaturePolicy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.LocalScreenActive
import com.nuvio.app.core.ui.ScreenActivityEffect
import com.nuvio.app.core.ui.AppTheme
import com.nuvio.app.core.ui.LocalNuvioBottomNavigationOverlayPadding
import com.nuvio.app.core.ui.NuvioReorderableLazyColumn
import com.nuvio.app.core.ui.NuvioScreen
import com.nuvio.app.core.ui.NuvioScreenHeader
import com.nuvio.app.core.ui.PlatformBackHandler
import com.nuvio.app.core.ui.isLiquidGlassNativeTabBarSupported
import com.nuvio.app.features.addons.AddonListRow
import com.nuvio.app.features.addons.AddonRepository
import com.nuvio.app.features.details.MetaScreenSettingsRepository
import com.nuvio.app.features.details.MetaScreenSettingsUiState
import com.nuvio.app.core.ui.PosterCardStyleRepository
import com.nuvio.app.core.ui.PosterCardStyleUiState
import com.nuvio.app.features.collection.CollectionRepository
import com.nuvio.app.features.addons.enabledAddons
import com.nuvio.app.features.addons.firstEnabledManifestError
import com.nuvio.app.features.addons.hasPendingEnabledManifests
import com.nuvio.app.features.addons.isWaitingForFirstEnabledManifest
import com.nuvio.app.features.addons.rememberAddonListRows
import com.nuvio.app.features.debrid.DebridSettings
import com.nuvio.app.features.debrid.DebridSettingsRepository
import com.nuvio.app.features.home.HomeCatalogSettingsItem
import com.nuvio.app.features.home.HomeCatalogSettingsRepository
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.buildAddonCatalogRefreshSignature
import com.nuvio.app.features.livetv.LiveTvRepository
import com.nuvio.app.features.mdblist.MdbListSettings
import com.nuvio.app.features.mdblist.MdbListSettingsRepository
import com.nuvio.app.features.mdblist.MdbListTracker
import com.nuvio.app.features.notifications.EpisodeReleaseNotificationsRepository
import com.nuvio.app.features.notifications.EpisodeReleaseNotificationsUiState

import com.nuvio.app.features.profiles.ProfileRepository
import com.nuvio.app.features.simkl.SimklAuthRepository
import com.nuvio.app.features.simkl.SimklAuthUiState
import com.nuvio.app.features.trakt.TraktAuthUiState
import com.nuvio.app.features.trakt.TraktAuthRepository
import com.nuvio.app.features.trakt.TraktCommentsSettings
import com.nuvio.app.features.tracking.TrackingSettingsRepository
import com.nuvio.app.features.tracking.TrackingSettingsUiState
import com.nuvio.app.features.tmdb.TmdbSettings
import com.nuvio.app.features.details.OmdbSettingsRepository
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import com.nuvio.app.features.usenet.UsenetRepository
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesRepository
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesUiState
import com.nuvio.app.features.party.PartyRepository
import com.nuvio.app.features.p2p.P2pSettingsRepository
import com.nuvio.app.isIos
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.compose_settings_page_root
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource


@Composable
private fun watchPartyRow(onClick: () -> Unit): (() -> Unit)? {
    val available by PartyRepository.available.collectAsStateWithLifecycle()
    return onClick.takeIf { available }
}

private fun SettingsPage.isEnabledByPolicy(): Boolean =
    when (this) {
        SettingsPage.SupportersContributors -> AppFeaturePolicy.supportersContributorsPageEnabled
        SettingsPage.PlaybackP2p -> P2pSettingsRepository.isVisible
        SettingsPage.Usenet, SettingsPage.UsenetSorting, SettingsPage.UsenetFilters, SettingsPage.UsenetSortPriority,
        SettingsPage.UsenetDiagnostics, SettingsPage.UsenetStats ->
            UsenetRepository.isSupported
        SettingsPage.PlaybackBuffer -> !isIos
        else -> true
    }

@Composable
private fun settingsPageTitles(): Map<SettingsPage, String> {
    val titles = mutableMapOf<SettingsPage, String>()
    for (page in SettingsPage.entries) {
        titles[page] = stringResource(page.titleRes)
    }
    return titles
}

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    rootActionRequests: Flow<Unit> = emptyFlow(),
    initialPageName: String = SettingsPage.Root.name,
    requestedPageName: String? = null,
    onRequestedPageConsumed: () -> Unit = {},
    rootActionsEnabled: Boolean = true,
    isSelectedTab: Boolean = true,
    onNavigatePage: ((pageName: String, title: String) -> Unit)? = null,
    onExternalBack: (() -> Unit)? = null,
    showInternalHeader: Boolean = true,
    onSwitchProfile: (() -> Unit)? = null,
    onEditProfile: (() -> Unit)? = null,
    onPosterClick: ((MetaPreview) -> Unit)? = null,
    onHomescreenClick: () -> Unit = {},
    onCatalogsClick: () -> Unit = {},
    onMetaScreenClick: () -> Unit = {},
    onContinueWatchingClick: () -> Unit = {},
    onAddonsClick: () -> Unit = {},
    onPluginsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onSupportersContributorsClick: () -> Unit = {},
    onLicensesAttributionsClick: () -> Unit = {},
    onWhatsNewClick: () -> Unit = {},
    onCheckForUpdatesClick: (() -> Unit)? = null,
    onTestUpdateBannerClick: (() -> Unit)? = null,
    onCollectionsClick: () -> Unit = {},
    onWatchPartyClick: () -> Unit = {},
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val screenActive = LocalScreenActive.current
        val pageStateHolder = rememberSaveableStateHolder()

        val selectedTheme by remember {
            ThemeSettingsRepository.ensureLoaded()
            ThemeSettingsRepository.selectedTheme
        }.collectAsStateWithLifecycle()
        val amoledEnabled by remember { ThemeSettingsRepository.amoledEnabled }.collectAsStateWithLifecycle()
        val liquidGlassNativeTabBarSupported = remember {
            isLiquidGlassNativeTabBarSupported()
        }
        val selectedAppLanguage by remember { ThemeSettingsRepository.selectedAppLanguage }.collectAsStateWithLifecycle()
        val shieldSettings = com.nuvio.app.LocalShieldNavigation.current
        val appIconState by remember(shieldSettings) {
            if (!shieldSettings) AppIconRepository.ensureLoaded()
            AppIconRepository.state
        }.collectAsStateWithLifecycle()
        val appIconScope = rememberCoroutineScope()
        val onAppIconSelected: (AppIconOption) -> Unit = { icon ->
            appIconScope.launch { AppIconRepository.select(icon) }
        }
        val tmdbSettings by remember {
            TmdbSettingsRepository.ensureLoaded()
            TmdbSettingsRepository.uiState
        }.collectAsStateWithLifecycle()
        val omdbApiKey by remember {
            OmdbSettingsRepository.ensureLoaded()
            OmdbSettingsRepository.apiKey
        }.collectAsStateWithLifecycle()
        val mdbListSettings by remember {
            MdbListSettingsRepository.ensureLoaded()
            MdbListSettingsRepository.uiState
        }.collectAsStateWithLifecycle()
        val debridSettings by remember {
            DebridSettingsRepository.ensureLoaded()
            DebridSettingsRepository.uiState
        }.collectAsStateWithLifecycle()
        val traktAuthUiState by remember {
            TraktAuthRepository.ensureLoaded()
            TraktAuthRepository.uiState
        }.collectAsStateWithLifecycle()
        val simklAuthUiState by remember {
            SimklAuthRepository.ensureLoaded()
            SimklAuthRepository.uiState
        }.collectAsStateWithLifecycle()
        val traktCommentsEnabled by remember {
            TraktCommentsSettings.ensureLoaded()
            TraktCommentsSettings.enabled
        }.collectAsStateWithLifecycle()
        val mdbListConnected by remember {
            MdbListTracker.ensureLoaded()
            MdbListTracker.isAuthenticated
        }.collectAsStateWithLifecycle()
        val trackingSettingsUiState by remember {
            TrackingSettingsRepository.ensureLoaded()
            TrackingSettingsRepository.uiState
        }.collectAsStateWithLifecycle()
        val addonsUiState by remember {
            AddonRepository.initialize()
            AddonRepository.uiState
        }.collectAsStateWithLifecycle()
        val homescreenCatalogRefreshKey = remember(addonsUiState.addons) {
            buildAddonCatalogRefreshSignature(addonsUiState.addons)
        }
        val addonManifestsLoading = addonsUiState.addons.hasPendingEnabledManifests()
        val addonManifestErrorMessage = addonsUiState.addons.firstEnabledManifestError()
        val homescreenSettingsUiState by remember {
            HomeCatalogSettingsRepository.snapshot()
            HomeCatalogSettingsRepository.uiState
        }.collectAsStateWithLifecycle()
        val collections by CollectionRepository.collections.collectAsStateWithLifecycle()
        val addonListRows = rememberAddonListRows()
        val metaScreenSettingsUiState by remember {
            MetaScreenSettingsRepository.ensureLoaded()
            MetaScreenSettingsRepository.uiState
        }.collectAsStateWithLifecycle()
        val continueWatchingPreferencesUiState by remember {
            ContinueWatchingPreferencesRepository.ensureLoaded()
            ContinueWatchingPreferencesRepository.uiState
        }.collectAsStateWithLifecycle()
        val posterCardStyleUiState by remember {
            PosterCardStyleRepository.ensureLoaded()
            PosterCardStyleRepository.uiState
        }.collectAsStateWithLifecycle()
        val episodeReleaseNotificationsUiState by remember {
            EpisodeReleaseNotificationsRepository.ensureLoaded()
            EpisodeReleaseNotificationsRepository.uiState
        }.collectAsStateWithLifecycle()
        val profileSettingsState by remember {
            ProfileRepository.state
        }.collectAsStateWithLifecycle()
        val liveTvUiState by remember {
            LiveTvRepository.ensureLoaded()
            LiveTvRepository.uiState
        }.collectAsStateWithLifecycle()

        LaunchedEffect(homescreenCatalogRefreshKey) {
            val enabledAddons = addonsUiState.addons.enabledAddons()
            if (!enabledAddons.isWaitingForFirstEnabledManifest()) {
                HomeCatalogSettingsRepository.syncCatalogs(enabledAddons)
            }
        }

        LaunchedEffect(Unit) {
            CollectionRepository.initialize()
        }

        LaunchedEffect(collections) {
            HomeCatalogSettingsRepository.syncCollections(collections)
        }

        val initialPage = remember(initialPageName) {
            runCatching { SettingsPage.valueOf(initialPageName) }
                .getOrDefault(SettingsPage.Root)
                .takeIf { it.isEnabledByPolicy() }
                ?: SettingsPage.Root
        }
        var currentPage by rememberSaveable(initialPageName) { mutableStateOf(initialPage.name) }
        val scrollToTopRequests = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }
        val pageTitles = if (onNavigatePage != null) settingsPageTitles() else emptyMap()
        val page = remember(currentPage) {
            runCatching { SettingsPage.valueOf(currentPage) }
                .getOrDefault(SettingsPage.Root)
                .takeIf { it.isEnabledByPolicy() }
                ?: SettingsPage.Root
        }
        val previousPage = page.previousPage()?.let { if(shieldSettings && it==SettingsPage.Integrations) SettingsPage.Root else it }

        fun openPage(targetPage: SettingsPage) {
            if (!targetPage.isEnabledByPolicy()) return
            val externalNavigator = onNavigatePage
            if (externalNavigator == null) {
                currentPage = targetPage.name
                return
            }
            if (targetPage == SettingsPage.Root && onExternalBack != null) {
                onExternalBack()
                return
            }
            externalNavigator(
                targetPage.name,
                pageTitles.getValue(targetPage),
            )
        }

        fun navigateBack() {
            val parentPage = previousPage ?: return
            if (onNavigatePage != null && onExternalBack != null) {
                onExternalBack()
            } else {
                currentPage = parentPage.name
            }
        }

        val openHomescreen = if (onNavigatePage != null) {
            { openPage(SettingsPage.Homescreen) }
        } else {
            onHomescreenClick
        }
        val openCatalogs = if (onNavigatePage != null) {
            { openPage(SettingsPage.Catalogs) }
        } else {
            onCatalogsClick
        }
        val openMetaScreen = if (onNavigatePage != null) {
            { openPage(SettingsPage.MetaScreen) }
        } else {
            onMetaScreenClick
        }
        val openContinueWatching = if (onNavigatePage != null) {
            { openPage(SettingsPage.ContinueWatching) }
        } else {
            onContinueWatchingClick
        }
        val openAddons = if (onNavigatePage != null) {
            { openPage(SettingsPage.Addons) }
        } else {
            onAddonsClick
        }
        val openPlugins = if (onNavigatePage != null) {
            { openPage(SettingsPage.Plugins) }
        } else {
            onPluginsClick
        }
        val openAccount = if (onNavigatePage != null) {
            { openPage(SettingsPage.Account) }
        } else {
            onAccountClick
        }
        val openSupportersContributors = if (onNavigatePage != null) {
            { openPage(SettingsPage.SupportersContributors) }
        } else {
            onSupportersContributorsClick
        }
        val openLicensesAttributions = if (onNavigatePage != null) {
            { openPage(SettingsPage.LicensesAttributions) }
        } else {
            onLicensesAttributionsClick
        }
        val openWhatsNew = if (onNavigatePage != null) {
            { openPage(SettingsPage.WhatsNew) }
        } else {
            onWhatsNewClick
        }

        LaunchedEffect(page, currentPage) {
            if (page.name != currentPage) {
                currentPage = page.name
            }
        }

        ScreenActivityEffect(rootActionRequests, rootActionsEnabled, page) { active ->
            if (!active || !rootActionsEnabled) return@ScreenActivityEffect
            rootActionRequests.collect {
                val pageToOpen = page.previousPage()
                if (pageToOpen != null) {
                    navigateBack()
                } else {
                    scrollToTopRequests.tryEmit(Unit)
                }
            }
        }

        ScreenActivityEffect(requestedPageName, rootActionsEnabled) { active ->
            if (!active || !rootActionsEnabled) return@ScreenActivityEffect
            val requestedPage = requestedPageName ?: return@ScreenActivityEffect
            val targetPage = runCatching { SettingsPage.valueOf(requestedPage) }.getOrNull()
            if (targetPage == null || !targetPage.isEnabledByPolicy()) {
                onRequestedPageConsumed()
                return@ScreenActivityEffect
            }
            openPage(targetPage)
            onRequestedPageConsumed()
        }

        PlatformBackHandler(
            enabled = screenActive && previousPage != null && (rootActionsEnabled || onExternalBack != null),
            onBack = ::navigateBack,
        )

        if (isSelectedTab || page == SettingsPage.Root) {
            pageStateHolder.SaveableStateProvider("content") {
                    ShieldSettingsScreen(
                        page = page,
                        scrollToTopRequests = scrollToTopRequests,
                        onPageChange = ::openPage,
                        onNavigateBack = ::navigateBack,
                        showInternalHeader = showInternalHeader,
                        rememberLastProfileEnabled = profileSettingsState.rememberLastProfileEnabled,
                        selectedTheme = selectedTheme,
                        onThemeSelected = ThemeSettingsRepository::setTheme,
                        amoledEnabled = amoledEnabled,
                        onAmoledToggle = ThemeSettingsRepository::setAmoled,
                        liquidGlassNativeTabBarSupported = liquidGlassNativeTabBarSupported,
                        appIconState = appIconState,
                        onAppIconSelected = onAppIconSelected,
                        onAppIconFailureDismissed = AppIconRepository::clearFailure,
                        selectedAppLanguage = selectedAppLanguage,
                        onAppLanguageSelected = ThemeSettingsRepository::setAppLanguage,
                        episodeReleaseNotificationsUiState = episodeReleaseNotificationsUiState,
                        tmdbSettings = tmdbSettings,
                        omdbApiKey = omdbApiKey,
                        mdbListSettings = mdbListSettings,
                        debridSettings = debridSettings,
                        liveTvUiState = liveTvUiState,
                        traktAuthUiState = traktAuthUiState,
                        simklAuthUiState = simklAuthUiState,
                        traktCommentsEnabled = traktCommentsEnabled,
                        mdbListConnected = mdbListConnected,
                        trackingSettingsUiState = trackingSettingsUiState,
                        homescreenHeroEnabled = homescreenSettingsUiState.heroEnabled,
                        homescreenHeroTrailerPlaybackEnabled = homescreenSettingsUiState.heroTrailerPlaybackEnabled,
                        homescreenHeroTrailerStartDelaySeconds = homescreenSettingsUiState.heroTrailerStartDelaySeconds,
                        homescreenHeroTrailerStartUnmuted = homescreenSettingsUiState.heroTrailerStartUnmuted,
                        homescreenShowCatalogType = homescreenSettingsUiState.showCatalogType,
                        homescreenHideUnreleasedContent = homescreenSettingsUiState.hideUnreleasedContent,
                        homescreenFollowAddonsOrder = homescreenSettingsUiState.followAddonsOrder,
                        homescreenItems = homescreenSettingsUiState.items,
                        homescreenCatalogLoading = addonManifestsLoading,
                        homescreenCatalogErrorMessage = addonManifestErrorMessage,
                        addonListRows = addonListRows,
                        metaScreenSettingsUiState = metaScreenSettingsUiState,
                        continueWatchingPreferencesUiState = continueWatchingPreferencesUiState,
                        posterCardStyleUiState = posterCardStyleUiState,
                        onSwitchProfile = onSwitchProfile,
                        onEditProfile = onEditProfile,
                        onPosterClick = onPosterClick,
                        onSupportersContributorsClick = openSupportersContributors,
                        onLicensesAttributionsClick = openLicensesAttributions,
                        onWhatsNewClick = openWhatsNew,
                        onCheckForUpdatesClick = onCheckForUpdatesClick,
                        onTestUpdateBannerClick = onTestUpdateBannerClick,
                        onCollectionsClick = onCollectionsClick,
                        onWatchPartyClick = onWatchPartyClick,
                    )
            }
        }
    }
}

@Composable
private fun ShieldSettingsScreen(
    page: SettingsPage,
    scrollToTopRequests: Flow<Unit>,
    onPageChange: (SettingsPage) -> Unit,
    onNavigateBack: () -> Unit,
    showInternalHeader: Boolean,
    rememberLastProfileEnabled: Boolean,
    selectedTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    amoledEnabled: Boolean,
    onAmoledToggle: (Boolean) -> Unit,
    liquidGlassNativeTabBarSupported: Boolean,
    appIconState: AppIconSettingsState,
    onAppIconSelected: (AppIconOption) -> Unit,
    onAppIconFailureDismissed: () -> Unit,
    selectedAppLanguage: AppLanguage,
    onAppLanguageSelected: (AppLanguage) -> Unit,
    episodeReleaseNotificationsUiState: EpisodeReleaseNotificationsUiState,
    tmdbSettings: TmdbSettings,
    omdbApiKey: String,
    mdbListSettings: MdbListSettings,
    debridSettings: DebridSettings,
    liveTvUiState: com.nuvio.app.features.livetv.LiveTvUiState,
    traktAuthUiState: TraktAuthUiState,
    simklAuthUiState: SimklAuthUiState,
    traktCommentsEnabled: Boolean,
    mdbListConnected: Boolean,
    trackingSettingsUiState: TrackingSettingsUiState,
    homescreenHeroEnabled: Boolean,
    homescreenHeroTrailerPlaybackEnabled: Boolean,
    homescreenHeroTrailerStartDelaySeconds: Int,
    homescreenHeroTrailerStartUnmuted: Boolean,
    homescreenShowCatalogType: Boolean,
    homescreenHideUnreleasedContent: Boolean,
    homescreenFollowAddonsOrder: Boolean,
    homescreenItems: List<HomeCatalogSettingsItem>,
    homescreenCatalogLoading: Boolean,
    homescreenCatalogErrorMessage: String?,
    addonListRows: List<AddonListRow>,
    metaScreenSettingsUiState: MetaScreenSettingsUiState,
    continueWatchingPreferencesUiState: ContinueWatchingPreferencesUiState,
    posterCardStyleUiState: PosterCardStyleUiState,
    onSwitchProfile: (() -> Unit)? = null,
    onEditProfile: (() -> Unit)? = null,
    onPosterClick: ((MetaPreview) -> Unit)? = null,
    onSupportersContributorsClick: () -> Unit = {},
    onLicensesAttributionsClick: () -> Unit = {},
    onWhatsNewClick: () -> Unit = {},
    onCheckForUpdatesClick: (() -> Unit)? = null,
    onTestUpdateBannerClick: (() -> Unit)? = null,
    onCollectionsClick: () -> Unit = {},
    onWatchPartyClick: () -> Unit = {},
) {
    var selectedCategory by rememberSaveable { mutableStateOf(SettingsCategory.You.name) }
    val activeCategory = settingsCategoryForName(selectedCategory)
    val tv = com.nuvio.app.LocalShieldNavigation.current
    val paneActive = LocalScreenActive.current
    com.nuvio.app.BackupOnExit(paneActive)
    val group = remember { com.nuvio.app.ShieldSettingsTargets() }
    val files=com.nuvio.app.LocalStudioFiles.current
    val currentDesign=com.nuvio.app.LocalShieldStyle.current
    val checkUpdate: (() -> Unit)? = onCheckForUpdatesClick?.let { check ->
        {
            val id=com.nuvio.app.features.profiles.ProfileRepository.activeProfileId
            if (files!=null && files.read("auto$id")=="on") {
                files.export(com.nuvio.app.snapshot(currentDesign),true) { check() }
            } else check()
        }
    }
    var studio by remember { mutableStateOf<Int?>(null) }
    val launchDesigner: (Int) -> Unit = { studio = it }
    val stage = studio


    var discordPane by remember(page) { mutableStateOf(false) }
    val buttons = remember { SettingsCategory.entries.map { androidx.compose.ui.focus.FocusRequester() } }
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topOffset = if (tv) 8.dp else max(statusBarPadding + 24.dp, 48.dp) + 64.dp
    val isCompactHeight = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.height.toDp()
    } < 500.dp
    val sidebarTopOffset = if (isCompactHeight) max(statusBarPadding + 12.dp, 24.dp) else topOffset

    LaunchedEffect(page, activeCategory, paneActive, discordPane) {
        if (page.opensInlineOnTablet && activeCategory != page.category) {
            selectedCategory = page.category.name
            return@LaunchedEffect
        }
        if (!tv || !paneActive) return@LaunchedEffect
        val categoryChanged = group.categoryChanged
        group.categoryChanged = false
        val wasNested = group.previous.isNotEmpty() && group.previous != SettingsPage.Root.name
        group.previous = page.name
        group.pageKey = activeCategory.name + "/" + page.name + (if (discordPane) "/Discord" else "")
        group.inspected = ""
        group.toggle = null
        group.info = ""
        if(group.switchingTab) {
            group.switchingTab=false
            val target=if(group.switchingSubTab) group.subTab else group.tab
            group.switchingSubTab=false
            repeat(6) {
                androidx.compose.runtime.withFrameNanos { }
                if(runCatching { target.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
            }
        }
        if (page == SettingsPage.Root && !wasNested) {
            if (group.sidebarFocused == null) {
                repeat(8) {
                    androidx.compose.runtime.withFrameNanos { }
                    if (runCatching { group.category?.requestFocus() == true }.getOrDefault(false)) return@LaunchedEffect
                }
            }
            return@LaunchedEffect
        }
        repeat(12) {
            androidx.compose.runtime.withFrameNanos { }
            if (page == SettingsPage.Root && group.sidebarFocused != null && categoryChanged) return@LaunchedEffect
            if (group.enter() || (it >= 6 && runCatching { group.pane.requestFocus() }.getOrDefault(false))) return@LaunchedEffect
        }
    }

    fun openInlinePage(page: SettingsPage) {
        group.categoryChanged = false
        if(page!=SettingsPage.Root) selectedCategory = page.category.name
        onPageChange(page)
    }

    if(stage!=null && paneActive) StudioEditor(stage,openPage={ target ->
        studio=null
        openInlinePage(target)
    }) { studio=null }

    val saveableStateHolder = rememberSaveableStateHolder()
    // Load once per overview visit, independent of lazy row recycling.
    if(paneActive && activeCategory==SettingsCategory.Services && (page==SettingsPage.Root || page==SettingsPage.Integrations)) {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                com.nuvio.app.features.cloud.WebDavRepository.reload()
            }
        }
    }
    val pages=remember(activeCategory,onSwitchProfile!=null) {
        settingsTabs(activeCategory,SettingsPage.Root,onSwitchProfile!=null).filter { it.second.isEnabledByPolicy() }
    }
    val subPages=remember(pages,page) {
        settingsTabs(activeCategory,page,onSwitchProfile!=null).filter { it.second.isEnabledByPolicy() }
            .takeUnless { it==pages }.orEmpty()
    }
    val activeTabPage=subPages.firstOrNull()?.second ?: page
    val chosen=pages.indexOfFirst { it.second==activeTabPage }.let { index ->
        if(index>=0) index else pages.indexOfFirst { it.second==activeTabPage.parentPage }.coerceAtLeast(0)
    }
    fun selectTab(target:SettingsPage,secondary:Boolean) {
        if(target==page) return
        group.switchingSubTab=secondary
        group.switchingTab=true
        openInlinePage(target)
    }
    fun enterContent() {
        if(!group.enter()) runCatching { group.pane.requestFocus() }
    }
    val sectionName=stringResource(if(page==SettingsPage.Root) activeCategory.labelRes else page.titleRes)
    var help by remember(page,activeCategory) { mutableStateOf(false) }
    androidx.compose.runtime.CompositionLocalProvider(LocalSectionName provides sectionName,com.nuvio.app.LocalShieldSettings provides if (tv) group else null, LocalStudio provides launchDesigner) {
    StudioWindow {
    Row(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .width(if (tv) 188.dp else 280.dp)
                .fillMaxHeight(),
            color = com.nuvio.app.LocalShieldStyle.current.sidebar(MaterialTheme.colorScheme.primary),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .tvScrollContainer()
                    .verticalScroll(rememberScrollState())
                    .padding(top = sidebarTopOffset)
                    .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.compose_settings_page_root),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                HorizontalDivider(color = Color.Transparent,thickness=1.dp)

                Spacer(modifier = Modifier.height(10.dp))
                SettingsCategory.entries.forEachIndexed { index, category ->
                    SettingsSidebarItem(
                        tvControl = if (!tv) null else Modifier.tvCategory(
                            buttons[index], buttons.getOrNull(index - 1), buttons.getOrNull(index + 1),
                            category == activeCategory,
                        ) {
                            group.categoryChanged = true
                            selectedCategory = category.name
                            if (page != SettingsPage.Root) onPageChange(SettingsPage.Root)
                        },
                        label = stringResource(category.labelRes),
                        icon = category.icon,
                        selected = category == activeCategory,
                        onClick = {
                            group.categoryChanged = true
                            selectedCategory = category.name
                            if (page != SettingsPage.Root) {
                                onPageChange(SettingsPage.Root)
                            }
                        },
                    )
                }
            }
        }

        Spacer(Modifier.fillMaxHeight().width(1.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha=.14f)))
        Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal=20.dp)) {
            if(!discordPane && page!=SettingsPage.WhatsNew) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { ShieldSettingsHeader(activeCategory,page) }
                    Text("Preview",Modifier.tvControl().clickable { help=true }.padding(10.dp),
                        color=MaterialTheme.colorScheme.primary,fontSize=14.sp)
                }
                ShieldTabs(pages.map { it.first },chosen,anchor=group.tab,
                    firstLeft={ runCatching { group.category?.requestFocus() } },
                    enter={
                        if(subPages.isEmpty() || !runCatching { group.subTab.requestFocus() }.getOrDefault(false)) enterContent()
                    }) { index -> selectTab(pages[index].second,false) }
                if(subPages.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    val subIndex=subPages.indexOfFirst { it.second==page || (page==SettingsPage.MediaServer && it.second==page.parentPage) }
                    ShieldTabs(subPages.map { it.first },subIndex.coerceAtLeast(0),small=true,anchor=group.subTab,
                        firstLeft={ runCatching { group.category?.requestFocus() } },
                        enter={ enterContent() }) { index -> selectTab(subPages[index].second,true) }
                }
            }
        // Preserve the scroll anchor for each TV category as well as each nested page.
        val paneKey = if (tv) activeCategory.name + "/" + page.name else page.name
        saveableStateHolder.SaveableStateProvider(paneKey + (if (discordPane) "/Discord" else "")) {
            if (discordPane) {
                com.nuvio.app.DiscordTv.page(paneActive) { discordPane = false }
            } else
            if (page == SettingsPage.WhatsNew) {
                WhatsNewSettingsScreen(onBack = onNavigateBack)
            } else {
            val listState = rememberLazyListState()
            ScreenActivityEffect(listState) { screenActive ->
                if (!screenActive) listState.stopScroll()
            }
            val bottomOverlayPadding = LocalNuvioBottomNavigationOverlayPadding.current
            LaunchedEffect(scrollToTopRequests) {
                scrollToTopRequests.collect {
                    listState.animateScrollToItem(0)
                }
            }
            val watchPartyRowClick = watchPartyRow(onWatchPartyClick)
            Column(Modifier.fillMaxSize()) {

            NuvioReorderableLazyColumn(
                state = listState,
                onReorder = if (!tv || page == SettingsPage.Addons || page == SettingsPage.Catalogs ||
                    page == SettingsPage.Homescreen || page == SettingsPage.MdbListRatings
                ) ::moveSettingsListRow else null,
                itemSpacing = 4.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (tv) Modifier.focusRequester(group.pane) else Modifier)
                    .tvScrollContainer(),
                contentPadding = PaddingValues(
                    start = 0.dp,
                    top = topOffset,
                    end = 0.dp,
                    bottom = 24.dp + bottomOverlayPadding,
                ),
                scrollThresholdPadding = PaddingValues(top = topOffset, bottom = bottomOverlayPadding),
            ) {
                when (if(page==SettingsPage.Root && activeCategory==SettingsCategory.Services) SettingsPage.Integrations else page) {
                    SettingsPage.Root -> {
                        if(activeCategory==SettingsCategory.Look) {
                            item(key="studio") {
                                SettingsNavigationRow(title="Design Studio",
                                    description="Customize your nuvio Your way and love it.",
                                    isTablet=true,onClick={ launchDesigner(12) })
                            }
                            listOf("Colors" to 32,"Layout" to 2,"Cards" to 13,"Navigation" to 0,"Player" to 4,"Sources" to 29,"My designs" to 21).forEach { (name,panel) ->
                                item(key="studio$panel") {
                                    SettingsNavigationRow(title=name,description="Edit in Design Studio",isTablet=true,onClick={launchDesigner(panel)})
                                }
                            }
                        } else {
                            if(activeCategory==SettingsCategory.System) item(key="backup") {
                                SettingsNavigationRow(title="Backup & restore",description="Save or restore this profile",isTablet=true,onClick={ launchDesigner(8) })
                            }
                            settingsRootContent(
                                isTablet = true,
                                onPageClick = ::openInlinePage,
                                onSwitchProfileClick = if (onSwitchProfile != null) {
                                    { openInlinePage(SettingsPage.Profile) }
                                } else {
                                    null
                                },
                                onWatchPartyClick = watchPartyRowClick,
                                category = activeCategory,
                            )
                        }
                    }
                    SettingsPage.Account -> accountSettingsContent(
                        isTablet = true,
                    )
                    SettingsPage.Profile -> profileInsightsContent(
                        isTablet = true,
                        onSwitchProfile = onSwitchProfile,
                        onEditProfile = onEditProfile,
                        onPosterClick = onPosterClick,
                    )
                    SettingsPage.SupportersContributors -> {
                        if (AppFeaturePolicy.supportersContributorsPageEnabled) {
                            supportersContributorsContent(isTablet = true)
                        }
                    }
                    SettingsPage.LicensesAttributions -> licensesAttributionsContent(
                        isTablet = true,
                    )
                    SettingsPage.WhatsNew -> Unit
                    SettingsPage.Playback,
                    SettingsPage.PlaybackPlayer,
                    SettingsPage.PlaybackStreamSelection,
                    SettingsPage.PlaybackUpNext,
                    SettingsPage.PlaybackSkipSegments,
                    SettingsPage.PlaybackInterface,
                    SettingsPage.PlaybackAudio,
                    SettingsPage.PlaybackSubtitles,
                    SettingsPage.PlaybackVideo,
                    SettingsPage.PlaybackBuffer,
                    SettingsPage.PlaybackP2p -> playbackSettingsContent(
                        isTablet = true,
                        page = page,
                        onPageChange = ::openInlinePage,
                    )
                    SettingsPage.Streams -> streamsSettingsContent(
                        isTablet = true,
                    )
                    SettingsPage.Appearance -> appearanceSettingsContent(
                        isTablet = true,
                        selectedTheme = selectedTheme,
                        onThemeSelected = onThemeSelected,
                        amoledEnabled = amoledEnabled,
                        onAmoledToggle = onAmoledToggle,
                        appIconState = appIconState,
                        onAppIconSelected = onAppIconSelected,
                        onAppIconFailureDismissed = onAppIconFailureDismissed,
                        selectedAppLanguage = selectedAppLanguage,
                        onAppLanguageSelected = onAppLanguageSelected,
                    )
                    SettingsPage.Layout -> layoutSettingsContent(
                        isTablet = true,
                        liquidGlassNativeTabBarSupported = liquidGlassNativeTabBarSupported,
                        onHomescreenClick = { openInlinePage(SettingsPage.Homescreen) },
                        onMetaScreenClick = { openInlinePage(SettingsPage.MetaScreen) },
                        onStreamsClick = { openInlinePage(SettingsPage.Streams) },
                        onContinueWatchingClick = { openInlinePage(SettingsPage.ContinueWatching) },
                        onPosterCustomizationClick = { launchDesigner(13) },
                    )
                    SettingsPage.About -> aboutSettingsContent(
                        isTablet = true,
                        onWhatsNewClick = { openInlinePage(SettingsPage.WhatsNew) },
                        onSupportersContributorsClick = { openInlinePage(SettingsPage.SupportersContributors) },
                        onLicensesAttributionsClick = { openInlinePage(SettingsPage.LicensesAttributions) },
                        onCheckForUpdatesClick = checkUpdate,
                        onTestUpdateBannerClick = onTestUpdateBannerClick,
                        showSupportersContributorsPage = AppFeaturePolicy.supportersContributorsPageEnabled,
                    )
                    SettingsPage.Advanced -> advancedSettingsContent(
                        isTablet = true,
                        rememberLastProfileEnabled = rememberLastProfileEnabled,
                        onDebugLogsClick = { openInlinePage(SettingsPage.DebugLogs) },
                    )
                    SettingsPage.DebugLogs -> debugLogsSettingsContent(
                        isTablet = true,
                    )
                    SettingsPage.Notifications -> notificationsSettingsContent(
                        isTablet = true,
                        uiState = episodeReleaseNotificationsUiState,
                    )
                    SettingsPage.Downloads -> downloadsSettingsContent(
                        isTablet = true,
                    )
                    SettingsPage.ContinueWatching -> continueWatchingSettingsContent(
                        isTablet = true,
                        isVisible = continueWatchingPreferencesUiState.isVisible,
                        style = continueWatchingPreferencesUiState.style,
                        upNextFromFurthestEpisode = continueWatchingPreferencesUiState.upNextFromFurthestEpisode,
                        useEpisodeThumbnails = continueWatchingPreferencesUiState.useEpisodeThumbnails,
                        showUnairedNextUp = continueWatchingPreferencesUiState.showUnairedNextUp,
                        showPremieresInCw = continueWatchingPreferencesUiState.showPremieresInCw,
                        blurNextUp = continueWatchingPreferencesUiState.blurNextUp,
                        showResumePromptOnLaunch = continueWatchingPreferencesUiState.showResumePromptOnLaunch,
                        sortMode = continueWatchingPreferencesUiState.sortMode,
                        clickAction = continueWatchingPreferencesUiState.clickAction,
                    )
                    SettingsPage.PosterCustomization -> posterCustomizationSettingsContent(
                        isTablet = true,
                        uiState = posterCardStyleUiState,
                    )
                    SettingsPage.ContentDiscovery -> contentDiscoveryContent(
                        isTablet = true,
                        showPluginsEntry = AppFeaturePolicy.pluginsEnabled,
                        onAddonsClick = { openInlinePage(SettingsPage.Addons) },
                        onPluginsClick = { openInlinePage(SettingsPage.Plugins) },
                        onMediaServersClick = { openInlinePage(SettingsPage.MediaServers) },
                        onCatalogsClick = { openInlinePage(SettingsPage.Catalogs) },
                        onCollectionsClick = onCollectionsClick,
                    )
                    SettingsPage.Usenet -> usenetSettingsContent(
                        isTablet = true,
                        onSortingClick = { openInlinePage(SettingsPage.UsenetSorting) },
                        onFiltersClick = { openInlinePage(SettingsPage.UsenetFilters) },
                        onSortPriorityClick = { openInlinePage(SettingsPage.UsenetSortPriority) },
                        onDiagnosticsClick = { openInlinePage(SettingsPage.UsenetDiagnostics) },
                        onStatsClick = { openInlinePage(SettingsPage.UsenetStats) },
                    )
                    SettingsPage.UsenetSorting -> usenetSortingContent(isTablet = true)
                    SettingsPage.UsenetFilters -> usenetFiltersContent(isTablet = true)
                    SettingsPage.UsenetSortPriority -> usenetSortPriorityContent(isTablet = true)
                    SettingsPage.UsenetDiagnostics -> usenetDiagnosticsContent(isTablet = true)
                    SettingsPage.UsenetStats -> usenetStatsContent(isTablet = true)
                    SettingsPage.Addons -> addonsSettingsContent(addonListRows)
                    SettingsPage.MediaServers -> mediaServersSettingsContent(
                        isTablet = true,
                        onServerClick = { openInlinePage(SettingsPage.MediaServer) },
                    )
                    SettingsPage.MediaServer -> mediaServerSettingsContent(
                        isTablet = true,
                        onBack = onNavigateBack,
                    )
                    SettingsPage.Plugins -> if (AppFeaturePolicy.pluginsEnabled) pluginsSettingsContent() else addonsSettingsContent(addonListRows)
                    SettingsPage.Homescreen -> homescreenSettingsContent(
                        isTablet = true,
                        heroEnabled = homescreenHeroEnabled,
                        heroTrailerPlaybackEnabled = homescreenHeroTrailerPlaybackEnabled,
                        heroTrailerStartDelaySeconds = homescreenHeroTrailerStartDelaySeconds,
                        heroTrailerStartUnmuted = homescreenHeroTrailerStartUnmuted,
                        showCatalogType = homescreenShowCatalogType,
                        hideUnreleasedContent = homescreenHideUnreleasedContent,
                        items = homescreenItems,
                    )
                    SettingsPage.Catalogs -> catalogsSettingsContent(
                        isTablet = true,
                        followAddonsOrder = homescreenFollowAddonsOrder,
                        items = homescreenItems,
                        isCatalogLoading = homescreenCatalogLoading,
                        catalogErrorMessage = homescreenCatalogErrorMessage,
                    )
                    SettingsPage.MetaScreen -> metaScreenSettingsContent(
                        isTablet = true,
                        uiState = metaScreenSettingsUiState,
                    )
                    SettingsPage.Integrations -> {
                        item(key = "shield-discord") {
                            com.nuvio.app.DiscordTv.entry {
                                group.history[group.pageKey] = "Discord Rich Presence"
                                discordPane = true
                            }
                        }
                        integrationsContent(
                            isTablet = true,
                            accountCount=com.nuvio.app.features.debrid.DebridProviders.visible().count { debridSettings.apiKeyFor(it.id).isNotBlank() },
                            onTrackingClick={ openInlinePage(SettingsPage.TraktAuthentication) },
                            onDebridClick = { onPageChange(SettingsPage.Debrid) },
                            onTmdbClick = { onPageChange(SettingsPage.TmdbEnrichment) },
                            onMdbListClick = { onPageChange(SettingsPage.MdbListRatings) },
                            onOmdbClick = { onPageChange(SettingsPage.Omdb) },
                            onLiveTvClick = { onPageChange(SettingsPage.LiveTv) },
                            onUsenetClick = { onPageChange(SettingsPage.Usenet) },
                            onWebDavClick = { onPageChange(SettingsPage.WebDav) },
                        )
                    }
                    SettingsPage.Debrid -> debridSettingsContent(
                        isTablet = true,
                        settings = debridSettings,
                    )
                    SettingsPage.TraktAuthentication -> trackingSettingsContent(
                        isTablet = true,
                        traktUiState = traktAuthUiState,
                        simklUiState = simklAuthUiState,
                        settingsUiState = trackingSettingsUiState,
                        commentsEnabled = traktCommentsEnabled,
                        mdbListConnected = mdbListConnected,
                        onCommentsEnabledChange = TraktCommentsSettings::setEnabled,
                    )
                    SettingsPage.TmdbEnrichment -> tmdbSettingsContent(
                        isTablet = true,
                        settings = tmdbSettings,
                    )
                    SettingsPage.MdbListRatings -> mdbListSettingsContent(
                        isTablet = true,
                        settings = mdbListSettings,
                    )
                    SettingsPage.Omdb -> omdbSettingsContent(
                        isTablet = true,
                        apiKey = omdbApiKey,
                    )
                    SettingsPage.LiveTv -> liveTvSettingsContent(
                        isTablet = true,
                        uiState = liveTvUiState,
                    )
                    SettingsPage.WebDav -> webDavSettingsContent(isTablet = true)
                }
            }
            }
        }
        }
        }
        if(help && paneActive) androidx.compose.ui.window.Dialog(onDismissRequest={ help=false }) {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface,
                androidx.compose.foundation.shape.RoundedCornerShape(18.dp)).padding(12.dp)) {
                Text("Close",Modifier.tvControl().clickable { help=false }.padding(10.dp),color=MaterialTheme.colorScheme.primary)
                StudioInspector(group,page,activeCategory,Modifier.fillMaxWidth().weight(1f),false)
            }
        }
    }
    }
    }
}
