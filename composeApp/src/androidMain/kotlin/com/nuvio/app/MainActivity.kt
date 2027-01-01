package com.nuvio.app

import android.content.Intent
import android.content.res.Configuration
import com.nuvio.app.features.audiosync.AudioSyncFallback
import com.nuvio.app.features.autosync.AutoSyncPreferencesAndroid
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.ui.input.key.*

import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.nuvio.app.core.auth.AuthStorage
import com.nuvio.app.core.network.ServerConfigurationStorage
import com.nuvio.app.core.diagnostics.SentryInitializer
import com.nuvio.app.core.deeplink.handleAppUrl
import com.nuvio.app.core.poster.CustomPosterUrlStorage
import com.nuvio.app.core.storage.PlatformLocalAccountDataCleaner
import com.nuvio.app.core.storage.RetiredDiscordLogin
import com.nuvio.app.core.startup.StartupPreloader
import com.nuvio.app.core.sync.SyncClientIdentityStorage
import com.nuvio.app.core.ui.CardDepthStyleStorage
import com.nuvio.app.core.ui.NuvioSheetBackdrop
import com.nuvio.app.core.ui.NuvioSheetBackdropHost
import com.nuvio.app.core.ui.glass.rememberNuvioBackdrop
import com.nuvio.app.core.ui.PosterCardStyleStorage
import com.nuvio.app.features.addons.AddonHttpClientProvider
import com.nuvio.app.features.addons.AddonStorage
import com.nuvio.app.features.collection.CollectionMobileSettingsStorage
import com.nuvio.app.features.collection.CollectionStorage
import com.nuvio.app.features.debrid.DebridSettingsStorage
import com.nuvio.app.features.downloads.DownloadNetworkGuard
import com.nuvio.app.features.downloads.DownloadsLiveStatusPlatform
import com.nuvio.app.features.downloads.DownloadsPlatformDownloader
import com.nuvio.app.features.downloads.DownloadsSettingsStorage
import com.nuvio.app.features.downloads.DownloadsStorage
import com.nuvio.app.features.downloads.DownloadsStoragePlatform
import com.nuvio.app.features.library.LibraryDisplaySettingsStorage
import com.nuvio.app.features.library.LibraryReleaseScheduleStorage
import com.nuvio.app.features.membership.MemberAssetStorage
import com.nuvio.app.features.calendar.CalendarStorage
import com.nuvio.app.features.library.LibraryStorage
import com.nuvio.app.core.storage.AppFileCache
import com.nuvio.app.features.livetv.LiveTvStorage
import com.nuvio.app.features.details.MetaScreenSettingsStorage
import com.nuvio.app.features.details.OmdbEpisodeRatingsStorage
import com.nuvio.app.features.details.OmdbSettingsStorage
import com.nuvio.app.features.details.SeasonViewModeStorage
import com.nuvio.app.features.ratings.UserRatingsStorage
import com.nuvio.app.features.home.HomeCatalogSettingsStorage
import com.nuvio.app.features.mdblist.MdbListSettingsStorage
import com.nuvio.app.features.notifications.EpisodeReleaseNotificationPlatform
import com.nuvio.app.features.notifications.EpisodeReleaseNotificationsStorage
import com.nuvio.app.features.player.PlayerSettingsStorage
import com.nuvio.app.features.player.PlayerTrackPreferenceStorage
import com.nuvio.app.features.player.ExternalPlayerPlatform
import com.nuvio.app.features.player.SubtitleFileCache
import com.nuvio.app.features.player.PlayerPictureInPictureManager
import com.nuvio.app.features.p2p.P2pSettingsStorage
import com.nuvio.app.features.p2p.P2pStreamingEngine
import com.nuvio.app.features.plugins.PluginStorage
import com.nuvio.app.features.profiles.AvatarStorage
import com.nuvio.app.features.profiles.ProfileBiometricAuth
import com.nuvio.app.features.profiles.ProfilePinCacheStorage
import com.nuvio.app.features.profiles.ProfileStorage
import com.nuvio.app.features.search.DiscoverSelectionStorage
import com.nuvio.app.features.search.SearchHistoryStorage
import com.nuvio.app.features.servers.ServerStorage
import com.nuvio.app.features.settings.ProfileTitleFactsStorage
import com.nuvio.app.features.settings.SentrySettingsStorage
import com.nuvio.app.features.settings.ThemeSettingsStorage
import com.nuvio.app.features.trakt.TraktAuthStorage
import com.nuvio.app.features.trakt.TraktCommentsStorage
import com.nuvio.app.features.trakt.TraktLibraryStorage
import com.nuvio.app.features.trakt.TraktSyncStorage
import com.nuvio.app.features.trakt.TraktSettingsStorage
import com.nuvio.app.features.mdblist.PlatformMdbListAuthPersistence
import com.nuvio.app.features.mdblist.PlatformMdbListSyncStorage
import com.nuvio.app.features.anilist.PlatformAniListAuthPersistence
import com.nuvio.app.features.anilist.PlatformAniListSyncStorage
import com.nuvio.app.features.wetrakr.PlatformWeTrakrAuthPersistence
import com.nuvio.app.features.wetrakr.PlatformWeTrakrSyncStorage
import com.nuvio.app.features.publicmetadb.PlatformPublicMetaDbAuthPersistence
import com.nuvio.app.features.publicmetadb.PlatformPublicMetaDbSyncStorage
import com.nuvio.app.features.simkl.SimklAuthStorage
import com.nuvio.app.features.simkl.SimklSyncStorage
import com.nuvio.app.features.tmdb.TmdbSettingsStorage
import com.nuvio.app.features.updater.AndroidAppUpdaterPlatform
import com.nuvio.app.features.usenet.UsenetPlatform
import com.nuvio.app.features.watched.WatchedStorage
import com.nuvio.app.features.streams.SmartStreamSettingsStorage
import com.nuvio.app.features.watching.domain.WatchedThresholdStorage
import com.nuvio.app.features.streams.StreamLinkCacheStorage
import com.nuvio.app.features.streams.StreamBadgeSettingsStorage
import com.nuvio.app.features.streams.BingeGroupCacheStorage
import com.nuvio.app.features.watchprogress.ContinueWatchingEnrichmentStorage
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesStorage
import com.nuvio.app.features.watchprogress.ResumePromptStorage
import com.nuvio.app.features.watchprogress.WatchProgressStorage
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import android.provider.MediaStore
import android.content.ContentValues
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts

open class MainActivity : AppCompatActivity() {
    private val startupScope = MainScope()
    private var importResult: ((String?) -> Unit)? = null
    private val openStudioFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val callback=importResult
        importResult=null
        startupScope.launch {
            val text=withContext(Dispatchers.IO) {
                runCatching {
                    contentResolver.openInputStream(requireNotNull(uri))?.bufferedReader()?.use { reader ->
                        val buffer=CharArray(4096)
                        val result=StringBuilder()
                        while(true) {
                            val count=reader.read(buffer)
                            if(count<0) break
                            require(result.length+count<=65536)
                            result.append(buffer,0,count)
                        }
                        result.toString()
                    }
                }.getOrNull()
            }
            callback?.invoke(text)
        }
    }
    private val studioFiles = object: StudioFiles {
        private val prefs get()=getSharedPreferences("shield_style",MODE_PRIVATE)
        override fun read(key:String)=prefs.getString(key,null)
        override fun write(key:String,data:String) { prefs.edit().putString(key,data).apply() }
        override fun choose(done:(String?)->Unit) {
            importResult=done
            runCatching { openStudioFile.launch(arrayOf("*/*")) }.onFailure {
                importResult=null
                done(null)
            }
        }
        override fun export(data:String,automatic:Boolean,done:(String)->Unit) {
            if(android.os.Build.VERSION.SDK_INT<29) {
                done("Downloads export requires Android 10 or later.")
                return
            }
            val key="autoFiles"+com.nuvio.app.features.profiles.ProfileRepository.activeProfileId
            if(automatic && read(key+"last")==data) { done("Backup unchanged"); return }
            startupScope.launch {
                val name="Nuvio-"+(if(automatic) "Auto-" else "")+System.currentTimeMillis()+".json"
                val result=withContext(Dispatchers.IO) {
                    runCatching {
                        val values=ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME,name)
                            put(MediaStore.MediaColumns.MIME_TYPE,"application/json")
                            put(MediaStore.MediaColumns.IS_PENDING,1)
                        }
                        val out=requireNotNull(contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values))
                        try {
                            requireNotNull(contentResolver.openOutputStream(out)).use { it.write(data.toByteArray()) }
                            values.clear()
                            values.put(MediaStore.MediaColumns.IS_PENDING,0)
                            check(contentResolver.update(out,values,null,null)>0)
                            if(automatic) {
                                val all=listOf(out.toString())+read(key).orEmpty().split('|').filter { it.isNotBlank() }
                                write(key,all.take(5).joinToString("|"))
                                write(key+"last",data)
                                all.drop(5).forEach { old -> runCatching { contentResolver.delete(Uri.parse(old),null,null) } }
                            }
                        } catch(t:Exception) {
                            contentResolver.delete(out,null,null)
                            throw t
                        }
                        "Saved in Downloads / "+name
                    }.getOrElse { "Backup failed. Check free space and storage access." }
                }
                done(result)
            }
        }
    }
    private val shieldKeys = com.nuvio.app.features.player.ShieldKeyDispatcher()
    private var heldMenuKey = -1
    private val handledDowns = mutableSetOf<Int>()

    // The native player surface can own focus before Compose receives its first key.
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        val code = event.keyCode
        if (code == heldMenuKey) {
            if (event.action == android.view.KeyEvent.ACTION_UP) {
                heldMenuKey = -1
                return true
            }
            if (event.repeatCount > 0) return true
            heldMenuKey = -1
        }
        if (event.action == android.view.KeyEvent.ACTION_UP && handledDowns.remove(code)) return true
        val handler = shieldKeys.handler ?: return super.dispatchKeyEvent(event)
        if (event.action != android.view.KeyEvent.ACTION_DOWN) return super.dispatchKeyEvent(event)
        if (event.repeatCount == 0) handledDowns.remove(code)
        val media = when (code) {
            android.view.KeyEvent.KEYCODE_MEDIA_PAUSE -> "pause"
            android.view.KeyEvent.KEYCODE_MEDIA_PLAY -> "play"
            android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, android.view.KeyEvent.KEYCODE_SPACE -> "toggle"
            android.view.KeyEvent.KEYCODE_MEDIA_REWIND -> "rewind"
            android.view.KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> "forward"
            else -> null
        }
        if (media != null) {
            if (event.repeatCount > 0 && code in handledDowns && media != "rewind" && media != "forward") return true
            if (shieldKeys.media?.invoke(media) != true) return super.dispatchKeyEvent(event)
            handledDowns.add(code)
            return true
        }
        val key = when (code) {
            android.view.KeyEvent.KEYCODE_DPAD_CENTER, android.view.KeyEvent.KEYCODE_ENTER,
            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER -> androidx.compose.ui.input.key.Key.DirectionCenter
            android.view.KeyEvent.KEYCODE_DPAD_UP -> androidx.compose.ui.input.key.Key.DirectionUp
            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> androidx.compose.ui.input.key.Key.DirectionDown
            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> androidx.compose.ui.input.key.Key.DirectionLeft
            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> androidx.compose.ui.input.key.Key.DirectionRight
            else -> return super.dispatchKeyEvent(event)
        }
        if (event.repeatCount > 0 && code in handledDowns &&
            (key == androidx.compose.ui.input.key.Key.DirectionCenter ||
                key == androidx.compose.ui.input.key.Key.DirectionUp ||
                key == androidx.compose.ui.input.key.Key.DirectionDown)) return true
        shieldKeys.repeat = event.repeatCount
        if (!handler(key)) return super.dispatchKeyEvent(event)
        handledDowns.add(code)
        return true
    }
    private var contentShown = false
    private var intentsReady = false
    private var launchAnimationLoading = false
    private val onLaunchAnimationLoading: (Boolean) -> Unit = { launchAnimationLoading = it }

    private fun applyEdgeToEdge() {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                scrim = android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.dark(
                scrim = 0xFF020404.toInt(),
            ),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Sideloading can bypass the store's Leanback filter. Never start the
        // phone UI or initialize the Discord driver on unsupported hardware.
        if (!isTvDevice()) {
            super.onCreate(savedInstanceState)
            android.widget.Toast.makeText(this, "Nuvio TV Enhanced requires NVIDIA SHIELD TV.", android.widget.Toast.LENGTH_LONG).show()
            finish()
            return
        }
        val bootMark = android.os.SystemClock.elapsedRealtime()
        val splashScreen = installSplashScreen()
        applyEdgeToEdge()
        ThemeSettingsStorage.initialize(applicationContext)
        com.nuvio.app.core.ui.background.AppBackgroundStorage.initialize(applicationContext)
        SentrySettingsStorage.initialize(applicationContext)
        com.nuvio.app.features.plugins.PluginScrapingStorage.initialize(applicationContext)
        com.nuvio.app.features.cloud.WebDavStorage.initialize(applicationContext)
        SentryInitializer.start(application)
        super.onCreate(savedInstanceState)
        DiscordTv.driver?.dispose()
        DiscordTv.select(false)
        discordConnection = runCatching {
            Class.forName("app.presence.Bridge")
                .getConstructor(android.app.Activity::class.java).newInstance(this) as DiscordDriver
        }.getOrNull()
        DiscordTv.driver = discordConnection
        ProfileBiometricAuth.initialize(this)
        AutoSyncPreferencesAndroid.initialize(applicationContext) // AutoSync hook
        AudioSyncFallback.initialize(applicationContext)
        window.setBackgroundDrawableResource(R.color.nuvio_background)
        SyncClientIdentityStorage.initialize(applicationContext)
        AddonHttpClientProvider.initialize(applicationContext)
        AddonStorage.initialize(applicationContext)
        AuthStorage.initialize(applicationContext)
        ServerConfigurationStorage.initialize(applicationContext)
        LibraryStorage.initialize(applicationContext)
        LiveTvStorage.initialize(applicationContext)
        AppFileCache.initialize(applicationContext)
        WatchedStorage.initialize(applicationContext)
        MetaScreenSettingsStorage.initialize(applicationContext)
        com.nuvio.app.features.shuffle.EpisodeShuffleStorage.initialize(applicationContext)
        HomeCatalogSettingsStorage.initialize(applicationContext)
        PlayerSettingsStorage.initialize(applicationContext)
        com.nuvio.app.features.player.seekpreview.SeekPreviewAndroid.initialize(applicationContext)
        PlayerTrackPreferenceStorage.initialize(applicationContext)
        P2pSettingsStorage.initialize(applicationContext)
        P2pStreamingEngine.initialize(applicationContext)
        UsenetPlatform.initialize(applicationContext)
        ExternalPlayerPlatform.initialize(applicationContext)
        SubtitleFileCache.initialize(applicationContext)
        ProfileStorage.initialize(applicationContext)
        AvatarStorage.initialize(applicationContext)
        ProfilePinCacheStorage.initialize(applicationContext)
        MemberAssetStorage.initialize(applicationContext)
        DiscoverSelectionStorage.initialize(applicationContext)
        SearchHistoryStorage.initialize(applicationContext)
        SeasonViewModeStorage.initialize(applicationContext)
        PosterCardStyleStorage.initialize(applicationContext)
        CustomPosterUrlStorage.initialize(applicationContext)
        CardDepthStyleStorage.initialize(applicationContext)
        DebridSettingsStorage.initialize(applicationContext)
        TmdbSettingsStorage.initialize(applicationContext)
        OmdbEpisodeRatingsStorage.initialize(applicationContext)
        OmdbSettingsStorage.initialize(applicationContext)
        UserRatingsStorage.initialize(applicationContext)
        MdbListSettingsStorage.initialize(applicationContext)
        TraktAuthStorage.initialize(applicationContext)
        TraktCommentsStorage.initialize(applicationContext)
        TraktLibraryStorage.initialize(applicationContext)
        TraktSettingsStorage.initialize(applicationContext)
        TraktSyncStorage.initialize(applicationContext)
        PlatformMdbListAuthPersistence.initialize(applicationContext)
        ServerStorage.initialize(applicationContext)
        PlatformMdbListSyncStorage.initialize(applicationContext)
        PlatformAniListAuthPersistence.initialize(applicationContext)
        PlatformAniListSyncStorage.initialize(applicationContext)
        PlatformWeTrakrAuthPersistence.initialize(applicationContext)
        PlatformWeTrakrSyncStorage.initialize(applicationContext)
        PlatformPublicMetaDbAuthPersistence.initialize(applicationContext)
        PlatformPublicMetaDbSyncStorage.initialize(applicationContext)
        RetiredDiscordLogin.initialize(applicationContext)
        SimklAuthStorage.initialize(applicationContext)
        SimklSyncStorage.initialize(applicationContext)
        LibraryDisplaySettingsStorage.initialize(applicationContext)
        LibraryReleaseScheduleStorage.initialize(applicationContext)
        ContinueWatchingPreferencesStorage.initialize(applicationContext)
        ResumePromptStorage.initialize(applicationContext)
        ContinueWatchingEnrichmentStorage.initialize(applicationContext)
        EpisodeReleaseNotificationsStorage.initialize(applicationContext)
        CalendarStorage.initialize(applicationContext)
        WatchProgressStorage.initialize(applicationContext)
        StreamLinkCacheStorage.initialize(applicationContext)
        SmartStreamSettingsStorage.initialize(applicationContext)
        WatchedThresholdStorage.initialize(applicationContext)
        StreamBadgeSettingsStorage.initialize(applicationContext)
        BingeGroupCacheStorage.initialize(applicationContext)
        ProfileTitleFactsStorage.initialize(applicationContext)
        PluginStorage.initialize(applicationContext)
        CollectionMobileSettingsStorage.initialize(applicationContext)
        CollectionStorage.initialize(applicationContext)
        DownloadsStorage.initialize(applicationContext)
        DownloadsStoragePlatform.initialize(applicationContext)
        DownloadsPlatformDownloader.initialize(applicationContext)
        DownloadsLiveStatusPlatform.initialize(applicationContext)
        DownloadsSettingsStorage.initialize(applicationContext)
        DownloadNetworkGuard.initialize(applicationContext)
        AndroidAppUpdaterPlatform.initialize(applicationContext)
        PlatformLocalAccountDataCleaner.initialize(applicationContext)
        EpisodeReleaseNotificationPlatform.initialize(applicationContext)
        EpisodeReleaseNotificationPlatform.bindActivity(this)
        splashScreen.setKeepOnScreenCondition { !contentShown }
        splashScreen.setOnExitAnimationListener {
            android.util.Log.i("ShieldStartup", "Activity to splash exit: ${android.os.SystemClock.elapsedRealtime() - bootMark} ms")
            it.remove()
            applyEdgeToEdge()
        }

        android.util.Log.i("ShieldStartup", "Activity initialization: ${android.os.SystemClock.elapsedRealtime() - bootMark} ms")
        StartupPreloader.beginTv()
        startupScope.launch {
            StartupPreloader.awaitChooser()
            android.util.Log.i("ShieldStartup", "Profile cache ready: ${android.os.SystemClock.elapsedRealtime() - bootMark} ms")
            StartupPreloader.awaitReady()
            android.util.Log.i("ShieldStartup", "Preload ready: ${android.os.SystemClock.elapsedRealtime() - bootMark} ms")
        }
        if (StartupPreloader.isComplete) {
            acceptIntents()
            showContent()
        } else {
            val restoring = savedInstanceState != null
            if (!restoring) showContent()
            startupScope.launch {
                StartupPreloader.awaitReady()
                if (isFinishing || isDestroyed) return@launch
                acceptIntents()
                if (restoring) showContent()
            }
        }
    }

    private fun acceptIntents() {
        intentsReady = true
        handleIncomingAppIntent(intent)
    }

    private fun isTvDevice(): Boolean {
        val tv = (resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
            Configuration.UI_MODE_TYPE_TELEVISION || packageManager.hasSystemFeature("android.software.leanback")
        return tv && android.os.Build.MANUFACTURER.equals("NVIDIA", ignoreCase = true) &&
            android.os.Build.MODEL.contains("SHIELD", ignoreCase = true)
    }

    private fun showContent() {
        setContent {
            val sheetBackdropSource = rememberNuvioBackdrop()
            val sheetBackdrop = remember(sheetBackdropSource) { NuvioSheetBackdrop(sheetBackdropSource) }
            CompositionLocalProvider(LocalLaunchAnimationLoading provides onLaunchAnimationLoading) {
                NuvioSheetBackdropHost(sheetBackdrop = sheetBackdrop) {
                    CompositionLocalProvider(
                        LocalShieldNavigation provides true,
                        LocalStudioFiles provides studioFiles,
                        LocalCinemaClock provides { delta:Long ->
                            android.text.format.DateFormat.getTimeFormat(this@MainActivity).format(java.util.Date(System.currentTimeMillis()+delta))
                        },
                        LocalShieldKeyRepeat provides { event: androidx.compose.ui.input.key.KeyEvent ->
                            event.nativeKeyEvent.repeatCount > 0
                        },
                        LocalShieldHold provides { key: androidx.compose.ui.input.key.Key ->
                            heldMenuKey = when (key) {
                                androidx.compose.ui.input.key.Key.Enter -> android.view.KeyEvent.KEYCODE_ENTER
                                androidx.compose.ui.input.key.Key.NumPadEnter -> android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
                                else -> android.view.KeyEvent.KEYCODE_DPAD_CENTER
                            }
                        },
                        com.nuvio.app.features.player.LocalShieldKeys provides shieldKeys,
                        LocalShieldQr provides { url: String ->
                            val matrix = com.google.zxing.qrcode.QRCodeWriter().encode(
                                url, com.google.zxing.BarcodeFormat.QR_CODE, 1, 1
                            )
                            List(matrix.height) { y -> BooleanArray(matrix.width) { x -> matrix[x, y] } }
                        },
                    ) {
                            val prefs = remember { getSharedPreferences("shield_style", MODE_PRIVATE) }
                            val startupTab = remember {
                                val id=com.nuvio.app.features.profiles.ProfileRepository.activeProfileId
                                ShieldStyle.decode(prefs.getString("design_$id",null)).startTab()
                            }
                            ShieldStyleHost(
                                read = { id -> prefs.getString("design_$id", prefs.getString("rail_v1", null)) },
                                write = { id, data -> prefs.edit().putString("design_$id", data).apply() },
                            ) { App(initialTab = startupTab) }
                    }
                }
            }
        }
        contentShown = true
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intentsReady) handleIncomingAppIntent(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        PlayerPictureInPictureManager.onUserLeaveHint(this)
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        PlayerPictureInPictureManager.onPictureInPictureModeChanged(this, isInPictureInPictureMode)
    }

    private var discordConnection: DiscordDriver? = null

    override fun onStart() {
        super.onStart()
        discordConnection?.visible(true)
    }

    override fun onStop() {
        discordConnection?.visible(false)
        super.onStop()
    }

    override fun onDestroy() {
        if (DiscordTv.driver === discordConnection) {
            DiscordTv.select(false)
            discordConnection?.dispose()
            DiscordTv.driver = null
        }
        discordConnection = null
        startupScope.cancel()
        EpisodeReleaseNotificationPlatform.unbindActivity(this)
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray,
    ) {
        if (EpisodeReleaseNotificationPlatform.handlePermissionRequestResult(requestCode, grantResults)) {
            return
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    private fun handleIncomingAppIntent(intent: Intent?) {
        val appUrl = (intent?.dataString ?: intent?.getStringExtra(LinkActivity.EXTRA_LINK))?.trim().orEmpty()
        if (appUrl.isBlank()) return
        handleAppUrl(appUrl)
    }
}
