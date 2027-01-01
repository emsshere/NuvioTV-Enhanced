package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nuvio.app.core.ui.PosterCardStyleRepository
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.player.TransportFace
import com.nuvio.app.features.player.SeekBubble
import com.nuvio.app.features.player.seekScale
import com.nuvio.app.features.player.PauseFace
import com.nuvio.app.features.player.PromptFace
import com.nuvio.app.features.player.facts
import com.nuvio.app.features.player.skip.NextEpisodeInfo
import com.nuvio.app.features.settings.ThemeSettingsRepository as Theme
import com.nuvio.app.features.home.HomeCatalogSettingsRepository as Home
import com.nuvio.app.features.watchprogress.ContinueWatchingCardDisplayRepository as Cards
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesRepository as Progress
import com.nuvio.app.features.player.tvLabel
import com.nuvio.app.features.player.inlineTools
import com.nuvio.app.features.player.extraSlots
import com.nuvio.app.features.player.PlayerToolbarPlacement
import com.nuvio.app.core.ui.CardDepthStyleRepository as Depth
import com.nuvio.app.core.ui.NuvioCardDepthSurface
import com.nuvio.app.features.player.PlayerToolbarLayout
import com.nuvio.app.features.player.SubtitleAppearanceControls
import com.nuvio.app.features.settings.PlayerToolbarEditorContent
import com.nuvio.app.features.settings.SettingsPage
import com.nuvio.app.features.settings.SettingsCategory
import com.nuvio.app.features.profiles.ProfileRepository
import org.jetbrains.compose.resources.stringResource

internal val LocalStudio = staticCompositionLocalOf<(Int) -> Unit> { {} }
private val panels=listOf("Navigation","Items & order","Home & layout","Dialogs & popups","Player","Timeline","Skip & Next Up","Favorites","Backup & restore","Player buttons","Subtitles","Recent changes","Appearance","Cards & posters","Continue Watching","Search","Library","Details","Sources","Pause screen","Animations","My designs","Button styles","Quick menus","Episodes","Settings window","Who’s watching","Avatars","Finding sources","Layout","Play Best","Motion","Surfaces","Text & focus","Borders & overlays","Status & player","Extra actions","Hero sources","Manage rows","Row style","Trailers","Preview","Browsing","Movie","Series","Paused movie","Paused series")
private val studioGroups=listOf("Appearance","Colors","Profiles","Navigation","Home","Cards","Continue watching","Browsing","Details","Sources","Player","Overlays","Menus","Settings","Animations","Discord RPC","My designs")
private val studioSections=listOf(
    listOf(12),listOf(32,33,34,35),listOf(26,27),listOf(0,1),listOf(2,37,40,38,39),listOf(13),listOf(14),
    listOf(15,16),listOf(17,24),listOf(29,28,18,30),listOf(4,9,36,22,5,10),listOf(19,6),
    listOf(23,3),listOf(25),listOf(31,20),listOf(41,42,43,44,45,46),listOf(21,7,11,8)
)
private fun tabName(index:Int)=when(index) {
    18->"Stream cards"
    12->"Theme & color"
    0->"Bar style"
    4->"Controls"
    2->"Hero & layout"
    21->"Saved designs"
    else->panels[index]
}
private fun Int.playerPanel()=this in 4..6 || this==19 || this==22
private fun Int.initialMode()=when(this){19->1;5->2;6->4;else->0}
private val media = listOf("All","Movies","Series","Live TV")
private val states = listOf("Playing","Paused","Seeking","Buffering","Next episode","Skip intro","Skip recap","Skip outro","Skip credits")
private val quiet = Color(0xFFB4B8C6)
private val surface = Color(0xFF101017)
private fun RailOption.panel() = when {
    this==RailOption.HomeLine -> 39
    this==RailOption.HomeMode -> 2
    this==RailOption.NavFrame -> 0
    this==RailOption.NavBacking -> 0
    this==RailOption.NavStroke -> 0
    this==RailOption.NavStrokeInk -> 0
    this==RailOption.NavOpenFill -> 0
    this==RailOption.NavOpenAlpha -> 0
    this==RailOption.NavOpenWidth -> 0
    this==RailOption.NavCellHeight -> 0
    this==RailOption.NavMarker -> 0
    this==RailOption.NavHotFill -> 0
    this==RailOption.NavHotInk -> 0
    this==RailOption.NavIdleFill -> 0
    this==RailOption.NavPadding -> 0
    this==RailOption.ThumbFit -> 5
    this==RailOption.ThumbRatio -> 5
    this==RailOption.ThumbInk -> 5
    this==RailOption.ThumbFill -> 5
    this==RailOption.ThumbEdge -> 5
    this==RailOption.ThumbTime -> 5
    this==RailOption.ThumbLine -> 5
    this==RailOption.HomeSize -> 2
    this==RailOption.HomeSide -> 2
    this==RailOption.HomeWidth -> 2
    this==RailOption.HomePad -> 2
    this==RailOption.HomeLogo -> 2
    this==RailOption.HomeLogoSize -> 2
    this==RailOption.HomeTitleInk -> 2
    this==RailOption.HomeDetailsInk -> 2
    this==RailOption.HomePlotInk -> 2
    this==RailOption.HomeArt -> 2
    this==RailOption.HomeShadeInk -> 2
    this==RailOption.HomeGround -> 2
    this==RailOption.HomeLineInk -> 39
    this==RailOption.HomeHeadingInk -> 39
    this==RailOption.HomeLineWidth -> 39
    this==RailOption.HomeLineHeight -> 39
    this==RailOption.HomeHeadingSize -> 39
    this==RailOption.HomeRowInset -> 39
    this==RailOption.HomeRowGap -> 39
    this==RailOption.HomeCardGap -> 39
    this==RailOption.HomeHeading -> 39
    this==RailOption.HomeLineStyle -> 39

    this==RailOption.PaintBackground -> 32
    this==RailOption.PaintBackgroundAmoled -> 32
    this==RailOption.PaintSurface -> 32
    this==RailOption.PaintSurfaceElevated -> 32
    this==RailOption.PaintSurfaceCard -> 32
    this==RailOption.PaintSurfaceSheet -> 32
    this==RailOption.PaintSurfaceDialog -> 32
    this==RailOption.PaintSurfacePopover -> 32
    this==RailOption.PaintNativeChrome -> 32
    this==RailOption.PaintTextPrimary -> 33
    this==RailOption.PaintTextSecondary -> 33
    this==RailOption.PaintTextMuted -> 33
    this==RailOption.PaintTextDisabled -> 33
    this==RailOption.PaintTextInverse -> 33
    this==RailOption.PaintAccent -> 33
    this==RailOption.PaintAccentStrong -> 33
    this==RailOption.PaintOnAccent -> 33
    this==RailOption.PaintFocusRing -> 33
    this==RailOption.PaintFocusBackground -> 33
    this==RailOption.PaintBorderSubtle -> 34
    this==RailOption.PaintBorderDefault -> 34
    this==RailOption.PaintBorderStrong -> 34
    this==RailOption.PaintBorderFocus -> 34
    this==RailOption.PaintBorderSelected -> 34
    this==RailOption.PaintSuccess -> 35
    this==RailOption.PaintWarning -> 35
    this==RailOption.PaintDanger -> 35
    this==RailOption.PaintInfo -> 35
    this==RailOption.PaintNeutral -> 35
    this==RailOption.PaintOverlayScrim -> 34
    this==RailOption.PaintOverlayHover -> 34
    this==RailOption.PaintOverlayPressed -> 34
    this==RailOption.PaintOverlaySelected -> 34
    this==RailOption.PaintOverlayDisabled -> 34
    this==RailOption.PaintShimmer -> 35
    this==RailOption.PaintSkeleton -> 35
    this==RailOption.PaintPlayerControlsBackground -> 35
    this==RailOption.PaintPlayerControlsForeground -> 35
    this==RailOption.PaintPlayerTimelineTrack -> 35
    this==RailOption.PaintPlayerTimelineFill -> 35
    this==RailOption.PaintPlayerSubtitlePreview -> 35
    this==RailOption.PaintPlayerBuffering -> 35
    this==RailOption.PaintParentalGuide -> 35
    this==RailOption.ExtraSubs -> 36
    this==RailOption.ExtraMini -> 36
    this==RailOption.ExtraCustomize -> 36
    this==RailOption.ExtraLock -> 36
    this==RailOption.ExtraDisc -> 36
    this==RailOption.ExtraCast -> 36
    this==RailOption.ExtraParty -> 36
    this==RailOption.ExtraStream -> 36
    this==RailOption.ExtraRecommendations -> 36
    this==RailOption.CardRatio -> 13
    this==RailOption.CardHeight -> 13
    this==RailOption.CardDim -> 13
    this==RailOption.CardFit -> 13
    this==RailOption.CardFocus -> 13
    this==RailOption.CardStroke -> 13
    this==RailOption.CardLabel -> 13
    this==RailOption.CardYear -> 13
    this==RailOption.CardScore -> 13
    this==RailOption.CardSpacing -> 13
    this==RailOption.CardBadge -> 13
    this==RailOption.CardWatched -> 13
    this==RailOption.CardBadgeInk -> 13
    this==RailOption.CardBadgeFill -> 13
    this==RailOption.CardZoom -> 13
    this==RailOption.CardShadow -> 13
    this==RailOption.CardGradient -> 13
    this==RailOption.ProgressInk -> 14
    this==RailOption.ProgressBase -> 14
    this==RailOption.ProgressSize -> 14
    this==RailOption.ProgressText -> 14
    this==RailOption.PauseInk -> 19
    this==RailOption.PauseWidth -> 19
    this==RailOption.PauseLines -> 19
    this==RailOption.PauseSpace -> 19
    this==RailOption.PauseMargin -> 19
    this==RailOption.PauseGap -> 19
    this==RailOption.PauseLogoWidth -> 19
    this==RailOption.PauseShadeColor -> 19
    this==RailOption.PauseHeadingText -> 19
    this==RailOption.SourceSide -> 29
    this==RailOption.SourceText -> 29
    this==RailOption.SourceBadge -> 29
    this==RailOption.SourceCount -> 29
    this==RailOption.SourceBackdrop -> 29
    this==RailOption.SourceFill -> 18
    this==RailOption.SourceMeta -> 18
    this==RailOption.NavBackground -> 0
    this==RailOption.NavIcons -> 0
    this==RailOption.NavActive -> 0
    this==RailOption.ControlInk -> 4
    this==RailOption.ControlFill -> 4
    this==RailOption.ControlActive -> 4
    this==RailOption.ControlSelected -> 4
    this==RailOption.TimelineFill -> 5
    this==RailOption.TimelineTrack -> 5
    this==RailOption.SkipColor -> 6
    this==RailOption.NextColor -> 6
    this==RailOption.MenuFill -> 23
    this==RailOption.MenuInk -> 23
    this==RailOption.ProfileInk -> 26
    this==RailOption.StudioInk -> 25
    this==RailOption.StudioOutline -> 25
    this==RailOption.DialogTone || this==RailOption.DialogAlpha -> 3
    ordinal>=RailOption.WindowRows.ordinal -> 25
    this==RailOption.WindowTone -> 25
    this==RailOption.WindowAlpha -> 25
    this==RailOption.WindowSize -> 25
    this==RailOption.WindowCorner -> 25
    this==RailOption.WindowEdge -> 25
    this==RailOption.WindowAccent -> 25
    this==RailOption.WindowType -> 25
    this==RailOption.WindowShade -> 25
    this==RailOption.WindowPanel -> 25
    this==RailOption.WindowFX -> 25
    this==RailOption.ProfileTone -> 26
    this==RailOption.ProfileShade -> 26
    this==RailOption.ProfileHeading -> 26
    this==RailOption.ProfileText -> 26
    this==RailOption.ProfileManage -> 26
    this==RailOption.ProfileLock -> 26
    this==RailOption.FaceSize -> 27
    this==RailOption.FaceShape -> 27
    this==RailOption.FaceGap -> 27
    this==RailOption.FaceAccent -> 27
    this==RailOption.FaceMotion -> 27
    this==RailOption.FaceZoom -> 27
    this==RailOption.LoadLabel -> 28
    this==RailOption.LoadIcon -> 28
    this==RailOption.LoadProgress -> 28
    this==RailOption.LoadCount -> 28
    this==RailOption.LoadTime -> 28
    this==RailOption.LoadShade -> 28
    this==RailOption.LoadTone -> 28
    this==RailOption.LoadAccent -> 28
    this==RailOption.LoadEmpty -> 28
    this==RailOption.SourceTone -> 29
    this==RailOption.SourceAlpha -> 29
    this==RailOption.SourceWidth -> 29
    this==RailOption.SourceShade -> 29
    this==RailOption.SourceLogo -> 29
    this==RailOption.SourceEpisode -> 29
    this==RailOption.SourceFocus -> 29
    this==RailOption.SourceActive -> 29
    this==RailOption.SourceRadius -> 29
    this==RailOption.BestMode -> 30
    this==RailOption.BestName -> 30
    this==RailOption.BestSummary -> 30
    this==RailOption.BestAccent -> 30
    this==RailOption.BestTools -> 30
    this==RailOption.SourceFile -> 18
    this==RailOption.SourceProvider -> 18
    this==RailOption.SourcePlay -> 18
    this==RailOption.SourceQuality -> 18
    this==RailOption.SourceCard -> 18
    this==RailOption.ReduceMotion -> 31
    this==RailOption.SceneSpeed -> 31
    this==RailOption.RailHide -> 0
    this==RailOption.RailAlignment -> 0
    ordinal>=RailOption.EpisodeFlow.ordinal -> 24
    ordinal>=RailOption.DetailHeight.ordinal -> 17
    ordinal>=RailOption.MenuPosition.ordinal -> 23
    ordinal>=RailOption.Action0.ordinal -> 22
    this==RailOption.Fade -> 20
    this==RailOption.PosterText || this==RailOption.PosterZoom -> 13
    this==RailOption.Pause -> 19
    this==RailOption.Seek -> 5
    ordinal>=RailOption.StreamShape.ordinal -> 18
    ordinal>=RailOption.DetailScores.ordinal -> 17
    this==RailOption.LibraryGrid -> 16
    ordinal>=RailOption.SearchGrid.ordinal -> 15
    ordinal>=RailOption.PauseMode.ordinal -> 19
    ordinal>=RailOption.IntroMode.ordinal -> 6
    ordinal>=RailOption.ThumbSize.ordinal -> 5
    ordinal>=RailOption.LabelsMode.ordinal -> 4
    ordinal < RailOption.HomeRank.ordinal -> 0
    ordinal < RailOption.HeroShade.ordinal -> 1
    ordinal < RailOption.Popup.ordinal -> 2
    ordinal < RailOption.Player.ordinal -> 3
    ordinal < RailOption.Bar.ordinal -> 4
    ordinal < RailOption.Pause.ordinal -> 5
    else -> 6
}

@Composable
internal fun StudioWindow(content: @Composable () -> Unit) {
    val nav = LocalShieldTargets.current
    val style=LocalShieldStyle.current
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if(style[RailOption.WindowShade]!=1) ShieldBackdrop(nav?.preview?.art)
        DesignFrame(style,content)
    }
}

@Composable
internal fun Line(label:String,value:String="",active:Boolean=false,modifier:Modifier=Modifier,
    onFocus:(() -> Unit)?=null, change:((Int)->Unit)?=null, swatch:Color?=null, run:()->Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape=RoundedCornerShape(10.dp)
    val color=MaterialTheme.colorScheme.primary
    val applyAction=label=="Apply"
    Row(modifier.heightIn(min=if(value.isEmpty()) 36.dp else 46.dp).clip(shape)
        .background(if(applyAction) color else if(active || focused) color.copy(alpha=if(focused) .22f else .12f) else LocalShieldStyle.current.rowFill(color))
        .border(if(focused) 2.dp else 1.dp,if(focused && applyAction) Color.White else if(focused) color else Color.White.copy(alpha=.12f),shape)
        .onFocusChanged { focused=it.isFocused; if(it.isFocused) onFocus?.invoke() }
        .onPreviewKeyEvent {
            if(change==null || it.type!=KeyEventType.KeyDown) false
            else when(it.key) {
                Key.DirectionLeft -> { change(-1); true }
                Key.DirectionRight -> { change(1); true }
                else -> false
            }
        }.clickable(onClick=run).padding(horizontal=11.dp,vertical=8.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        if(swatch!=null) Box(Modifier.size(21.dp).background(swatch,shape).border(1.dp,Color.White,shape))
        Text(label,Modifier.weight(1f,fill=value.isNotEmpty()),color=if(applyAction) MaterialTheme.colorScheme.onPrimary else LocalShieldStyle.current.paint(RailOption.StudioInk,Color.White),fontSize=15.sp,lineHeight=18.sp,
            fontWeight=FontWeight.Medium,maxLines=2,overflow=TextOverflow.Ellipsis)
        if(value=="On" || value=="Off") {
            val on=value=="On"
            Box(Modifier.size(42.dp,24.dp).background(if(on) LocalShieldStyle.current.tint(RailOption.WindowSwitch,color) else Color(0xFF585866),RoundedCornerShape(50)).padding(3.dp),
                contentAlignment=if(on) Alignment.CenterEnd else Alignment.CenterStart) {
                Box(Modifier.size(18.dp).background(Color.White,RoundedCornerShape(50)))
            }
        } else if(value.isNotEmpty()) {
            if(change!=null) Text("‹",color=quiet,fontSize=21.sp)
            Text(value,color=if(focused || active) Color.White else quiet,fontSize=14.sp,maxLines=2,
                lineHeight=17.sp,overflow=TextOverflow.Ellipsis,modifier=Modifier.widthIn(max=155.dp))
            if(change!=null) Text("›",color=quiet,fontSize=21.sp)
        }
    }
}

@Composable
internal fun StudioInspector(group:ShieldSettingsTargets,page:SettingsPage,category:SettingsCategory,modifier:Modifier,obscured:Boolean) {
    val heading=stringResource(if(page==SettingsPage.Root) category.labelRes else page.titleRes)
    val title=group.inspected.ifBlank { heading }
    val player=page.name.startsWith("Playback") || title.contains("player",true)
    val service=category==SettingsCategory.Services || title.contains("Discord",true)
    val panel=when {
        page==SettingsPage.MetaScreen -> 17
        page==SettingsPage.PlaybackSubtitles -> 10
        page==SettingsPage.PlaybackInterface -> 9
        player -> 4
        title.contains("navigation",true) -> 0
        category==SettingsCategory.Look -> 12
        else -> 3
    }
    Column(modifier.background(MaterialTheme.colorScheme.surface.copy(alpha=.65f)).padding(14.dp).verticalScroll(rememberScrollState()),
        verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text(heading,color=MaterialTheme.colorScheme.primary,fontSize=14.sp)
        Text(title,color=Color.White,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis,fontSize=18.sp)
        if(page==SettingsPage.ContinueWatching) {
            val card by com.nuvio.app.features.watchprogress.ContinueWatchingCardDisplayRepository.uiState.collectAsState()
            val prefs by com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesRepository.uiState.collectAsState()
            if(prefs.isVisible) Box(Modifier.fillMaxWidth().aspectRatio(1.78f).clip(RoundedCornerShape(14.dp)).background(Color(0xFF29354B))) {
                if(!obscured) ShieldBackdrop(LocalShieldTargets.current?.preview?.art)
                if(card.showStatusBadge) Text("Up next",Modifier.padding(8.dp).background(Color.Black).padding(4.dp),color=Color.White)
                if(card.showTitle) Text("Afterlight",Modifier.align(Alignment.BottomStart).padding(12.dp),color=Color.White)
                Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(.65f).height(4.dp).background(MaterialTheme.colorScheme.primary))
            } else Text("Row hidden",color=quiet)
        } else if(page==SettingsPage.PlaybackBuffer) {
            val p by PlayerSettingsRepository.uiState.collectAsState()
            Text("Start  ·  ${p.playbackStartBufferSeconds}s",color=Color.White)
            Text("Resume  ·  ${p.playbackRebufferSeconds}s",color=Color.White)
            Text("Buffer  ·  ${p.playbackMinBufferSeconds}–${p.playbackMaxBufferSeconds}s",color=Color.White)
            Text(if(p.customPlaybackBuffersEnabled) "Custom targets" else "Automatic buffering",color=quiet)
        } else if(page==SettingsPage.PlaybackAudio) {
            val p by PlayerSettingsRepository.uiState.collectAsState()
            Text("Preferred language   "+p.preferredAudioLanguage,color=Color.White)
            Text(if(p.androidAudioPassthroughEnabled) "Audio passthrough enabled" else "Audio passthrough off",color=quiet)
        } else if(service) {
            Column(Modifier.fillMaxWidth().background(Color(0xFF272B3D),RoundedCornerShape(14.dp)).padding(14.dp)) {
                if(title.contains("discord",true)) {
                    Text("Discord  ·  Example",color=quiet)
                    Text("Watching Afterlight",color=Color.White)
                    Text("S1 E2    •    18:42",color=quiet)
                } else Text("Service settings",color=Color.White)
                Text("Preview only. No account changes.",color=quiet,fontSize=12.sp)
            }
        } else if(player || category==SettingsCategory.Look || title.contains("designer",true)) {
            if(obscured) Spacer(Modifier.fillMaxWidth().aspectRatio(16f/9))
            else Scene(LocalShieldStyle.current,panel,0,0)
        }
        group.toggle?.let { checked ->
            Text(if(checked) "On  →  Off" else "Off  →  On",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
            Text("Close the preview to change this setting.",color=quiet,fontSize=13.sp)
        }
        Text(group.info.ifBlank { "Use ↑ ↓ to browse, OK to open and Back to return." },color=quiet,fontSize=14.sp,maxLines=6,overflow=TextOverflow.Ellipsis)

    }
}

@Composable
private fun Scene(style:ShieldStyle,panel:Int,state:Int,sample:Int,field:RailOption?=null) {
    val art=LocalShieldTargets.current?.preview?.art
    val heroVisible=panel!=2 || Home.uiState.collectAsState().value.heroEnabled
    val oled=panel==12 && Theme.amoledEnabled.collectAsState().value
    val accent=style.accent(MaterialTheme.colorScheme.primary)
    val player=if(panel.playerPanel() || panel==9 || panel==10 || panel==36) PlayerSettingsRepository.uiState.collectAsState().value else PlayerSettingsRepository.uiState.value
    val poster=if(panel in 0..2) PosterCardStyleRepository.uiState.collectAsState().value else PosterCardStyleRepository.uiState.value
    val demo=remember { ShieldTargets() }
    BoxWithConstraints(Modifier.aspectRatio(16f/9).clip(RoundedCornerShape(12.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF263B59),Color(0xFF8F5666),Color(0xFF10101D))))) {
        val scale=constraints.maxWidth.coerceAtLeast(1)/960f
        CompositionLocalProvider(LocalDensity provides Density(scale,1f),LocalShieldStyle provides style) {
            Box(Modifier.fillMaxSize()) {
                if((panel==12 && oled) || (!heroVisible)) Box(Modifier.fillMaxSize().background(Color.Black))
                else ShieldBackdrop(art)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha=.15f),Color(0xE7080910)))))
                if(panel in 32..35) {
                    PaletteExample(style,field)
                } else if(panel==13 || panel==14) {
                    CardExample(style,panel,art,sample)
                } else if(panel==18 || panel in 25..31) {
                    NewScene(style,panel,sample)
                } else if(panel==10) {
                    val sub=player.subtitleStyle
                    Text("Beyond the ridge, a light.",Modifier.align(Alignment.BottomCenter)
                        .padding(bottom=(24+sub.bottomOffset).dp).background(sub.backgroundColor).padding(6.dp),
                        fontSize=sub.fontSizeSp.sp,color=sub.textColor,fontWeight=if(sub.bold) FontWeight.Bold else FontWeight.Normal,
                        style=androidx.compose.ui.text.TextStyle(shadow=if(sub.outlineEnabled)
                            androidx.compose.ui.graphics.Shadow(color=sub.outlineColor,blurRadius=sub.outlineWidth.toFloat()) else null))
                } else if(panel.playerPanel() || panel==9 || panel==36) {
                    val demoActions=if(panel==22) RailOption.entries.slice(RailOption.Action0.ordinal..RailOption.Action22.ordinal).map { when(it) {
                        RailOption.Action0 -> "Play"
                        RailOption.Action1 -> "−10s"
                        RailOption.Action2 -> "+10s"
                        else -> it.title
                    } } else buildList {
                        add(if(state==1) "Play" else "Pause")
                        if(player.showSkipButtons && style.lane!=3) {
                            add("−${player.skipBackwardSeconds}s")
                            add("+${player.skipForwardSeconds}s")
                        }
                        val available=player.toolbarLayout.entries.map { it.button.tvLabel() }+extraSlots.keys+"Recommendations"
                        addAll(inlineTools(player.toolbarLayout,available,style,panel==36 || (panel==9 && sample%2!=0)))
                        add("Exit")
                    }
                    val showPause=state==1 && style[RailOption.PauseMode]!=2 && (player.pauseOverlayEnabled || style[RailOption.PauseMode]==1)
                    val bar=state!=1 || style[RailOption.PauseBar]==0
                    if(showPause) PauseFace(style,"Afterlight",null,"S1 E2   The crossing","A signal from the mountains changes the course of the expedition.",
                        "Mia Vale   •   James Lee",style.facts("Adventure   ·   Drama","8.6","2026"),4958000L,bar)
                    if(bar && state<4) Box(Modifier.fillMaxSize(),contentAlignment=Alignment.BottomCenter) {
                        TransportFace(style,"Afterlight",null,if(style.lane==2) "S1 E2   ·   The crossing" else null,
                            demoActions,if(panel==36 || panel==9 && sample%2!=0) (demoActions.indexOf("Less")+1).coerceAtMost(demoActions.lastIndex) else if(panel==22) sample.mod(demoActions.size) else 0,state==2,state!=1,1122000L,if(style.lane==3) 0L else 6080000L,
                            player.toolbarLayout.alignment,player.playerControlGlassEnabled,compact=showPause,
                            frame={ if(state==2) SeekBubble(style,1122000L,6080000L,player.seekPreviewEnabled) {
                                if(art!=null) ShieldBackdrop(art,style.seekScale())
                                else Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
                                    val frame=if(style[RailOption.ThumbFit]==0) Modifier.fillMaxSize() else Modifier.aspectRatio(4f/3f)
                                    Box(frame.background(Brush.verticalGradient(listOf(Color(0xFF568CBD),Color(0xFF101A3A)))),contentAlignment=Alignment.Center){
                                        Text("Afterlight",color=Color.White,fontSize=16.sp)
                                    }
                                }
                            } })
                    }
                    if(state==3) Text("Buffering…",Modifier.align(Alignment.Center),color=Color.White,fontSize=28.sp)
                    if(state>=4) {
                        var count by remember(state,style.nextSeconds()) { mutableStateOf(style.nextSeconds()) }
                        LaunchedEffect(state,style.nextSeconds()) {
                            if(state==4) while(true) { kotlinx.coroutines.delay(1000); count=if(count==1) style.nextSeconds() else count-1 }
                        }
                        val next=if(state==4) NextEpisodeInfo("demo",1,3,"Northern lights",art,"The crew follows the signal into the valley.",null,true,false,null) else null
                        PromptFace(style,next,states[state],count,true,0,false)
                    }
                } else if(panel==23) {
                    QuickMenuExample(style,art,sample)
                } else if(panel==17 || panel==24) {
                    TitleExample(style,panel==24,art,sample)
                } else if(panel in 13..18 || panel==20) {
                    BrowseExample(style,panel,art)
                } else {
                    val home by Home.uiState.collectAsState()
                    val navSample=if(panel in 0..1) sample else -1
                    val entry=when(panel) {
                        38 -> home.items.getOrNull(sample)
                        37 -> remember(home.items) { home.items.filterNot { it.isCollection } }.getOrNull(sample)
                        else -> null
                    }
                    BoxWithConstraints(Modifier.fillMaxSize().padding(style.contentInset(navSample>=0))) {
                        val h=if(home.heroEnabled) style.heroHeight(maxHeight) else 0.dp
                        if(home.heroEnabled) HomeBannerFace(
                            ShieldPreview("Afterlight",art,when(panel) {
                                37 -> entry?.displayTitle ?: "Featured sources"
                                40 -> if(home.heroTrailerPlaybackEnabled) "Trailer after "+home.heroTrailerStartDelaySeconds+"s" else "Trailers off"
                                else -> "S1 E2    The crossing    •    Adventure"
                            },"At the edge of winter, a lone explorer heads north. One last signal leads across the ice.",LocalShieldTargets.current?.preview?.logo),
                            h,home.heroStyle==com.nuvio.app.features.home.HomeHeroStyle.CARD,true){
                            Text("★  8.6",color=Color(0xFFFFCE68),fontSize=18.sp)
                        }
                        Column(Modifier.fillMaxSize().padding(top=h).padding(horizontal=style.rowInset(22.dp))) {
                        CompositionLocalProvider(LocalHomeShelves provides true) {
                            com.nuvio.app.core.ui.NuvioShelfSectionHeader(title=entry?.displayTitle ?: "Continue Watching")
                        }
                        Spacer(Modifier.height(if(style[RailOption.HomeRowGap]==0) 10.dp else style.steps(RailOption.HomeRowGap).dp))
                        Row(horizontalArrangement=Arrangement.spacedBy(if(style[RailOption.HomeCardGap]==0) 12.dp else style.steps(RailOption.HomeCardGap).dp)) {
                            listOf("North","Shore","Orbit","Echo").forEachIndexed { i,name ->
                                Box(Modifier.weight(1f).height(listOf(112,105,97)[style[RailOption.PosterZoom]].dp)
                                    .clip(RoundedCornerShape(poster.cornerRadiusDp.dp))
                                    .background(Brush.linearGradient(listOf(listOf(Color(0xFF76424A),Color(0xFF338899),Color(0xFF535583),Color(0xFF986137))[i],Color(0xFF141522))))) {
                                    if(i==0) ShieldBackdrop(art)
                                    if(navSample<0 && i==0) Box(Modifier.fillMaxSize().border(4.dp,accent,RoundedCornerShape(poster.cornerRadiusDp.dp)))
                                    if(style[RailOption.PosterText]==0 && !poster.hideLabelsEnabled)
                                        Text(name,Modifier.align(Alignment.Center),color=Color.White,fontSize=22.sp)
                                    Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(.28f+.14f*i).height(5.dp).background(accent))
                                }
                            }
                        }
                    }
                    }
                    ShieldRail(AppScreenTab.Home,true,{},{},demo,{},demo=true,sample=navSample)
                    if(panel==3) {
                        val shape=RoundedCornerShape(listOf(20,0,14,30)[style[RailOption.Popup]].dp)
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.55f)))
                        Column(Modifier.align(Alignment.Center).width(listOf(556,480,680)[style[RailOption.PopupWidth]].dp)
                            .background(style.dialogSurface(surface),shape).border(if(style[RailOption.PopupBorder]==2) 2.dp else 1.dp,
                                listOf(accent,quiet,accent,Color.Transparent)[style[RailOption.PopupBorder]],shape).padding(24.dp)) {
                            Text("Audio language",fontWeight=FontWeight.Bold,fontSize=24.sp,color=Color.White)
                            Text("✓   English",Modifier.padding(vertical=18.dp),color=accent,fontSize=20.sp)
                            Text("Dutch",color=Color.White,fontSize=20.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun StudioEditor(initial:Int,openPage:(SettingsPage)->Unit,close:()->Unit) {
    val profile by ProfileRepository.state.collectAsState()
    LaunchedEffect(Unit) { PlayerSettingsRepository.ensureLoaded(); PosterCardStyleRepository.ensureLoaded(); Depth.ensureLoaded(); Theme.ensureLoaded(); Cards.ensureLoaded(); Progress.ensureLoaded() }
    val saved=LocalShieldStyle.current
    val update=LocalUpdateShieldStyle.current
    val files=LocalStudioFiles.current
    val id=profile.activeProfile?.profileIndex ?: 1
    val ownerKey=DiscordTv.designKey
    val discordDriver=DiscordTv.driver
    val rpc=remember(ownerKey,discordDriver){ RpcDesk(ownerKey,discordDriver) }
    var leaveRpc by remember(rpc) {mutableStateOf(false)}
    var section by remember { mutableStateOf(initial.takeIf { it in panels.indices } ?: 12) }
    var mode by remember { mutableStateOf(initial.initialMode()) }
    var sample by remember { mutableStateOf(0) }
    var full by remember { mutableStateOf(false) }
    var compare by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var simple by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<RailOption?>(null) }
    var hover by remember { mutableStateOf<Pair<RailOption,Int>?>(null) }
    var expanded by remember { mutableStateOf<RailOption?>(null) }
    var picker by remember { mutableStateOf<RailOption?>(null) }
    var draft by remember(id) { mutableStateOf(saved) }
    val undo=remember(id) { mutableStateListOf<ShieldStyle>() }
    val redo=remember(id) { mutableStateListOf<ShieldStyle>() }
    var message by remember { mutableStateOf("") }
    val dirty=remember(draft,saved) { draft.copy(lane=0)!=saved.copy(lane=0) }
    val lists=remember(id) { mutableMapOf<Int, LazyListState>() }
    val list=lists.getOrPut(section) { LazyListState() }
    val groupIndex=studioSections.indexOfFirst { section in it }.coerceAtLeast(0)
    val children=studioSections[groupIndex]
    val last=remember(id) { studioSections.map { it.first() }.toMutableList() }
    val body=remember { FocusRequester() }
    val modalTarget=remember { FocusRequester() }
    val optionTargets=remember(id) { mutableMapOf<RailOption,FocusRequester>() }
    val previewActions=remember { FocusRequester() }
    var readyPanel by remember { mutableStateOf(section) }
    // Skip building intermediate previews while a held remote crosses several tabs.
    LaunchedEffect(section) {
        if(readyPanel!=section) {
            kotlinx.coroutines.delay(85)
            readyPanel=section
        }
    }
    val activeTab=remember { FocusRequester() }
    val childTab=remember { FocusRequester() }
    var restoreOption by remember { mutableStateOf(false) }
    var restorePreview by remember { mutableStateOf(false) }
    fun switchPanel(index:Int) {
        if(section==index) return
        last[groupIndex]=section
        section=index
        if(index in 42..46) rpc.sample=index-42
        last[studioSections.indexOfFirst { index in it }]=index
        selected=null
        expanded=null
        hover=null
        sample=0
        compare=false
        message=""
        mode=index.initialMode()
        if(index==6) draft=draft.copy(lane=2)
    }
    fun leaveChoice() {
        expanded=null
        hover=null
        restoreOption=true
    }
    var recent by remember(id) { mutableStateOf(files?.read("changes$id").orEmpty().split(",").mapNotNull { it.toIntOrNull() }) }
    val visible=if(section==7 || section==11) selected?.panel() ?: 0 else section
    val hovered=hover?.takeIf { it.first==expanded }
    val displayed=if(compare) saved.copy(lane=draft.lane) else if(hovered!=null) draft.withLabel(hovered.first,"").set(hovered.first,hovered.second) else draft
    fun edit(next:ShieldStyle) {
        if(next==draft) return
        if(undo.size>=50) undo.removeAt(0)
        undo.add(draft); redo.clear()
        draft=next; hover=null; compare=false; message=""
    }
    fun applyDraft() {
        val changed=RailOption.entries.filter { option ->
            draft.colors[option.ordinal]!=saved.colors[option.ordinal] || draft.names[option.ordinal]!=saved.names[option.ordinal] || (0..3).any { lane -> draft.copy(lane=lane)[option]!=saved.copy(lane=lane)[option] }
        }.map { it.ordinal }
        recent=(changed+recent).distinct().take(20)
        files?.write("changes$id",recent.joinToString(","))
        update(draft)
        compare=false
        message=if(changed.any{it in RailOption.ProfileTone.ordinal..RailOption.FaceZoom.ordinal || it==RailOption.ProfileInk.ordinal}) "Profile chooser saved for this device" else "Saved to this profile"
    }
    fun back() {
        when {
            full -> { full=false; restorePreview=true }
            confirm -> confirm=false
            expanded!=null -> leaveChoice()
            leaveRpc -> leaveRpc=false
            rpc.dirty -> leaveRpc=true
            dirty -> confirm=true
            else -> close()
        }
    }
    LaunchedEffect(expanded,full,confirm,picker,leaveRpc) {
        if(picker!=null) return@LaunchedEffect
        val target=when {
            full || confirm || leaveRpc -> modalTarget
            restorePreview -> previewActions
            restoreOption -> selected?.let { optionTargets[it] } ?: body
            expanded!=null -> body
            else -> activeTab
        }
        restorePreview=false
        restoreOption=false
        repeat(5) {
            withFrameNanos { }
            if(runCatching { target.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
        }
        runCatching { body.requestFocus() }
    }
    Dialog(onDismissRequest={ back() },properties=DialogProperties(usePlatformDefaultWidth=false,dismissOnClickOutside=false)) {
    picker?.let { opt ->
        StudioColorDialog(opt,draft,{picker=null; restoreOption=expanded==null},{next->edit(next); picker=null;leaveChoice()}){trial->
            Scene(trial,opt.panel(),mode,sample,opt)
        }
    }
        if(full) {
            Box(Modifier.fillMaxSize().background(Color.Black).focusRequester(modalTarget).tvPanel().onPreviewKeyEvent {
                if(it.type!=KeyEventType.KeyDown) false
                else if(visible in 0..1 && it.key in listOf(Key.DirectionUp,Key.DirectionDown,Key.DirectionLeft,Key.DirectionRight)) {
                    val edge=displayed[RailOption.Edge]
                    val toward=listOf(Key.DirectionLeft,Key.DirectionUp,Key.DirectionRight,Key.DirectionDown)
                    if(it.key==toward[edge]) sample=sample.coerceAtLeast(0)
                    else if(it.key==toward[(edge+2)%4]) sample=-1
                    else if(sample>=0) sample=(sample+if(it.key==Key.DirectionRight || it.key==Key.DirectionDown) 1 else -1).mod(5)
                    true
                }
                else when(it.key) {
                    Key.DirectionRight,Key.DirectionLeft -> {
                        val delta=if(it.key==Key.DirectionRight) 1 else -1
                        if(visible.playerPanel()) mode=(mode+delta).mod(states.size) else sample=(sample+delta).mod(if(visible==9) 60 else 5)
                        true
                    }
                    else -> false
                }
            }.clickable { back() },contentAlignment=Alignment.Center) { Scene(displayed,visible,mode,sample,selected) }
        } else if(leaveRpc) {
            Column(Modifier.width(380.dp).background(surface,RoundedCornerShape(20.dp)).padding(18.dp).tvPanel(),
                verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text("Unsaved Discord cards",color=Color.White,fontSize=20.sp)
                Line("Keep editing",modifier=Modifier.focusRequester(modalTarget)){leaveRpc=false}
                Line("Save cards and continue"){if(rpc.save()){leaveRpc=false;back()}}
                Line("Discard card edits"){rpc.revert();leaveRpc=false;back()}
                if(rpc.message.isNotBlank()) Text(rpc.message,color=quiet,fontSize=14.sp)
            }
        } else if(confirm) {
            Column(Modifier.width(360.dp).background(surface,RoundedCornerShape(20.dp)).padding(18.dp).tvPanel(),
                verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("Unsaved design",color=Color.White,fontSize=20.sp)
                Line("Keep editing",modifier=Modifier.focusRequester(modalTarget)) { confirm=false }
                Line("Apply and close") { applyDraft(); close() }
                Line("Discard changes") { close() }
            }
        } else StudioWindow {
            Column(Modifier.fillMaxSize().padding(horizontal=22.dp,vertical=12.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Design Studio",fontSize=27.sp,lineHeight=29.sp,fontWeight=FontWeight.Bold,color=Color.White)
                        Text("Customize your nuvio Your way and love it.",fontSize=14.sp,lineHeight=18.sp,color=quiet)
                    }
                    if(section !in 41..46) Line("Reset colors") { edit(draft.copy(colors=emptyMap())) }
                    Line("Close") { back() }
                }
                ShieldTabs(studioGroups,groupIndex,anchor=activeTab,
                    enter={ runCatching { childTab.requestFocus() } }) { switchPanel(last[it]) }
                Spacer(Modifier.height(4.dp))
                key(groupIndex) { ShieldTabs(children.map { tabName(it) },children.indexOf(section),small=true,anchor=childTab,
                    enter={ runCatching { body.requestFocus() } },up={runCatching{activeTab.requestFocus()} }) { switchPanel(children[it]) } }
                Spacer(Modifier.height(8.dp))
                if(section in 41..46) {
                    Box(Modifier.weight(1f).fillMaxWidth()){
                        RpcWorkspace(section,rpc,body,list){next->
                            switchPanel(next)
                            restoreOption=false
                        }
                    }
                } else Row(Modifier.weight(1f).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(17.dp)) {
                Box(Modifier.weight(if(section==8 || section==21) 1f else .47f).fillMaxHeight().focusRequester(body).focusGroup()) {
                val optionChoice=expanded
                if(section==8 || section==21) {
                    if(dirty) Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("Save or discard this design before restoring.",color=Color.White)
                        Line("Apply") { applyDraft() }
                        Line("Discard") { draft=saved; undo.clear(); redo.clear() }
                    } else BackupPanel(id,files,saved,section==21) { restored ->
                        draft=restored; update(restored); undo.clear(); redo.clear()
                    }
                } else {
                    val options=remember(section,simple,recent,draft.stars) { RailOption.entries.filter { option ->
                        if(section==11) option.ordinal in recent else if(section==7) option.ordinal in draft.stars
                        else if(section==23 && option in listOf(RailOption.Popup,RailOption.PopupWidth,RailOption.PopupBorder)) true
                        else option.panel()==section &&
                            (!simple || section>=12 || option in listOf(RailOption.Edge,RailOption.Labels,RailOption.Dock,RailOption.Tint,
                                RailOption.Icons,RailOption.Avatar,RailOption.HeroText,RailOption.PosterText,RailOption.Popup,
                                RailOption.Player,RailOption.PlayerTint,RailOption.Title,RailOption.Ink,RailOption.Bar,
                                RailOption.Pause,RailOption.NextSize))
                    }.sortedBy { when(it) {
                        RailOption.Edge, RailOption.Player -> -4
                        RailOption.LabelsMode -> -3
                        RailOption.Surface -> -2
                        RailOption.GlassTint -> -1
                        else -> it.ordinal
                    } } }
                    if(optionChoice!=null) {
                        val option=optionChoice
                        Column(Modifier.fillMaxSize().tvScrollContainer().verticalScroll(rememberScrollState()),
                            verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            Line("‹  "+option.title,modifier=Modifier.fillMaxWidth()) { leaveChoice() }
                            if(option.canPaint) Line("Custom color",draft.colors[option.ordinal]?.hexCode() ?: "Choose",modifier=Modifier.fillMaxWidth(),swatch=draft.colors[option.ordinal]?.let{Color(it)} ?: draft.defaultInk(option)) { hover=null; picker=option }
                            if(option.editableLabel) {
                                androidx.compose.material3.OutlinedTextField(
                                    value=draft.names[option.ordinal].orEmpty(),
                                    onValueChange={ edit(draft.withLabel(option,it)) },
                                    label={ Text("Custom label") },singleLine=true,
                                    modifier=Modifier.fillMaxWidth().tvControl())
                            }
                            option.values.forEachIndexed { index,name ->
                                Line(name,if(draft[option]==index && option.ordinal !in draft.colors) "✓" else "",draft[option]==index && option.ordinal !in draft.colors,
                                    Modifier.fillMaxWidth().onFocusChanged { focus ->
                                        if(focus.isFocused) hover=option to index
                                        else if(hover==(option to index)) hover=null
                                    }) { edit(draft.withLabel(option,"").set(option,index)); leaveChoice() }
                            }
                            Line("Reset option",modifier=Modifier.fillMaxWidth()) { edit(draft.reset(option)); leaveChoice() }
                            Line(if(option.ordinal in draft.stars) "Remove favorite" else "Add favorite",modifier=Modifier.fillMaxWidth()) {
                                edit(draft.copy(stars=if(option.ordinal in draft.stars) draft.stars-option.ordinal else draft.stars+option.ordinal))
                                leaveChoice()
                            }
                        }
                    } else
                    if(section==37 || section==38) {
                        StudioCatalogs(section==37,list,{sample=it},draft[RailOption.HomeMode]) { edit(draft.set(RailOption.HomeMode,1)) }
                    } else if(section==9 || section==10) {
                        val p by PlayerSettingsRepository.uiState.collectAsState()
                        Column(Modifier.fillMaxSize()) {
                            Text("Changes save immediately",color=quiet,fontSize=13.sp)
                            if(section==9) {
                                val layout=p.toolbarLayout
                                LazyColumn(Modifier.fillMaxSize().tvScrollContainer(),state=list,verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                    item { Line("Alignment",layout.alignment.name,modifier=Modifier.fillMaxWidth()){
                                        val all=com.nuvio.app.features.player.PlayerControlBarAlignment.entries
                                        PlayerSettingsRepository.setToolbarLayout(layout.withAlignment(all[(layout.alignment.ordinal+1)%all.size]))
                                    } }
                                    item { Text("OK changes group. Left / Right moves an action.",color=quiet,fontSize=13.sp) }
                                    items(layout.entries,key={it.button.name}) { entry->
                                        val i=layout.entries.indexOf(entry)
                                        Line(entry.button.tvLabel(),listOf("Primary","Expanded","Hidden")[entry.placement.ordinal],modifier=Modifier.fillMaxWidth(),
                                            change={delta->PlayerSettingsRepository.setToolbarLayout(layout.moved(i,i+delta))},
                                            onFocus={ sample=if(entry.placement==PlayerToolbarPlacement.OVERFLOW) 1 else 0 }){
                                            PlayerSettingsRepository.setToolbarLayout(layout.withPlacement(entry.button,PlayerToolbarPlacement.entries[(entry.placement.ordinal+1)%3]))
                                        }
                                    }
                                    item { Line("Restore default buttons"){PlayerSettingsRepository.setToolbarLayout(PlayerToolbarLayout.Default)} }
                                }
                            }
                            else Column(Modifier.fillMaxWidth().tvScrollContainer().verticalScroll(rememberScrollState())) {
                                SubtitleAppearanceControls(style=p.subtitleStyle,spacing=8.dp,onStyleChanged=PlayerSettingsRepository::setSubtitleStyle)
                            }
                        }
                    } else LazyColumn(Modifier.fillMaxSize().tvScrollContainer(),state=list,verticalArrangement=Arrangement.spacedBy(6.dp)) {

                        if(section in listOf(2,5,6,12,13,14,16,17,18,40)) item {
                            Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                if(section==40 && draft[RailOption.HomeMode]!=2)
                                    Line("Use carousel & trailers","Apply to activate"){edit(draft.set(RailOption.HomeMode,2))}
                                StudioLinks(section,dirty,openPage)
                            }
                        }
                        if(section==0 && draft[RailOption.NavBacking]==0 && draft[RailOption.Labels]!=1) item {
                            Text("The pill disappears on expansion. Choose Show under Menu surface to keep it behind labels.",color=quiet,fontSize=13.sp)
                        }
                        if(section==2 && draft[RailOption.HomeMode]==2) item {
                            Text("The carousel uses its own artwork layout. Hero styling applies to focused and featured titles.",color=quiet,fontSize=13.sp)
                        }
                        if(section==26 || section==27) item { Text("Shared across profiles on this TV.",color=quiet,fontSize=13.sp) }
                        if(section==25) item { Line("Restore window defaults") { edit(RailOption.entries.filter{it.panel()==25}.fold(draft){d,o->d.reset(o)}) } }
                        if(section==30) item { Text("Play Best requires smart sorting and an available recommendation.",color=quiet,fontSize=13.sp) }
                        if(section==23) item { Text("Hold OK on a poster or Continue Watching card. Corners, width and border also apply to dialogs.",color=quiet,fontSize=13.sp,lineHeight=17.sp) }
                        if(section==24) item { Text("Use the saved layout to follow the Details settings. Press the magnifier to search.",color=quiet,fontSize=13.sp,lineHeight=17.sp) }
                        if(section==6) item { Text("Player setting inherits your existing rules. Skip prompts require chapter or provider timestamps.",color=quiet,fontSize=13.sp) }
                        if(section in 4..7 || section==11 || section==19 || section==22) item {
                            Line("Applies to",media[draft.lane],modifier=Modifier.fillMaxWidth()) {
                                draft=draft.copy(lane=(draft.lane+1)%4)
                            }
                        }
                        if(options.isEmpty() && (section==7 || section==11)) item { Text(if(section==11) "Apply a design to see changes." else "Star any control to find it here.",color=quiet) }
                        items(options,key={ it.name }) { option ->
                            Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                val title=when(option) {
                                    RailOption.Player -> "Preset"
                                    RailOption.LabelsMode -> "Buttons"
                                    RailOption.Surface -> "Control background"
                                    else -> option.title
                                }
                                Line((if(option.ordinal in draft.stars) "★ " else "")+title,
                                    draft.colors[option.ordinal]?.hexCode() ?: draft.names[option.ordinal] ?: option.values[draft[option]],false,
                                    Modifier.fillMaxWidth().focusRequester(optionTargets.getOrPut(option) { FocusRequester() }).onPreviewKeyEvent {
                                        if(it.type!=KeyEventType.KeyDown) false
                                        else when(it.key) {
                                            Key.DirectionRight -> { runCatching { previewActions.requestFocus() }; true }
                                            Key.DirectionLeft -> { runCatching { childTab.requestFocus() }; true }
                                            else -> false
                                        }
                                    },
                                    swatch=if(option.canPaint) draft.colors[option.ordinal]?.let{Color(it)} ?: draft.defaultInk(option) else null,
                                    onFocus={
                                        selected=option
                                        if(option==RailOption.NavFrame || option==RailOption.NavStroke || option==RailOption.NavStrokeInk || option==RailOption.NavBackground || option==RailOption.Opacity || option==RailOption.Dock) sample=-1
                                        if(option==RailOption.NavOpenAlpha || option==RailOption.NavOpenFill || option==RailOption.NavOpenWidth || option==RailOption.NavBacking || option==RailOption.NavMarker) sample=2
                                        if(option==RailOption.LoadEmpty) sample=3 else if(option.panel()==28) sample=0
                                        if(option.panel()==22) sample=(option.ordinal-RailOption.Action0.ordinal).coerceIn(0,22)
                                        if(option.panel().playerPanel()) mode=when(option) {
                                            RailOption.RecapMode -> 6
                                            RailOption.OutroMode -> 7
                                            RailOption.CreditsMode -> 8
                                            RailOption.IntroMode,RailOption.SkipPlace,RailOption.SkipTime,RailOption.SkipSize,RailOption.SkipLook,RailOption.SkipOpacity -> 5
                                            RailOption.Pause -> 1
                                            RailOption.Seek -> 2
                                            RailOption.SkipShape,RailOption.SkipColor -> 5
                                            else -> option.panel().initialMode()
                                        }
                                    }) { selected=option; if(option.canPaint && option.values.size==1) picker=option else expanded=option }
                            }
                        }
                        if(section==4) item {
                            Column(verticalArrangement=Arrangement.spacedBy(6.dp)) { StudioLinks(section,dirty,openPage) }
                        }
                        if(options.isNotEmpty() || simple) item { Line(if(simple) "Advanced controls" else "Simple controls") { simple=!simple; expanded=null } }
                        if(options.isNotEmpty()) item { Line("Reset visible controls") { edit(options.fold(draft) { d,o -> d.reset(o) }) } }
                    }
                }
                }
                if(section!=8 && section!=21) {
                    Spacer(Modifier.fillMaxHeight().width(1.dp).background(Color.White.copy(alpha=.12f)))
                    Column(Modifier.weight(.53f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text(if(compare) "Saved design" else if(hovered!=null) "Live preview  ·  OK to choose" else "Live preview"+if(dirty) "   •   Unsaved" else "",
                            color=Color.White,fontSize=17.sp,lineHeight=20.sp,fontWeight=FontWeight.Bold)
                        Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center) {
                            if(section==readyPanel && picker==null) Scene(displayed,visible,mode,sample,selected)
                            else Text(panels[visible],color=quiet,fontSize=18.sp)
                        }
                        Row(Modifier.fillMaxWidth().focusRequester(previewActions).focusGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            Line("Full screen",modifier=Modifier.weight(1.16f).onPreviewKeyEvent {
                                if(it.type==KeyEventType.KeyDown && it.key==Key.DirectionLeft) {
                                    val target=selected?.let { optionTargets[it] }
                                    if(target==null || !runCatching{target.requestFocus()}.getOrDefault(false)) runCatching { body.requestFocus() }
                                    true
                                } else false
                            }) { full=true }
                            Line(if(compare) "Draft" else "Compare",modifier=Modifier.weight(1f)) { compare=!compare }
                            Line("Apply",active=true,modifier=Modifier.weight(.86f)) { applyDraft() }
                        }
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            Line(if(visible==9) "More / Less" else if(visible in 25..27 || visible==31) "Replay" else if(visible==28) "Cycle status" else if(visible.playerPanel()) states[mode] else if(visible==23 || visible==24 || visible==17) "Cycle focus" else if(sample<0) "Collapsed" else "Cycle focus",modifier=Modifier.weight(1.55f)) {
                                if(visible.playerPanel()) mode=(mode+1)%states.size else if(visible==9) sample++ else if(visible==13 || visible==14) sample=(sample+1)%3 else if(visible>=25 || visible==18 || visible==23 || visible==24 || visible==17) sample=(sample+1)%5 else sample=if(sample>=4) -1 else sample+1
                            }
                            Line("Undo",modifier=Modifier.weight(1f)) { if(undo.isNotEmpty()) { redo.add(draft); draft=undo.removeAt(undo.lastIndex); compare=false } }
                            Line("Redo",modifier=Modifier.weight(1f)) { if(redo.isNotEmpty()) { undo.add(draft); draft=redo.removeAt(redo.lastIndex); compare=false } }
                        }
                        if(message.isNotEmpty()) Text(message,color=quiet,fontSize=13.sp)
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun BackupPanel(id:Int,files:StudioFiles?,style:ShieldStyle,slots:Boolean,restore:(ShieldStyle)->Unit) {
    if(files==null) { Text("Storage unavailable",color=quiet); return }
    var plan by remember(id) { mutableStateOf<RestorePlan?>(null) }
    var groups by remember { mutableStateOf(setOf<String>()) }
    var note by remember(id) { mutableStateOf("") }
    var auto by remember(id) { mutableStateOf(files.read("auto$id")=="on") }
    val safety="safety$id"
    fun inspect(data:String?) {
        plan=runCatching { parseSnapshot(requireNotNull(data)) }.getOrNull()
        groups=setOf("Design")+plan?.actions.orEmpty().map { it.first }
        note=if(plan==null) "No compatible file selected. Nothing changed." else "Choose groups, then confirm."
    }
    Column(Modifier.fillMaxSize().padding(10.dp).tvScrollContainer().verticalScroll(rememberScrollState()),
        verticalArrangement=Arrangement.spacedBy(7.dp)) {
        Text(if(slots) "My designs" else "Backup & restore",color=Color.White,fontSize=22.sp)
        Text("Active profile only. Includes design, appearance, poster, home and player preferences. Excludes accounts, add-ons, history and credentials.",color=quiet,fontSize=14.sp)
        Text(note,color=MaterialTheme.colorScheme.primary,fontSize=14.sp)
        val ready=plan
        if(ready!=null) {
            (setOf("Design")+ready.actions.map { it.first }).forEach { group ->
                Line(group,if(group in groups) "Restore" else "Skip",modifier=Modifier.fillMaxWidth()) {
                    groups=if(group in groups) groups-group else groups+group
                }
            }
            Line("Cancel") { plan=null; note="" }
            Line("Confirm restore") {
                if(groups.isNotEmpty() && ProfileRepository.activeProfileId==id) {
                    val before=snapshot(style)
                    files.write(safety,before)
                    val ok=runCatching {
                        ready.actions.filter { it.first in groups }.forEach { it.second() }
                        if("Design" in groups) restore(ready.style)
                    }.isSuccess
                    if(!ok) runCatching { parseSnapshot(before).actions.forEach { it.second() }; restore(style) }
                    note=if(ok) "Restored. A local recovery copy was saved." else "Restore failed. Check the recovery copy."
                    plan=null
                }
            }
        } else {
            if(!slots) {
            Line("Export profile settings to Downloads") { files.export(snapshot(style),false) { note=it } }
            Line("Share design only") { files.export(snapshot(style,true),false) { note=it } }
            Line("Import a backup or design") { files.choose { inspect(it) } }
            Line("Restore previous local copy") { inspect(files.read(safety)) }
            Line("Auto backup on exit or update check",if(auto) "On" else "Off",modifier=Modifier.fillMaxWidth()) {
                auto=!auto; files.write("auto$id",if(auto) "on" else "off")
                if(auto) files.export(snapshot(style),true) { note=it }
            }
            }
            if(slots) {
            Line("Export design") { files.export(snapshot(style,true),false) { note=it } }
            Text("Local design slots",color=quiet)
            for(slot in 1..3) {
                val key="slot${id}_$slot"
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Line("Save design $slot",modifier=Modifier.weight(1f)) { files.write(key,snapshot(style,true)); note="Saved design $slot" }
                    Line("Load design $slot",modifier=Modifier.weight(1f)) { inspect(files.read(key)) }
                }
            }
            }
        }
    }
}

@Composable
internal fun BackupOnExit(active:Boolean) {
    val files=LocalStudioFiles.current ?: return
    val current by rememberUpdatedState(LocalShieldStyle.current)
    val profile by ProfileRepository.state.collectAsState()
    val id=profile.activeProfile?.profileIndex ?: return
    if(active) DisposableEffect(files,id) {
        onDispose {
            if(ProfileRepository.activeProfileId==id && files.read("auto$id")=="on") {
                runCatching { files.export(snapshot(current),true) {} }
            }
        }
    }
}

@Composable
private fun StudioLinks(section:Int,dirty:Boolean,openTarget:(SettingsPage)->Unit) {
    @Composable fun toggle(label:String,on:Boolean,change:(Boolean)->Unit) {
        Line(label,if(on) "On" else "Off",modifier=Modifier.fillMaxWidth()) { change(!on) }
    }
    @Composable fun advanced(label:String,page:SettingsPage) {
        if(dirty) Text("Apply your design before opening "+label,color=quiet,fontSize=13.sp)
        else Line(label,"›",modifier=Modifier.fillMaxWidth()) { openTarget(page) }
    }
    if(section !in listOf(6,17,18)) Text("These preferences save immediately",color=quiet,fontSize=13.sp)
    when(section) {
        12 -> {
            val oled by Theme.amoledEnabled.collectAsState()
            val dynamicArt by Theme.dynamicArtworkBackgroundEnabled.collectAsState()
            val liquid by Theme.liquidGlassEffectsEnabled.collectAsState()
            val tint by Theme.showCatalogAccentEnabled.collectAsState()
            val theme by Theme.selectedTheme.collectAsState()
            toggle("AMOLED black",oled,Theme::setAmoled)
            toggle("Glass effects",liquid,Theme::setLiquidGlassEffectsEnabled)
            toggle("Artwork backgrounds",dynamicArt,Theme::setDynamicArtworkBackground)
            toggle("Catalog accent",tint,Theme::setShowCatalogAccent)
            val all=com.nuvio.app.core.ui.AppTheme.entries
            Line("Theme",theme.name.lowercase().replace('_',' '),modifier=Modifier.fillMaxWidth(),
                change={ delta->Theme.setTheme(all[(theme.ordinal+delta).mod(all.size)]) }) {
                Theme.setTheme(all[(theme.ordinal+1).mod(all.size)])
            }
            advanced("Advanced theme preferences",SettingsPage.Appearance)
        }
        2 -> {
            val home by Home.uiState.collectAsState()
            toggle("Hero",home.heroEnabled,Home::setHeroEnabled)
            Line("Hero style",home.heroStyle.name.lowercase().replace('_',' '),modifier=Modifier.fillMaxWidth()){
                val all=com.nuvio.app.features.home.HomeHeroStyle.entries
                Home.setHeroStyle(all[(home.heroStyle.ordinal+1)%all.size])
            }
        }
        40 -> {
            val home by Home.uiState.collectAsState()
            Text("Carousel mode plays available trailers after the delay.",color=quiet,fontSize=13.sp)
            toggle("Hero trailers",home.heroTrailerPlaybackEnabled,Home::setHeroTrailerPlaybackEnabled)
            Line("Trailer delay",home.heroTrailerStartDelaySeconds.toString()+"s",
                modifier=Modifier.fillMaxWidth(),change={Home.setHeroTrailerStartDelaySeconds((home.heroTrailerStartDelaySeconds+it).coerceIn(0,10))}){
                Home.setHeroTrailerStartDelaySeconds((home.heroTrailerStartDelaySeconds+1)%11)
            }
            toggle("Start with sound",home.heroTrailerStartUnmuted,Home::setHeroTrailerStartUnmuted)
        }
        13,16 -> {
            val p by PosterCardStyleRepository.uiState.collectAsState()
            toggle("Library badge",p.showLibraryBadge,PosterCardStyleRepository::setShowLibraryBadge)
            if(section==13) {
                val sizes=listOf(100,112,126,140,156)
                val corners=listOf(0,6,12,18,24)
                Line("Card width",p.widthDp.toString(),modifier=Modifier.fillMaxWidth(),change={PosterCardStyleRepository.setWidthDp((p.widthDp+it).coerceIn(80,200))}) {
                    PosterCardStyleRepository.setWidthDp(sizes[(sizes.indexOf(p.widthDp)+1)%sizes.size])
                }
                Line("Card corners",p.cornerRadiusDp.toString(),modifier=Modifier.fillMaxWidth(),change={PosterCardStyleRepository.setCornerRadiusDp((p.cornerRadiusDp+it).coerceIn(0,50))}) {
                    PosterCardStyleRepository.setCornerRadiusDp(corners[(corners.indexOf(p.cornerRadiusDp)+1)%corners.size])
                }
                toggle("Landscape cards",p.catalogLandscapeModeEnabled,PosterCardStyleRepository::setCatalogLandscapeModeEnabled)
                toggle("Hide labels",p.hideLabelsEnabled,PosterCardStyleRepository::setHideLabelsEnabled)
            }
            toggle("Landscape logo",p.alwaysShowLandscapeClearlogo,PosterCardStyleRepository::setAlwaysShowLandscapeClearlogo)
            if(section==13) {
                val depth by Depth.uiState.collectAsState()
                toggle("Card depth",depth.enabled,Depth::setEnabled)
                if(depth.enabled) {
                    Line("Edge strength",depth.edgeStrength.toString(),modifier=Modifier.fillMaxWidth(),change={Depth.setEdgeStrength((depth.edgeStrength+it).coerceIn(0,100))}){}
                    Line("Sheen",depth.sheenStrength.toString(),modifier=Modifier.fillMaxWidth(),change={Depth.setSheenStrength((depth.sheenStrength+it).coerceIn(0,100))}){}
                    Line("Coverage",depth.edgeCoverage.toString(),modifier=Modifier.fillMaxWidth(),change={Depth.setEdgeCoverage((depth.edgeCoverage+it).coerceIn(0,100))}){}
                    NuvioCardDepthSurface.entries.forEach { surface->toggle(surface.name,depth.isSurfaceEnabled(surface)){Depth.setSurfaceEnabled(surface,it)} }
                }
            }
        }
        14 -> {
            val c by Cards.uiState.collectAsState()
            val prefs by Progress.uiState.collectAsState()
            toggle("Show row",prefs.isVisible,Progress::setVisible)
            Line("Card layout",prefs.style.name.lowercase().replace('_',' '),modifier=Modifier.fillMaxWidth()){
                val all=com.nuvio.app.features.watchprogress.ContinueWatchingSectionStyle.entries
                Progress.setStyle(all[(prefs.style.ordinal+1)%all.size])
            }
            Line("Sort order",prefs.sortMode.name.lowercase().replace('_',' '),modifier=Modifier.fillMaxWidth()){
                val all=com.nuvio.app.features.watchprogress.ContinueWatchingSortMode.entries
                Progress.setSortMode(all[(prefs.sortMode.ordinal+1)%all.size])
            }
            Line("On selection",prefs.clickAction.name.lowercase().replace('_',' '),modifier=Modifier.fillMaxWidth()){
                val all=com.nuvio.app.features.watchprogress.ContinueWatchingClickAction.entries
                Progress.setClickAction(all[(prefs.clickAction.ordinal+1)%all.size])
            }
            toggle("Titles",c.showTitle,Cards::setShowTitle)
            toggle("Status badges",c.showStatusBadge,Cards::setShowStatusBadge)
            toggle("Episode thumbnails",prefs.useEpisodeThumbnails,Progress::setUseEpisodeThumbnails)
            toggle("Blur next episode",prefs.blurNextUp,Progress::setBlurNextUp)
            toggle("Use furthest episode",prefs.upNextFromFurthestEpisode,Progress::setUpNextFromFurthestEpisode)
            toggle("Unaired episodes",prefs.showUnairedNextUp,Progress::setShowUnairedNextUp)
            toggle("Premieres",prefs.showPremieresInCw,Progress::setShowPremieresInCw)
            toggle("Resume prompt on launch",prefs.showResumePromptOnLaunch,Progress::setShowResumePromptOnLaunch)

        }
        17 -> advanced("Detail layout",SettingsPage.MetaScreen)
        18 -> advanced("Stream options",SettingsPage.Streams)
        4,5 -> {
            val player by PlayerSettingsRepository.uiState.collectAsState()
            if(section==4) {
                toggle("Glass controls",player.playerControlGlassEnabled,PlayerSettingsRepository::setPlayerControlGlassEnabled)
                toggle("Seek buttons",player.showSkipButtons,PlayerSettingsRepository::setShowSkipButtons)
                toggle("Title artwork",player.showPlayerTitleLogo,PlayerSettingsRepository::setShowPlayerTitleLogo)
            } else {
                val jumps=listOf(5,10,15,30,60)
                Line("Rewind",player.skipBackwardSeconds.toString()+"s",modifier=Modifier.fillMaxWidth()) {
                    PlayerSettingsRepository.setSkipBackwardSeconds(jumps[(jumps.indexOf(player.skipBackwardSeconds)+1)%jumps.size])
                }
                Line("Forward",player.skipForwardSeconds.toString()+"s",modifier=Modifier.fillMaxWidth()) {
                    PlayerSettingsRepository.setSkipForwardSeconds(jumps[(jumps.indexOf(player.skipForwardSeconds)+1)%jumps.size])
                }
                toggle("Preview frames",player.seekPreviewEnabled,PlayerSettingsRepository::setSeekPreviewEnabled)
            }
        }
        6 -> {
            advanced("Skip providers",SettingsPage.PlaybackSkipSegments)
            advanced("Up next timing",SettingsPage.PlaybackUpNext)
        }
    }
}

@Composable
private fun BrowseExample(style:ShieldStyle,panel:Int,art:String?) {
    val p by PosterCardStyleRepository.uiState.collectAsState()
    val prefs by Progress.uiState.collectAsState()
    val c by Cards.uiState.collectAsState()
    val accent=style.accent(MaterialTheme.colorScheme.primary)
    Column(Modifier.fillMaxSize().background(Color(0xB3070A13)).padding(44.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Text(panels[panel],color=Color.White,fontWeight=FontWeight.Bold,fontSize=34.sp)
        when(panel) {
            18 -> repeat(3) { i ->
                Text(listOf("4K  ·  HDR10   •   Dolby Atmos","1080p  ·  English   •   5.1","720p  ·  English   •   Stereo")[i],
                    Modifier.fillMaxWidth().background(if(i==0) accent.copy(alpha=.45f) else surface,
                        RoundedCornerShape(listOf(12,0,24)[style[RailOption.StreamShape]].dp))
                        .padding(horizontal=20.dp,vertical=listOf(20,10,30)[style[RailOption.StreamDensity]].dp),color=Color.White,fontSize=25.sp)
            }
            20 -> {
                var on by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { while(true) { kotlinx.coroutines.delay(1100); on=!on } }
                val shade by androidx.compose.animation.animateColorAsState(if(on) accent else surface,androidx.compose.animation.core.tween(style.fadeMs()))
                Text("Play",Modifier.background(shade,RoundedCornerShape(28.dp)).padding(22.dp),color=Color.White,fontSize=26.sp)
            }
            else -> {
                if(panel==15 && style[RailOption.History]==0) Text("Recent searches     Afterlight     Orbit",color=Color.White,fontSize=21.sp)
                val cols=when(panel) {
                    14 -> 3
                    15 -> style[RailOption.SearchGrid].let { if(it==0) 5 else it+3 }
                    16 -> style[RailOption.LibraryGrid].let { if(it==0) 5 else it+3 }
                    else -> (820/p.widthDp.coerceAtLeast(80)).coerceIn(3,8)
                }
                if(panel==14 && !prefs.isVisible) Text("Row hidden",color=Color.White,fontSize=24.sp)
                else Row(horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                    repeat(cols) { i ->
                        Box(Modifier.weight(1f).aspectRatio(if(p.catalogLandscapeModeEnabled || panel==14) 1.78f else .67f + style[RailOption.PosterZoom]*.08f)
                            .clip(RoundedCornerShape(p.cornerRadiusDp.dp)).background(if(i%2==0) Color(0xFF403753) else Color(0xFF183853))) {
                            if(i==0 && (panel!=14 || prefs.useEpisodeThumbnails)) ShieldBackdrop(art)
                            if((panel==14 && c.showStatusBadge) || (panel!=14 && p.showLibraryBadge && i==0))
                                Text(if(panel==14) "Up next" else "✓",Modifier.background(surface).padding(6.dp),color=Color.White,fontSize=17.sp)
                            if(if(panel==14) c.showTitle else !p.hideLabelsEnabled && style[RailOption.PosterText]==0)
                                Text(listOf("Afterlight","Orbit","Echo")[i%3],Modifier.align(Alignment.BottomCenter).padding(10.dp),color=Color.White,fontSize=18.sp)
                            if(panel==14) Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(.65f).height(5.dp).background(accent))
                        }
                    }
                }
            }
        }
    }
}
