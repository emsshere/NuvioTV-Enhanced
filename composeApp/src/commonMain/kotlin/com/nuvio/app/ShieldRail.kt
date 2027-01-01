package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.composed
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.key.*
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import com.nuvio.app.features.profiles.*

internal val LocalShieldNavigation = staticCompositionLocalOf { false }
internal val LocalShieldTargets = staticCompositionLocalOf<ShieldTargets?> { null }

internal val LocalShieldRatingItem = compositionLocalOf<com.nuvio.app.features.home.MetaPreview?> { null }
internal val LocalShieldCoverFocus = compositionLocalOf { false }

internal data class ShieldPreview(
    val title: String, val art: String?, val subtitle: String?,
    val description: String? = null, val logo: String? = null,
    val resume: com.nuvio.app.features.watchprogress.ContinueWatchingItem? = null,
    val catalog: com.nuvio.app.features.home.MetaPreview? = null,
)
internal class ShieldTargets {
    val rail = AppScreenTab.entries.associateWith { FocusRequester() }
    val content = FocusRequester()
    var currentTab by mutableStateOf(AppScreenTab.Home)
    var live: FocusRequester? = null
    var search: FocusRequester? = null
    var category: FocusRequester? = null
    var source: FocusRequester? = null
    var sort: FocusRequester? = null
    val library = linkedMapOf<String, FocusRequester>()
    val positions = mutableMapOf<Pair<Int, Int>, FocusRequester>()
    var libraryLast: String? = null
    var edge=0
    fun focusLibrary() = focus(libraryLast?.let { library[it] }) || focus(library.values.firstOrNull())
    val cards = linkedMapOf<String, FocusRequester>()
    var last: String? = null
    var owner by mutableStateOf<Int?>(null)
    var preview by mutableStateOf<ShieldPreview?>(null)
    var bannerRating by mutableStateOf<Pair<String, com.nuvio.app.features.details.MetaDetails>?>(null)
    var bannerEnabled by mutableStateOf(false)
    var pending by mutableStateOf<AppScreenTab?>(null)
    var expanded by mutableStateOf(false)
    var returning = false

    companion object {
        val saver = androidx.compose.runtime.saveable.listSaver<ShieldTargets, Any>(
            save = { listOf(it.last.orEmpty(), it.owner ?: -1, !it.expanded && (it.last != null || it.libraryLast != null), it.libraryLast.orEmpty()) },
            restore = { saved ->
                ShieldTargets().apply {
                    last = (saved[0] as String).ifBlank { null }
                    owner = (saved[1] as Int).takeIf { it >= 0 }
                    returning = saved[2] as Boolean
                    libraryLast = (saved.getOrNull(3) as? String)?.ifBlank { null }
                }
            },
        )
    }

    fun focus(requester: FocusRequester?): Boolean =
        requester != null && runCatching { requester.requestFocus() }.getOrDefault(false)

    fun enter(tab: AppScreenTab): Boolean {
        if (tab == AppScreenTab.LiveTv && focus(live)) return true
        if (tab == AppScreenTab.Settings) return focus(category)
        if (tab == AppScreenTab.Library) return (libraryLast != null && focusLibrary()) || focus(source) || focusLibrary()
        if (tab == AppScreenTab.Search && focus(search)) return true
        if (tab == AppScreenTab.Home) {
            if (focus(last?.let { cards[it] })) return true
            val resume = cards.entries.firstOrNull { it.key.startsWith("resume:") }
            if (focus(resume?.value)) return true
            if (focus(cards.values.firstOrNull())) return true
        }
        return focus(content)
    }
}

@Composable
internal fun BoxScope.ShieldRail(
    selected: AppScreenTab, live: Boolean, activate: (AppScreenTab) -> Unit,
    profiles: () -> Unit, nav: ShieldTargets, back: () -> Unit, demo: Boolean = false, sample: Int = 0,
) {
    val style = LocalShieldStyle.current
    val tabs = remember(style, live) {
        val first = when (style[RailOption.Order]) {
            1 -> listOf(AppScreenTab.Home, AppScreenTab.Library, AppScreenTab.Search)
            2 -> listOf(AppScreenTab.Library)
            3 -> listOf(AppScreenTab.Search)
            4 -> listOf(AppScreenTab.Settings)
            else -> emptyList()
        }
        fun rank(tab: AppScreenTab) = style[when(tab) {
            AppScreenTab.Home -> RailOption.HomeRank
            AppScreenTab.Library -> RailOption.LibraryRank
            AppScreenTab.Search -> RailOption.SearchRank
            AppScreenTab.LiveTv -> RailOption.LiveRank
            AppScreenTab.Settings -> RailOption.SettingsRank
        }]
        val arranged = (first + AppScreenTab.entries).distinct()
            .filter { (live || it != AppScreenTab.LiveTv) && rank(it) != 6 }.toMutableList()
        val ranked = arranged.filter { rank(it) > 0 }.sortedBy { rank(it) }
        arranged.removeAll(ranked.toSet())
        ranked.forEach { arranged.add((rank(it)-1).coerceAtMost(arranged.size),it) }
        arranged.ifEmpty { listOf(AppScreenTab.Settings) }.toList()
    }
    val profileState by ProfileRepository.state.collectAsState()
    val avatars by AvatarRepository.avatars.collectAsState()
    val active = profileState.activeProfile
    val accent = style.accent(MaterialTheme.colorScheme.primary)
    val horizontal = style.horizontal
    val edge = style[RailOption.Edge]
    if(!demo) SideEffect { nav.edge=edge }
    if (!demo) SideEffect { nav.currentTab = selected }
    val browsing = if(demo) sample>=0 else nav.expanded
    val showText = style.pinned || (style[RailOption.Labels] == 0 && browsing)
    val opened = showText
    val width = if (showText) style.wideWidth else style.compactWidth
    val radius = listOf(32, 12, 0)[style[RailOption.Shape]].dp
    val shape = RoundedCornerShape(radius)
    val outline = style[RailOption.Highlight] == 1
    val spacing = listOf(8, 2, 14)[style[RailOption.Spacing]].dp
    val iconSize = listOf(24, 20, 30)[style[RailOption.Size]].dp
    val vertical = when (style[RailOption.Anchor]) {
        1 -> Alignment.Top
        2 -> Alignment.Bottom
        else -> Alignment.CenterVertically
    }
    val opacity = listOf(1f, .85f, .65f, .4f, 0f)[style[RailOption.Opacity]]
    val canvas = MaterialTheme.colorScheme.background
    val background = if (canvas.alpha == 0f) Color(0xFF0A101D) else canvas
    val avatar = remember { FocusRequester() }
    if (!demo) {
    LaunchedEffect(selected) {
        if (nav.pending == selected || nav.returning || selected == AppScreenTab.Home) {
            nav.returning = false
            repeat(24) {
                withFrameNanos { }
                if (selected == AppScreenTab.Library && nav.libraryLast != null && nav.libraryLast !in nav.library && it < 3) return@repeat
                if (nav.enter(selected)) {
                    nav.pending = null
                    return@LaunchedEffect
                }
            }
            nav.pending = null
        }
        nav.focus(nav.rail[selected])
    }
    com.nuvio.app.core.ui.PlatformBackHandler(enabled = nav.expanded) {
        if (!nav.enter(selected)) back()
    }
    DisposableEffect(nav) {
        onDispose {
            nav.returning = !nav.expanded
            nav.expanded = false
        }
    }
    }
    fun open(tab: AppScreenTab) {
        if (tab != selected) {
            nav.pending = tab
            activate(tab)
        } else nav.enter(tab)
    }
    val dock = style[RailOption.Dock]
    val shell=style[RailOption.NavFrame]
    val full=shell==3
    val frame=when(shell){
        0 -> RoundedCornerShape(50)
        1 -> RoundedCornerShape(20.dp)
        else -> RoundedCornerShape(0.dp)
    }
    val showSurface=when(style[RailOption.NavBacking]){
        0 -> !opened
        2 -> false
        3 -> opened
        else -> true
    }
    val base=style.paint(RailOption.NavBackground,background)
    val expandedColor=style.paint(RailOption.NavOpenFill,base.copy(alpha=1f))
    val color=if(opened) expandedColor.copy(alpha=expandedColor.alpha*style.steps(RailOption.NavOpenAlpha)/100f)
        else base.copy(alpha=base.alpha*opacity*(if(dock==3) .72f else 1f))
    val stroke=style[RailOption.NavStroke]
    val pad=style.navPad
    val anchor=style[RailOption.RailAlignment]
    val align = when(edge) {
        1 -> listOf(Alignment.TopCenter,Alignment.TopStart,Alignment.TopEnd)[anchor]
        3 -> listOf(Alignment.BottomCenter,Alignment.BottomStart,Alignment.BottomEnd)[anchor]
        2 -> listOf(Alignment.CenterEnd,Alignment.TopEnd,Alignment.BottomEnd)[style[RailOption.Anchor]]
        else -> listOf(Alignment.CenterStart,Alignment.TopStart,Alignment.BottomStart)[style[RailOption.Anchor]]
    }
    val showAvatar = style[RailOption.Avatar] == 0
    val count = tabs.size + if (showAvatar) 1 else 0
    // A single surface owns both states. Keep shape, clipping and border together.
    val frameMod = Modifier.align(align).zIndex(5f)
        .graphicsLayer { alpha=if(style[RailOption.RailHide]==1 && !browsing) 0f else 1f }
        .padding(style.margin)
        .then(if(horizontal) Modifier.height(style.depth).then(if(full) Modifier.fillMaxWidth()
            else Modifier.width((count*(if(showText) 120 else 60)+32).dp))
            else Modifier.width(width).then(if(full) Modifier.fillMaxHeight() else Modifier.wrapContentHeight()))
        .then(if(!showSurface) Modifier else Modifier.clip(frame).background(color)
            .then(when(dock){
                2 -> Modifier.background(accent.copy(alpha=.09f*color.alpha))
                3 -> Modifier.background(Brush.verticalGradient(listOf(Color.White.copy(alpha=.09f*color.alpha),Color.Transparent)))
                4 -> Modifier.background(Brush.verticalGradient(listOf(accent.copy(alpha=.18f*color.alpha),Color.Transparent)))
                else -> Modifier
            })
            .then(if(stroke>0) Modifier.border(stroke.dp,style.paint(RailOption.NavStrokeInk,accent.copy(alpha=.55f)),frame) else Modifier))
        .then(if(demo) Modifier else Modifier.onFocusChanged { nav.expanded = it.hasFocus }.focusGroup())
        .padding(horizontal=if(horizontal && shell==0) pad+9.dp else pad,
            vertical=if(!horizontal && shell==0 && showText) pad+22.dp else pad)
    @Composable fun keys(cell: Modifier) {
        for(index in (if(showAvatar) -1 else 0) until tabs.size) {
            val tab = tabs.getOrNull(index)
            key(tab) {
                val requester = if(tab == null) avatar else nav.rail.getValue(tab)
                var actual by remember { mutableStateOf(false) }
                val focused = if(demo) sample >= 0 && index == sample % tabs.size.coerceAtLeast(1) else actual
                val label = when(tab) {
                    null -> active?.name ?: "Profiles"
                    else -> when(tab) {
                        AppScreenTab.Home -> RailOption.HomeName
                        AppScreenTab.Search -> RailOption.SearchName
                        AppScreenTab.Library -> RailOption.LibraryName
                        AppScreenTab.LiveTv -> RailOption.LiveName
                        AppScreenTab.Settings -> RailOption.SettingsName
                    }.let { style.names[it.ordinal] ?: it.values[style[it]] }
                }
                val alt = style[RailOption.Icons] == 1
                val current=tab==selected && (!browsing || style[RailOption.NavMarker]!=0)
                val hot=style.paint(RailOption.NavHotFill,accent)
                val tint = when {
                    focused && !outline -> style.paint(RailOption.NavHotInk,if(hot.luminance()>.35f) Color.Black else Color.White)
                    focused -> style.paint(RailOption.NavHotInk,accent)
                    current -> style.paint(RailOption.NavActive,accent)
                    else -> style.paint(RailOption.NavIcons,MaterialTheme.colorScheme.onBackground)
                }
                val focusColor = when {
                    focused && !outline -> hot
                    current && (!browsing || style[RailOption.NavMarker]==2) -> style.paint(RailOption.NavIdleFill,accent.copy(alpha=.17f))
                    else -> Color.Transparent
                }
                val fill = if(style[RailOption.Motion]==0 || style[RailOption.ReduceMotion]==1) focusColor else androidx.compose.animation.animateColorAsState(
                    focusColor, animationSpec=androidx.compose.animation.core.tween(style[RailOption.Motion]*90)).value
                val click = if(demo) Modifier else Modifier.focusRequester(requester).onFocusChanged { actual=it.isFocused }
                    .onPreviewKeyEvent { e ->
                        if(e.type != KeyEventType.KeyDown) false
                        else if(e.key == listOf(Key.DirectionRight,Key.DirectionDown,Key.DirectionLeft,Key.DirectionUp)[edge]) {
                            if(!nav.enter(selected)) nav.focus(nav.content)
                            true
                        } else if(e.key==Key.DirectionLeft || e.key==Key.DirectionRight || e.key==Key.DirectionUp || e.key==Key.DirectionDown) {
                            val forward=if(horizontal) Key.DirectionRight else Key.DirectionDown
                            val backward=if(horizontal) Key.DirectionLeft else Key.DirectionUp
                            if(e.key==forward || e.key==backward) {
                                val next=index+if(e.key==forward) 1 else -1
                                if(next==-1 && showAvatar) nav.focus(avatar)
                                else tabs.getOrNull(next)?.let { nav.focus(nav.rail[it]) }
                            }
                            true
                        } else false
                    }.clickable { if(tab==null) profiles() else open(tab) }
                Box(cell.clip(shape).then(if(focused && outline) Modifier.border(listOf(2,1,3)[style[RailOption.Ring]].dp,hot,shape) else Modifier)
                    .background(fill).then(click),contentAlignment=Alignment.Center) {
                    @Composable fun glyph() {
                        if(tab==null) ActiveProfileMiniAvatar(active, avatars, focused, size=28)
                        else {
                            val iconChoice=when(tab) {
                                AppScreenTab.Home -> RailOption.HomeIcon
                                AppScreenTab.Search -> RailOption.SearchIcon
                                AppScreenTab.Library -> RailOption.LibraryIcon
                                AppScreenTab.LiveTv -> RailOption.LiveIcon
                                AppScreenTab.Settings -> RailOption.SettingsIcon
                            }
                            val image=when(iconChoice.values[style[iconChoice]]) {
                                "Home" -> Icons.Filled.Home
                                "Star" -> Icons.Filled.Star
                                "Heart" -> Icons.Filled.Favorite
                                "Tune" -> Icons.Filled.Tune
                                "Explore" -> Icons.Filled.Explore
                                "Search" -> Icons.Filled.Search
                                "Bookmark" -> Icons.Filled.Bookmark
                                "Video" -> Icons.Filled.VideoLibrary
                                "TV" -> Icons.Filled.Tv
                                "Live" -> Icons.Filled.LiveTv
                                "Settings" -> Icons.Filled.Settings
                                else -> when(tab) {
                            AppScreenTab.Home -> if(alt) Icons.Filled.Explore else Icons.Filled.Home
                            AppScreenTab.Search -> if(alt) Icons.Filled.ManageSearch else Icons.Filled.Search
                            AppScreenTab.Library -> if(alt) Icons.Filled.VideoLibrary else Icons.Filled.Bookmark
                            AppScreenTab.LiveTv -> if(alt) Icons.Filled.LiveTv else Icons.Filled.Tv
                            AppScreenTab.Settings -> if(alt) Icons.Filled.Tune else Icons.Filled.Settings
                                }
                            }
                            Icon(image,label,modifier=Modifier.size(iconSize),tint=tint)
                        }
                    }
                    @Composable fun caption() {
                        if(showText) Text(label,color=tint,maxLines=1,overflow=TextOverflow.Ellipsis,
                            fontWeight=if(style[RailOption.Weight]==1) FontWeight.Bold else FontWeight.Normal,
                            fontSize=listOf(15,13,17)[style[RailOption.Font]].sp)
                    }
                    if(horizontal) Column(horizontalAlignment=Alignment.CenterHorizontally) { glyph(); caption() }
                    else Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.width(style.compactWidth-pad-pad),contentAlignment=Alignment.Center) { glyph() }
                        caption()
                    }
                }
            }
        }
    }
    if(horizontal) Row(frameMod,horizontalArrangement=Arrangement.spacedBy(spacing)) {
        keys(Modifier.weight(1f).fillMaxHeight())
    } else Column(frameMod,verticalArrangement=Arrangement.spacedBy(spacing,vertical)) {
        keys(Modifier.fillMaxWidth().height(style.steps(RailOption.NavCellHeight).dp))
    }
}

internal fun ShieldStyle.contentInset(expanded:Boolean=false): PaddingValues {
    val size = when {
        this[RailOption.Push]==1 || (!expanded && this[RailOption.RailHide]==1) -> 0.dp
        expanded && !horizontal && this[RailOption.Labels]==0 -> wideWidth + margin + margin
        else -> depth + margin + margin
    }
    return when(this[RailOption.Edge]) {
        1 -> PaddingValues(top=size)
        2 -> PaddingValues(end=size)
        3 -> PaddingValues(bottom=size)
        else -> PaddingValues(start=size)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ShieldTile(
    id: String, first: Boolean, preview: ShieldPreview,
    click: (() -> Unit)?, hold: (() -> Unit)?,
    neighbors: () -> List<String?>, content: @Composable () -> Unit,
) {
    val nav = LocalShieldTargets.current
    val target = remember(id) { FocusRequester() }
    var focused by remember(id) { mutableStateOf(false) }
    val poster = id.startsWith("catalog:")
    val scale = if (focused) 1.02f else 1f
    if (focused && nav != null && nav.currentTab == AppScreenTab.Home) {
        LaunchedEffect(nav, id, preview) {
            if (nav.preview != null) kotlinx.coroutines.delay(105L)
            if (focused && nav.last == id) nav.preview = preview
        }
        if (nav.bannerEnabled) ShieldNeighborArtwork(id, neighbors)
    }
    DisposableEffect(nav, id, click != null) {
        if (click != null) nav?.cards?.put(id, target)
        onDispose { if (nav?.cards?.get(id) === target) nav?.cards?.remove(id) }
    }
    Box(
        Modifier.zIndex(if (focused) 1f else 0f)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .focusRequester(target)
            .onFocusChanged {
                focused = it.isFocused
                if (focused && nav != null && nav.currentTab == AppScreenTab.Home) {
                    nav.last = id
                }
            }
            .onPreviewKeyEvent {
                first && nav?.edge==0 && it.type == KeyEventType.KeyDown && it.key == Key.DirectionLeft &&
                    nav?.focus(nav.rail[nav.currentTab]) == true
            }
            .then(if (focused && !poster) Modifier.border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp)) else Modifier)
            .shieldPress(click, hold)
            .combinedClickable(enabled = click != null, onClick = { click?.invoke() }, onLongClick = hold)
            .padding(4.dp),
    ) { CompositionLocalProvider(LocalShieldCoverFocus provides (poster && focused)) { content() } }
}

@Composable
internal fun ShieldBanner(displayed: ShieldPreview, height: androidx.compose.ui.unit.Dp,card:Boolean=false) {
    // Publish local text in the focus frame. Only metadata enrichment needs a delay.
    val type = displayed.resume?.parentMetaType ?: displayed.catalog?.type.orEmpty()
    val id = displayed.resume?.parentMetaId ?: displayed.catalog?.id.orEmpty()
    val meta = shieldMetadata(type, id, displayed.catalog?.imdbRating)
    val nav = LocalShieldTargets.current
    SideEffect { nav?.bannerRating = meta?.let { (type + ":" + id) to it } }
    val hasRatings = !meta?.imdbRating.isNullOrBlank() || !displayed.catalog?.imdbRating.isNullOrBlank() ||
        !meta?.externalRatings.isNullOrEmpty() || !displayed.catalog?.externalRatings.isNullOrEmpty()
    val info = remember(displayed, meta) {
        val row = displayed.resume
        val episode = meta?.videos?.firstOrNull { it.id == row?.videoId }
        val line = listOfNotNull(
            if (row?.seasonNumber != null && row.episodeNumber != null) "S${row.seasonNumber} E${row.episodeNumber}" else null,
            row?.episodeTitle ?: episode?.title,
            meta?.genres?.firstOrNull(),
            meta?.releaseInfo?.trim()?.trimEnd('–','-', '—')?.takeIf { it.isNotBlank() }
                ?: displayed.catalog?.releaseInfo,
            displayed.subtitle?.takeIf { row != null || displayed.catalog?.releaseInfo.isNullOrBlank() },
        ).filter { it.isNotBlank() }.distinct().joinToString("  ·  ")
        displayed.copy(art = row?.background ?: meta?.background ?: displayed.art,
            logo = displayed.logo ?: meta?.logo, subtitle = line,
            description = listOfNotNull(episode?.overview, displayed.description, meta?.description)
                .firstNotNullOfOrNull { raw ->
                    raw.tvPlainText().replaceFirst(leadingRating, "").trim().takeIf { it.isNotEmpty() }
                })
    }
    HomeBannerFace(info,height,card,hasRatings) {
        com.nuvio.app.features.details.components.ShieldRatings(displayed.catalog,meta)
    }
}

internal val LocalHomeShelves=staticCompositionLocalOf { false }

@Composable
internal fun HomeBannerFace(info:ShieldPreview,height:androidx.compose.ui.unit.Dp,card:Boolean,hasRatings:Boolean,
    ratings:@Composable ()->Unit){
    val d=LocalShieldStyle.current
    val canvas=MaterialTheme.colorScheme.background
    val base=d.paint(RailOption.HomeGround,if(canvas.alpha<.95f) Color(0xFF090A12) else canvas)
    val mask=d.paint(RailOption.HomeShadeInk,Color.Black)
    val side=d[RailOption.HomeSide]
    val edge=when(side) { 1->Alignment.End; 2->Alignment.CenterHorizontally;else->Alignment.Start }
    val position=when(side) { 1->Alignment.TopEnd; 2->Alignment.TopCenter;else->Alignment.TopStart }
    val veil=remember(side,mask) {
        val near=mask.copy(alpha=mask.alpha*.82f)
        val far=mask.copy(alpha=0f)
        Brush.horizontalGradient(when(side){
            1->listOf(far,near)
            2->listOf(far,near,far)
            else->listOf(near,far)
        })
    }
    val fade=remember(base,card) { Brush.verticalGradient(
        0f to Color.Transparent, (if(card).66f else .24f) to base.copy(alpha=base.alpha*.08f),
        (if(card).99f else .65f) to base.copy(alpha=base.alpha*.87f),1f to base) }
    val factor=listOf(1f,.76f,1.14f)[d[RailOption.HomeLogoSize]]
    Box(Modifier.fillMaxSize().background(base)) {
        val bounds=if(card) Modifier.fillMaxWidth().height(height).padding(horizontal=14.dp,vertical=6.dp).clip(RoundedCornerShape(18.dp))
            else Modifier.fillMaxSize()
        Box(bounds) {
            if(d[RailOption.HomeArt]==0) ShieldBackdrop(info.art)
            Box(Modifier.fillMaxSize().background(mask.copy(alpha=mask.alpha*listOf(0f,.12f,.35f,.62f)[d[RailOption.HeroShade]]))
                .background(veil).background(fade))
            Column(Modifier.align(position).height(height).fillMaxWidth(d.steps(RailOption.HomeWidth)/100f)
                .padding(horizontal=d.steps(RailOption.HomePad).dp,vertical=8.dp),
                horizontalAlignment=edge,verticalArrangement=Arrangement.spacedBy(5.dp,Alignment.CenterVertically)) {
                if(d[RailOption.HomeLogo]!=2) ShieldTitle(info.title,info.logo.takeIf{d[RailOption.HomeLogo]==0},
                    d.paint(RailOption.HomeTitleInk,Color.White),factor)
                if(d[RailOption.HeroInfo]==0 && !info.subtitle.isNullOrBlank()) Text(info.subtitle.orEmpty(),
                    color=d.paint(RailOption.HomeDetailsInk,Color.White),fontSize=14.sp,lineHeight=17.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
                if(d[RailOption.HeroRating]==0 && hasRatings) ratings()
                if(d[RailOption.HeroText]!=1) info.description?.let { Text(it,color=d.paint(RailOption.HomePlotInk,Color(0xFFE2E3EA)),
                    fontSize=15.sp,lineHeight=19.sp,maxLines=if(d[RailOption.HeroText]>=2) d[RailOption.HeroText]-1
                        else if(height<195.dp && hasRatings) 1 else if(height<215.dp) 2 else 3,overflow=TextOverflow.Ellipsis) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun shieldPosterAction(click: (() -> Unit)?, hold: (() -> Unit)?): Modifier =
    Modifier.shieldPress(click, hold).combinedClickable(onClick = { click?.invoke() }, onLongClick = hold)

internal class ShieldSettingsTargets {
    val tab = FocusRequester()
    val subTab = FocusRequester()
    var switchingTab=false
    var switchingSubTab=false
    val pane = FocusRequester()
    val rows = linkedSetOf<FocusRequester>()
    val labels = mutableMapOf<FocusRequester, String>()
    val history = mutableMapOf<String, String>()
    var pageKey = ""
    var previous = ""
    var categoryChanged = false
    var inspected by mutableStateOf("")
    var info by mutableStateOf("")
    var toggle by mutableStateOf<Boolean?>(null)
    val categoryActions = mutableMapOf<FocusRequester, () -> Unit>()
    var sidebarFocused: FocusRequester? = null
    fun enter(): Boolean {
        val wanted = history[pageKey]
        val preferred = rows.firstOrNull { labels[it] == wanted }
        if (preferred != null && runCatching { preferred.requestFocus() }.getOrDefault(false)) return true
        return rows.toList().any { it !== preferred && runCatching { it.requestFocus() }.getOrDefault(false) }
    }
    var category: FocusRequester? = null
}
internal val LocalShieldSettings = staticCompositionLocalOf<ShieldSettingsTargets?> { null }

@Composable
internal fun Modifier.tvScrollContainer(): Modifier =
    if (LocalShieldNavigation.current) focusProperties { canFocus = false }.focusGroup() else this

@Composable
internal fun Modifier.tvHighlight(): Modifier {
    if (!LocalShieldNavigation.current) return this
    var active by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.primary
    val settings=LocalShieldSettings.current!=null
    val corner=if(settings) 11.dp else 15.dp
    // Read focus in the draw phase. Moving the D-pad only invalidates the two rings.
    return this.onFocusChanged { active = it.isFocused }.drawWithContent {
        val radius = CornerRadius(corner.toPx())
        if (active) drawRoundRect(color.copy(alpha = .22f), cornerRadius = radius)
        drawContent()
        if (active) {
            val stroke = (if(settings) 2.dp else 3.dp).toPx()
            val inset = stroke / 2f + 1f
            drawRoundRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size((size.width - 2*inset).coerceAtLeast(0f), (size.height - 2*inset).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(corner.toPx() - inset),
                style = Stroke(stroke),
            )
        }
    }
}

@Composable
internal fun Modifier.tvSettingsRow(enabled: Boolean, label: String = "", summary: String? = null, checked: Boolean? = null): Modifier {
    if (!LocalShieldNavigation.current || !enabled) return this
    val group = LocalShieldSettings.current
    val target = remember { FocusRequester() }
    var owns by remember { mutableStateOf(false) }
    LaunchedEffect(owns, label, summary, checked) {
        if(owns && group != null) {
            group.inspected = label
            group.info = summary.orEmpty()
            group.toggle = checked
        }
    }
    DisposableEffect(target, group, label) {
        group?.rows?.add(target)
        group?.labels?.put(target, label)
        onDispose {
            group?.rows?.remove(target)
            group?.labels?.remove(target)
        }
    }
    return this.padding(vertical = 4.dp)
        .heightIn(min = 55.dp)
        .background(MaterialTheme.colorScheme.onSurface.copy(alpha=.046f),RoundedCornerShape(11.dp))
        .border(1.dp,MaterialTheme.colorScheme.onSurface.copy(alpha=.105f),RoundedCornerShape(11.dp))
        .focusRequester(target).onFocusChanged {
        owns = it.isFocused
        if (it.isFocused && group != null) group.history[group.pageKey] = label
    }.onKeyEvent {
        it.type == KeyEventType.KeyDown && it.key == Key.DirectionLeft &&
            runCatching { group?.category?.requestFocus() == true }.getOrDefault(false)
    }.tvHighlight()
}

@Composable
internal fun Modifier.tvCategory(
    target: FocusRequester, previous: FocusRequester?, next: FocusRequester?,
    selected: Boolean, choose: () -> Unit,
): Modifier {
    val nav = LocalShieldTargets.current ?: return this.tvHighlight().clickable { choose() }
    val group = LocalShieldSettings.current ?: return this.tvHighlight().clickable { choose() }
    val scope = rememberCoroutineScope()
    DisposableEffect(selected, nav, target, group) {
        if (selected) {
            nav.category = target
            group.category = target
        }
        onDispose {
            if (nav.category === target) nav.category = null
            if (group.category === target) group.category = null
        }
    }
    val latestChoose by rememberUpdatedState(choose)
    DisposableEffect(target, group) {
        group.categoryActions[target] = { latestChoose() }
        onDispose {
            group.categoryActions.remove(target)
            if (group.sidebarFocused === target) group.sidebarFocused = null
        }
    }
    // Compose can move focus to the first sidebar item while replacing a pane.
    // Only an intentional navigation event may change the selected category.
    fun moveTo(destination: FocusRequester?) {
        if (destination != null && nav.focus(destination)) {
            group.categoryActions[destination]?.invoke()
        }
    }
    fun enterRows() {
        if (!selected) choose()
        if (selected && (group.enter() || nav.focus(group.tab))) return
        scope.launch {
            repeat(12) {
                withFrameNanos { }
                if (group.sidebarFocused !== target) return@launch
                if (group.category === target && (group.enter() || (it >= 3 && nav.focus(group.pane)))) return@launch
            }
        }
    }
    return this.focusRequester(target)
        .onFocusChanged {
            if (it.isFocused) group.sidebarFocused = target
            else if (group.sidebarFocused === target) group.sidebarFocused = null
        }
        .onPreviewKeyEvent {
            if (it.type != KeyEventType.KeyDown) false else when (it.key) {
                Key.DirectionLeft -> true
                Key.DirectionRight -> { if (!selected || !nav.focus(group.tab)) enterRows(); true }
                Key.DirectionDown -> { moveTo(next); true }
                Key.DirectionUp -> { moveTo(previous); true }
                else -> false
            }
        }.tvHighlight().clickable { enterRows() }
}

@Composable
internal fun Modifier.tvSort(): Modifier {
    val nav = LocalShieldTargets.current ?: return this
    val target = remember { FocusRequester() }
    DisposableEffect(nav, target) {
        nav.sort = target
        onDispose { if (nav.sort === target) nav.sort = null }
    }
    return focusRequester(target).onPreviewKeyEvent {
        if (it.type != KeyEventType.KeyDown) false else when (it.key) {
            Key.DirectionUp -> nav.focus(nav.source)
            Key.DirectionDown -> nav.focusLibrary()
            Key.DirectionLeft -> nav.edge==0 && nav.focus(nav.rail[AppScreenTab.Library])
            else -> false
        }
    }.tvHighlight()
}

internal class ShieldDetails(val savedAction: MutableState<String>, val revealPlay: () -> Unit) {
    val play = FocusRequester()
    val back = FocusRequester()
    var lastAction by savedAction
    var caption by mutableStateOf("")
    val names = mutableMapOf<FocusRequester, String>()
    var allowBack by mutableStateOf(false)
    val actions = linkedSetOf<FocusRequester>()
    fun focus(target: FocusRequester?) = target != null && runCatching { target.requestFocus() }.getOrDefault(false)
}

internal val LocalShieldDetails = staticCompositionLocalOf<ShieldDetails?> { null }

@Composable
internal fun Modifier.tvDetailBack(targets: ShieldDetails?): Modifier {
    if (targets == null) return this
    val scope = rememberCoroutineScope()
    return focusProperties { canFocus = targets.allowBack }.focusRequester(targets.back).onPreviewKeyEvent {
        if (it.type != KeyEventType.KeyDown || it.key != Key.DirectionDown) false
        else {
            if (targets.focus(targets.play)) true
            else {
                targets.revealPlay()
                scope.launch {
                    repeat(10) {
                        withFrameNanos { }
                        if (targets.focus(targets.play)) return@launch
                    }
                    targets.actions.toList().any { targets.focus(it) }
                }
                false
            }
        }
    }
}

@Composable
internal fun Modifier.tvDetailButton(play: Boolean, enabled: Boolean = true, activate: (() -> Unit)? = null, label: String = ""): Modifier {
    if (!LocalShieldNavigation.current || !enabled) return this
    val targets = LocalShieldDetails.current ?: return this.tvHighlight()
    val target = remember(targets, play) { if (play) targets.play else FocusRequester() }
    val name = if (play) "primary" else label
    DisposableEffect(target, name) {
        if (!play) targets.actions.add(target)
        targets.names[target] = name
        onDispose {
            targets.actions.remove(target)
            targets.names.remove(target)
        }
    }
    val active = com.nuvio.app.core.ui.LocalScreenActive.current
    LaunchedEffect(target, active) {
        if (!active || !play) return@LaunchedEffect
        val preferred = targets.lastAction
        repeat(30) {
            withFrameNanos { }
            val saved = targets.actions.firstOrNull { targets.names[it] == preferred }
            if (targets.focus(saved) || targets.focus(target)) {
                targets.allowBack = true
                return@LaunchedEffect
            }
        }
    }
    var pressed by remember(target) { mutableStateOf(false) }
    return focusRequester(target).onFocusChanged {
        if (!it.isFocused) {
            pressed = false
            if (targets.caption == label) targets.caption = ""
        } else {
            targets.caption = label
            targets.lastAction = name
            targets.allowBack = true
        }
    }.onPreviewKeyEvent {
        if (activate != null && (it.key == Key.DirectionCenter || it.key == Key.Enter || it.key == Key.NumPadEnter)) {
            if (it.type == KeyEventType.KeyDown) pressed = true
            else if (it.type == KeyEventType.KeyUp && pressed) {
                pressed = false
                activate()
            }
            true
        } else if (it.type != KeyEventType.KeyDown) false else when (it.key) {
            Key.DirectionUp -> targets.focus(targets.back) || run {
                targets.revealPlay()
                false
            }
            Key.DirectionLeft, Key.DirectionRight -> {
                val actions = targets.actions.toList()
                val index = actions.indexOf(target)
                when {
                    play -> it.key == Key.DirectionRight && targets.focus(actions.firstOrNull())
                    index == 0 && it.key == Key.DirectionLeft -> targets.focus(targets.play)
                    else -> index >= 0 && targets.focus(actions.getOrNull(index + if (it.key == Key.DirectionLeft) -1 else 1))
                }
            }
            else -> false
        }
    }.tvRing(if (play) 14 else 100)
}

internal class ShieldEntry {
    var claimed = false
}

internal val LocalShieldEntry = staticCompositionLocalOf<ShieldEntry?> { null }

@Composable
internal fun Modifier.tvEntry(enabled: Boolean, entry: ShieldEntry?): Modifier {
    if (!LocalShieldNavigation.current || !enabled) return this
    val target = remember { FocusRequester() }
    LaunchedEffect(entry, target) {
        if (entry == null || entry.claimed) return@LaunchedEffect
        withFrameNanos { }
        if (!entry.claimed && runCatching { target.requestFocus() }.getOrDefault(false)) entry.claimed = true
    }
    return focusRequester(target).tvHighlight()
}

@Composable
internal fun Modifier.tvSource(first: Boolean): Modifier {
    val nav = LocalShieldTargets.current ?: return this
    val target = remember { FocusRequester() }
    DisposableEffect(first, nav, target) {
        if (first) nav.source = target
        onDispose { if (nav.source === target) nav.source = null }
    }
    return this.focusRequester(target).onPreviewKeyEvent {
        if (it.type != KeyEventType.KeyDown) false else when (it.key) {
            Key.DirectionLeft -> first && nav.edge==0 && nav.focus(nav.rail[AppScreenTab.Library])
            Key.DirectionDown -> nav.focus(nav.sort) || nav.focusLibrary()
            else -> false
        }
    }.tvHighlight()
}

@Composable
internal fun Modifier.tvLibraryPoster(id: String, column: Int, row: Int): Modifier {
    val nav = LocalShieldTargets.current ?: return this
    val target = remember(id) { FocusRequester() }
    DisposableEffect(nav, target, row, column) {
        nav.library[id] = target
        nav.positions[row to column] = target
        onDispose {
            if (nav.library[id] === target) nav.library.remove(id)
            if (nav.positions[row to column] === target) nav.positions.remove(row to column)
        }
    }
    fun vertical(destination: Int): Boolean {
        val closest = nav.positions.keys.filter { it.first == destination }
            .minByOrNull { kotlin.math.abs(it.second - column) } ?: return false
        return nav.focus(nav.positions[closest])
    }
    return this.focusRequester(target).onFocusChanged {
        if (it.isFocused) nav.libraryLast = id
    }.onPreviewKeyEvent {
        if (it.type != KeyEventType.KeyDown) false else when (it.key) {
            Key.DirectionLeft -> if (column == 0) nav.edge==0 && nav.focus(nav.rail[AppScreenTab.Library]) else nav.focus(nav.positions[row to (column - 1)])
            Key.DirectionRight -> nav.focus(nav.positions[row to (column + 1)])
            Key.DirectionUp -> if (row > 0) vertical(row - 1) else nav.focus(nav.sort) || nav.focus(nav.source)
            Key.DirectionDown -> vertical(row + 1)
            else -> false
        }
    }
}

@Composable
internal fun ShieldExit(title: String, message: String, yes: String, no: String, dismiss: () -> Unit, exit: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = dismiss) {
        val cancel = remember { FocusRequester() }
        val confirm = remember { FocusRequester() }
        Column(Modifier.width(400.dp).background(Color(0xFF171721), RoundedCornerShape(22.dp)).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(title, color = Color.White, fontSize = 23.sp)
            Text(message, color = Color(0xFFCACAD9), fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShieldAction(no, Modifier.weight(1f).focusRequester(cancel).focusProperties { right = confirm }, action = dismiss)
                ShieldAction(yes, Modifier.weight(1f).focusRequester(confirm).focusProperties { left = cancel }, action = exit)
            }
        }
        LaunchedEffect(Unit) { withFrameNanos { }; cancel.requestFocus() }
    }
}

// Use these in modifier builders shared with touch layouts.
internal fun Modifier.tvControl(): Modifier = composed { this.tvHighlight() }

internal fun Modifier.tvPassive(): Modifier = composed {
    if (LocalShieldNavigation.current) this.focusProperties { canFocus = false } else this
}

internal fun Modifier.tvPanel(): Modifier = composed {
    if (!LocalShieldNavigation.current) return@composed this
    val pane = remember { FocusRequester() }
    LaunchedEffect(pane) {
        repeat(12) {
            withFrameNanos { }
            if (runCatching { pane.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
        }
    }
    this.focusRequester(pane).focusGroup()
}

@Composable
internal fun Modifier.tvLiveTab(selected: Boolean): Modifier {
    val nav = LocalShieldTargets.current ?: return this
    val tab = remember { FocusRequester() }
    DisposableEffect(nav, selected, tab) {
        if (selected) nav.live = tab
        onDispose { if (nav.live === tab) nav.live = null }
    }
    return focusRequester(tab)
}

@Composable
internal fun shieldMetadata(type: String, id: String, imdb: String?): com.nuvio.app.features.details.MetaDetails? {
    if (!com.nuvio.app.core.ui.LocalScreenActive.current) return null
    val repo = com.nuvio.app.features.details.MetaDetailsRepository
    var details by remember(type, id) { mutableStateOf(repo.peek(type, id)) }
    LaunchedEffect(type, id, imdb) {
        if (type.isBlank() || id.isBlank()) return@LaunchedEffect
        kotlinx.coroutines.delay(260)
        try {
            val settings = com.nuvio.app.features.mdblist.MdbListSettingsRepository.snapshot()
            val base = details ?: if (imdb.isNullOrBlank() || settings.isActive) repo.fetch(type, id) else null
            details = base
            val service = com.nuvio.app.features.mdblist.MdbListMetadataService
            if (base != null && base.externalRatings.isEmpty() && service.shouldFetchForMeta(base, id, settings)) {
                details = service.enrichMeta(base, id, settings)
            }
        } catch (cancel: kotlinx.coroutines.CancellationException) {
            throw cancel
        } catch (_: Exception) {
            // Keep the catalog metadata when a provider is offline.
        }
    }
    return details
}


// Let the remote adjust a slider before focus search can leave the row.
@Composable
internal fun Modifier.shieldAdjust(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    onFinished: (() -> Unit)? = null,
): Modifier {
    if (!enabled || LocalShieldSettings.current == null) return this
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    return onPreviewKeyEvent { event ->
        when (event.key) {
            Key.DirectionLeft, Key.DirectionRight -> {
                if (event.type == KeyEventType.KeyDown) {
                    val count = if (steps > 0) steps + 1 else 20
                    val delta = (range.endInclusive - range.start) / count
                    val increase = (event.key == Key.DirectionRight) != rtl
                    onValueChange((value + (if (increase) delta else -delta)).coerceIn(range))
                } else if (event.type == KeyEventType.KeyUp) onFinished?.invoke()
                true
            }
            else -> false
        }
    }
}

internal fun Modifier.shieldBoundary(nav:ShieldTargets,edge:Int,tab:AppScreenTab):Modifier =
    focusProperties {
        onExit = {
            val toward=when(edge){
                1->FocusDirection.Up
                2->FocusDirection.Right
                3->FocusDirection.Down
                else->FocusDirection.Left
            }
            if(requestedFocusDirection==toward) { nav.focus(nav.rail[tab]) }
            else if(requestedFocusDirection==FocusDirection.Up || requestedFocusDirection==FocusDirection.Down ||
                requestedFocusDirection==FocusDirection.Left || requestedFocusDirection==FocusDirection.Right) cancelFocusChange()
        }
    }
