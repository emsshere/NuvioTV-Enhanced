package com.nuvio.app.features.player

import com.nuvio.app.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.ui.PlatformBackHandler
import com.nuvio.app.features.player.skip.internalSkipAction

internal class ShieldKeyDispatcher {
    var repeat = 0
    var handler: ((Key) -> Boolean)? = null
    var media: ((String) -> Boolean)? = null
}

internal val LocalShieldKeys = staticCompositionLocalOf<ShieldKeyDispatcher?> { null }

@Composable
internal fun PlayerScreenRuntime.BindShieldRemote(remote: ShieldTransport, enabled: State<Boolean>) {
    val dispatcher = LocalShieldKeys.current ?: return
    DisposableEffect(dispatcher, remote, this) {
        val handler: (Key) -> Boolean = { key ->
            if (exitStarted) true else if (playerControlsLocked && !isMiniPresentation && !hasInteractiveOverlay) {
                if (key == Key.DirectionCenter && lockedOverlayVisible) unlockPlayerControls()
                else revealLockedOverlay()
                true
            } else if (showParentalGuide && !hasInteractiveOverlay && !showPartyPanel && !showPartyChat &&
                !showSwitchEngineConfirm && !showSubtitleSyncByEar && !playerControlsLocked && !isMiniPresentation && errorMessage == null) {
                showParentalGuide = false
                controlsVisible = true
                controlsActivityTick++
                remote.leaveTimeline()
                remote.button = 0
                true
            } else if (!enabled.value || errorMessage != null || showPartyPanel || isMiniPresentation) false
            else {
                navigate(remote, key, key == Key.DirectionCenter, dispatcher.repeat)
                true
            }
        }
        dispatcher.handler = handler
        dispatcher.media = { action ->
            if (exitStarted || isMiniPresentation || errorMessage != null || playerControlsLocked ||
                stillWatchingCountdown != null || hasInteractiveOverlay || showPartyPanel || showPartyChat ||
                showSwitchEngineConfirm || showSubtitleSyncByEar) false
            else {
                showParentalGuide = false
                if (remote.menu.isNotEmpty()) remote.close(this@BindShieldRemote)
                remote.toolbar=false
                remote.prompt=false
                remote.button = 0
                remote.leaveTimeline()
                when (action) {
                    "play" -> setPlaybackPlaying(true)
                    "pause" -> setPlaybackPlaying(false)
                    "rewind" -> seekBy(-skipStepMs(PlayerSeekDirection.Backward))
                    "forward" -> seekBy(skipStepMs(PlayerSeekDirection.Forward))
                    else -> togglePlayback()
                }
                controlsVisible = true
                controlsActivityTick++
                true
            }
        }
        onDispose {
            if (dispatcher.handler === handler) {
                dispatcher.handler = null
                dispatcher.media = null
            }
        }
    }
}

internal class ShieldTransport(val commitSeek: State<(Long) -> Unit>) {
    var previewMs by mutableStateOf<Long?>(null)
    var button by mutableStateOf(0)
    var timeline by mutableStateOf(false)
    fun leaveTimeline() {
        timeline = false
        previewMs = null
    }
    var menu by mutableStateOf("")
    var index by mutableStateOf(0)
    var expanded by mutableStateOf(false)
    var design by mutableStateOf(ShieldStyle())
    var toolbar by mutableStateOf(false)
    var prompt by mutableStateOf(false)
    var choice by mutableStateOf(0)
    var quick by mutableStateOf<Long?>(null)
    var quickTick by mutableStateOf(0)
    var speed=0
    var centerDown = false
    var ratingAllowed = false

    fun close(runtime: PlayerScreenRuntime) {
        menu = ""
        index = 0
        runtime.shieldMenuOpen = false
        runtime.controlsActivityTick++
    }
}

private class Choice(val text: String, val run: () -> Unit)

private fun PlayerScreenRuntime.buttons(canRate: Boolean, remote:ShieldTransport): List<String> = buildList {
    val layout = playerSettingsUiState.toolbarLayout
    add(if (shouldPlay) "Pause" else "Play")
    if (playerSettingsUiState.showSkipButtons && !isLiveTvPlayback) {
        add("−${playerSettingsUiState.skipBackwardSeconds}s")
        add("+${playerSettingsUiState.skipForwardSeconds}s")
    }
    if (canSkip()) {
        add("Skip segment")
    }
    val available = options("Toolbar", canRate).map { it.text }
    addAll(inlineTools(layout,available,remote.design,remote.expanded))
    add("Exit")
}

internal fun inlineTools(layout:PlayerToolbarLayout, available:List<String>, style:ShieldStyle, expanded:Boolean):List<String> {
    val primary=layout.visibleButtons.map { it.tvLabel() }.filter { it in available }.toMutableList()
    val secondary=layout.overflowButtons.map { it.tvLabel() }.filter { it in available }.toMutableList()
    val managed=layout.entries.map { it.button.tvLabel() }.toSet()
    for(name in available.distinct()) if(name !in managed) {
        val option=extraSlots[name] ?: RailOption.ExtraRecommendations
        when(style[option]) {
            0 -> secondary.add(name)
            1 -> primary.add(name)
        }
    }
    if(secondary.isNotEmpty()){
        if(expanded) {
            primary.add("Less")
            primary.addAll(secondary)
        } else primary.add("More")
    }
    return primary
}

internal val extraSlots=mapOf("Toggle subtitles" to RailOption.ExtraSubs,"Mini player" to RailOption.ExtraMini,
    "Customize controls" to RailOption.ExtraCustomize,"Lock controls" to RailOption.ExtraLock,
    "Disc titles" to RailOption.ExtraDisc,"Cast" to RailOption.ExtraCast,"Watch party" to RailOption.ExtraParty,
    "Stream information" to RailOption.ExtraStream)

internal fun PlayerToolbarButton.tvLabel(): String = when (this) {
    PlayerToolbarButton.NEXT_EPISODE -> "Next"
    PlayerToolbarButton.LIVE_CHANNELS -> "Channels"
    PlayerToolbarButton.MATCH_DETAILS -> "Match details"
    PlayerToolbarButton.SPEED -> "Speed"
    PlayerToolbarButton.RESIZE -> "Picture"
    PlayerToolbarButton.SUBTITLES -> "Subtitles"
    PlayerToolbarButton.CHAPTERS -> "Chapters"
    PlayerToolbarButton.AUDIO -> "Audio"
    PlayerToolbarButton.QUALITY -> "Quality"
    PlayerToolbarButton.SOURCES -> "Sources"
    PlayerToolbarButton.EPISODES -> "Episodes"
    PlayerToolbarButton.RATE -> "Rate"
    PlayerToolbarButton.EXTERNAL_PLAYER -> "External player"
    PlayerToolbarButton.PLAYBACK_INFO -> "Playback information"
    PlayerToolbarButton.SWITCH_ENGINE -> "Switch engine"
    PlayerToolbarButton.VIDEO_SETTINGS -> "Video enhancements"
    PlayerToolbarButton.SLEEP_TIMER -> "Timer"
    PlayerToolbarButton.SUBMIT_INTRO -> "Submit intro"
}

private fun PlayerScreenRuntime.options(menu: String, ratingAllowed: Boolean): List<Choice> = buildList<Choice> {
    when (menu) {
        "Timer" -> {
            add(Choice("Turn off") { setSleepTimer(null) })
            if (!isLiveTvPlayback) add(Choice("End of episode") { setSleepTimer(PlayerSleepTimer.EndOfEpisode) })
            PlayerSleepTimerMinuteOptions.forEach { minutes ->
                add(Choice("$minutes minutes") { setSleepTimer(PlayerSleepTimer.After(minutes)) })
            }
        }
        "Toolbar" -> {
            if ((!isLiveTvPlayback || sportsSession?.hasSources == true) && sourcesVideoId != null)
                add(Choice("Sources") { openSourcesPanel() })
            add(Choice("Audio") { refreshTracks(); showAudioModal = true })
            if (!isLiveTvPlayback) {
                add(Choice("Subtitles") { refreshTracks(); showSubtitleModal = true })
                add(Choice("Toggle subtitles") { clearAutoSubtitleState(); toggleSubtitlesFromControls() })
                add(Choice("Speed") { showSpeedPanel = true })
            }
            add(Choice("Picture") { cycleResizeMode() })
            add(Choice("Timer") { showSleepTimerPanel = true })
            if (nextEpisodeInfo?.hasAired == true && !nextEpisodeAutoPlaySearching && nextEpisodeAutoPlayCountdown == null)
                add(Choice("Next") { if (!partyBlocksControl()) playNextEpisode() })
            val engine = playerController?.playbackEngine?.switchTarget
            if (engine != null && (engine != AndroidPlaybackEngine.Libmpv || !clearKeyHlsNeedsExoPlayer))
                add(Choice("Switch engine") { showSwitchEngineConfirm = true })
            if (playerSettingsUiState.miniPlayerEnabled && canHandOffToMiniPlayer())
                add(Choice("Mini player") { if (handOffToMiniPlayer()) args.onBack() })
            add(Choice("Customize controls") { showToolbarCustomizer = true })
            add(Choice("Lock controls") { lockPlayerControls(); revealLockedOverlay() })
            if (isSeries) add(Choice("Episodes") { openEpisodesPanel() })
            if (isAnimePlayback) add(Choice("Video enhancements") { showVideoSettingsModal = true })
            add(Choice("Quality") { openQualityPanel() })
            if (showMovieRecommendationCard && args.onOpenMetaDetails != null) {
                movieRecommendationCandidates.forEach { preview ->
                    add(Choice("Recommended · " + preview.name) {
                        flushWatchProgress()
                        args.onOpenMetaDetails?.invoke(preview)
                    })
                }
            }
            if (chapters.isNotEmpty()) add(Choice("Chapters") { openChaptersPanel() })
            if (!isLiveTvPlayback && playbackSnapshot.discTitles.size > 1) add(Choice("Disc titles") { openDiscTitlesPanel() })
            if (isLiveTvPlayback) add(Choice("Channels") { showLiveChannelsPanel = true })
            if (sportsSession?.hasMatchDetails == true) add(Choice("Match details") { openMatchPanel() })
            if (playbackSnapshot.castAvailable || playbackSnapshot.castDeviceName != null)
                add(Choice("Cast") { playerController?.showCastDialog() })
            if (com.nuvio.app.features.party.PartyRepository.available.value)
                add(Choice("Watch party") { openPartyPanel() })
            if (ratingAllowed) add(Choice("Rate") { showUserRatingSheet = true })
            if (isSeries && activeSeasonNumber != null && activeEpisodeNumber != null &&
                listOf(activeVideoId, parentMetaId, metaUiState.meta?.id).any { it?.startsWith("tt") == true } &&
                playerSettingsUiState.introSubmitEnabled && playerSettingsUiState.introDbApiKey.isNotBlank())
                add(Choice("Submit intro") { showSubmitIntroModal = true })

            add(Choice("Playback information") { showStreamInfoModal = true })
            add(Choice("Stream information") { openStreamInfo() })
            externalPlaybackAction()?.let { add(Choice("External player", it)) }
            val hidden = playerSettingsUiState.toolbarLayout.hiddenButtons
            if (hidden.isNotEmpty()) {
                val labels = hidden.map { it.tvLabel() }.toSet()
                removeAll { it.text in labels }
            }
        }
        "Audio" -> {
            add(Choice("Audio settings") { refreshTracks(); showAudioModal = true })
            val tracks = serverAudioTracks.ifEmpty { audioTracks }
            for (track in tracks) {
                val selected = if (serverAudioTracks.isEmpty()) track.index == selectedAudioIndex else track.isSelected
                add(Choice((if (selected) "✓  " else "") + track.label.ifBlank { track.language ?: "Track " + track.index }) {
                    if (serverAudioTracks.isNotEmpty()) selectServerAudioTrack(track.index)
                    else {
                        selectedAudioIndex = track.index
                        persistAudioPreference(track)
                        playerController?.selectAudioTrack(track.index)
                    }
                })
            }
            add(Choice("Restore player sound") {
                playerController?.setMuted(false)
                playerController?.setPlayerVolume(1f)
                refreshTracks()
            })
            playerController?.playbackEngine?.switchTarget?.let { target ->
                if (target != AndroidPlaybackEngine.Libmpv || !clearKeyHlsNeedsExoPlayer) {
                    add(Choice("Switch to " + target.label) { switchPlaybackEngine() })
                }
            }
        }
        "Subtitles" -> {
            if (!isLiveTvPlayback) add(Choice("Subtitle settings") { refreshTracks(); showSubtitleModal = true })
            add(Choice("Off") {
                clearAutoSubtitleState()
                selectBuiltInSubtitleByUser(-1)
            })
            for (track in serverSubtitleTracks.ifEmpty { subtitleTracks }) {
                add(Choice(track.label.ifBlank { track.language ?: "Track " + track.index }) {
                    clearAutoSubtitleState()
                    selectBuiltInSubtitleByUser(track.index)
                })
            }
            for (track in visibleAddonSubtitles) {
                add(Choice(track.display + (track.addonName?.let { " · " + it } ?: "")) {
                    clearAutoSubtitleState()
                    selectAddonSubtitleByUser(track)
                })
            }
        }
        "Speed" -> for (speed in PlayerPlaybackSpeedOptions) {
            add(Choice(speed.toString() + "×") { setPlaybackSpeedFromPicker(speed) })
        }
    }
}

internal fun Modifier.shieldRemote(
    runtime: PlayerScreenRuntime, remote: ShieldTransport, target: FocusRequester, enabled: State<Boolean>,
): Modifier = this.focusRequester(target).onPreviewKeyEvent { event ->
    if (!enabled.value || runtime.errorMessage != null || runtime.showPartyPanel) return@onPreviewKeyEvent false
    val key = event.key
    val center = key == Key.DirectionCenter || key == Key.Enter || key == Key.NumPadEnter
    if (!center && key != Key.DirectionLeft && key != Key.DirectionRight &&
        key != Key.DirectionUp && key != Key.DirectionDown) return@onPreviewKeyEvent false
    if (event.type == KeyEventType.KeyUp) {
        if (center) remote.centerDown = false
        return@onPreviewKeyEvent true
    }
    if (center && remote.centerDown) return@onPreviewKeyEvent true
    if (center) remote.centerDown = true
    runtime.navigate(remote, key, center)
    true
}.focusable()

private fun PlayerScreenRuntime.skipCurrent() {
    if(isPartyControlLocked || skipIntervalDismissed) return
    val duration=playbackSnapshot.durationMs
    val interval=activeSkipInterval ?: return
    val target=interval.internalSkipAction(skipIntervals,duration)?.targetMs ?: return
    if(target<=playbackSnapshot.positionMs || duration<=0) return
    val clipped=target.coerceAtMost(duration-1)
    val controller=playerController ?: return
    controller.seekTo(clipped)
    scheduleProgressSyncAfterSeek(clipped)
    publishPartyPlayback(positionMs=clipped)
    autoSkippedIntervals.add(interval)
    skipIntervalDismissed=true
}
private fun PlayerScreenRuntime.canNext()=showNextEpisodeCard && !nextEpisodeCardDismissed &&
    nextEpisodeInfo?.hasAired==true && !isPartyControlLocked && stillWatchingCountdown==null

private fun PlayerScreenRuntime.canSkip()=!skipIntervalDismissed && !isPartyControlLocked &&
    activeSkipInterval?.internalSkipAction(skipIntervals,playbackSnapshot.durationMs)!=null

private fun PlayerScreenRuntime.dismissNext() {
    shieldNextSeconds=null
    cancelNextEpisodeAutoPlay()
    nextEpisodeCardDismissed=true
    showNextEpisodeCard=false
}

private fun PlayerScreenRuntime.navigate(remote: ShieldTransport, key: Key, center: Boolean, repeats:Int=0) {
    if (stillWatchingCountdown != null) {
        if (center && !partyBlocksControl()) onStillWatchingContinue()
        return
    }
    controlsActivityTick++
    val left=key==Key.DirectionLeft
    val right=key==Key.DirectionRight
    if(!controlsVisible) {
        remote.toolbar=false
        remote.leaveTimeline()
        remote.button=0
    }
    if(remote.prompt && (canNext() || canSkip())) {
        when {
            left || right -> remote.choice=if(right) 1 else 0
            center -> {
                remote.prompt=false
                if(canNext()) {
                    if(remote.choice==1) dismissNext()
                    else if(!partyBlocksControl()) {
                        dismissNext()
                        playNextEpisode()
                    }
                } else skipCurrent()
            }
            else -> remote.prompt=false
        }
        return
    }
    if(!remote.timeline && remote.menu.isEmpty()) {
        if(remote.quick!=null && !left && !right) remote.quick=null
        if(key==Key.DirectionUp && (canNext() || canSkip()) && (!remote.toolbar || remote.button==0)) {
            remote.prompt=true; remote.choice=0; remote.quick=null
            return
        }
        if(shouldPlay && !remote.toolbar) {
            if((left || right) && !isLiveTvPlayback && playbackSnapshot.durationMs>0) {
                if(partyBlocksControl()) return
                if(repeats>0 && repeats%3!=0) return
                val factor=when {
                    remote.speed==1 || repeats<6 -> 1
                    remote.speed==2 || repeats>=18 -> 5
                    else -> 2
                }
                val step=if(right) skipStepMs(PlayerSeekDirection.Forward) else -skipStepMs(PlayerSeekDirection.Backward)
                val to=((remote.quick ?: playbackSnapshot.positionMs)+step*factor).coerceIn(0L,playbackSnapshot.durationMs-1)
                remote.quick=to
                remote.quickTick++
                remote.commitSeek.value(to)
                controlsVisible=true
                return
            }
            remote.quick=null
            remote.button=0
            controlsVisible=true
            if(center) {
                setPlaybackPlaying(false)
                remote.toolbar=false
            } else remote.toolbar=true
            return
        }
        if(!controlsVisible && center) {
            setPlaybackPlaying(true)
            return
        }
        controlsVisible=true
        remote.toolbar=true
    }
    if (remote.menu.isNotEmpty()) {
        val choices = options(remote.menu, remote.ratingAllowed)
        val current = remote.index.coerceIn(0, choices.lastIndex.coerceAtLeast(0))
        when {
            center -> {
                val choice = choices.getOrNull(current)
                remote.close(this)
                choice?.run?.invoke()
            }
            key == Key.DirectionLeft -> remote.close(this)
            key == Key.DirectionUp -> remote.index = (current - 1).coerceAtLeast(0)
            key == Key.DirectionDown -> remote.index = (current + 1).coerceAtMost(choices.lastIndex.coerceAtLeast(0))
        }
        return
    }
    if (remote.timeline) {
        val duration = playbackSnapshot.durationMs
        val from = remote.previewMs ?: playbackSnapshot.positionMs
        when {
            duration <= 0L || key == Key.DirectionDown -> remote.leaveTimeline()
            key == Key.DirectionUp -> Unit
            key == Key.DirectionLeft -> remote.previewMs =
                (from - skipStepMs(PlayerSeekDirection.Backward)).coerceAtLeast(0L)
            key == Key.DirectionRight -> remote.previewMs =
                (from + skipStepMs(PlayerSeekDirection.Forward)).coerceAtMost(duration - 1L)
            center -> {
                remote.previewMs?.let { remote.commitSeek.value(it.coerceIn(0L, duration - 1L)) }
                remote.leaveTimeline()
            }
        }
        return
    }
    val actions = buttons(remote.ratingAllowed,remote)
    val current = remote.button.coerceIn(0, actions.lastIndex)
    when {
        key == Key.DirectionUp -> remote.timeline = !isLiveTvPlayback && playbackSnapshot.durationMs > 0
        key == Key.DirectionDown -> controlsVisible = false
        key == Key.DirectionLeft -> remote.button = (current - 1).coerceAtLeast(0)
        key == Key.DirectionRight -> remote.button = (current + 1).coerceAtMost(actions.lastIndex)
        center -> when (val action = actions[current]) {
            "Play", "Pause" -> {
                setPlaybackPlaying(!shouldPlay)
                remote.toolbar=false
                remote.button=0
            }
            "Exit" -> exitPlayer()
            "Skip segment" -> skipCurrent()
            "−${playerSettingsUiState.skipBackwardSeconds}s" -> seekBy(-skipStepMs(PlayerSeekDirection.Backward))
            "+${playerSettingsUiState.skipForwardSeconds}s" -> seekBy(skipStepMs(PlayerSeekDirection.Forward))
            "More" -> { remote.expanded=true; remote.button=current+1 }
            "Less" -> remote.expanded=false
            "Audio", "Subtitles", "Speed", "Timer" -> {
                if (action == "Audio" || action == "Subtitles") refreshTracks()
                remote.index = if (action == "Speed") PlayerPlaybackSpeedOptions.indexOf(playbackSnapshot.playbackSpeed).coerceAtLeast(0) else 0
                remote.menu = action
                shieldMenuOpen = true
            }
            else -> options("Toolbar", remote.ratingAllowed).firstOrNull { it.text == action }?.run?.invoke()
        }
    }
}

private fun tvTime(ms: Long): String {
    val s = ms.coerceAtLeast(0) / 1000
    return (s / 60).toString() + ":" + (s % 60).toString().padStart(2, '0')
}

@Composable
internal fun PlayerScreenRuntime.ShieldTransportBar(remote: ShieldTransport, canRate: Boolean) {
    androidx.compose.runtime.SideEffect { remote.ratingAllowed = canRate }
    DisposableEffect(remote) {
        onDispose {
            remote.centerDown = false
            if (remote.menu.isNotEmpty()) remote.close(this@ShieldTransportBar)
        }
    }
    val sourceStyle=LocalShieldStyle.current
    val style=remember(sourceStyle,isLiveTvPlayback,isMoviePlayback) {
        sourceStyle.copy(lane=if(isLiveTvPlayback) 3 else if(isMoviePlayback) 1 else 2)
    }
    SideEffect { remote.speed=style[RailOption.HoldSpeed]; remote.design=style }
    LaunchedEffect(controlsVisible) {
        if(!controlsVisible){ remote.expanded=false; remote.button=0 }
    }
    LaunchedEffect(remote.quickTick) {
        if(remote.quick!=null) {
            kotlinx.coroutines.delay(930)
            remote.quick=null
            if(shouldPlay && !remote.toolbar) controlsVisible=false
        }
    }
    LaunchedEffect(shouldPlay) {
        remote.expanded=false; remote.button=0; remote.toolbar=false; remote.quick=null
        remote.leaveTimeline()
    }
    val next=nextEpisodeInfo?.takeIf { canNext() }
    val interval=activeSkipInterval?.takeIf { canSkip() && next==null }
    LaunchedEffect(next?.videoId,interval) { remote.prompt=false; remote.choice=0 }
    LaunchedEffect(interval,style[RailOption.SkipTime]) {
        val time=listOf(0,5,10,20)[style[RailOption.SkipTime]]
        if(interval!=null && time>0) {
            kotlinx.coroutines.delay(time*1000L)
            if(!remote.prompt && interval==activeSkipInterval) skipIntervalDismissed=true
        }
    }
    if(stillWatchingCountdown!=null) return
    val paused=!shouldPlay && initialLoadCompleted && !playbackSnapshot.isEnded
    val showBar=controlsVisible && (!paused || style[RailOption.PauseBar]==0 || remote.toolbar || remote.menu.isNotEmpty())
    val info=paused && controlsVisible && !remote.timeline && remote.menu.isEmpty() &&
        (style[RailOption.PauseMode]==1 || (style[RailOption.PauseMode]==0 && playerSettingsUiState.pauseOverlayEnabled))
    var ready by remember(info) { mutableStateOf(false) }
    LaunchedEffect(info) { if(info) { kotlinx.coroutines.delay(listOf(0L,1000L,3000L,5000L)[style[RailOption.PauseDelay]]); ready=true } }
    val episode=if(activeSeasonNumber!=null && activeEpisodeNumber!=null) listOfNotNull(activeSeasonNumber?.let { "S"+it },activeEpisodeNumber?.let { "E"+it },activeEpisodeTitle).joinToString("  ") else null
    if(info && ready) {
        val meta=playerMeta ?: metaUiState.meta
        PauseFace(style,if(isLiveTvPlayback) activeStreamTitle else title,if(isLiveTvPlayback) activeLogo else logo,episode,
            activePauseDescription ?: meta?.description ?: activeStreamSubtitle,meta?.cast?.take(5)?.joinToString("   •   "){ it.name }.orEmpty(),
            style.facts(meta?.genres?.take(3)?.joinToString("  ·  "),meta?.imdbRating,meta?.releaseInfo),
            if(isLiveTvPlayback) 0L else ((playbackSnapshot.durationMs-playbackSnapshot.positionMs)/playbackSnapshot.playbackSpeed.toDouble().coerceAtLeast(.1)).toLong(),showBar)
    }
    val promptVisible=(interval!=null || next!=null) && !remote.timeline && remote.quick==null && remote.menu.isEmpty()
    if(promptVisible) {
        val label=when(style.skipOption(interval?.type.orEmpty())) {
            RailOption.IntroMode -> "Skip intro"
            RailOption.RecapMode -> "Skip recap"
            RailOption.CreditsMode -> "Skip credits"
            else -> "Skip outro"
        }
        Box(Modifier.fillMaxSize().then(Modifier.zIndex(2f))) {
            PromptFace(style,next,label,shieldNextSeconds ?: nextEpisodeAutoPlayCountdown,remote.prompt,remote.choice,showBar,nextEpisodeAutoPlaySearching)
        }
    }
    PlatformBackHandler(enabled=promptVisible && (remote.prompt || !controlsVisible)) {
        if(next!=null) dismissNext() else skipIntervalDismissed=true
        remote.prompt=false
    }
    if(!showBar) {
        PlatformBackHandler(enabled=controlsVisible && !remote.prompt) { controlsVisible=false }
        return
    }
    LaunchedEffect(remote.timeline, activePlaybackSourceUrl) {
        if (remote.timeline && playbackSnapshot.durationMs <= 0L) remote.leaveTimeline()
    }
    PlatformBackHandler(enabled = !remote.prompt) {
        if (remote.menu.isNotEmpty()) remote.close(this)
        else if (remote.timeline) {
            remote.leaveTimeline()
            controlsActivityTick++
        } else if(remote.expanded) {
            remote.expanded=false
            remote.button=buttons(canRate,remote).indexOf("More").coerceAtLeast(0)
            controlsActivityTick++
        } else { controlsVisible = false; remote.toolbar=false; remote.quick=null }
    }

    val accent = style.tint(RailOption.PlayerTint,MaterialTheme.colorScheme.primary)
    val onAccent = if(style[RailOption.PlayerTint]==0) MaterialTheme.colorScheme.onPrimary else Color.Black
    val glass = playerSettingsUiState.playerControlGlassEnabled
    val pill = RoundedCornerShape(20.dp)
    val railShape = RoundedCornerShape(50)
    val sheen = remember { Brush.verticalGradient(listOf(Color(0x42FFFFFF), Color(0x16141723))) }
    val pane = remember { Brush.verticalGradient(listOf(Color(0xAC252637), Color(0xD411121D))) }
    if (remote.menu.isNotEmpty()) {
        val choices = options(remote.menu, remote.ratingAllowed)
        val current = remote.index.coerceIn(0, choices.lastIndex.coerceAtLeast(0))
        val first = (current - 2).coerceIn(0, (choices.size - 5).coerceAtLeast(0))
        Column(Modifier.fillMaxWidth().then(
            if (glass) Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                .clip(pill).background(pane).border(1.dp, Color(0x44FFFFFF), pill)
                .padding(horizontal = 22.dp, vertical = 18.dp)
            else Modifier.background(Color(0xF5101019)).padding(32.dp)
        ),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(remote.menu + "   " + (current + 1) + " / " + choices.size,
                fontSize = 21.sp, color = Color.White, fontWeight = FontWeight.Bold)
            choices.drop(first).take(5).forEachIndexed { index, choice ->
                val selected = first + index == current
                Text(choice.text, color = if (selected) onAccent else Color.White, fontSize = 16.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().background(if (selected) accent else Color.Transparent,
                        RoundedCornerShape(12.dp)).padding(10.dp))
            }
            Text("↑ / ↓  Browse     OK  Select     Back  Close", color = Color.LightGray)
        }
        return
    }
    val snapshot = playbackSnapshot
    val duration = snapshot.durationMs
    val position = remote.quick ?: remote.previewMs ?: snapshot.positionMs
    // Keep the original SHIELD transport for profiles that have not opted into a design.
    if(style.originalPlayer() && !remote.timeline && remote.quick==null && !info) {
        Column(
            Modifier.fillMaxWidth().wrapContentHeight().background(Brush.verticalGradient(
                if (playerSettingsUiState.playerControlGlassEnabled)
                    listOf(Color.Transparent, Color(0x79111420), Color(0xA30B0D17), Color(0xC8151722))
                else listOf(Color.Transparent, Color(0xEF080808), Color.Black)
            )).padding(start = 36.dp, end = 36.dp, top = 40.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (playerSettingsUiState.showPlayerTitleLogo && !isLiveTvPlayback && !logo.isNullOrBlank()) {
                com.nuvio.app.ShieldTitle(title, logo)
            } else Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (playerSettingsUiState.chapterTitleEnabled) {
                chapters.lastOrNull { it.startMs <= position }?.title?.let {
                    Text(it, color = Color.LightGray, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (!isLiveTvPlayback && duration > 0) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(tvTime(position), color = Color.White)
                    Box(Modifier.weight(1f).height(if (remote.timeline) 10.dp else 5.dp)
                        .then(if (glass) Modifier.clip(railShape).background(Color(0x4DFFFFFF)) else Modifier.background(Color.DarkGray))) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth((position.toFloat() / duration).coerceIn(0f, 1f))
                            .background(if (remote.timeline) accent else Color.White))
                    }
                    Text(tvTime(duration), color = Color.White)
                    PlayerEndTimeLabel(
                        positionMs = position, durationMs = duration,
                        playbackSpeed = snapshot.playbackSpeed, isPlaying = snapshot.isPlaying, metrics = metrics,
                    )
                }
            }
            val layout = playerSettingsUiState.toolbarLayout
            val alignment = when (layout.alignment) {
                PlayerControlBarAlignment.LEFT -> Alignment.Start
                PlayerControlBarAlignment.RIGHT -> Alignment.End
                PlayerControlBarAlignment.CENTER -> Alignment.CenterHorizontally
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, alignment)) {
                val actions = buttons(canRate,remote)
                val start = (remote.button - 2).coerceIn(0, (actions.size - 5).coerceAtLeast(0))
                if (start > 0) Text("‹", color = Color.White, fontSize = 24.sp)
                actions.drop(start).take(5).forEachIndexed { offset, action ->
                    val index = start + offset
                    val selected = !remote.timeline && index == remote.button.coerceIn(0, actions.lastIndex)
                    Text(action, color = if (selected) onAccent else Color.White, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1,
                        modifier = Modifier.then(
                            if (glass) Modifier.background(if (selected) accent else Color(0x60202330), pill)
                                .background(sheen, pill).border(1.dp, Color.White.copy(alpha = if (selected) .72f else .24f), pill)
                            else Modifier.background(if (selected) accent else Color(0xFF343440), pill)
                        )
                            .padding(horizontal = 12.dp, vertical = 10.dp))
                }
                if (start + 5 < actions.size) Text("›", color = Color.White, fontSize = 24.sp)
            }
            Text(when {
                remote.timeline -> "← / →  Preview     OK  Seek     ↓  Cancel"
                isLiveTvPlayback || duration <= 0 -> "← / →  Controls     OK  Select"
                else -> "← / →  Controls     ↑  Timeline     OK  Select"
            }, color = if (remote.timeline) accent else Color.LightGray, fontSize = 14.sp)
        }
        return
    }
    TransportFace(style,if(isLiveTvPlayback) activeStreamTitle else title,logo.takeIf { playerSettingsUiState.showPlayerTitleLogo && !isLiveTvPlayback },
        episode ?: if(playerSettingsUiState.chapterTitleEnabled) chapters.lastOrNull { it.startMs <= position }?.title else null,
        buttons(canRate,remote), remote.button,remote.timeline || remote.quick!=null,shouldPlay,position,if(isLiveTvPlayback) 0L else duration,
        playerSettingsUiState.toolbarLayout.alignment, glass,
        compact=info && ready,
        frame = {
            if((remote.timeline || remote.quick!=null) && !isLiveTvPlayback && duration>0)
                if(playerSettingsUiState.seekPreviewEnabled && activeTorrentInfoHash==null &&
                    style[RailOption.ThumbSize]!=3 && style[RailOption.Seek]==0)
                    ShieldSeekFrame(style,position,duration)
                else SeekBubble(style,position,duration,false) {}
        },
        endTime = {
            PlayerEndTimeLabel(positionMs=position,durationMs=duration,playbackSpeed=snapshot.playbackSpeed,
                isPlaying=snapshot.isPlaying,metrics=metrics)
        })
}

@Composable
internal fun TransportFace(
    style: com.nuvio.app.ShieldStyle, title: String, logo: String?, chapter: String?,
    actions: List<String>, button: Int, timeline: Boolean, playing: Boolean, position: Long, duration: Long,
    alignmentSetting: PlayerControlBarAlignment, defaultGlass: Boolean,
    compact:Boolean=false, frame: @Composable ColumnScope.() -> Unit = {}, endTime: @Composable RowScope.() -> Unit = {},
) {
    val preset = style[RailOption.Player]
    val accent = style.tint(RailOption.PlayerTint,MaterialTheme.colorScheme.primary)
    val onAccent = if(style[RailOption.PlayerTint]==0) MaterialTheme.colorScheme.onPrimary else Color.Black
    val glass = when(style[RailOption.Surface]) {
        1 -> true
        2,3 -> false
        else -> if(preset==0 || preset==7) defaultGlass else preset in listOf(2,5)
    }
    val shape = RoundedCornerShape(listOf(if(preset==6) 2 else 20,30,10,0)[style[RailOption.Buttons]].dp)
    val ink = listOf(if(preset==8) Color(0xFFE32134) else if(timeline || preset in 0..2) accent else Color.White,accent,Color.White,Color(0xFF72EDC0),Color(0xFFFFD174))[style[RailOption.Ink]]
    val base = when {
        style[RailOption.Surface]==3 -> Color.Transparent
        glass -> Color(0xCE141826)
        preset==3 && style[RailOption.Surface]==0 -> Color(0x88000000)
        else -> Color.Black
    }
    val outer = if (preset==5) Modifier.padding(horizontal=28.dp,vertical=18.dp).clip(RoundedCornerShape(26.dp)) else Modifier
    val gradient = remember(base,preset) { Brush.verticalGradient(listOf(
        if(preset==5) base.copy(alpha=base.alpha*.67f) else Color.Transparent,
        base.copy(alpha=base.alpha*.76f),base)) }
    val pad = listOf(36,18,64)[style[RailOption.Inset]].dp
    val font = listOf(15,13,17)[style[RailOption.ControlSize]]
    Column(Modifier.fillMaxWidth().wrapContentHeight().then(outer).background(gradient)
        .padding(start=pad,end=pad,top=if(preset==1) 62.dp else 36.dp,bottom=listOf(26,12,54)[style[RailOption.Lift]].dp),
        verticalArrangement=Arrangement.spacedBy(if(preset==3) 6.dp else 11.dp)) {
        if(!compact && !timeline) {
        Column(Modifier.fillMaxWidth(),horizontalAlignment=if(preset==8) Alignment.End else Alignment.Start) {
        if(!playing && style[RailOption.Pause]==1) Text("PAUSED",color=accent,fontWeight=FontWeight.Bold)
        if(style[RailOption.Title]!=3 && (playing || style[RailOption.Pause]!=2)) {
            if(!logo.isNullOrBlank() && style[RailOption.Title]==0) com.nuvio.app.ShieldTitle(title,logo)
            else Text(title,color=Color.White,fontWeight=FontWeight.Bold,
                fontSize=listOf(if(preset==1) 32 else 22,17,30)[style[RailOption.Title]].sp,
                maxLines=1,overflow=TextOverflow.Ellipsis)
        }
        if(!chapter.isNullOrBlank()) Text(chapter,color=Color.LightGray,fontSize=14.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
        }
        }
        frame()
        if(duration>0) Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
            if(style[RailOption.Times]!=2) Text(tvTime(position),color=Color.White)
            val h = listOf(if(preset==3 || preset==8) 3 else 5,3,8,12)[style[RailOption.Bar]]
            Box(Modifier.weight(1f).height((h+if(timeline) 5 else 0).dp)
                .clip(RoundedCornerShape(if(style[RailOption.Round]==0) 50 else 0))
                .background(style.paint(RailOption.TimelineTrack,Color.White.copy(alpha=listOf(.30f,.14f,.54f)[style[RailOption.Track]])))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth((position.toFloat()/duration).coerceIn(0f,1f)).background(style.paint(RailOption.TimelineFill,ink)))
            }
            if(style[RailOption.Times]==0) { Text(tvTime(duration),color=Color.White); endTime() }
        }
        val alignment = if(preset==8) Alignment.Start else when(alignmentSetting) {
            PlayerControlBarAlignment.LEFT -> Alignment.Start
            PlayerControlBarAlignment.RIGHT -> Alignment.End
            PlayerControlBarAlignment.CENTER -> Alignment.CenterHorizontally
        }
        val labels=style.originalPlayer() || style[RailOption.LabelsMode] in 1..3 || actions.any { style.buttonVariant(it)==5 }
        val count=listOf(if(labels) 5 else if(preset==8) 6 else 10,3,4,5,8)[style[RailOption.Count]]
        val current = button.coerceIn(0,actions.lastIndex.coerceAtLeast(0))
        val start = (current-count/2).coerceIn(0,(actions.size-count).coerceAtLeast(0))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(listOf(8,4,14)[style[RailOption.Gap]].dp,alignment)) {
            if(start>0) Text("‹",color=Color.White,fontSize=24.sp)
            actions.drop(start).take(count).forEachIndexed { index, action ->
                val selected = !timeline && index+start==current
                CinemaButton(style,action,selected,font,glass,shape,accent,onAccent,count)
            }
            if(start+count<actions.size) Text("›",color=Color.White,fontSize=24.sp)
        }
        if(style[RailOption.Hints]==1)
            Text(when {
                timeline -> "← / →  Preview     OK  Seek     ↓  Cancel"
                duration<=0 -> "← / →  Controls     OK  Select"
                else -> "← / →  Controls     ↑  Timeline     OK  Select"
            },color=if(timeline) accent else Color.LightGray,fontSize=14.sp)
    }
}

// Open the decoder only while the timeline owns focus. Fast repeats coalesce
// into the latest target, and leaving the timeline disposes the controller.
@Composable
private fun PlayerScreenRuntime.ShieldSeekFrame(style:ShieldStyle,position: Long, duration: Long) {
    val controller = com.nuvio.app.features.player.seekpreview.rememberSeekPreviewController(
        url = activePlaybackSourceUrl,
        headers = activeSourceHeaders,
    )
    if(controller==null) {
        SeekBubble(style,position,duration,false) {}
        return
    }
    val target = position.coerceAtLeast(0L) / 1000L
    LaunchedEffect(controller, target, duration) {
        kotlinx.coroutines.delay(90)
        controller.request(target * 1000L, duration)
    }
    val frame = controller.frame?.takeIf { kotlin.math.abs(it.positionMs-position)<=5000L }
    SeekBubble(style,position,duration,frame!=null) {
        if(frame!=null) androidx.compose.foundation.Image(
            bitmap=frame.bitmap,contentDescription=null,modifier=Modifier.fillMaxSize(),
            contentScale=style.seekScale()
        )
    }
}

internal fun ShieldStyle.seekScale()=if(this[RailOption.ThumbFit]==0) androidx.compose.ui.layout.ContentScale.Crop
    else androidx.compose.ui.layout.ContentScale.Fit

@Composable
internal fun SeekBubble(style:ShieldStyle,position:Long,duration:Long,available:Boolean=true,image:@Composable ()->Unit) {
    val fraction=when(style[RailOption.ThumbPlace]) {
        1 -> .5f
        2 -> 0f
        3 -> 1f
        else -> (position.toFloat()/duration.coerceAtLeast(1L)).coerceIn(0f,1f)
    }
    val show=available && style[RailOption.ThumbSize]!=3 && style[RailOption.Seek]==0
    val width=if(show) listOf(154,116,194)[style[RailOption.ThumbSize]].dp else 88.dp
    val ratio=listOf(16f/9f,4f/3f,1f,2f)[style[RailOption.ThumbRatio]]
    val shape=RoundedCornerShape(listOf(9,0,20)[style[RailOption.ThumbCorner]].dp)
    val color=style.paint(RailOption.ThumbEdge,if(style[RailOption.ThumbBorder]==1) Color.White else style.tint(RailOption.PlayerTint,MaterialTheme.colorScheme.primary))
    val fill=style.paint(RailOption.ThumbFill,Color.Black)
    val ink=style.paint(RailOption.ThumbInk,Color.White)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val x=((maxWidth-width)*fraction).coerceAtLeast(0.dp)
        Column(Modifier.offset(x=x).width(width).clip(shape).background(fill)
            .then(if(style[RailOption.ThumbBorder]==2) Modifier else Modifier.border(style.steps(RailOption.ThumbLine).dp,color,shape)),
            horizontalAlignment=Alignment.CenterHorizontally) {
            if(show) Box(Modifier.fillMaxWidth().aspectRatio(ratio).clip(androidx.compose.ui.graphics.RectangleShape)) {
                image()
                if(style[RailOption.ThumbTime]==1) Text(tvTime(position),Modifier.align(Alignment.BottomCenter)
                    .padding(5.dp).background(fill,RoundedCornerShape(6.dp)).padding(horizontal=6.dp,vertical=2.dp),color=ink,fontSize=14.sp)
            }
            if(!show || style[RailOption.ThumbTime]==0) Text(tvTime(position),Modifier.padding(4.dp),color=ink,fontSize=14.sp)
        }
    }
}
