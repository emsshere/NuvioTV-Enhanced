package com.nuvio.app.core.startup

import com.nuvio.app.core.logging.InAppLogger
import com.nuvio.app.features.details.MetaScreenSettingsRepository
import com.nuvio.app.features.home.HomeRepository
import com.nuvio.app.features.library.LibraryRepository
import com.nuvio.app.features.livetv.LiveTvRepository
import com.nuvio.app.features.notifications.EpisodeReleaseNotificationsRepository
import com.nuvio.app.features.p2p.P2pSettingsRepository
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.profiles.ProfileRepository
import com.nuvio.app.features.servers.ServerRepository
import com.nuvio.app.features.watched.WatchedRepository
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesRepository
import com.nuvio.app.features.watchprogress.WatchProgressRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.TimeSource

private const val LogTag = "App/StartupPreload"
private const val SlowPreloadWarningMs = 6_000L

object StartupPreloader {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Deferred<Unit>? = null
    private val profilesReady = kotlinx.coroutines.CompletableDeferred<Unit>()
    internal suspend fun awaitChooser() {
        if (job != null) profilesReady.await()
    }

    val isComplete: Boolean
        get() = job?.isCompleted == true

    val isPending: Boolean
        get() = job?.isCompleted == false

    fun begin() {
        if (job == null) start()
    }

    internal fun beginTv() {
        if (job == null) start(tv = true)
    }

    suspend fun awaitIfStarted() {
        if (job != null) awaitReady()
    }

    suspend fun awaitReady() {
        val active = job ?: start()
        if (withTimeoutOrNull(SlowPreloadWarningMs) { active.await() } == null) {
            InAppLogger.warn(LogTag, "preload slower than ${SlowPreloadWarningMs}ms, still waiting")
            active.await()
        }
    }

    private fun start(tv: Boolean = false): Deferred<Unit> = scope.async(
        start = if (tv) kotlinx.coroutines.CoroutineStart.UNDISPATCHED else kotlinx.coroutines.CoroutineStart.DEFAULT
    ) {
        val started = TimeSource.Monotonic.markNow()
        step("profiles") { ProfileRepository.loadCachedProfiles() }
        profilesReady.complete(Unit)
        withContext(Dispatchers.IO) {
            // Keep the tracking providers in order. The Home file and independent
            // preferences can load alongside them, after profile identity is known.
            if (tv) {
                launch { step("homeSnapshot") { HomeRepository.preloadSnapshot() } }
                launch {
                    step("liveTv") { LiveTvRepository.ensureLoaded() }
                }
                launch {
                    step("playerSettings") { PlayerSettingsRepository.ensureLoaded() }
                    step("p2pSettings") { P2pSettingsRepository.ensureLoaded() }
                    step("metaScreen") { MetaScreenSettingsRepository.ensureLoaded() }
                }
            }
            step("library") { LibraryRepository.ensureLoaded() }
            step("watched") { WatchedRepository.ensureLoaded() }
            step("watchProgress") { WatchProgressRepository.ensureLoaded() }
            step("continueWatching") { ContinueWatchingPreferencesRepository.ensureLoaded() }
            if (!tv) {
                step("playerSettings") { PlayerSettingsRepository.ensureLoaded() }
                step("p2pSettings") { P2pSettingsRepository.ensureLoaded() }
            }
            step("servers") { ServerRepository.ensureLoaded() }
            if (!tv) step("metaScreen") { MetaScreenSettingsRepository.ensureLoaded() }
            step("releaseNotifications") { EpisodeReleaseNotificationsRepository.ensureLoaded() }
            if (!tv) {
                step("liveTv") { LiveTvRepository.ensureLoaded() }
                step("homeSnapshot") { HomeRepository.preloadSnapshot() }
            }
        }
        InAppLogger.info(LogTag, "preloaded in ${started.elapsedNow().inWholeMilliseconds}ms")
    }.also { job = it }

    private inline fun step(name: String, block: () -> Unit) {
        try {
            block()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Throwable) {
            InAppLogger.warn(LogTag, "$name failed: ${error::class.simpleName}: ${error.message}")
        }
    }
}
