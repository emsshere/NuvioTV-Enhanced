package com.nuvio.app.features.player

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.nuvio.app.*
import com.nuvio.app.features.player.skip.NextEpisodeInfo

private fun symbol(action:String) = when(action) {
    "Play" -> Icons.Default.PlayArrow
    "Pause" -> Icons.Default.Pause
    "Next","Skip segment" -> Icons.Default.SkipNext
    "Subtitles" -> Icons.Default.ClosedCaption
    "Audio" -> Icons.Default.VolumeUp
    "Speed" -> Icons.Default.Speed
    "Timer" -> Icons.Default.Timer
    "Picture" -> Icons.Default.AspectRatio
    "Quality" -> Icons.Default.HighQuality
    "Sources" -> Icons.Default.Cloud
    "Episodes","Channels" -> Icons.Default.List
    "Chapters" -> Icons.Default.Bookmark
    "Rate" -> Icons.Default.Star
    "Exit" -> Icons.Default.Close
    "Playback information","Match details" -> Icons.Default.Info
    "External player" -> Icons.Default.OpenInNew
    "Switch engine" -> Icons.Default.SwapHoriz
    "Video enhancements" -> Icons.Default.Tune
    "Submit intro" -> Icons.Default.Add
    "Less" -> Icons.Default.KeyboardArrowLeft
    "Lock controls" -> Icons.Default.Lock
    "Watch party" -> Icons.Default.Group
    "Toggle subtitles" -> Icons.Default.ClosedCaption
    "Stream information" -> Icons.Default.Info
    "Cast" -> Icons.Default.Cast
    "Mini player" -> Icons.Default.PictureInPicture
    "More" -> Icons.Default.MoreHoriz
    else -> when(action.firstOrNull()) {
        '+' -> Icons.Default.FastForward
        '−' -> Icons.Default.FastRewind
        else -> Icons.Default.Settings
    }
}

@Composable
internal fun CinemaButton(style:ShieldStyle,action:String,selected:Boolean,baseSize:Int,glass:Boolean,shape:RoundedCornerShape,accent:Color,onAccent:Color,count:Int) {
    val variant=style.buttonVariant(action)
    val font=baseSize+when(variant) { 1-> -3;2->3;else->0 }
    val mode=when(variant) { 3->5;4->4;5->1;else->if(style.originalPlayer()) 2 else style[RailOption.LabelsMode] }
    val frost=glass || mode==5
    val form=if(mode==4) RoundedCornerShape(50) else shape
    val light=style[RailOption.Player]==8
    val ink=style.paint(if(selected) RailOption.ControlSelected else RailOption.ControlInk,if(!selected) Color.White else if(light) Color.Black else onAccent)
    val fill by animateColorAsState(style.paint(if(selected) RailOption.ControlActive else RailOption.ControlFill,if(selected) { if(light) Color.White else accent }
        else if(frost) Color.White.copy(alpha=listOf(.16f,.09f,.29f)[style[RailOption.GlassTint]])
        else if(mode==4 || style.originalPlayer()) Color.Black.copy(alpha=.52f) else Color.Transparent),tween(style.fadeMs()))
    Row(Modifier.widthIn(max=if(count>=8) 74.dp else if(count>=5) 125.dp else 164.dp)
        .clip(form).background(fill)
        .then(if(frost) Modifier.background(Brush.verticalGradient(listOf(Color(0x22FFFFFF),Color.Transparent)))
            .border(1.dp,Color.White.copy(alpha=.34f),form) else Modifier)
        .padding(horizontal=if(mode==4) 9.dp else 11.dp,vertical=9.dp),
        horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically) {
        if(mode!=2) Icon(symbol(action),contentDescription=action,tint=ink,modifier=Modifier.size((font+7).dp))
        if(mode==1 || mode==2 || (mode==3 && selected))
            Text(action,fontWeight=FontWeight.Bold,color=ink,fontSize=font.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}

@Composable
internal fun PauseFace(s:ShieldStyle,title:String,logo:String?,episode:String?,description:String?,cast:String,
    metadata:String,remaining:Long,bar:Boolean) {
    val fade=remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) { fade.animateTo(1f,tween(s.fadeMs())) }
    val clock=LocalCinemaClock.current
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { while(true) { kotlinx.coroutines.delay(15000); tick++ } }
    val now=remember(tick,clock) { clock(0L) }
    val end=remember(tick,clock,remaining) { clock(remaining) }
    val side=s[RailOption.PauseSide]
    val dim=listOf(.78f,.52f,.9f,1f)[s[RailOption.PauseDim]]
    val layer=s[RailOption.PauseLayer]
    val veil=s.paint(RailOption.PauseShadeColor,Color.Black)
    val shade=listOf(veil.copy(alpha=veil.alpha*dim),veil.copy(alpha=veil.alpha*dim*.18f))
    val textColor=s.paint(RailOption.PauseInk,Color.White)
    val font=listOf(16,14,19)[s[RailOption.PauseSize]]
    val edge=listOf(Alignment.CenterStart,Alignment.Center,Alignment.CenterEnd)[side]
    val brush=when(layer) {
        1 -> Brush.verticalGradient(shade.reversed())
        3 -> Brush.verticalGradient(listOf(Color.Transparent,Color.Transparent))
        else -> Brush.horizontalGradient(if(side==2) shade.reversed() else if(side==1) listOf(shade[1],shade[0],shade[1]) else shade)
    }
    Box(Modifier.fillMaxSize().graphicsLayer { alpha=fade.value }.background(brush).padding(horizontal=listOf(38,20,56,72)[s[RailOption.PauseMargin]].dp,vertical=18.dp)) {
        if(s[RailOption.PauseClock]==0) Text(now,Modifier.align(if(side==2) Alignment.TopStart else Alignment.TopEnd),color=textColor,fontSize=22.sp)
        Box(Modifier.fillMaxSize().padding(bottom=if(bar) listOf(128,112,150,176)[s[RailOption.PauseGap]].dp else 0.dp),contentAlignment=edge) {
            val shape=RoundedCornerShape(20.dp)
            Column(Modifier.fillMaxWidth(listOf(.73f,.55f,.65f,.85f)[s[RailOption.PauseWidth]]).then(if(layer==2) Modifier.background(Color.White.copy(alpha=listOf(.14f,.07f,.23f)[s[RailOption.GlassTint]]),shape)
                .border(1.dp,Color.White.copy(alpha=.28f),shape).padding(14.dp) else Modifier),
                verticalArrangement=Arrangement.spacedBy(listOf(5,2,8)[s[RailOption.PauseSpace]].dp)) {
                @Composable fun line(value:String?,size:Int=font,bold:Boolean=false,lines:Int=1) {
                    if(!value.isNullOrBlank()) Text(value,color=textColor,fontSize=size.sp,lineHeight=(size+3).sp,
                        fontWeight=if(bold) FontWeight.Bold else FontWeight.Normal,maxLines=lines,overflow=TextOverflow.Ellipsis)
                }
                if(s[RailOption.PauseHeading]==0) line(s.caption(RailOption.PauseHeadingText))
                val order=s[RailOption.PauseOrder]
                if(order==1 && s[RailOption.PauseEpisode]==0) line(episode,font+3,true)
                val height=listOf(66,48,84)[s[RailOption.LogoSize]]
                if(s[RailOption.PauseLogo]==0 && !logo.isNullOrBlank()) {
                    var failed by remember(logo) { mutableStateOf(false) }
                    if(!failed) AsyncImage(model=logo,contentDescription=title,contentScale=ContentScale.Fit,
                        alignment=Alignment.CenterStart,modifier=Modifier.size(listOf(height*3,140,200,260)[s[RailOption.PauseLogoWidth]].dp,height.dp),onError={ failed=true })
                    else line(title,font+14,true)
                } else if(s[RailOption.PauseLogo]!=2) line(title,font+height/5,true)
                if(order!=1 && s[RailOption.PauseEpisode]==0) line(episode,font+3,true)
                line(metadata,font-1)
                if(order==2 && s[RailOption.PauseCast]==0 && cast.isNotBlank()) line("Cast   "+cast,font-1)
                if(s[RailOption.PauseDetails]==0) line(description,font,false,listOf(2,1,3,4)[s[RailOption.PauseLines]])
                if(order!=2 && s[RailOption.PauseCast]==0 && cast.isNotBlank()) line("Cast   "+cast,font-1)
                if(remaining>0) line(listOfNotNull(
                    if(s[RailOption.PauseTime]==0) ((remaining+59999)/60000).toString()+" min left" else null,
                    if(s[RailOption.PauseEnd]==0) "Ends at "+end else null).joinToString("   •   "),font-1)
            }
        }
    }
}

internal fun ShieldStyle.facts(genres:String?,rating:String?,year:String?)=listOfNotNull(
    genres?.takeIf { this[RailOption.PauseGenres]==0 && it.isNotBlank() },
    rating?.takeIf { this[RailOption.PauseRating]==0 && it.isNotBlank() }?.let { "★ "+it },
    year?.takeIf { this[RailOption.PauseYear]==0 && it.isNotBlank() }).joinToString("   •   ")

@Composable
internal fun PromptFace(s:ShieldStyle,next:NextEpisodeInfo?,skip:String?,seconds:Int?,focused:Boolean,choice:Int,bar:Boolean,searching:Boolean=false) {
    val fade=remember(next?.videoId,skip) { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(fade) { fade.animateTo(1f,tween(s.fadeMs())) }
    val isNext=next!=null
    if(!isNext && skip==null) return
    val pos=s[if(isNext) RailOption.NextPlace else RailOption.SkipPlace]
    val edge=listOf(Alignment.BottomEnd,Alignment.BottomStart,Alignment.TopEnd,Alignment.TopStart)[pos]
    val look=s[RailOption.NextLook]
    val shape=RoundedCornerShape(listOf(16,0,30)[s[if(isNext) RailOption.NextShape else RailOption.SkipShape]].dp)
    val glass=if(isNext) look==3 else s[RailOption.SkipLook]==3
    val accent=if(look==2 && isNext) Color(0xFFE32134) else s.tint(RailOption.PlayerTint,MaterialTheme.colorScheme.primary)
    val panelAlpha=if(isNext) listOf(.88f,1f,.62f)[s[RailOption.NextOpacity]] else listOf(1f,.8f,.55f)[s[RailOption.SkipOpacity]]
    Box(Modifier.fillMaxSize().padding(start=32.dp,end=32.dp,top=26.dp,bottom=if(bar && pos<2) 190.dp else 32.dp),contentAlignment=edge) {
        Column(Modifier.graphicsLayer { alpha=fade.value }.then(if(isNext) Modifier.width(listOf(334,280,400)[s[RailOption.NextSize]].dp) else Modifier)
            .clip(shape).background(s.paint(if(isNext) RailOption.NextColor else RailOption.SkipColor,if(glass) Color(0xFF333B49).copy(alpha=panelAlpha*.72f) else Color.Black.copy(alpha=panelAlpha)))
            .border(if(focused) 2.dp else 1.dp,if(focused) accent else Color.White.copy(alpha=.32f),shape)
            .padding(if(look==4 && isNext) 8.dp else 13.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            if(next!=null) {
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    if(look !in listOf(1,4) && s[RailOption.NextArt]!=1 && next.thumbnail!=null)
                        AsyncImage(model=next.thumbnail,contentDescription=null,contentScale=ContentScale.Crop,
                            modifier=Modifier.size(94.dp,57.dp).clip(RoundedCornerShape(8.dp)).then(if(s[RailOption.NextArt]==2) Modifier.blur(12.dp) else Modifier))
                    Column(Modifier.weight(1f)) {
                        Text(if(searching) "Finding source…" else (if(!focused) "↑   " else "")+"Up next   S"+next.season+" E"+next.episode+(seconds?.let { "   "+it+"s" } ?: ""),color=Color.White,fontSize=14.sp,maxLines=1)
                        if(look!=4) Text(next.title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=17.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                }
                if(look !in listOf(1,4) && s[RailOption.NextInfo]==0 && !next.overview.isNullOrBlank())
                    Text(next.overview.orEmpty(),color=Color.LightGray,fontSize=13.sp,lineHeight=16.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
                if(seconds!=null) Box(Modifier.fillMaxWidth().height(3.dp).background(Color.DarkGray)) {
                    Box(Modifier.fillMaxWidth((seconds.toFloat()/s.nextSeconds()).coerceIn(0f,1f)).fillMaxHeight().background(accent))
                }
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    listOf("Play now",if(seconds!=null || searching) "Cancel autoplay" else "Watch credits").forEachIndexed { i,text ->
                        Text(text,Modifier.background(if(focused && choice==i) accent else Color(0x35FFFFFF),RoundedCornerShape(8.dp)).padding(8.dp),color=Color.White,fontSize=13.sp)
                    }
                }
            } else {
                val mode=s[RailOption.SkipLook]
                val size=listOf(17,14,21)[s[RailOption.SkipSize]]
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    if(mode!=2) Icon(Icons.Default.SkipNext,contentDescription=skip,tint=Color.White,modifier=Modifier.size((size+5).dp))
                    if(mode!=1) Text(skip.orEmpty(),color=Color.White,fontSize=size.sp,fontWeight=FontWeight.Bold)
                    if(!focused) Text("↑",color=Color.LightGray)
                }
            }
        }
    }
}
