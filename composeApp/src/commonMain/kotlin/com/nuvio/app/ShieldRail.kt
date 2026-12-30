package com.nuvio.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val LocalShieldNavigation = staticCompositionLocalOf { false }

@Composable
internal fun ShieldRail(
    selected: AppScreenTab,
    live: Boolean,
    activate: (AppScreenTab) -> Unit,
) {
    val tabs = AppScreenTab.entries.filter { live || it != AppScreenTab.LiveTv }
    val requesters = remember { AppScreenTab.entries.associateWith { FocusRequester() } }
    val accent = Color(0xFFC7BAFF)
    Column(
        Modifier.width(144.dp).fillMaxHeight().background(Color(0xFF10101B))
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("NUVIO TV", color = accent, fontSize = 17.sp, modifier = Modifier.padding(12.dp))
        Spacer(Modifier.height(16.dp))
        tabs.forEach { tab ->
            key(tab) {
                var focused by remember { mutableStateOf(false) }
                val background = when {
                    focused -> accent
                    tab == selected -> Color(0xFF383151)
                    else -> Color.Transparent
                }
                Text(
                    if (tab == AppScreenTab.LiveTv) "Live TV" else tab.name,
                    color = if (focused) Color(0xFF10101B) else Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        .focusRequester(requesters.getValue(tab))
                        .onFocusChanged { focused = it.isFocused }
                        .background(background, RoundedCornerShape(10.dp))
                        .clickable { activate(tab) }
                        .padding(12.dp),
                )
            }
        }
    }
    LaunchedEffect(Unit) {
        requesters.getValue(if (selected in tabs) selected else AppScreenTab.Home).requestFocus()
    }
}
