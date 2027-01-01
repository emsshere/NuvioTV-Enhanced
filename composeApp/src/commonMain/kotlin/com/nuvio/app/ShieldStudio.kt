package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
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
import com.nuvio.app.features.player.tvLabel
import com.nuvio.app.features.player.PlayerToolbarLayout
import com.nuvio.app.features.player.SubtitleAppearanceControls
import com.nuvio.app.features.settings.PlayerToolbarEditorContent
import com.nuvio.app.features.settings.SettingsPage
import com.nuvio.app.features.settings.SettingsCategory
import com.nuvio.app.features.profiles.ProfileRepository
import org.jetbrains.compose.resources.stringResource

internal val LocalStudio = staticCompositionLocalOf<(Int) -> Unit> { {} }
private val panels = listOf("Navigation","Items & order","Home & posters","Dialogs","Player designer","Timeline","Pause & next","Favorites","Backup & restore","Player buttons","Subtitles","Recent changes")
private val media = listOf("All","Movies","Series","Live TV")
private val states = listOf("Playing","Paused","Seeking","Buffering","Next episode","Skip intro")
private val quiet = Color(0xFFB4B8C6)
private val surface = Color(0xFF12141C)
private fun RailOption.panel() = when {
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
    val shape = RoundedCornerShape(24.dp)
    Box(Modifier.fillMaxSize().background(Color(0xFF06070C))) {
        ShieldBackdrop(nav?.preview?.art)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.68f)))
        Box(Modifier.fillMaxSize().padding(horizontal=22.dp,vertical=16.dp).clip(shape)
            .background(MaterialTheme.colorScheme.surface).border(1.dp,quiet.copy(alpha=.44f),shape)) { content() }
    }
}

@Composable
private fun Line(label:String,value:String="",active:Boolean=false,modifier:Modifier=Modifier,
    onFocus:(() -> Unit)?=null, change:((Int)->Unit)?=null, run:()->Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape=RoundedCornerShape(12.dp)
    val color=MaterialTheme.colorScheme.primary
    Row(modifier.heightIn(min=41.dp).clip(shape)
        .background(if(active || focused) color.copy(alpha=if(focused) .22f else .12f) else Color.White.copy(alpha=.042f))
        .then(if(focused) Modifier.border(2.dp,color,shape) else Modifier)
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
        Text(label,Modifier.weight(1f,fill=value.isNotEmpty()),color=Color.White,fontSize=14.sp,
            fontWeight=FontWeight.Medium,maxLines=2,overflow=TextOverflow.Ellipsis)
        if(value.isNotEmpty()) Text(value,color=color,fontSize=13.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.widthIn(max=120.dp))
    }
}

@Composable
internal fun StudioInspector(group:ShieldSettingsTargets,page:SettingsPage,category:SettingsCategory,modifier:Modifier,obscured:Boolean) {
    val heading=stringResource(if(page==SettingsPage.Root) category.labelRes else page.titleRes)
    val title=group.inspected.ifBlank { heading }
    val player=page.name.startsWith("Playback") || title.contains("player",true)
    val service=title.contains("Discord",true) || page in listOf(SettingsPage.Integrations,SettingsPage.TraktAuthentication,SettingsPage.Debrid,SettingsPage.WebDav)
    val panel=when {
        page==SettingsPage.PlaybackSubtitles -> 10
        page==SettingsPage.PlaybackInterface -> 9
        player -> 4
        title.contains("navigation",true) -> 0
        category==SettingsCategory.Look -> 2
        else -> 3
    }
    Column(modifier.background(surface).padding(14.dp).verticalScroll(rememberScrollState()),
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
            Text("OK changes this setting",color=quiet,fontSize=13.sp)
        }
        Text(group.info.ifBlank { "Use ↑ ↓ to browse, OK to open and Back to return." },color=quiet,fontSize=14.sp,maxLines=6,overflow=TextOverflow.Ellipsis)
        val launchPanel =LocalStudio.current
        Line("Design studio",modifier=Modifier.fillMaxWidth()) { launchPanel(panel) }
        Line("Backup & restore",modifier=Modifier.fillMaxWidth()) { launchPanel(8) }
    }
}

@Composable
private fun Scene(style:ShieldStyle,panel:Int,state:Int,sample:Int) {
    val art=LocalShieldTargets.current?.preview?.art
    val accent=style.accent(MaterialTheme.colorScheme.primary)
    val player by PlayerSettingsRepository.uiState.collectAsState()
    val poster by PosterCardStyleRepository.uiState.collectAsState()
    val demo=remember { ShieldTargets() }
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(16f/9).clip(RoundedCornerShape(12.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF263B59),Color(0xFF8F5666),Color(0xFF10101D))))) {
        val scale=constraints.maxWidth.coerceAtLeast(1)/960f
        CompositionLocalProvider(LocalDensity provides Density(scale,1f),LocalShieldStyle provides style) {
            Box(Modifier.fillMaxSize()) {
                ShieldBackdrop(art)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha=.15f),Color(0xE7080910)))))
                if(panel==10) {
                    val sub=player.subtitleStyle
                    Text("Beyond the ridge, a light.",Modifier.align(Alignment.BottomCenter)
                        .padding(bottom=(24+sub.bottomOffset).dp).background(sub.backgroundColor).padding(6.dp),
                        fontSize=sub.fontSizeSp.sp,color=sub.textColor,fontWeight=if(sub.bold) FontWeight.Bold else FontWeight.Normal,
                        style=androidx.compose.ui.text.TextStyle(shadow=if(sub.outlineEnabled)
                            androidx.compose.ui.graphics.Shadow(color=sub.outlineColor,blurRadius=sub.outlineWidth.toFloat()) else null))
                } else if(panel in 4..6 || panel==9) {
                    val demoActions=buildList {
                        add(if(state==1) "Play" else "Pause")
                        if(player.showSkipButtons && style.lane!=3) {
                            add("−${player.skipBackwardSeconds}s")
                            add("+${player.skipForwardSeconds}s")
                        }
                        if(player.toolbarLayout.entries==PlayerToolbarLayout.Default.entries)
                            addAll(listOf("Sources","Audio","Subtitles","Quality","Speed"))
                        else addAll(player.toolbarLayout.visibleButtons.map { it.tvLabel() })
                        add("More"); add("Exit")
                    }
                    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.BottomCenter) {
                        TransportFace(style,"Afterlight",null,if(style.lane==2) "S1 E2   ·   The crossing" else null,
                            demoActions,
                            if(panel==9) sample.mod(demoActions.size) else 0,state==2,state!=1,1122000L,if(style.lane==3) 0L else 6080000L,
                            player.toolbarLayout.alignment,player.playerControlGlassEnabled,
                            frame={ if(state==2 && style[RailOption.Seek]==0 && player.seekPreviewEnabled)
                                Box(Modifier.align(Alignment.CenterHorizontally).size(186.dp,104.dp).background(Color.DarkGray),contentAlignment=Alignment.Center) {
                                    ShieldBackdrop(art); Text("18:42",color=Color.White)
                                } })
                    }
                    if(state==3) Text("Buffering…",Modifier.align(Alignment.Center),color=Color.White,fontSize=28.sp)
                    if(state>=4) {
                        val next=state==4
                        val corner=listOf(16,0,30)[style[if(next) RailOption.NextShape else RailOption.SkipShape]]
                        Text(if(next) "Up next   ·   S1 E3    10s" else "Skip intro",Modifier.align(Alignment.TopEnd).padding(32.dp)
                            .width(if(next) listOf(292,254,348)[style[RailOption.NextSize]].dp else 140.dp)
                            .background(Color.Black.copy(alpha=if(next) listOf(.89f,1f,.65f)[style[RailOption.NextOpacity]] else .8f),RoundedCornerShape(corner.dp)).padding(18.dp),color=Color.White)
                    }
                } else {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=listOf(0f,.12f,.35f,.62f)[style[RailOption.HeroShade]])))
                    Column(Modifier.fillMaxSize().padding(style.contentInset()).padding(26.dp),
                        verticalArrangement=Arrangement.spacedBy(10.dp,Alignment.Bottom)) {
                        Text("Afterlight",fontSize=44.sp,lineHeight=48.sp,color=Color.White,fontWeight=FontWeight.Bold)
                        if(style[RailOption.HeroInfo]==0) Text("S1 E2    The crossing    •    Adventure",color=Color.White,fontSize=19.sp)
                        if(style[RailOption.HeroRating]==0) Text("★  8.6",color=Color(0xFFFFCE68),fontSize=18.sp)
                        if(style[RailOption.HeroText]!=1) Text("At the edge of winter, a lone explorer heads north."+
                            (if(style[RailOption.HeroText]==2) "" else "\nOne last signal leads across the ice."),color=Color.White,fontSize=18.sp)
                        Spacer(Modifier.height(18.dp))
                        Text("Continue watching",fontWeight=FontWeight.Bold,color=Color.White,fontSize=22.sp)
                        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                            listOf("North","Shore","Orbit","Echo").forEachIndexed { i,name ->
                                Box(Modifier.weight(1f).height(listOf(112,105,97)[style[RailOption.PosterZoom]].dp)
                                    .clip(RoundedCornerShape(poster.cornerRadiusDp.dp))
                                    .background(Brush.linearGradient(listOf(listOf(Color(0xFF76424A),Color(0xFF338899),Color(0xFF535583),Color(0xFF986137))[i],Color(0xFF141522))))) {
                                    if(i==0) ShieldBackdrop(art)
                                    if(style[RailOption.PosterText]==0 && !poster.hideLabelsEnabled)
                                        Text(name,Modifier.align(Alignment.Center),color=Color.White,fontSize=22.sp)
                                    Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(.28f+.14f*i).height(5.dp).background(accent))
                                }
                            }
                        }
                    }
                    ShieldRail(AppScreenTab.Home,true,{},{},demo,{},demo=true,sample=sample)
                    if(panel==3) {
                        val shape=RoundedCornerShape(listOf(20,0,14,30)[style[RailOption.Popup]].dp)
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.55f)))
                        Column(Modifier.align(Alignment.Center).width(listOf(556,480,680)[style[RailOption.PopupWidth]].dp)
                            .background(surface,shape).border(if(style[RailOption.PopupBorder]==2) 2.dp else 1.dp,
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
internal fun StudioEditor(initial:Int,close:()->Unit) {
    val profile by ProfileRepository.state.collectAsState()
    LaunchedEffect(Unit) { PlayerSettingsRepository.ensureLoaded(); PosterCardStyleRepository.ensureLoaded() }
    val saved=LocalShieldStyle.current
    val update=LocalUpdateShieldStyle.current
    val files=LocalStudioFiles.current
    val id=profile.activeProfile?.profileIndex ?: 1
    var section by remember { mutableStateOf(initial) }
    var mode by remember { mutableStateOf(0) }
    var sample by remember { mutableStateOf(0) }
    var full by remember { mutableStateOf(false) }
    var compare by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var simple by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<RailOption?>(null) }
    var hover by remember { mutableStateOf<Pair<RailOption,Int>?>(null) }
    var expanded by remember { mutableStateOf<RailOption?>(null) }
    var draft by remember(id) { mutableStateOf(saved) }
    val undo=remember(id) { mutableStateListOf<ShieldStyle>() }
    val redo=remember(id) { mutableStateListOf<ShieldStyle>() }
    var message by remember { mutableStateOf("") }
    val dirty=draft.encode()!=saved.encode()
    val list=rememberLazyListState()
    var recent by remember(id) { mutableStateOf(files?.read("changes$id").orEmpty().split(",").mapNotNull { it.toIntOrNull() }) }
    val visible=if(section==7 || section==11) selected?.panel() ?: 0 else section
    val hovered=hover?.takeIf { it.first==expanded }
    val displayed=if(compare) saved.copy(lane=draft.lane) else if(hovered!=null) draft.set(hovered.first,hovered.second) else draft
    fun edit(next:ShieldStyle) {
        if(next==draft) return
        if(undo.size>=50) undo.removeAt(0)
        undo.add(draft); redo.clear()
        draft=next; hover=null; compare=false; message=""
    }
    fun applyDraft() {
        val changed=RailOption.entries.filter { option ->
            draft.names[option.ordinal]!=saved.names[option.ordinal] || (0..3).any { lane -> draft.copy(lane=lane)[option]!=saved.copy(lane=lane)[option] }
        }.map { it.ordinal }
        recent=(changed+recent).distinct().take(20)
        files?.write("changes$id",recent.joinToString(","))
        update(draft)
        compare=false
        message="Saved to this profile"
    }
    fun back() {
        when {
            full -> full=false
            confirm -> confirm=false
            expanded!=null -> expanded=null
            dirty -> confirm=true
            else -> close()
        }
    }
    LaunchedEffect(section) { list.scrollToItem(0) }
    Dialog(onDismissRequest={ back() },properties=DialogProperties(usePlatformDefaultWidth=false,dismissOnClickOutside=false)) {
        if(full) {
            Box(Modifier.fillMaxSize().background(Color.Black).tvPanel().onPreviewKeyEvent {
                if(it.type!=KeyEventType.KeyDown) false
                else when(it.key) {
                    Key.DirectionRight,Key.DirectionLeft -> {
                        val delta=if(it.key==Key.DirectionRight) 1 else -1
                        if(visible in 4..6) mode=(mode+delta).mod(states.size) else sample=(sample+delta).mod(if(visible==9) 60 else 5)
                        true
                    }
                    else -> false
                }
            }.clickable { full=false },contentAlignment=Alignment.Center) { Scene(displayed,visible,mode,sample) }
        } else if(confirm) {
            Column(Modifier.width(360.dp).background(surface,RoundedCornerShape(20.dp)).padding(18.dp).tvPanel(),
                verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("Unsaved design",color=Color.White,fontSize=20.sp)
                Line("Keep editing") { confirm=false }
                Line("Apply and close") { applyDraft(); close() }
                Line("Discard changes") { close() }
            }
        } else StudioWindow {
            Row(Modifier.fillMaxSize().tvPanel().background(surface).padding(14.dp),horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                Column(Modifier.width(152.dp).fillMaxHeight().tvScrollContainer().verticalScroll(rememberScrollState()),
                    verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("Design studio",fontSize=19.sp,fontWeight=FontWeight.Bold,color=Color.White)
                    panels.forEachIndexed { index,name ->
                        Line(name,active=index==section,modifier=Modifier.fillMaxWidth()) {
                            section=index; selected=null; expanded=null; hover=null; if(index==6) draft=draft.copy(lane=2); compare=false; message=""
                            mode=if(index==6) 1 else 0
                        }
                    }
                    Line("Close",modifier=Modifier.fillMaxWidth()) { back() }
                }
                if(section==8) {
                    if(dirty) Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("Save or discard this design before restoring.",color=Color.White)
                        Line("Apply") { applyDraft() }
                        Line("Discard") { draft=saved; undo.clear(); redo.clear() }
                    } else BackupPanel(id,files,saved) { restored ->
                        draft=restored; update(restored); undo.clear(); redo.clear()
                    }
                } else {
                    val options=RailOption.entries.filter { option ->
                        if(section==11) option.ordinal in recent else if(section==7) option.ordinal in draft.stars else option.panel()==section &&
                            (!simple || option in listOf(RailOption.Edge,RailOption.Labels,RailOption.Dock,RailOption.Tint,
                                RailOption.Icons,RailOption.Avatar,RailOption.HeroText,RailOption.PosterText,RailOption.Popup,
                                RailOption.Player,RailOption.PlayerTint,RailOption.Title,RailOption.Ink,RailOption.Bar,
                                RailOption.Pause,RailOption.NextSize))
                    }.sortedBy { if(it==RailOption.Edge) -1 else it.ordinal }
                    if(section==9 || section==10) {
                        val p by PlayerSettingsRepository.uiState.collectAsState()
                        Column(Modifier.weight(.43f).fillMaxHeight()) {
                            Text(panels[section],color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
                            Text("Changes save immediately",color=quiet,fontSize=13.sp)
                            if(section==9) PlayerToolbarEditorContent(p.toolbarLayout,PlayerSettingsRepository::setToolbarLayout,
                                modifier=Modifier.fillMaxSize(),scrollHeaderWithList=true)
                            else Column(Modifier.fillMaxWidth().tvScrollContainer().verticalScroll(rememberScrollState())) {
                                SubtitleAppearanceControls(style=p.subtitleStyle,spacing=8.dp,onStyleChanged=PlayerSettingsRepository::setSubtitleStyle)
                            }
                        }
                    } else LazyColumn(Modifier.weight(.43f).fillMaxHeight().tvScrollContainer(),state=list,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        item { Text(panels[section],fontSize=20.sp,color=Color.White,fontWeight=FontWeight.Bold) }
                        if(section==6) item { Text("Next episode cards use Series. Skip shape is shared.",color=quiet,fontSize=13.sp) }
                        if(section in 4..7 || section==11) item {
                            Line("Applies to",media[draft.lane],modifier=Modifier.fillMaxWidth()) {
                                draft=draft.copy(lane=(draft.lane+1)%4)
                            }
                        }
                        if(options.isEmpty()) item { Text(if(section==11) "Apply a design to see changes." else "Star any control to find it here.",color=quiet) }
                        items(options,key={ it.name }) { option ->
                            Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                Line((if(option.ordinal in draft.stars) "★ " else "")+option.title,
                                    draft.names[option.ordinal] ?: option.values[draft[option]],expanded==option,Modifier.fillMaxWidth(),onFocus={
                                        selected=option
                                        if(option.panel()==6) mode=when(option) {
                                            RailOption.Pause -> 1
                                            RailOption.Seek -> 2
                                            RailOption.SkipShape -> 5
                                            else -> 4
                                        }
                                    }) { expanded=if(expanded==option) null else option }
                                if(expanded==option) {
                                    if(option.ordinal in RailOption.HomeName.ordinal..RailOption.SettingsName.ordinal) {
                                        androidx.compose.material3.OutlinedTextField(
                                            value=draft.names[option.ordinal].orEmpty(),
                                            onValueChange={ edit(draft.withLabel(option,it)) },
                                            label={ Text("Custom label") },singleLine=true,
                                            modifier=Modifier.fillMaxWidth().tvControl())
                                    }
                                    option.values.forEachIndexed { index,name ->
                                        Line(name,if(draft[option]==index) "✓" else "",draft[option]==index,
                                            Modifier.fillMaxWidth().padding(start=14.dp).onFocusChanged { focus ->
                                                if(focus.isFocused) hover=option to index
                                                else if(hover==(option to index)) hover=null
                                            }) { edit(draft.withLabel(option,"").set(option,index)); expanded=null }
                                    }
                                    Line("Reset option",modifier=Modifier.fillMaxWidth()) { edit(draft.reset(option)) }
                                    Line(if(option.ordinal in draft.stars) "Remove favorite" else "Add favorite",modifier=Modifier.fillMaxWidth()) {
                                        edit(draft.copy(stars=if(option.ordinal in draft.stars) draft.stars-option.ordinal else draft.stars+option.ordinal))
                                    }
                                }
                            }
                        }
                        item { Line(if(simple) "Advanced controls" else "Simple controls") { simple=!simple; expanded=null } }
                        item { Line("Reset visible controls") { edit(options.fold(draft) { d,o -> d.reset(o) }) } }
                    }
                    Column(Modifier.weight(.57f).fillMaxHeight().tvScrollContainer().verticalScroll(rememberScrollState()),
                        verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text(if(compare) "Saved design" else if(hovered!=null) "Preview   •   OK to choose" else "Live preview"+if(dirty) "   •   Unsaved" else "",
                            color=MaterialTheme.colorScheme.primary,fontSize=18.sp,fontWeight=FontWeight.Bold)
                        Scene(displayed,visible,mode,sample)
                        Text(selected?.let { it.title+"   /   "+it.values[displayed[it]] } ?: "OK expands an option. Back closes it.",color=quiet,fontSize=14.sp)
                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            Line(if(visible in 4..6) states[mode] else if(sample<0) "Collapsed" else "Cycle focus",modifier=Modifier.weight(1f)) {
                                if(visible in 4..6) mode=(mode+1)%states.size else if(visible==9) sample++ else sample=if(sample>=4) -1 else sample+1
                            }
                            Line("Full screen",modifier=Modifier.weight(1f)) { full=true }
                            Line("Apply",active=dirty,modifier=Modifier.weight(1f)) { applyDraft() }
                        }
                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            Line("Undo",modifier=Modifier.weight(1f)) { if(undo.isNotEmpty()) { redo.add(draft); draft=undo.removeAt(undo.lastIndex); compare=false } }
                            Line("Redo",modifier=Modifier.weight(1f)) { if(redo.isNotEmpty()) { undo.add(draft); draft=redo.removeAt(redo.lastIndex); compare=false } }
                            Line(if(compare) "Draft" else "Compare",modifier=Modifier.weight(1f)) { compare=!compare }
                        }
                        if(message.isNotEmpty()) Text(message,color=quiet)
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupPanel(id:Int,files:StudioFiles?,style:ShieldStyle,restore:(ShieldStyle)->Unit) {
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
        Text("Backup & restore",color=Color.White,fontSize=22.sp)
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
            Line("Export profile settings to Downloads") { files.export(snapshot(style),false) { note=it } }
            Line("Share design only") { files.export(snapshot(style,true),false) { note=it } }
            Line("Import a backup or design") { files.choose { inspect(it) } }
            Line("Restore previous local copy") { inspect(files.read(safety)) }
            Line("Auto backup on exit or update check",if(auto) "On" else "Off",modifier=Modifier.fillMaxWidth()) {
                auto=!auto; files.write("auto$id",if(auto) "on" else "off")
                if(auto) files.export(snapshot(style),true) { note=it }
            }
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
