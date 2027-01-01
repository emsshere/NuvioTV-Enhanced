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
import androidx.compose.ui.platform.LocalViewConfiguration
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

// Wait for release so that key repeats and the final key-up never reach
// the newly opened sheet. Touch and accessibility still use combinedClickable.
internal fun Modifier.shieldPress(click: (() -> Unit)?, hold: (() -> Unit)?): Modifier = composed {
    if (!LocalShieldNavigation.current || hold == null) return@composed this
    val timeout = LocalViewConfiguration.current.longPressTimeoutMillis
    val press = remember { mutableStateOf<TimeMark?>(null) }
    this.onFocusChanged { if (!it.isFocused) press.value = null }
        .onPreviewKeyEvent { e ->
            if (e.key != Key.DirectionCenter && e.key != Key.Enter && e.key != Key.NumPadEnter) false
            else {
                if (e.type == KeyEventType.KeyDown && press.value == null) press.value = TimeSource.Monotonic.markNow()
                if (e.type == KeyEventType.KeyUp) {
                    val start = press.value
                    press.value = null
                    if (start != null) {
                        if (start.elapsedNow().inWholeMilliseconds >= timeout) hold() else click?.invoke()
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
