package com.nuvio.app.features.player

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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

internal class ShieldKeyDispatcher {
    var handler: ((Key) -> Boolean)? = null
}

internal val LocalShieldKeys = staticCompositionLocalOf<ShieldKeyDispatcher?> { null }

@Composable
internal fun PlayerScreenRuntime.BindShieldRemote(remote: ShieldTransport, enabled: State<Boolean>) {
    val dispatcher = LocalShieldKeys.current ?: return
    DisposableEffect(dispatcher, remote, this) {
        val handler: (Key) -> Boolean = { key ->
            if (showParentalGuide && !hasInteractiveOverlay && !showPartyPanel && !showPartyChat &&
                !showSwitchEngineConfirm && !showSubtitleSyncByEar && !playerControlsLocked && !isMiniPresentation && errorMessage == null) {
                showParentalGuide = false
                controlsVisible = true
                controlsActivityTick++
                remote.timeline = false
                remote.button = 0
                true
            } else if (!enabled.value || errorMessage != null || showPartyPanel || isMiniPresentation) false
            else {
                navigate(remote, key, key == Key.DirectionCenter)
                true
            }
        }
        dispatcher.handler = handler
        onDispose { if (dispatcher.handler === handler) dispatcher.handler = null }
    }
}

internal class ShieldTransport {
    var button by mutableStateOf(0)
    var timeline by mutableStateOf(false)
    var menu by mutableStateOf("")
    var index by mutableStateOf(0)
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

private fun PlayerScreenRuntime.buttons() = buildList {
    add(if (playbackSnapshot.isPlaying) "Pause" else "Play")
    if ((!isLiveTvPlayback || sportsSession?.hasSources == true) && sourcesVideoId != null) add("☁ Sources")
    add("Audio")
    add("Subtitles")
    if (!isLiveTvPlayback) add("Speed")
    add("More")
    add("Picture")
    add("Timer")
    if (nextEpisodeInfo?.hasAired == true && !nextEpisodeAutoPlaySearching && nextEpisodeAutoPlayCountdown == null) add("Next")
    add("Exit")
}

private fun PlayerScreenRuntime.options(menu: String, ratingAllowed: Boolean): List<Choice> = buildList {
    when (menu) {
        "Timer" -> {
            add(Choice("Turn off") { setSleepTimer(null) })
            if (!isLiveTvPlayback) add(Choice("End of episode") { setSleepTimer(PlayerSleepTimer.EndOfEpisode) })
            PlayerSleepTimerMinuteOptions.forEach { minutes ->
                add(Choice("$minutes minutes") { setSleepTimer(PlayerSleepTimer.After(minutes)) })
            }
        }
        "More" -> {
            if (isSeries) add(Choice("Episodes") { openEpisodesPanel() })
            if (isAnimePlayback) add(Choice("Video enhancements") { showVideoSettingsModal = true })
            add(Choice("Quality") { openQualityPanel() })
            add(Choice("Audio settings") { refreshTracks(); showAudioModal = true })
            if (!isLiveTvPlayback) add(Choice("Subtitle settings") { refreshTracks(); showSubtitleModal = true })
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
        }
        "Audio" -> {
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
        "Speed" -> for (speed in listOf(0.75f, 1f, 1.25f, 1.5f, 2f)) {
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

private fun PlayerScreenRuntime.navigate(remote: ShieldTransport, key: Key, center: Boolean) {
    if (stillWatchingCountdown != null) {
        if (center && !partyBlocksControl()) onStillWatchingContinue()
        return
    }
    controlsActivityTick++
    if (!controlsVisible) {
        remote.button = 0
        remote.timeline = false
        controlsVisible = true
        return
    }
    if (remote.menu.isNotEmpty()) {
        val choices = options(remote.menu, remote.ratingAllowed)
        val current = remote.index.coerceIn(0, choices.lastIndex.coerceAtLeast(0))
        when {
            center -> {
                remote.close(this)
                choices.getOrNull(current)?.run?.invoke()
            }
            key == Key.DirectionLeft -> remote.close(this)
            key == Key.DirectionUp -> remote.index = (current - 1).coerceAtLeast(0)
            key == Key.DirectionDown -> remote.index = (current + 1).coerceAtMost(choices.lastIndex.coerceAtLeast(0))
        }
        return
    }
    if (remote.timeline) {
        when (key) {
            Key.DirectionLeft -> seekBy(-skipStepMs(PlayerSeekDirection.Backward))
            Key.DirectionRight -> seekBy(skipStepMs(PlayerSeekDirection.Forward))
            else -> remote.timeline = false
        }
        return
    }
    val actions = buttons()
    val current = remote.button.coerceIn(0, actions.lastIndex)
    when {
        key == Key.DirectionUp -> remote.timeline = !isLiveTvPlayback && playbackSnapshot.durationMs > 0
        key == Key.DirectionDown -> controlsVisible = false
        key == Key.DirectionLeft -> remote.button = (current - 1).coerceAtLeast(0)
        key == Key.DirectionRight -> remote.button = (current + 1).coerceAtMost(actions.lastIndex)
        center -> when (val action = actions[current]) {
            "Play", "Pause" -> togglePlayback()
            "Exit" -> exitPlayer()
            "☁ Sources" -> openSourcesPanel()
            "Picture" -> cycleResizeMode()
            "Next" -> if (!partyBlocksControl()) playNextEpisode()
            else -> {
                if (action == "Audio" || action == "Subtitles") refreshTracks()
                remote.index = if (action == "Speed") 1 else 0
                remote.menu = action
                shieldMenuOpen = true
            }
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
    if (!controlsVisible || stillWatchingCountdown != null) return
    PlatformBackHandler(enabled = true) {
        if (remote.menu.isNotEmpty()) remote.close(this)
        else {
            remote.timeline = false
            controlsVisible = false
        }
    }
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    if (remote.menu.isNotEmpty()) {
        val choices = options(remote.menu, remote.ratingAllowed)
        val current = remote.index.coerceIn(0, choices.lastIndex.coerceAtLeast(0))
        val first = (current - 2).coerceIn(0, (choices.size - 5).coerceAtLeast(0))
        Column(Modifier.fillMaxWidth().background(Color(0xF5101019)).padding(32.dp),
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
    val position = snapshot.positionMs
    Column(
        Modifier.fillMaxWidth().wrapContentHeight().background(Brush.verticalGradient(
            listOf(Color.Transparent, Color(0xE6101019), Color(0xFF0D0D14))
        )).padding(start = 36.dp, end = 36.dp, top = 40.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (!isLiveTvPlayback && duration > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(tvTime(position), color = Color.White)
                Box(Modifier.weight(1f).height(if (remote.timeline) 10.dp else 5.dp).background(Color.DarkGray)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth((position.toFloat() / duration).coerceIn(0f, 1f))
                        .background(if (remote.timeline) accent else Color.White))
                }
                Text(tvTime(duration), color = Color.White)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val actions = buttons()
            val start = (remote.button - 2).coerceIn(0, (actions.size - 5).coerceAtLeast(0))
            if (start > 0) Text("‹", color = Color.White, fontSize = 24.sp)
            actions.drop(start).take(5).forEachIndexed { offset, action ->
                val index = start + offset
                val selected = !remote.timeline && index == remote.button.coerceIn(0, actions.lastIndex)
                Text(action, color = if (selected) onAccent else Color.White, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1,
                    modifier = Modifier.background(if (selected) accent else Color(0xFF343440), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp))
            }
            if (start + 5 < actions.size) Text("›", color = Color.White, fontSize = 24.sp)
        }
        Text(when {
            remote.timeline -> "← / →  Seek     ↓  Controls"
            isLiveTvPlayback || duration <= 0 -> "← / →  Controls     OK  Select"
            else -> "← / →  Controls     ↑  Timeline     OK  Select"
        }, color = if (remote.timeline) accent else Color.LightGray, fontSize = 14.sp)
    }
}
