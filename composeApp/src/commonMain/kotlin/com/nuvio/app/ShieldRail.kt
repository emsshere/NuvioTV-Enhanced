package com.nuvio.app

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import com.nuvio.app.core.ui.NuvioAsyncImage
import com.nuvio.app.features.profiles.*

internal val LocalShieldNavigation = staticCompositionLocalOf { false }
internal val LocalShieldTargets = staticCompositionLocalOf<ShieldTargets?> { null }

internal data class ShieldPreview(val title: String, val art: String?, val subtitle: String?)
internal class ShieldTargets {
    val rail = AppScreenTab.entries.associateWith { FocusRequester() }
    val content = FocusRequester()
    var search: FocusRequester? = null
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
    val width by animateDpAsState(if (nav.expanded) 208.dp else 64.dp, tween(160))
    val showText = nav.expanded && width > 136.dp
    val avatar = remember { FocusRequester() }
    LaunchedEffect(selected) {
        if (nav.pending == selected || nav.returning || selected == AppScreenTab.Home) {
            nav.returning = false
            repeat(10) {
                withFrameNanos { }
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
            .background(Color(0xFA11121B))
            .onFocusChanged { nav.expanded = it.hasFocus }
            .focusGroup().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 16.dp),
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
    val scale by animateFloatAsState(if (focused) 1.035f else 1f, tween(110))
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
        item.art?.let { art ->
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
        .combinedClickable(onClick = { click?.invoke() }, onLongClick = hold)
}
