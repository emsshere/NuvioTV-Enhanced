package com.nuvio.app

import androidx.compose.runtime.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import com.nuvio.app.features.settings.*
import com.nuvio.app.core.ui.PlatformBackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.auth.AuthRepository
import com.nuvio.app.core.auth.AuthState
import com.nuvio.app.core.auth.isAnonymous
import com.nuvio.app.features.profiles.ProfileRepository
import kotlinx.coroutines.delay

interface DiscordDriver {
    fun readCards(profileKey:String):String
    fun saveCards(profileKey:String,raw:String):Boolean
    fun profile(key: String)
    fun command(action: String)
    fun visible(shown: Boolean)
    fun dispose()
}

data class TvVideo(val name: String, val state: String, val poster: String,
                   val position: Long, val duration: Long, val paused: Boolean,
                   val genres: List<String>, val mediaId: String, val imdb: String,
                   val kind: String, val year: String)

object DiscordTv {
    var driver: DiscordDriver? by mutableStateOf(null)
    private var gate by mutableStateOf("")
    private var owner: Any? = null
    private var video: TvVideo? = null
    private var note by mutableStateOf("Off")
    private var linked by mutableStateOf(false)
    private var sharing by mutableStateOf(false)
    private var browsing by mutableStateOf(false)
    private var paused by mutableStateOf(true)
    private var busy by mutableStateOf(false)
    private fun current(): String {
        val auth = AuthRepository.state.value as? AuthState.Authenticated ?: return ""
        val state = ProfileRepository.state.value
        val p = state.activeProfile ?: return ""
        if (auth.isAnonymous || auth.userId.isBlank() || p.userId != auth.userId ||
            !state.isLoaded || p.id.isBlank() || state.profiles.none { it.id == p.id && it.userId == p.userId }) return ""
        return "${auth.userId}:${p.id}:${p.profileIndex}"
    }

    internal val designKey get()=gate
    internal fun cardNotice(slot:Int):String=when{
        !valid(gate) || driver==null -> "Preview only  ·  Choose a synced profile to save"
        !linked -> "Offline preview  ·  Link Discord under Services"
        !sharing -> "Sharing off  ·  Enable under Services → Discord"
        slot==0 && !browsing -> "Browsing is off under Services → Discord"
        slot>=3 && !paused -> "Paused playback is off under Services → Discord"
        else -> "Sample activity  ·  Only saved changes go live"
    }
    @Composable
    internal fun StudioPrivacy() {
        val scopeKey=gate
        if(!linked || !valid(scopeKey) || driver==null) return
        fun toggle(action:String){
            if(!busy && valid(scopeKey) && linked) driver?.command(action)
        }
        Text(if(busy) "Discord is connecting…" else "Sharing switches take effect immediately for this profile.",fontSize=14.sp,color=Color.LightGray)
        if(!busy) {
            Line("Share on Discord",if(sharing) "On" else "Off",modifier=Modifier.fillMaxWidth()){toggle("share")}
            Line("Show browsing",if(browsing) "On" else "Off",modifier=Modifier.fillMaxWidth()){toggle("browse")}
            Line("Show paused playback",if(paused) "On" else "Off",modifier=Modifier.fillMaxWidth()){toggle("pause")}
        }
    }
    fun valid(key: String) = key.isNotEmpty() && key == gate && key == current()
    fun select(ready: Boolean) {
        val next = if (ready) current() else ""
        if (gate == next) return
        gate = next
        video = null
        owner = null
        status("Off", false, false, false, true, false)
        driver?.profile(next)
    }
    fun status(text: String, saved: Boolean, enabled: Boolean, browse: Boolean, pause: Boolean, waiting: Boolean) {
        note = text
        linked = saved
        sharing = enabled
        browsing = browse
        paused = pause
        busy = waiting
    }
    fun snapshot(key: String): TvVideo? = if (valid(key)) video else null

    // A player created for a different profile must never be rebound to the new account.
    @Composable
    internal fun player(index: Int, sample: () -> TvVideo) {
        val token = remember(index) { Any() }
        val origin = remember(token) { current() }
        val latest by rememberUpdatedState(sample)
        val active = gate
        DisposableEffect(token, active) {
            onDispose {
                if (owner === token) { video = null; owner = null }
            }
        }
        LaunchedEffect(token, active) {
            if (origin != active || !valid(origin) || ProfileRepository.activeProfileId != index) return@LaunchedEffect
            owner = token
            while (owner === token && valid(origin) && ProfileRepository.activeProfileId == index) {
                video = latest()
                delay(750L)
            }
        }
    }

    private object ActivityIcon : androidx.compose.ui.graphics.painter.Painter() {
        override val intrinsicSize = Size(32f,32f)
        private val controller=androidx.compose.ui.graphics.Path().apply {
            moveTo(4f,22f)
            cubicTo(4f,17f,5f,12f,8f,9f)
            lineTo(12f,7.5f)
            lineTo(13f,9f)
            cubicTo(15f,8.3f,17f,8.3f,19f,9f)
            lineTo(20f,7.5f)
            lineTo(24f,9f)
            cubicTo(27f,12f,28f,17f,28f,22f)
            lineTo(22f,25f)
            lineTo(20f,22f)
            cubicTo(18f,23f,14f,23f,12f,22f)
            lineTo(10f,25f)
            close()
        }
        override fun androidx.compose.ui.graphics.drawscope.DrawScope.onDraw() {
            val blue=Color(0xFF5865F2)
            val u=size.width/32f
            drawRoundRect(blue,cornerRadius=androidx.compose.ui.geometry.CornerRadius(8f*u))
            scale(u,u,pivot=Offset.Zero) { drawPath(controller,Color.White) }
            drawCircle(blue,2f*u,Offset(12f*u,16.5f*u))
            drawCircle(blue,2f*u,Offset(20f*u,16.5f*u))
        }
    }

    @Composable
    internal fun entry(open: () -> Unit) {
        SettingsNavigationRow(
            title="Discord Rich Presence",description=null,iconPainter=ActivityIcon,isTablet=true,
            trailingContent={
                Text(when { sharing -> "Sharing"; linked -> "Connected"; else -> "Set up" },
                    color=MaterialTheme.colorScheme.onSurfaceVariant)
                Icon(Icons.Default.ChevronRight,null,Modifier.padding(start=10.dp))
            },onClick=open)

    }

    private var code by mutableStateOf("")
    fun showCode(value: String) { code = value }

    @Composable
    private fun pairing(value: String) {
        val encode = LocalShieldQr.current
        val matrix = remember(value) {
            runCatching { encode("https://discord.com/activate?user_code=$value") }.getOrNull()
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            if (!matrix.isNullOrEmpty()) {
                Canvas(Modifier.size(146.dp).background(Color.White, RoundedCornerShape(10.dp))) {
                    val unit = (size.minDimension / (matrix.size + 8)).toInt().coerceAtLeast(1).toFloat()
                    val margin = ((size.minDimension - unit * matrix.size) / 2).toInt()
                    matrix.forEachIndexed { y, row -> row.forEachIndexed { x, dark ->
                        if (dark) drawRect(Color.Black, Offset(margin + x * unit, margin + y * unit), Size(unit, unit))
                    } }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Approve on your phone", style = MaterialTheme.typography.titleLarge)
                Text("Scan the QR code or enter this code at discord.com/activate.")
                Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Keep this code private.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    @Composable
    internal fun page(active: Boolean, back: () -> Unit) {
        val scopeKey = gate
        val profile = ProfileRepository.state.value.activeProfile?.name.orEmpty()
        val group = LocalShieldSettings.current
        val state = rememberScrollState()
        fun act(action: String) { if (valid(scopeKey)) driver?.command(action) }
        fun leave() {
            if (busy && !linked) act("cancel")
            back()
        }
        PlatformBackHandler(enabled = active, onBack = { leave() })
        DisposableEffect(scopeKey) {
            onDispose { if (busy && !linked && valid(scopeKey)) driver?.command("cancel") }
        }
        // Preserve the actual focus node through a reconnect. Only switch
        // controls when the account changes, or a new sign-in is started.
        val pairingNow = busy && !linked
        var ownsPane by remember { mutableStateOf(true) }
        LaunchedEffect(active, linked, pairingNow, scopeKey) {
            if (!active || group == null) return@LaunchedEffect
            if (!ownsPane && group.sidebarFocused === group.category && group.category != null) return@LaunchedEffect
            val wanted = when {
                pairingNow -> "Cancel"
                linked -> "Share on Discord"
                else -> "Link with your phone"
            }
            repeat(10) {
                withFrameNanos { }
                val row = group.rows.firstOrNull { group.labels[it] == wanted }
                if (row != null && runCatching { row.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
            }
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 16.dp)
            .onFocusChanged { ownsPane = it.hasFocus }.focusGroup()
            .onPreviewKeyEvent {
                it.type == KeyEventType.KeyDown && it.key == Key.DirectionLeft &&
                    group?.category?.requestFocus() == true
            }) {
            Text("Services  /  Integrations", color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium)
            Text("Discord Rich Presence", style = MaterialTheme.typography.headlineSmall)
            Column(Modifier.weight(1f).fillMaxWidth().tvScrollContainer().verticalScroll(state)
                .padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsGroup(true) {
                    if (code.isNotBlank() && busy) pairing(code)
                    else Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.size(44.dp).background(Color(0xFF5865F2), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Forum, contentDescription = null, tint = Color.White)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(if (profile.isBlank()) "Discord" else profile, style = MaterialTheme.typography.titleLarge)
                            Text(when {
                                scopeKey.isBlank() -> "Choose a synced Nuvio profile to link Discord."
                                driver == null -> "Discord is unavailable."
                                else -> note.replace(Regex(" [(][0-9]{15,22}[)]"), "")
                            }, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (scopeKey.isNotEmpty() && driver != null && !linked) {
                        SettingsGroupDivider(true)
                        if (busy) SettingsClickableRow("Cancel", isTablet = true) { act("cancel") }
                        else {
                            SettingsNavigationRow("Link with your phone", "Scan a one-time code. Discord can stay on your phone.",
                                isTablet = true) { act("qr") }
                            SettingsGroupDivider(true)
                            SettingsClickableRow("Use Discord on this TV", isTablet = true) { act("login") }
                        }
                    }
                }
                val studio=LocalStudio.current
                SettingsGroup(true) {
                    SettingsNavigationRow("Design Discord cards","Preview browsing, movies, series and paused activity in Design Studio.",
                        isTablet=true) { studio(41) }
                }
                if (linked) {
                    SettingsSection("Activity sharing", true) {
                        SettingsGroup(true) {
                            SettingsSwitchRow("Share on Discord", "Only for $profile on this Shield", sharing,
                                isTablet = true) { act("share") }
                            SettingsGroupDivider(true)
                            SettingsSwitchRow("Show browsing", checked = browsing, isTablet = true) { act("browse") }
                            SettingsGroupDivider(true)
                            SettingsSwitchRow("Show paused playback", checked = paused, isTablet = true) { act("pause") }
                        }
                    }
                    SettingsGroup(true) {
                        if (sharing) {
                            SettingsClickableRow(if (busy) "Cancel reconnect" else "Reconnect", isTablet = true) {
                                if (busy) {
                                    group?.let { targets ->
                                        val row = targets.rows.firstOrNull { targets.labels[it] == "Share on Discord" }
                                        if (row != null) runCatching { row.requestFocus() }
                                    }
                                    act("cancel")
                                } else act("retry")
                            }
                            SettingsGroupDivider(true)
                        }
                        SettingsClickableRow("Unlink Discord from this profile", isTablet = true) { act("forget") }
                    }
                }
                Text("Other profiles have separate settings. Turn off Nuvio sharing in MireuTV to avoid duplicate activity.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
