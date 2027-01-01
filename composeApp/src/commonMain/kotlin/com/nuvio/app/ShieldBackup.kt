package com.nuvio.app

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.nuvio.app.features.home.HomeHeroStyle
import com.nuvio.app.core.ui.CardDepthStyleRepository as Depth
import com.nuvio.app.core.ui.NuvioCardDepthSurface
import com.nuvio.app.core.ui.AppTheme
import com.nuvio.app.core.ui.PosterCardStyleRepository as Posters
import com.nuvio.app.features.home.HomeCatalogSettingsRepository as Home
import com.nuvio.app.features.player.PlayerSettingsRepository as Player
import com.nuvio.app.features.player.PlayerToolbarLayout
import com.nuvio.app.features.settings.ThemeSettingsRepository as Theme
import com.nuvio.app.features.watchprogress.ContinueWatchingCardDisplayRepository as Cards
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesRepository as Progress
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

internal interface StudioFiles {
    fun export(data:String,automatic:Boolean,done:(String)->Unit)
    fun choose(done:(String?)->Unit)
    fun read(key:String):String?
    fun write(key:String,data:String)
}
internal val LocalStudioFiles=staticCompositionLocalOf<StudioFiles?> { null }
internal class StudioPref(val group:String,val key:String,val current:String,val prepare:(String)->()->Unit)

internal fun studioPrefs(): List<StudioPref> {
    Player.ensureLoaded()
    Theme.ensureLoaded()
    Cards.ensureLoaded()
    Progress.ensureLoaded()
    Posters.ensureLoaded()
    Depth.ensureLoaded()
    Home.snapshot()
    val result=mutableListOf<StudioPref>()
    fun flag(group:String,key:String,value:Boolean,write:(Boolean)->Unit) {
        result.add(StudioPref(group,key,value.toString()) { s ->
            val checked=s.toBooleanStrict()
            return@StudioPref { write(checked) }
        })
    }
    fun number(group:String,key:String,value:Int,write:(Int)->Unit) {
        result.add(StudioPref(group,key,value.toString()) { s ->
            val checked=s.toInt().also { require(when(key) {
                "widthDp" -> it in 80..200
                "cornerRadiusDp" -> it in 0..50
                else -> it in 0..2048
            }) }
            return@StudioPref { write(checked) }
        })
    }
    val depth=Depth.uiState.value
    val surfaces=NuvioCardDepthSurface.entries
    val depthData=listOf(depth.edgeStrength,depth.sheenStrength,depth.edgeCoverage).joinToString(",")+"|"+
        (listOf(depth.enabled)+surfaces.map{depth.isSurfaceEnabled(it)}).joinToString(",")
    result.add(StudioPref("Appearance","cardDepth",depthData){ data ->
        val numbers=data.substringBefore('|').split(',').map{it.toInt()}
        val switches=data.substringAfter('|').split(',').map{it.toBooleanStrict()}
        require(numbers.size==3 && numbers.all{it in 0..100} && switches.size==surfaces.size+1)
        return@StudioPref {
            Depth.setEdgeStrength(numbers[0])
            Depth.setSheenStrength(numbers[1])
            Depth.setEdgeCoverage(numbers[2])
            surfaces.forEachIndexed{ i,item -> Depth.setSurfaceEnabled(item,switches[i+1]) }
            Depth.setEnabled(switches[0])
        }
    })
    result.add(StudioPref("Appearance","theme",Theme.selectedTheme.value.name) { s ->
        val theme=AppTheme.valueOf(s)
        return@StudioPref { Theme.setTheme(theme) }
    })
    flag("Appearance","liquidGlass",Theme.liquidGlassEffectsEnabled.value,Theme::setLiquidGlassEffectsEnabled)
    flag("Appearance","amoled",Theme.amoledEnabled.value,Theme::setAmoled)
    flag("Appearance","dynamic",Theme.dynamicArtworkBackgroundEnabled.value,Theme::setDynamicArtworkBackground)
    flag("Appearance","accent",Theme.showCatalogAccentEnabled.value,Theme::setShowCatalogAccent)
    result.add(StudioPref("Player","toolbar",Player.uiState.value.toolbarLayout.encode()) { s ->
        val buttons=PlayerToolbarLayout.decode(s)
        require(buttons.encode()==s)
        return@StudioPref { Player.setToolbarLayout(buttons) }
    })
    flag("Player","showPlayerTitleLogo",Player.uiState.value.showPlayerTitleLogo,Player::setShowPlayerTitleLogo)
    flag("Player","showLoadingOverlay",Player.uiState.value.showLoadingOverlay,Player::setShowLoadingOverlay)
    flag("Player","showPlayerLoadingStatus",Player.uiState.value.showPlayerLoadingStatus,Player::setShowPlayerLoadingStatus)
    flag("Player","pauseOverlayEnabled",Player.uiState.value.pauseOverlayEnabled,Player::setPauseOverlayEnabled)
    flag("Player","showParentalGuide",Player.uiState.value.showParentalGuide,Player::setShowParentalGuide)
    number("Player","skipBackwardSeconds",Player.uiState.value.skipBackwardSeconds,Player::setSkipBackwardSeconds)
    number("Player","skipForwardSeconds",Player.uiState.value.skipForwardSeconds,Player::setSkipForwardSeconds)
    flag("Player","playerControlGlassEnabled",Player.uiState.value.playerControlGlassEnabled,Player::setPlayerControlGlassEnabled)
    flag("Player","liftSubtitlesWithControls",Player.uiState.value.liftSubtitlesWithControls,Player::setLiftSubtitlesWithControls)
    flag("Player","showSkipButtons",Player.uiState.value.showSkipButtons,Player::setShowSkipButtons)
    flag("Player","showEndTime",Player.uiState.value.showEndTime,Player::setShowEndTime)
    flag("Player","seekPreviewEnabled",Player.uiState.value.seekPreviewEnabled,Player::setSeekPreviewEnabled)
    flag("Player","movieRecommendationsEnabled",Player.uiState.value.movieRecommendationsEnabled,Player::setMovieRecommendationsEnabled)
    flag("Player","autoShowSubtitlesOnRewindEnabled",Player.uiState.value.autoShowSubtitlesOnRewindEnabled,Player::setAutoShowSubtitlesOnRewindEnabled)
    flag("Player","autoShowSubtitlesOnMuteEnabled",Player.uiState.value.autoShowSubtitlesOnMuteEnabled,Player::setAutoShowSubtitlesOnMuteEnabled)
    flag("Player","androidExoChaptersEnabled",Player.uiState.value.androidExoChaptersEnabled,Player::setAndroidExoChaptersEnabled)
    flag("Player","chapterTitleEnabled",Player.uiState.value.chapterTitleEnabled,Player::setChapterTitleEnabled)
    flag("Player","rememberAudioDelayPerDevice",Player.uiState.value.rememberAudioDelayPerDevice,Player::setRememberAudioDelayPerDevice)
    flag("Player","skipIntroEnabled",Player.uiState.value.skipIntroEnabled,Player::setSkipIntroEnabled)
    flag("Player","animeSkipEnabled",Player.uiState.value.animeSkipEnabled,Player::setAnimeSkipEnabled)
    flag("Player","streamAutoPlayNextEpisodeEnabled",Player.uiState.value.streamAutoPlayNextEpisodeEnabled,Player::setStreamAutoPlayNextEpisodeEnabled)
    flag("Player","stillWatchingEnabled",Player.uiState.value.stillWatchingEnabled,Player::setStillWatchingEnabled)
    number("Appearance","widthDp",Posters.uiState.value.widthDp,Posters::setWidthDp)
    number("Appearance","cornerRadiusDp",Posters.uiState.value.cornerRadiusDp,Posters::setCornerRadiusDp)
    flag("Appearance","catalogLandscapeModeEnabled",Posters.uiState.value.catalogLandscapeModeEnabled,Posters::setCatalogLandscapeModeEnabled)
    flag("Appearance","hideLabelsEnabled",Posters.uiState.value.hideLabelsEnabled,Posters::setHideLabelsEnabled)
    flag("Appearance","alwaysShowLandscapeClearlogo",Posters.uiState.value.alwaysShowLandscapeClearlogo,Posters::setAlwaysShowLandscapeClearlogo)
    flag("Appearance","showLibraryBadge",Posters.uiState.value.showLibraryBadge,Posters::setShowLibraryBadge)
    flag("Home","showTitle",Cards.uiState.value.showTitle,Cards::setShowTitle)
    flag("Home","showStatusBadge",Cards.uiState.value.showStatusBadge,Cards::setShowStatusBadge)
    flag("Home","isVisible",Progress.uiState.value.isVisible,Progress::setVisible)
    flag("Home","upNextFromFurthestEpisode",Progress.uiState.value.upNextFromFurthestEpisode,Progress::setUpNextFromFurthestEpisode)
    flag("Home","useEpisodeThumbnails",Progress.uiState.value.useEpisodeThumbnails,Progress::setUseEpisodeThumbnails)
    flag("Home","showUnairedNextUp",Progress.uiState.value.showUnairedNextUp,Progress::setShowUnairedNextUp)
    flag("Home","showPremieresInCw",Progress.uiState.value.showPremieresInCw,Progress::setShowPremieresInCw)
    flag("Home","blurNextUp",Progress.uiState.value.blurNextUp,Progress::setBlurNextUp)
    flag("Home","showResumePromptOnLaunch",Progress.uiState.value.showResumePromptOnLaunch,Progress::setShowResumePromptOnLaunch)
    flag("Home","heroEnabled",Home.uiState.value.heroEnabled,Home::setHeroEnabled)
    flag("Home","heroTrailerPlaybackEnabled",Home.uiState.value.heroTrailerPlaybackEnabled,Home::setHeroTrailerPlaybackEnabled)
    number("Home","heroTrailerStartDelaySeconds",Home.uiState.value.heroTrailerStartDelaySeconds,Home::setHeroTrailerStartDelaySeconds)
    flag("Home","showCatalogType",Home.uiState.value.showCatalogType,Home::setShowCatalogType)
    flag("Home","hideUnreleasedContent",Home.uiState.value.hideUnreleasedContent,Home::setHideUnreleasedContent)

    result.add(StudioPref("Home","heroStyle",Home.uiState.value.heroStyle.name) { s ->
        val hero=HomeHeroStyle.valueOf(s)
        return@StudioPref { Home.setHeroStyle(hero) }
    })
    val progress=Progress.uiState.value
    val home=Home.uiState.value
    val homeView=listOf(progress.style.name,progress.sortMode.name,progress.clickAction.name,
        home.followAddonsOrder.toString(),home.heroTrailerStartUnmuted.toString()).joinToString(",")
    result.add(StudioPref("Home","homeView",homeView) { data ->
        val v=data.split(",")
        require(v.size==5)
        val style=com.nuvio.app.features.watchprogress.ContinueWatchingSectionStyle.valueOf(v[0])
        val sort=com.nuvio.app.features.watchprogress.ContinueWatchingSortMode.valueOf(v[1])
        val tap=com.nuvio.app.features.watchprogress.ContinueWatchingClickAction.valueOf(v[2])
        val follow=v[3].toBooleanStrict()
        val sound=v[4].toBooleanStrict()
        return@StudioPref {
            Progress.setStyle(style)
            Progress.setSortMode(sort)
            Progress.setClickAction(tap)
            Home.setFollowAddonsOrder(follow)
            Home.setHeroTrailerStartUnmuted(sound)
        }
    })
    val sub=Player.uiState.value.subtitleStyle
    val caption=listOf(sub.textColor.toArgb(),sub.backgroundColor.toArgb(),sub.outlineColor.toArgb(),
        sub.fontSizeSp,sub.outlineWidth,sub.bottomOffset,if(sub.bold) 1 else 0,if(sub.outlineEnabled) 1 else 0)
    result.add(StudioPref("Player","caption",caption.joinToString(",")) { s ->
        val f=s.split(",").map { it.toInt() }
        require(f.size==8 && f[3] in 0..300 && f[4] in 0..100 && f[5] in 0..200 && f[6] in 0..1 && f[7] in 0..1)
        val next=sub.copy(textColor=Color(f[0]),backgroundColor=Color(f[1]),outlineColor=Color(f[2]),
            fontSizeSp=f[3],outlineWidth=f[4],bottomOffset=f[5],bold=f[6]==1,outlineEnabled=f[7]==1)
        return@StudioPref { Player.setSubtitleStyle(next) }
    })
    for(audio in listOf(true,false)) {
        val state=Player.uiState.value
        result.add(StudioPref("Player",if(audio) "audio" else "subtitles",
            if(audio) state.preferredAudioLanguage else state.preferredSubtitleLanguage) { s ->
            require(s.length<=64 && s.none { it.isISOControl() })
            return@StudioPref { if(audio) Player.setPreferredAudioLanguage(s) else Player.setPreferredSubtitleLanguage(s) }
        })
    }
    return result
}

internal fun snapshot(style:ShieldStyle,designOnly:Boolean=false):String {
    val data=mutableMapOf("format" to "NuvioShield-1","Design" to style.encode())
    if(!designOnly) studioPrefs().forEach { data[it.key]=it.current }
    return Json.encodeToString(data)
}
internal class RestorePlan(val style:ShieldStyle,val actions:List<Pair<String,()->Unit>>)
internal fun parseSnapshot(text:String):RestorePlan {
    require(text.length<=65536)
    val raw=Json.decodeFromString<Map<String,String>>(text)
    require(raw["format"]=="NuvioShield-1")
    val style=ShieldStyle.parse(raw.getValue("Design"))
    val fields=studioPrefs()
    val full=fields.map { it.key }.toSet()+setOf("format","Design")
    val optional=setOf("homeView","cardDepth","liquidGlass")
    require(raw.size==2 || (raw.keys.containsAll(full-optional) && full.containsAll(raw.keys)))
    val actions=fields.mapNotNull { p -> raw[p.key]?.let { p.group to p.prepare(it) } }
    return RestorePlan(style,actions)
}
