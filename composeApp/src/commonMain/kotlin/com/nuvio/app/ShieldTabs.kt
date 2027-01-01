package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.features.settings.SettingsCategory
import com.nuvio.app.features.settings.SettingsPage as Page

internal val LocalSectionName=compositionLocalOf { "" }

@Composable
internal fun ShieldTabs(labels:List<String>,selected:Int,small:Boolean=false,
    anchor:FocusRequester?=null,firstLeft:(()->Unit)?=null,enter:(()->Unit)?=null,choose:(Int)->Unit) {
    val accent=LocalShieldStyle.current.tint(RailOption.WindowTabs,MaterialTheme.colorScheme.primary)
    val targets=remember(labels) { labels.map { FocusRequester() } }
    val scroll=rememberScrollState()
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(scroll).focusGroup(),
            horizontalArrangement=Arrangement.spacedBy(if(small) 6.dp else 10.dp)) {
            labels.forEachIndexed { index,name ->
                val current=selected==index
                var focused by remember { mutableStateOf(false) }
                val shape=RoundedCornerShape(8.dp)
                Column(Modifier.then(if(current && anchor!=null) Modifier.focusRequester(anchor) else Modifier).focusRequester(targets[index]).onFocusChanged { focused=it.isFocused }
                    .onPreviewKeyEvent { e ->
                        if(e.type!=KeyEventType.KeyDown) false
                        else when(e.key) {
                            Key.DirectionLeft,Key.DirectionRight -> {
                                val next=index+if(e.key==Key.DirectionRight) 1 else -1
                                if(next in labels.indices) {
                                    runCatching { targets[next].requestFocus() }
                                    choose(next)
                                } else if(next<0) firstLeft?.invoke()
                                true
                            }
                            Key.DirectionDown -> if(enter!=null && current) { enter(); true } else false
                            else -> false
                        }
                    }.background(when { focused->accent.copy(alpha=.21f); small && current->accent.copy(alpha=.14f);else->Color.Transparent },shape)
                    .then(if(focused) Modifier.border(2.dp,accent,shape) else Modifier)
                    .clickable { if(current && enter!=null) enter() else choose(index) }
                    .padding(horizontal=if(small) 10.dp else 9.dp)
                    .width(IntrinsicSize.Max),horizontalAlignment=Alignment.CenterHorizontally) {
                    Text(name,modifier=Modifier.padding(vertical=if(small) 7.dp else 9.dp),
                        fontSize=if(small) 14.sp else 16.sp,lineHeight=19.sp,maxLines=1,
                        fontWeight=if(current) FontWeight.Bold else FontWeight.Medium,
                        color=if(current || focused) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha=.76f))
                    Box(Modifier.fillMaxWidth().height(if(small) 2.dp else 3.dp)
                        .background(if(current && !small) accent else Color.Transparent,RoundedCornerShape(50)))
                }
            }
        }
        if(!small) Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha=.12f)))
    }
}

internal fun settingsTabs(category:SettingsCategory, page:Page,profile:Boolean):List<Pair<String,Page>> {
    val overview="Overview" to Page.Root
    return when(category) {
        SettingsCategory.You -> listOfNotNull(overview,"Account" to Page.Account,if(profile) "Profiles" to Page.Profile else null)
        SettingsCategory.Look -> listOf("Design Studio" to Page.Root,"Themes" to Page.Appearance,
            "Layout" to Page.Layout,"Home" to Page.Homescreen,"Cards" to Page.PosterCustomization,
            "Continue watching" to Page.ContinueWatching,"Details" to Page.MetaScreen,"Sources" to Page.Streams)
        SettingsCategory.Watch -> when {
            page==Page.Playback || page.parentPage==Page.Playback -> listOf("General" to Page.Playback,
                "Player" to Page.PlaybackPlayer,"Audio" to Page.PlaybackAudio,"Video" to Page.PlaybackVideo,
                "Subtitles" to Page.PlaybackSubtitles,"Interface" to Page.PlaybackInterface,
                "Streams" to Page.PlaybackStreamSelection,"Up next" to Page.PlaybackUpNext,
                "Skipping" to Page.PlaybackSkipSegments,"Buffer" to Page.PlaybackBuffer,"P2P" to Page.PlaybackP2p)
            page==Page.ContentDiscovery || page.parentPage==Page.ContentDiscovery || page==Page.MediaServer ->
                listOf("General" to Page.ContentDiscovery,"Add-ons" to Page.Addons,
                    "Servers" to Page.MediaServers,"Catalogs" to Page.Catalogs)+
                    if(com.nuvio.app.core.build.AppFeaturePolicy.pluginsEnabled) listOf("Plugins" to Page.Plugins) else emptyList()
            else -> listOf(overview,"Discovery" to Page.ContentDiscovery,"Playback" to Page.Playback,"Downloads" to Page.Downloads)
        }
        SettingsCategory.Services -> when {
            page==Page.Usenet || page.parentPage==Page.Usenet -> listOf("General" to Page.Usenet,
                "Sorting" to Page.UsenetSorting,"Filters" to Page.UsenetFilters,"Priority" to Page.UsenetSortPriority,
                "Diagnostics" to Page.UsenetDiagnostics,"Stats" to Page.UsenetStats)
            page in listOf(Page.TmdbEnrichment,Page.MdbListRatings,Page.Omdb) -> listOf("TMDB" to Page.TmdbEnrichment,
                "MDBList" to Page.MdbListRatings,"OMDb" to Page.Omdb)
            else -> listOf(overview,"Accounts" to Page.Debrid,"Usenet" to Page.Usenet,"WebDAV" to Page.WebDav,
                "Metadata" to Page.TmdbEnrichment,"Tracking" to Page.TraktAuthentication,"Live TV" to Page.LiveTv)
        }
        SettingsCategory.System -> listOf(overview,"Notifications" to Page.Notifications,"Advanced" to Page.Advanced,
            "About" to Page.About,"Logs" to Page.DebugLogs)
    }
}
