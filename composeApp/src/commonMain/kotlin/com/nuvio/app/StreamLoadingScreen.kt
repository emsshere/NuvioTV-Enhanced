package com.nuvio.app

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nuvio.app.features.player.OpeningOverlay
import com.nuvio.app.features.player.subtitleLoadingStatusMessage
import com.nuvio.app.features.streams.StreamLaunch
import com.nuvio.app.features.streams.StreamsUiState
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.debrid_resolving_stream
import nuvio.composeapp.generated.resources.player_loading_preparing
import nuvio.composeapp.generated.resources.smart_streams_autoplay_candidate
import nuvio.composeapp.generated.resources.smart_streams_autoplay_searching
import nuvio.composeapp.generated.resources.streams_finding_source
import nuvio.composeapp.generated.resources.streams_loading_subtitles
import nuvio.composeapp.generated.resources.youtube_resolving_stream
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StreamLoadingScreen(
    launch: StreamLaunch,
    state: StreamsUiState,
    showStatus: Boolean,
    resolvingDebridStream: Boolean,
    resolvingYouTubeStream: Boolean = false,
    onBack: () -> Unit,
    preparingPlayback: Boolean = false,
    /** Replaces the generic preparing text, such as the release automatic fallback is trying. */
    preparingMessage: String? = null,
) {
    val message = when {
        !showStatus -> null
        resolvingDebridStream -> stringResource(Res.string.debrid_resolving_stream)
        resolvingYouTubeStream -> stringResource(Res.string.youtube_resolving_stream)
        preparingPlayback -> preparingMessage ?: stringResource(Res.string.player_loading_preparing)
        state.overlayMessage == stringResource(Res.string.streams_loading_subtitles) -> subtitleLoadingStatusMessage()
        state.overlayMessage != null -> state.overlayMessage
        state.autoPlayStream == null && state.smartAutoPlaySearch != null -> {
            val search = state.smartAutoPlaySearch
            val searching = stringResource(Res.string.smart_streams_autoplay_searching, search.loadedSources, search.totalSources)
            search.candidateSummary?.takeIf { it.isNotBlank() }
                ?.let { "$searching\n" + stringResource(Res.string.smart_streams_autoplay_candidate, it) }
                ?: searching
        }
        state.autoPlayStream != null -> stringResource(Res.string.player_loading_preparing)
        else -> stringResource(Res.string.streams_finding_source)
    }
    if(LocalShieldNavigation.current) {
        val style=LocalShieldStyle.current
        com.nuvio.app.core.ui.PlatformBackHandler(enabled=true) { onBack() }
        Box(Modifier.fillMaxSize().background(Color.Black).then(ShieldEntrance(style)),contentAlignment=Alignment.Center) {
            ShieldBackdrop(launch.background ?: launch.poster)
            Box(Modifier.fillMaxSize().background(style.loadingFill))
            Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.fillMaxWidth(.8f)) {
                if(!launch.logo.isNullOrBlank()) Box(Modifier.width(310.dp).height(110.dp)) {
                    coil3.compose.AsyncImage(model=launch.logo,contentDescription=launch.title,modifier=Modifier.fillMaxSize(),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
                } else Text(launch.title.orEmpty(),color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Bold,maxLines=2)
                if(message!=null) SourceStatus(style,
                    if(message==stringResource(Res.string.streams_finding_source)) style.caption(RailOption.LoadLabel) else message,
                    state.groups.count{!it.isLoading},state.groups.size,state.groups.sumOf{it.streams.size})
            }
        }
        return
    }
    OpeningOverlay(
        artwork = launch.background ?: launch.poster,
        logo = launch.logo,
        title = launch.title,
        onBack = onBack,
        horizontalSafePadding = 0.dp,
        message = message,
    )
}
