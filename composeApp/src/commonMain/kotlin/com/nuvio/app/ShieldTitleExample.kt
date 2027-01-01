package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.features.details.MetaEpisodeCardStyle
import com.nuvio.app.features.details.MetaScreenSettingsRepository
import com.nuvio.app.features.details.SeasonViewMode
import com.nuvio.app.features.details.SeasonViewModeStorage
import com.nuvio.app.features.details.components.EpisodeNavigatorState
import com.nuvio.app.features.details.components.ShieldEpisodeTools

@Composable
internal fun TitleExample(style:ShieldStyle,episodes:Boolean,art:String?,sample:Int) {
    val accent=MaterialTheme.colorScheme.primary
    val settings by MetaScreenSettingsRepository.uiState.collectAsState()
    val isList=when(style[RailOption.EpisodeFlow]) {
        0 -> false
        1 -> true
        else -> settings.episodeCardStyle==MetaEpisodeCardStyle.List
    }
    val poster=when(style[RailOption.SeasonMode]) {
        0 -> false
        1 -> true
        else -> remember { SeasonViewModeStorage.load()!=SeasonViewMode.Text }
    }
    val count=listOf(4,5,3)[style[RailOption.EpisodeSize]]
    val edge=listOf(14,0,12,24)[style[RailOption.EpisodeEdge]]
    val focus=sample.mod(5)
    Column(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xDB06070B),Color(0x4606070B))))
        .padding(horizontal=34.dp,vertical=20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        if(!episodes) {
            val size=listOf(46,39,53)[style[RailOption.DetailActions]]
            val lines=listOf(2,1,3,0)[style[RailOption.DetailPlot]]
            val logo=style[RailOption.DetailTitle]==0
            Column(Modifier.fillMaxWidth(listOf(.61f,.5f,.74f)[style[RailOption.DetailWidth]])
                .heightIn(min=listOf(180,236,302)[style[RailOption.DetailHeight]].dp),
                verticalArrangement=Arrangement.spacedBy(6.dp,Alignment.Bottom)) {
                Text(if(logo) "AFTERLIGHT" else "Afterlight",color=Color.White,fontWeight=FontWeight.Bold,
                    fontSize=if(logo) 42.sp else 32.sp,lineHeight=48.sp,letterSpacing=if(logo) 5.sp else 0.sp)
                if(style[RailOption.DetailFacts]==0) Text("2026   •   Adventure   •   48m   •   TV-14",color=Color.White,fontSize=16.sp)
                if(style[RailOption.DetailScores]==0) Text("★  8.6    •    93%",color=Color(0xFFFFCE68),fontSize=16.sp)
                if(lines>0) Text("A signal from a missing expedition reaches the last outpost before winter. Mia returns to the ridge to trace it, but a second transmission changes everything.",
                    color=Color.White,fontSize=16.sp,lineHeight=21.sp,maxLines=lines,overflow=TextOverflow.Ellipsis)
                if(style[RailOption.DetailCredits]==0) Text("Director   Alex Finch    •    Writer   Sam Lee",color=Color.LightGray,fontSize=14.sp)
            }
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                val shape=RoundedCornerShape(listOf(14,32,3)[style[RailOption.DetailShape]].dp)
                Box(Modifier.width((128+size*2).dp).height((size+4).dp).background(accent,shape)
                    .then(if(focus==0) Modifier.border(3.dp,Color.White,shape) else Modifier),contentAlignment=Alignment.Center) {
                    Text("▶   Resume S1 E2",fontSize=17.sp,color=MaterialTheme.colorScheme.onPrimary,fontWeight=FontWeight.Bold)
                }
                listOf(Icons.Default.Replay,Icons.Default.Share,Icons.Default.Add,Icons.Default.Info).forEachIndexed { i,icon ->
                    Box(Modifier.size(size.dp).background(Color.White.copy(alpha=.2f),RoundedCornerShape(50))
                        .then(if(focus==i+1) Modifier.border(3.dp,Color.White,RoundedCornerShape(50)) else Modifier),contentAlignment=Alignment.Center) {
                        Icon(icon,null,tint=Color.White)
                    }
                }
            }
            if(style[RailOption.DetailHint]==0) Text(listOf("Resume","Start from beginning","Share","Add to library","Details")[focus],color=Color.LightGray,fontSize=14.sp)
            if(style[RailOption.DetailLead]==1) {
                Text("Saved section order",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
                return@Column
            }
        }
        Text("Seasons",color=Color.White,fontWeight=FontWeight.Bold,fontSize=22.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            repeat(5) { i ->
                val shape=RoundedCornerShape(11.dp)
                Box(Modifier.width(116.dp).height(if(poster) 139.dp else 42.dp).clip(shape)
                    .background(if(i==0) accent.copy(alpha=.36f) else Color.White.copy(alpha=.12f))
                    .then(if(i==0) Modifier.border(2.dp,accent,shape) else Modifier),contentAlignment=Alignment.Center) {
                    if(poster) ShieldBackdrop(art)
                    Text("Season ${i+1}",color=Color.White,fontSize=16.sp,modifier=Modifier.background(Color.Black.copy(alpha=if(poster) .6f else 0f)).padding(4.dp))
                }
            }
        }
        if(episodes) {
            ShieldEpisodeTools(remember { EpisodeNavigatorState() },12,12,{},Modifier,preview=true)
            val shape=RoundedCornerShape(edge.dp)
            if(isList) {
                repeat(3) { i ->
                    Row(Modifier.fillMaxWidth().height(116.dp*(4f/count)).clip(shape)
                        .background(Color.White.copy(alpha=.12f)).then(if(i==focus%3) Modifier.border(3.dp,accent,shape) else Modifier)
                        .padding(6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                        Box(Modifier.width(154.dp).fillMaxHeight().clip(shape)) { ShieldBackdrop(art) }
                        Column {
                            Text("E${i+1}     "+listOf("The signal","The crossing","Northern lights")[i],color=Color.White,fontWeight=FontWeight.Bold)
                            if(style[RailOption.EpisodeMeta]==0) Text("Jan 1, 2026     ★ 8.6",color=Color.LightGray)
                            Text("The crew follows a signal into the valley.",color=Color.LightGray)
                        }
                    }
                }
            } else Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                repeat(count) { i ->
                    Box(Modifier.weight(1f).aspectRatio(1.6f).clip(shape).background(Color(0xFF20232D))
                        .then(if(i==focus%count) Modifier.border(3.dp,accent,shape) else Modifier)) {
                        ShieldBackdrop(art)
                        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color(0xAA08090E)).padding(10.dp)) {
                            Text("E${i+1}  "+listOf("The signal","The crossing","Northern lights","The valley","The return")[i],
                                color=Color.White,fontWeight=FontWeight.Bold,fontSize=15.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                            if(style[RailOption.EpisodeMeta]==0) Text("48m    ★ 8.6",color=Color.LightGray,fontSize=13.sp)
                        }
                    }
                }
            }
        }
    }
}
