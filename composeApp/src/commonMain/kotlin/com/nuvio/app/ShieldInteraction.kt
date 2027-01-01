package com.nuvio.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import kotlin.time.TimeMark
import kotlin.time.TimeSource

// The ring is drawn on top of the surface. Pink is also used for selection,
// so focus has its own white edge, including on an already selected action.
internal fun Modifier.tvRing(radius: Int = 14): Modifier = composed {
    if (!LocalShieldNavigation.current) return@composed this
    var focused by remember { mutableStateOf(false) }
    val shape = if (radius >= 100) androidx.compose.foundation.shape.CircleShape else RoundedCornerShape(radius.dp)
    this.onFocusChanged { focused = it.isFocused }
        .then(if (focused) Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = .32f), shape)
            .border(3.dp, Color.White, shape) else Modifier)
}

internal val LocalShieldKeyRepeat = staticCompositionLocalOf<(KeyEvent) -> Boolean> { { false } }

// Dialog windows receive keys independently of the activity. A release must have
// a matching fresh press in this window. Never arm on Android auto-repeat.
internal class ShieldSelectGate {
    private var armed: Key? = null
    fun consume(key:Key, down:Boolean, repeated:Boolean):Boolean {
        if(key!=Key.DirectionCenter && key!=Key.Enter && key!=Key.NumPadEnter) return false
        if(down) {
            if(repeated) return true
            armed=key
            return false
        }
        val orphan=armed!=key
        armed=null
        return orphan
    }
}

internal fun Modifier.shieldMenuKeys(): Modifier = composed {
    if(!LocalShieldNavigation.current) return@composed this
    val repeatKey=LocalShieldKeyRepeat.current
    val gate=remember { ShieldSelectGate() }
    onPreviewKeyEvent { e ->
        if(e.type!=KeyEventType.KeyDown && e.type!=KeyEventType.KeyUp) false
        else gate.consume(e.key,e.type==KeyEventType.KeyDown,repeatKey(e))
    }
}

internal val LocalShieldHold = staticCompositionLocalOf<(Key) -> Unit> { {} }

internal fun Modifier.shieldPress(click: (() -> Unit)?, hold: (() -> Unit)?): Modifier = composed {
    if (!LocalShieldNavigation.current || hold == null) return@composed this
    val scope = rememberCoroutineScope()
    val onHold by rememberUpdatedState<() -> Unit>(hold)
    val onTap by rememberUpdatedState(click)
    val blockRelease = LocalShieldHold.current
    val repeatKey=LocalShieldKeyRepeat.current
    val threshold=when(LocalShieldStyle.current[RailOption.MenuDelay]) { 1->700L; 2->1400L; else->1050L }
    val pending = remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val down = remember { mutableStateOf<Key?>(null) }
    val start = remember { mutableStateOf<TimeMark?>(null) }
    fun clear() {
        pending.value?.cancel()
        pending.value = null
        start.value = null
        down.value = null
    }
    this.onFocusChanged { if (!it.isFocused) clear() }
        .onPreviewKeyEvent { e ->
            val key = e.key
            if (key != Key.DirectionCenter && key != Key.Enter && key != Key.NumPadEnter) false
            else {
                if (e.type == KeyEventType.KeyDown && down.value == null && !repeatKey(e)) {
                    down.value = key
                    start.value = TimeSource.Monotonic.markNow()
                    pending.value = scope.launch {
                        kotlinx.coroutines.delay(threshold)
                        if (down.value == key && start.value != null) {
                            start.value = null
                            down.value = null
                            pending.value = null
                            blockRelease(key)
                            onHold()
                        }
                    }
                } else if (e.type == KeyEventType.KeyUp && down.value == key) {
                    val elapsed = start.value?.elapsedNow()?.inWholeMilliseconds
                    clear()
                    if (elapsed != null) {
                        if (elapsed >= threshold) onHold() else onTap?.invoke()
                    }
                }
                true
            }
        }
}

internal val leadingRating = Regex("""^\s*IMDb\s*[:★]?\s*\d+(?:[.,]\d+)?(?:/10)?(?:\s*[·|–-])?\s*""", RegexOption.IGNORE_CASE)

internal fun String.tvPlainText(): String = if ('&' !in this) this else
    replace("&amp;", "&").replace("&apos;", "'").replace("&#39;", "'")
        .replace("&#x27;", "'").replace("&quot;", "\"").replace("&nbsp;", " ")
        .replace("&lt;", "<").replace("&gt;", ">")

internal val LocalSourceToolbar = staticCompositionLocalOf { false }

@Composable
internal fun Modifier.tvInitialSource(): Modifier {
    val first = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(first) {
        repeat(12) {
            withFrameNanos { }
            if (runCatching { first.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
        }
    }
    return focusRequester(first)
}
