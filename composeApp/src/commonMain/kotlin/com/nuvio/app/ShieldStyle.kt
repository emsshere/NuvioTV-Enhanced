package com.nuvio.app

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal enum class RailOption(val title: String, vararg val values: String) {
    Labels("Labels", "Expand on focus", "Icons only", "Always visible"),
    Width("Width", "Standard", "Slim", "Wide"),
    Size("Icon size", "Medium", "Small", "Large"),
    Spacing("Spacing", "Standard", "Compact", "Roomy"),
    Anchor("Vertical position", "Center", "Top", "Bottom"),
    Shape("Button shape", "Pill", "Rounded", "Square"),
    Highlight("Focus", "Filled", "Outline"),
    Tint("Accent", "Use theme", "Ice", "Mint", "Lilac", "Gold", "Coral", "White"),
    Opacity("Background opacity", "100%", "85%", "65%", "40%", "0%"),
    Order("Tab order", "Default", "Home · Library · Search", "Library first", "Search first", "Settings first"),
    Edge("Bar position","Left","Top","Right","Bottom"),
    Dock("Bar surface","Solid","Floating","Floating outline","Glass","Gradient"),
    Margin("Screen inset","None","Small","Medium","Large"),
    Push("Content","Reserve space","Overlay"),
    Font("Label size","Medium","Small","Large"),
    Weight("Label weight","Regular","Bold"),
    Avatar("Profile shortcut","Show","Hide"),
    Motion("Focus fade","Instant","Fast","Soft"),
    Ring("Focus border","Regular","Thin","Thick"),
    HomeRank("Home order","Auto","1","2","3","4","5"),
    SearchRank("Search order","Auto","1","2","3","4","5","Hide"),
    LibraryRank("Library order","Auto","1","2","3","4","5","Hide"),
    LiveRank("Live TV order","Auto","1","2","3","4","5","Hide"),
    SettingsRank("Settings order","Auto","1","2","3","4","5"),
    HomeName("Home label","Home","Discover","Start","Browse"),
    SearchName("Search label","Search","Find","Explore"),
    LibraryName("Library label","Library","My list","Saved"),
    LiveName("Live label","Live TV","Channels","Guide"),
    SettingsName("Settings label","Settings","Options","Preferences"),
    Icons("Icon set","Classic","Alternative"),
    Startup("Start screen","Home","Search","Library","Settings"),
    HomeIcon("Home icon","Default","Home","Explore","Star","Heart"),
    SearchIcon("Search icon","Default","Search","Tune","Explore","Star"),
    LibraryIcon("Library icon","Default","Bookmark","Video","Star","Heart"),
    LiveIcon("Live TV icon","Default","TV","Live","Video","Star"),
    SettingsIcon("Settings icon","Default","Settings","Tune","Star","Heart"),
    HeroShade("Hero shade","Original","Soft","Dark","Black"),
    HeroText("Hero summary","Original","Hidden","One line","Two lines"),
    HeroRating("Hero ratings","Show","Hide"),
    HeroInfo("Episode details","Show","Hide"),
    PosterText("Poster labels","Original","Hide"),
    PosterZoom("Poster scale","Original","Compact","Small"),
    Popup("Dialog corners","Theme","Square","Soft","Round"),
    PopupWidth("Dialog width","Standard","Narrow","Wide"),
    PopupBorder("Dialog outline","Accent","Subtle","Bold","None"),
    Player("Player preset","Nuvio Original","Cinematic","Liquid Glass","Minimal","AMOLED","Floating","Classic","Custom"),
    PlayerTint("Controls accent","Theme","Ice","Mint","Lilac","Gold","Coral","White"),
    Title("Title size","Original","Small","Large","Hidden"),
    Surface("Panel","Preset","Glass","Black","Clear"),
    Buttons("Button shape","Preset","Pill","Rounded","Square"),
    ControlSize("Button size","Medium","Compact","Large"),
    Gap("Button spacing","Standard","Tight","Wide"),
    Count("Visible controls","5","3","4"),
    Bar("Progress height","Standard","Thin","Thick","Extra thick"),
    Round("Progress corners","Round","Square"),
    Ink("Progress color","Preset","Accent","White","Mint","Gold"),
    Track("Track opacity","Default","Faint","Bright"),
    Times("Timestamps","Both","Elapsed","Hidden"),
    Hints("Remote hints","Preset","On","Off"),
    Inset("Horizontal inset","Standard","Narrow","Wide"),
    Lift("Bottom inset","Standard","Low","Raised"),
    Pause("Paused title","Original","Paused label","Hide title"),
    Seek("Seek preview","Player setting","Hide frame"),
    NextSize("Next episode width","Standard","Small","Wide"),
    NextShape("Next episode corners","Standard","Square","Pill"),
    NextOpacity("Next episode panel","Standard","Dark","Light"),
    SkipShape("Skip button corners","Standard","Square","Round"),
    ;
    val player get() = ordinal >= Player.ordinal && this!=SkipShape
}

internal data class ShieldStyle(
    private val indices: Map<Int,Int> = emptyMap(),
    val lane: Int = 0,
    val stars: Set<Int> = emptySet(),
    val names: Map<Int,String> = emptyMap(),
) {
    operator fun get(option: RailOption): Int {
        val n = option.ordinal
        return (if (option.player) indices[lane * 1000 + n] else null) ?: indices[n] ?: 0
    }
    fun set(option: RailOption, index: Int): ShieldStyle {
        val k = option.ordinal + if (option.player) lane * 1000 else 0
        return copy(indices = indices + (k to index.mod(option.values.size)))
    }
    fun next(option: RailOption) = set(option, this[option] + 1)
    fun reset(option: RailOption) = copy(names=names-option.ordinal,indices = indices - (option.ordinal + if (option.player) lane * 1000 else 0))
    fun withLabel(field:RailOption,label:String):ShieldStyle {
        val safe=label.filter { it!='|' && it!=',' && !it.isISOControl() }.take(18)
        return copy(names=if(safe.isBlank()) names-field.ordinal else names+(field.ordinal to safe))
    }
    fun originalPlayer()=RailOption.entries.none { it.player && this[it]!=0 }
    fun encode() = "v2|" + indices.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" } + "|" + stars.sorted().joinToString(",") +
        "|" + names.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
    fun startTab() = when(this[RailOption.Startup]) {
        1 -> if(this[RailOption.SearchRank]==6) AppScreenTab.Home else AppScreenTab.Search
        2 -> if(this[RailOption.LibraryRank]==6) AppScreenTab.Home else AppScreenTab.Library
        3 -> AppScreenTab.Settings
        else -> AppScreenTab.Home
    }
    val horizontal get() = this[RailOption.Edge] % 2 == 1
    val margin get() = (this[RailOption.Margin] * 6).dp
    val depth get() = if (horizontal) (if (this[RailOption.Labels] == 1) 54 else 72).dp else inset
    fun tint(option: RailOption, theme: Color) = when(this[option]) {
        1 -> Color(0xFF81CEFF)
        2 -> Color(0xFF72EDC0)
        3 -> Color(0xFFC1A6FF)
        4 -> Color(0xFFFFD174)
        5 -> Color(0xFFFF978A)
        6 -> Color.White
        else -> theme
    }
    val pinned get() = this[RailOption.Labels] == 2
    val compactWidth get() = listOf(64, 56, 76)[this[RailOption.Width]].dp
    val wideWidth get() = listOf(198, 164, 232)[this[RailOption.Width]].dp
    val inset get() = if (pinned) wideWidth else compactWidth
    fun accent(theme: Color) = tint(RailOption.Tint,theme)
    companion object {
        fun parse(raw: String): ShieldStyle {
            val parts = raw.split('|')
            require(parts.size in 3..4 && parts[0] == "v2" && raw.length <= 8192)
            val values = parts[1].split(',').filter { it.isNotBlank() }.associate {
                val k = it.substringBefore(':').toInt()
                val v = it.substringAfter(':').toInt()
                require(k in 0..3999)
                val opt = RailOption.entries[k%1000]
                require(v in opt.values.indices && (k < 1000 || opt.player))
                k to v
            }
            return ShieldStyle(values, stars = parts[2].split(',').filter { it.isNotBlank() }.map {
                it.toInt().also { n -> require(n in RailOption.entries.indices) }
            }.toSet(),names=parts.getOrNull(3).orEmpty().split(',').filter { it.isNotBlank() }.associate {
                val k=it.substringBefore(':').toInt()
                val label=it.substringAfter(':')
                require(k in RailOption.HomeName.ordinal..RailOption.SettingsName.ordinal &&
                    label.length in 1..18 && label.none { ch -> ch.isISOControl() })
                k to label
            })
        }
        fun decode(raw: String?): ShieldStyle {
            if (raw?.startsWith("v2|") == true) return runCatching { parse(raw) }.getOrDefault(ShieldStyle())
            val parts = raw.orEmpty().split(',')
            return ShieldStyle(RailOption.entries.take(10).associate { option ->
                option.ordinal to (parts.getOrNull(option.ordinal)?.toIntOrNull()?.takeIf { it in option.values.indices } ?: 0)
            })
        }
    }
}

internal val LocalShieldStyle = compositionLocalOf { ShieldStyle() }
internal val LocalUpdateShieldStyle = compositionLocalOf<(ShieldStyle) -> Unit> { {} }

@Composable
internal fun ShieldStyleHost(read: (Int) -> String?, write: (Int,String) -> Unit, content: @Composable () -> Unit) {
    val profile by com.nuvio.app.features.profiles.ProfileRepository.state.collectAsState()
    val id = profile.activeProfile?.profileIndex ?: 1
    var style by remember(id) { mutableStateOf(ShieldStyle.decode(read(id))) }
    val update: (ShieldStyle) -> Unit = remember(id) { { next -> style = next.copy(lane=0); write(id,next.encode()) } }
    CompositionLocalProvider(LocalShieldStyle provides style, LocalUpdateShieldStyle provides update, content = content)
}
