package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.key.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import com.nuvio.app.core.ui.NuvioAsyncImage
import com.nuvio.app.features.profiles.*

internal val LocalShieldNavigation = staticCompositionLocalOf { false }
internal val LocalShieldTargets = staticCompositionLocalOf<ShieldTargets?> { null }

internal data class ShieldPreview(val title: String, val art: String?, val subtitle: String?)
internal class ShieldTargets {
    val rail = AppScreenTab.entries.associateWith { FocusRequester() }
    val content = FocusRequester()
    var search: FocusRequester? = null
    var category: FocusRequester? = null
    var source: FocusRequester? = null
    var sort: FocusRequester? = null
    val library = linkedMapOf<String, FocusRequester>()
    val positions = mutableMapOf<Pair<Int, Int>, FocusRequester>()
    var libraryLast: String? = null
    fun focusLibrary() = focus(libraryLast?.let { library[it] }) || focus(library.values.firstOrNull())
    val cards = linkedMapOf<String, FocusRequester>()
    var last: String? = null
    var owner: Int? = null
    var preview by mutableStateOf<ShieldPreview?>(null)
    var pending by mutableStateOf<AppScreenTab?>(null)
    var expanded by mutableStateOf(false)
    var returning = false

    companion object {
        val saver = androidx.compose.runtime.saveable.listSaver<ShieldTargets, Any>(
            save = { listOf(it.last.orEmpty(), it.owner ?: -1, !it.expanded && it.last != null) },
            restore = { saved ->
                ShieldTargets().apply {
                    last = (saved[0] as String).ifBlank { null }
                    owner = (saved[1] as Int).takeIf { it >= 0 }
                    returning = saved[2] as Boolean
                }
            },
        )
    }

    fun focus(requester: FocusRequester?): Boolean =
        requester != null && runCatching { requester.requestFocus() }.getOrDefault(false)

    fun enter(tab: AppScreenTab): Boolean {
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
internal fun ShieldRail(
    selected: AppScreenTab, live: Boolean, activate: (AppScreenTab) -> Unit,
    profiles: () -> Unit, nav: ShieldTargets, back: () -> Unit,
) {
    val tabs = AppScreenTab.entries.filter { live || it != AppScreenTab.LiveTv }
    val profileState by ProfileRepository.state.collectAsState()
    val avatars by AvatarRepository.avatars.collectAsState()
    val active = profileState.activeProfile
    val accent = MaterialTheme.colorScheme.primary
    val width = if (nav.expanded) 198.dp else 64.dp
    val showText = nav.expanded
    val avatar = remember { FocusRequester() }
    LaunchedEffect(selected) {
        if (nav.pending == selected || nav.returning || selected == AppScreenTab.Home) {
            nav.returning = false
            repeat(24) {
                withFrameNanos { }
                if (selected == AppScreenTab.Library && nav.library.isEmpty() && it < 5) return@repeat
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
    fun open(tab: AppScreenTab) {
        if (tab != selected) {
            nav.pending = tab
            activate(tab)
        } else nav.enter(tab)
    }
    Column(
        Modifier.zIndex(5f).width(width).fillMaxHeight()
            .background(Color(0xFF101019))
            .onFocusChanged { nav.expanded = it.hasFocus }
            .focusGroup().padding(horizontal = 8.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        for (index in -1 until tabs.size) {
            val tab = tabs.getOrNull(index)
            key(tab) {
                val requester = if (tab == null) avatar else nav.rail.getValue(tab)
                var focused by remember { mutableStateOf(false) }
                val label = when (tab) {
                    null -> active?.name ?: "Profiles"
                    AppScreenTab.LiveTv -> "Live TV"
                    else -> tab.name
                }
                val tint = when {
                    focused -> MaterialTheme.colorScheme.onPrimary
                    tab == selected -> accent
                    else -> Color.White
                }
                Row(
                    Modifier.fillMaxWidth().height(48.dp)
                        .focusRequester(requester).onFocusChanged { focused = it.isFocused }
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) false
                            else when (event.key) {
                                Key.DirectionRight -> { open(tab ?: selected); true }
                                Key.DirectionLeft -> true
                                Key.DirectionUp -> index == -1
                                Key.DirectionDown -> index == tabs.lastIndex
                                else -> false
                            }
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (focused) accent else if (tab == selected) accent.copy(alpha = .17f) else Color.Transparent)
                        .clickable { if (tab == null) profiles() else open(tab) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        if (tab == null) ActiveProfileMiniAvatar(active, avatars, focused, size = 32)
                        else Icon(when (tab) {
                            AppScreenTab.Home -> Icons.Filled.Home
                            AppScreenTab.Search -> Icons.Filled.Search
                            AppScreenTab.Library -> Icons.Filled.Bookmark
                            AppScreenTab.LiveTv -> Icons.Filled.Tv
                            AppScreenTab.Settings -> Icons.Filled.Settings
                        }, label, tint = tint)
                    }
                    if (showText) Text(label, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 16.sp)
                }
                if (tab == null) Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ShieldTile(
    id: String, first: Boolean, preview: ShieldPreview,
    click: (() -> Unit)?, hold: (() -> Unit)?, content: @Composable () -> Unit,
) {
    val nav = LocalShieldTargets.current
    val target = remember(id) { FocusRequester() }
    var focused by remember(id) { mutableStateOf(false) }
    val scale = if (focused) 1.02f else 1f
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
                if (focused && nav != null) {
                    nav.last = id
                    nav.preview = preview
                }
            }
            .onPreviewKeyEvent {
                first && it.type == KeyEventType.KeyDown && it.key == Key.DirectionLeft &&
                    nav?.focus(nav.rail[AppScreenTab.Home]) == true
            }
            .then(if (focused) Modifier.border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp)) else Modifier)
            .combinedClickable(enabled = click != null, onClick = { click?.invoke() }, onLongClick = hold)
            .padding(4.dp),
    ) { content() }
}

@Composable
internal fun ShieldBanner(item: ShieldPreview) {
    Box(Modifier.fillMaxWidth().height(210.dp).background(Color(0xFF0D0E17))) {
        var displayed by remember { mutableStateOf(item.art) }
        LaunchedEffect(item.art) {
            kotlinx.coroutines.delay(120)
            displayed = item.art
        }
        displayed?.let { art ->
            NuvioAsyncImage(imageUrl = art, contentDescription = item.title, modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop, animateIfPossible = false)
        }
        Column(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xF510101A), Color(0x2510101A))))
            .padding(28.dp), verticalArrangement = Arrangement.Center) {
            Text("NUVIO   /   TV", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(item.title, color = Color.White, fontSize = 32.sp, lineHeight = 37.sp,
                fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(.7f))
            item.subtitle?.let { Text(it, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun shieldPosterAction(click: (() -> Unit)?, hold: (() -> Unit)?): Modifier {
    var focused by remember { mutableStateOf(false) }
    return Modifier.onFocusChanged { focused = it.isFocused }
        .then(if (focused) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)) else Modifier)
        .padding(3.dp)
        .combinedClickable(onClick = { click?.invoke() }, onLongClick = hold)
}

internal class ShieldSettingsTargets {
    val rows = linkedSetOf<FocusRequester>()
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
    val shape = RoundedCornerShape(12.dp)
    val color = MaterialTheme.colorScheme.primary
    return this.onFocusChanged { active = it.isFocused }
        .then(if (active) Modifier.background(color.copy(alpha = .22f), shape)
            .border(3.dp, color, shape) else Modifier)
}

@Composable
internal fun Modifier.tvSettingsRow(enabled: Boolean): Modifier {
    if (!LocalShieldNavigation.current || !enabled) return this
    val group = LocalShieldSettings.current
    val target = remember { FocusRequester() }
    DisposableEffect(target, group) {
        group?.rows?.add(target)
        onDispose { group?.rows?.remove(target) }
    }
    return this.focusRequester(target).onPreviewKeyEvent {
        it.type == KeyEventType.KeyDown && it.key == Key.DirectionLeft &&
            group?.category?.requestFocus() == true
    }.tvHighlight()
}

@Composable
internal fun Modifier.tvCategory(
    target: FocusRequester, previous: FocusRequester?, next: FocusRequester?,
    selected: Boolean, choose: () -> Unit,
): Modifier {
    val nav = LocalShieldTargets.current ?: return this
    val group = LocalShieldSettings.current ?: return this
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
    fun enterRows() {
        choose()
        scope.launch {
            repeat(12) {
                withFrameNanos { }
                if (group.rows.toList().any { nav.focus(it) }) return@launch
            }
        }
    }
    return this.focusRequester(target)
        .onFocusChanged { if (it.isFocused && !selected) choose() }
        .onPreviewKeyEvent {
            if (it.type != KeyEventType.KeyDown) false else when (it.key) {
                Key.DirectionLeft -> nav.focus(nav.rail[AppScreenTab.Settings])
                Key.DirectionRight -> { enterRows(); true }
                Key.DirectionDown -> { nav.focus(next); true }
                Key.DirectionUp -> { nav.focus(previous); true }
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
            Key.DirectionLeft -> nav.focus(nav.rail[AppScreenTab.Library])
            else -> false
        }
    }.tvHighlight()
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
    var focused by remember { mutableStateOf(false) }
    return focusRequester(target).onFocusChanged { focused = it.isFocused }
        .then(if (focused) Modifier.background(Color.Black.copy(alpha = .38f), RoundedCornerShape(14.dp))
            .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp)) else Modifier)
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
            Key.DirectionLeft -> first && nav.focus(nav.rail[AppScreenTab.Library])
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
            Key.DirectionLeft -> if (column == 0) nav.focus(nav.rail[AppScreenTab.Library]) else nav.focus(nav.positions[row to (column - 1)])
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
