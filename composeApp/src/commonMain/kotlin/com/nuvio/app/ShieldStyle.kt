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
    Player("Player preset","Nuvio Cinema","Cinematic","Liquid Glass","Minimal","AMOLED","Floating","Nuvio Classic","Custom","Netflix","Legacy"),
    PlayerTint("Controls accent","Theme","Ice","Mint","Lilac","Gold","Coral","White"),
    Title("Title size","Original","Small","Large","Hidden"),
    Surface("Panel","Preset","Glass","Black","Clear"),
    Buttons("Button shape","Preset","Pill","Rounded","Square"),
    ControlSize("Button size","Medium","Compact","Large"),
    Gap("Button spacing","Standard","Tight","Wide"),
    Count("Visible controls","Auto","3","4","5","8"),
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
    LabelsMode("Controls","Icons","Icons and text","Text","Label on focus","Floating circles","Glass icons"),
    GlassTint("Glass opacity","Medium","Light","Deep"),
    HoldSpeed("Hold to seek","Accelerate","Constant","Fast"),
    ThumbSize("Seek thumbnail","Medium","Small","Large","Time only"),
    ThumbPlace("Preview anchor","Follow position","Center","Left","Right"),
    ThumbCorner("Thumbnail corners","Soft","Square","Round"),
    ThumbBorder("Thumbnail border","Accent","White","None"),
    IntroMode("Skip intro","Player setting","Off","Ask","Automatic"),
    RecapMode("Skip recap","Player setting","Off","Ask","Automatic"),
    OutroMode("Skip outro","Player setting","Off","Ask","Automatic"),
    CreditsMode("Movie credits","Player setting","Off","Ask","Automatic"),
    NextMode("Next episode","Player setting","Off","Ask","Automatic"),
    NextLook("Up next style","Cinematic","Compact","Netflix","Glass","Minimal"),
    NextPlace("Up next position","Bottom right","Bottom left","Top right","Top left"),
    NextTimer("Autoplay countdown","10 seconds","5 seconds","15 seconds","30 seconds"),
    NextArt("Episode art","Show","Hide","Blur"),
    NextInfo("Episode description","Show","Hide"),
    SkipPlace("Skip position","Bottom right","Bottom left","Top right","Top left"),
    SkipLook("Skip button","Icon and text","Icon","Text","Glass"),
    SkipTime("Prompt duration","Entire segment","5 seconds","10 seconds","20 seconds"),
    SkipSize("Skip size","Standard","Small","Large"),
    SkipOpacity("Skip opacity","Solid","Medium","Light"),
    PauseMode("Pause information","Player setting","On","Off"),
    PauseHeading("You're watching","Show","Hide"),
    PauseLogo("Artwork","Logo","Title","Hidden"),
    PauseEpisode("Episode line","Show","Hide"),
    PauseDetails("Description","Show","Hide"),
    PauseCast("Cast","Show","Hide"),
    PauseGenres("Genres","Show","Hide"),
    PauseRating("Rating","Show","Hide"),
    PauseYear("Year","Show","Hide"),
    PauseClock("Clock","Show","Hide"),
    PauseTime("Remaining time","Show","Hide"),
    PauseEnd("Finishes at","Show","Hide"),
    PauseSide("Position","Left","Center","Right"),
    PauseOrder("Order","Title first","Episode first","Cast before description"),
    PauseSize("Text size","Medium","Small","Large"),
    LogoSize("Logo size","Medium","Small","Large"),
    PauseDim("Shade","Medium","Light","Dark","Black"),
    PauseLayer("Background","Side gradient","Bottom gradient","Glass","Clear"),
    PauseDelay("Show after","Immediately","1 second","3 seconds","5 seconds"),
    PauseBar("Paused controls","Visible","On navigation"),
    SearchGrid("Discover columns","Automatic","4","5","6","7"),
    History("Recent searches","Show","Hide"),
    LibraryGrid("Library columns","Automatic","4","5","6","7"),
    DetailScores("Detail ratings","Show","Hide"),
    DetailCredits("Directors and writers","Show","Hide"),
    StreamShape("Stream corners","Soft","Square","Round"),
    StreamDensity("Stream spacing","Normal","Compact","Roomy"),
    Fade("Player transitions","Smooth","Instant","Slow"),
    Action0("Play / Pause","Default","Compact","Large","Glass","Circle","With label"),
    Action1("Rewind","Default","Compact","Large","Glass","Circle","With label"),
    Action2("Forward","Default","Compact","Large","Glass","Circle","With label"),
    Action3("Next","Default","Compact","Large","Glass","Circle","With label"),
    Action4("Channels","Default","Compact","Large","Glass","Circle","With label"),
    Action5("Match details","Default","Compact","Large","Glass","Circle","With label"),
    Action6("Speed","Default","Compact","Large","Glass","Circle","With label"),
    Action7("Picture","Default","Compact","Large","Glass","Circle","With label"),
    Action8("Subtitles","Default","Compact","Large","Glass","Circle","With label"),
    Action9("Chapters","Default","Compact","Large","Glass","Circle","With label"),
    Action10("Audio","Default","Compact","Large","Glass","Circle","With label"),
    Action11("Quality","Default","Compact","Large","Glass","Circle","With label"),
    Action12("Sources","Default","Compact","Large","Glass","Circle","With label"),
    Action13("Episodes","Default","Compact","Large","Glass","Circle","With label"),
    Action14("Rate","Default","Compact","Large","Glass","Circle","With label"),
    Action15("External player","Default","Compact","Large","Glass","Circle","With label"),
    Action16("Playback information","Default","Compact","Large","Glass","Circle","With label"),
    Action17("Switch engine","Default","Compact","Large","Glass","Circle","With label"),
    Action18("Video enhancements","Default","Compact","Large","Glass","Circle","With label"),
    Action19("Timer","Default","Compact","Large","Glass","Circle","With label"),
    Action20("Submit intro","Default","Compact","Large","Glass","Circle","With label"),
    Action21("More","Default","Compact","Large","Glass","Circle","With label"),
    Action22("Exit","Default","Compact","Large","Glass","Circle","With label"),
    MenuPosition("Position","Center","Left","Right"),
    MenuTone("Surface","Midnight","OLED black","Glass","Theme"),
    MenuArt("Cover art","Show","Hide"),
    MenuCaption("Subtitle","Show","Hide"),
    MenuIcons("Action icons","Show","Hide"),
    MenuDensity("Row spacing","Balanced","Compact","Roomy"),
    MenuFocus("Selection","Outline","Filled","Underline"),
    MenuTitle("Title size","Standard","Small","Large"),
    MenuShade("Dim background","Medium","Light","Dark"),
    MenuDelay("Hold duration","1.05 seconds","0.7 seconds","1.4 seconds"),
    DetailHeight("Header height","Compact","Standard","Cinematic"),
    DetailWidth("Text width","Balanced","Narrow","Wide"),
    DetailTitle("Title","Logo if available","Text"),
    DetailFacts("Year, genre and runtime","Show","Hide"),
    DetailPlot("Description","Two lines","One line","Three lines","Hidden"),
    DetailActions("Action size","Standard","Compact","Large"),
    DetailShape("Play button shape","Rounded","Pill","Square"),
    DetailHint("Action caption","Show","Hide"),
    DetailLead("Section order","Episodes first","Saved order"),
    EpisodeFlow("Episode layout","Horizontal","Vertical list","Use layout setting"),
    SeasonMode("Season selector","Compact labels","Posters","Use saved view"),
    EpisodeSize("Card size","Standard","Small","Large"),
    EpisodeEdge("Card corners","Theme","Square","Soft","Round"),
    EpisodeMeta("Card metadata","Show","Hide"),
    EpisodeTools("Search position","Right","Left"),
    EpisodeToolLabels("Go to and sort","Icons","Text"),
    EpisodeCount("Episode count","Show","Hide"),
    WindowTone("Window", "OLED black", "Graphite", "Midnight", "Plum", "Theme"),
    WindowAlpha("Opacity", "100%", "90%", "75%", "60%"),
    WindowSize("Window size", "Standard", "Wide", "Inset"),
    WindowCorner("Corners", "Soft", "Square", "Round"),
    WindowEdge("Outline", "Subtle", "Accent", "None"),
    WindowAccent("Highlight", "Theme", "Sky", "Mint", "Violet", "Gold", "Coral", "White"),
    WindowType("Text scale", "Normal", "Compact", "Large"),
    WindowShade("Backdrop", "Dim", "Black", "Light"),
    WindowPanel("Sidebar", "Blend", "Black", "Tint"),
    WindowFX("Transition", "Fade", "Slide", "Instant"),
    ProfileTone("Background", "OLED black", "Graphite", "Midnight", "Plum", "Artwork"),
    ProfileShade("Artwork shade", "80%", "100%", "50%", "20%"),
    ProfileHeading("Heading", "Who's watching?", "Choose a profile", "Welcome back", "Hidden"),
    ProfileText("Name size", "Normal", "Small", "Large"),
    ProfileManage("Manage button", "Outline", "Glass", "Solid"),
    ProfileLock("Lock badge", "Round", "Soft", "Square"),
    FaceSize("Avatar size", "Normal", "Small", "Large"),
    FaceShape("Shape", "Circle", "Soft", "Square"),
    FaceGap("Spacing", "Normal", "Close", "Wide"),
    FaceAccent("Focus", "Theme", "Sky", "Mint", "Violet", "Gold", "Coral", "White"),
    FaceMotion("Selection", "Zoom", "Fade", "Slide", "Instant"),
    FaceZoom("Focus scale", "108%", "100%", "114%"),
    LoadLabel("Loading message", "Finding sources\u2026", "Checking providers\u2026", "Looking for streams\u2026"),
    LoadIcon("Indicator", "Spinner", "Line", "None"),
    LoadProgress("Providers", "Show", "Hide"),
    LoadCount("Stream count", "Show", "Hide"),
    LoadTime("Elapsed time", "Show", "Hide"),
    LoadShade("Artwork shade", "75%", "100%", "50%", "25%"),
    LoadTone("Background", "OLED black", "Graphite", "Midnight", "Plum"),
    LoadAccent("Indicator color", "Theme", "Sky", "Mint", "Violet", "Gold", "Coral", "White"),
    LoadEmpty("Empty state", "Panel", "Minimal"),
    SourceTone("Panel color", "OLED black", "Graphite", "Midnight", "Plum"),
    SourceAlpha("Panel opacity", "85%", "100%", "65%", "40%"),
    SourceWidth("Panel width", "58%", "64%", "54%"),
    SourceShade("Artwork shade", "30%", "60%", "0%", "100%"),
    SourceLogo("Title", "Logo", "Text", "Hidden"),
    SourceEpisode("Episode info", "Show", "Hide"),
    SourceFocus("Accent", "Theme", "Sky", "Mint", "Violet", "Gold", "Coral", "White"),
    SourceActive("Active providers", "Hide", "Show"),
    SourceRadius("Panel corners", "Soft", "Square", "Round"),
    BestMode("Play Best", "Outlined", "Solid", "Subtle", "Hidden"),
    BestName("Button title", "Play Best", "Best for this device", "Recommended"),
    BestSummary("Quality summary", "Show", "Hide"),
    BestAccent("Play Best accent", "Theme", "Sky", "Mint", "Violet", "Gold", "Coral", "White"),
    BestTools("Sort and filter", "Icons", "Labels"),
    SourceFile("File name", "Show", "Hide"),
    SourceProvider("Provider badge", "Show", "Hide"),
    SourcePlay("Play icon", "Hide", "Show"),
    SourceQuality("Quality details", "Show", "Hide"),
    SourceCard("Card fill", "Black", "Glass", "Tint"),
    ReduceMotion("Motion", "Normal", "Reduced"),
    SceneSpeed("Transition speed", "Normal", "Fast", "Slow"),
    RailHide("Auto-hide", "Off", "On"),
    RailAlignment("Horizontal alignment", "Center", "Start", "End"),
    WindowRows("Row fill","Subtle","Black","Tinted","Glass"),
    WindowTabs("Tab color","Theme","Sky","Mint","Violet","Gold","Coral","White"),
    WindowSwitch("Switch color","Theme","Sky","Mint","Violet","Gold","Coral","White"),
    DialogTone("Dialog surface","OLED black","Graphite","Midnight","Plum","Theme"),
    DialogAlpha("Dialog opacity","100%","90%","75%"),
    ;
    val player get() = (ordinal in Player.ordinal..PauseBar.ordinal && this!=SkipShape) || ordinal in Action0.ordinal..Action22.ordinal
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
    fun originalPlayer()=this[RailOption.Player]==9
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
                require(RailOption.entries[k].editableLabel &&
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
    var style by remember(id) { mutableStateOf(ShieldStyle.decode(read(id)).withDevice(ShieldStyle.decode(read(-14)))) }
    val update: (ShieldStyle) -> Unit = remember(id) { { next -> style = next.copy(lane=0); write(id,next.encode()); write(-14,ShieldStyle().withDevice(next).encode()) } }
    CompositionLocalProvider(LocalShieldStyle provides style, LocalUpdateShieldStyle provides update, content = content)
}

internal val LocalCinemaClock=staticCompositionLocalOf<(Long)->String> { { "" } }
internal fun ShieldStyle.fadeMs()=duration(listOf(160,0,320)[this[RailOption.Fade]])
internal fun ShieldStyle.nextSeconds()=listOf(10,5,15,30)[this[RailOption.NextTimer]]
internal fun ShieldStyle.skipOption(type:String) = when(com.nuvio.app.features.player.skip.AutoSkipSegmentType.fromSkipIntervalType(type)) {
    com.nuvio.app.features.player.skip.AutoSkipSegmentType.INTRO -> RailOption.IntroMode
    com.nuvio.app.features.player.skip.AutoSkipSegmentType.RECAP -> RailOption.RecapMode
    com.nuvio.app.features.player.skip.AutoSkipSegmentType.OUTRO -> RailOption.OutroMode
    com.nuvio.app.features.player.skip.AutoSkipSegmentType.MOVIE_CREDITS -> RailOption.CreditsMode
    else -> null
}

private val actionOptions by lazy { RailOption.entries.slice(RailOption.Action0.ordinal..RailOption.Action22.ordinal).associateBy { it.title } }
internal fun ShieldStyle.buttonVariant(action:String):Int {
    val name=when {
        action=="Play" || action=="Pause" -> "Play / Pause"
        action.startsWith("−") -> "Rewind"
        action.startsWith("+") -> "Forward"
        else -> action
    }
    val option=actionOptions[name] ?: return 0
    return this[option]
}

internal val RailOption.editableLabel get() = ordinal in RailOption.HomeName.ordinal..RailOption.SettingsName.ordinal ||
    this==RailOption.ProfileHeading || this==RailOption.LoadLabel || this==RailOption.BestName
internal fun ShieldStyle.withDevice(device:ShieldStyle):ShieldStyle {
    val shared=RailOption.ProfileTone.ordinal..RailOption.FaceZoom.ordinal
    return copy(indices=indices.filterKeys{it !in shared}+device.indices.filterKeys{it in shared},
        names=names.filterKeys{it !in shared}+device.names.filterKeys{it in shared})
}
internal fun ShieldStyle.caption(o:RailOption)=names[o.ordinal] ?: o.values[this[o]]
internal fun ShieldStyle.tone(o:RailOption,fallback:Color=Color.Black)=when(this[o]){
    0->Color.Black
    1->Color(0xFF17171A)
    2->Color(0xFF081428)
    3->Color(0xFF200F23)
    else->fallback
}
internal fun ShieldStyle.duration(ms:Int)=if(this[RailOption.ReduceMotion]==1) 0 else when(this[RailOption.SceneSpeed]){
    1->ms/2
    2->ms*3/2
    else->ms
}
