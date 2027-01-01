package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import com.nuvio.app.RailOption.*

internal val ShieldStyle.faceShape get()=RoundedCornerShape(listOf(50,22,0)[this[FaceShape]])
internal val ShieldStyle.lockShape get()=RoundedCornerShape(listOf(50,22,0)[this[ProfileLock]])
internal val ShieldStyle.faceSize get()=listOf(100,76,114)[this[FaceSize]].dp
internal val ShieldStyle.faceGap get()=listOf(20,8,32)[this[FaceGap]].dp
internal val ShieldStyle.faceScale get()=listOf(1.08f,1f,1.14f)[this[FaceZoom]]
internal val ShieldStyle.faceText get()=listOf(16,14,19)[this[ProfileText]].sp
internal val ShieldStyle.manageFill get()=listOf(Color.Transparent,Color.White.copy(alpha=.14f),Color(0xFF353546))[this[ProfileManage]]
internal val ShieldStyle.profileFill get()=tone(ProfileTone).copy(alpha=opacity(ProfileTone,listOf(.8f,1f,.5f,.2f)[this[ProfileShade]]) * if(this[ProfileTone]==4) .32f else 1f)
internal val ShieldStyle.panelWidth get()=listOf(.58f,.64f,.54f)[this[SourceWidth]]
internal val ShieldStyle.cardFill get()=paint(SourceFill,when(this[SourceCard]){
    1->Color.White.copy(alpha=.09f)
    2->tint(SourceFocus,Color(0xFFFF4081)).copy(alpha=.17f)
    else->Color.Black
})
internal fun ShieldStyle.sourcePanel()=Modifier.fillMaxWidth(panelWidth).fillMaxHeight()
    .padding(18.dp)
    .clip(RoundedCornerShape(listOf(20,0,34)[this[SourceRadius]].dp))
    .background(tone(SourceTone).copy(alpha=opacity(SourceTone,listOf(.85f,1f,.65f,.4f)[this[SourceAlpha]]))).padding(8.dp)
internal val ShieldStyle.sourceDim get()=paint(SourceBackdrop,Color.Black).copy(alpha=opacity(SourceBackdrop,listOf(.30f,.60f,0f,1f)[this[SourceShade]]))
internal fun ShieldStyle.bestFrame(accent:Color):Modifier {
    val shape=RoundedCornerShape(16.dp)
    return Modifier.clip(shape).background(when(this[BestMode]){
        1->accent
        2->Color(0xFF232329)
        else->Color.Black
    }).border(1.dp,if(this[BestMode]==0) accent else Color.Transparent,shape)
}
@Composable internal fun ShieldEntrance(style:ShieldStyle,slide:Boolean=false,instant:Boolean=false):Modifier {
    val progress=remember { Animatable(if(instant || style.duration(200)==0) 1f else 0f) }
    LaunchedEffect(Unit){ progress.animateTo(1f,tween(if(instant) 0 else style.duration(210))) }
    return Modifier.graphicsLayer {
        alpha=progress.value
        if(slide) translationY=(1f-alpha)*24.dp.toPx()
    }
}
@Composable internal fun SourceStatus(style:ShieldStyle,message:String,done:Int,total:Int,count:Int,preview:Boolean=false) {
    var seconds by remember { mutableStateOf(0) }
    if(!preview && style[LoadTime]==0) LaunchedEffect(Unit){ while(true){delay(1000);seconds++} }
    val color=style.tint(LoadAccent,MaterialTheme.colorScheme.primary)
    Column(Modifier.padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)) {
        if(style[ReduceMotion]==0) when(style[LoadIcon]){
            0->CircularProgressIndicator(Modifier.size(28.dp),color=color,strokeWidth=3.dp)
            1->LinearProgressIndicator(Modifier.width(180.dp),color=color)
            else->Unit
        } else if(style[LoadIcon]!=2) Box(Modifier.width(100.dp).height(3.dp).background(color))
        Text(message,color=style.paint(SourceText,Color.White),fontWeight=FontWeight.Bold,fontSize=19.sp,maxLines=3,overflow=TextOverflow.Ellipsis)
        val info=listOfNotNull(if(style[LoadProgress]==0 && total>0) "$done / $total providers" else null,
            if(style[LoadCount]==0) "$count streams" else null,if(style[LoadTime]==0) "${if(preview) 6 else seconds}s" else null)
        if(info.isNotEmpty()) Text(info.joinToString("   ·   "),color=Color.White.copy(alpha=.8f),fontSize=14.sp)
    }
}
internal val ShieldStyle.loadingFill get()=tone(LoadTone).copy(alpha=opacity(LoadTone,listOf(.75f,1f,.5f,.25f)[this[LoadShade]]))
internal fun ShieldStyle.emptyFrame()=if(this[LoadEmpty]==1) Modifier else Modifier.background(tone(LoadTone),RoundedCornerShape(16.dp)).padding(14.dp)

internal fun ShieldStyle.sidebar(accent:Color)=when(this[WindowPanel]){
    1->Color.Black
    2->accent.copy(alpha=.13f)
    else->Color.Transparent
}
@Composable internal fun DesignFrame(style:ShieldStyle,content:@Composable ()->Unit){
    val old=MaterialTheme.colorScheme
    val accent=style.tint(WindowAccent,old.primary)
    val color=style.tone(WindowTone,old.surface)
    val shape=RoundedCornerShape(listOf(20,0,34)[style[WindowCorner]].dp)
    val inset=listOf(16,4,30)[style[WindowSize]].dp
    val outline=listOf(Color.White.copy(alpha=.32f),accent,Color.Transparent)[style[WindowEdge]]
    val density=androidx.compose.ui.platform.LocalDensity.current
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=listOf(.5f,1f,.2f)[style[WindowShade]]))) {
        Box(Modifier.fillMaxSize().then(ShieldEntrance(style,style[WindowFX]==1,style[WindowFX]==2)).padding(inset)
            .clip(shape).background(color.copy(alpha=color.alpha*listOf(1f,.9f,.75f,.6f)[style[WindowAlpha]])).border(1.dp,style.paint(StudioOutline,outline),shape)) {
            MaterialTheme(colorScheme=old.copy(primary=accent,onPrimary=if(accent.luminance()>.4f) Color.Black else Color.White,surface=color,onSurface=style.paint(StudioInk,Color.White))){
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
                    androidx.compose.ui.unit.Density(density.density,density.fontScale*listOf(1f,.92f,1.08f)[style[WindowType]]),content=content)
            }
        }
    }
}

@Composable internal fun BoxScope.NewScene(d:ShieldStyle,page:Int,index:Int){
    val primary=MaterialTheme.colorScheme.primary
    val focus=d.tint(SourceFocus,primary)
    val sample=index.mod(5)
    when(page){
        25->key(index,d[WindowFX]){
            DesignFrame(d){
                val tint=MaterialTheme.colorScheme.primary
                Row(Modifier.fillMaxSize()){
                    Column(Modifier.fillMaxHeight().width(194.dp).background(d.sidebar(tint)).padding(18.dp)){
                        Text("Settings",fontSize=22.sp,fontWeight=FontWeight.Bold,color=d.paint(StudioInk,Color.White))
                        listOf("You","Look","Media","Services","System").forEachIndexed{i,name->
                            Text(name,Modifier.padding(top=28.dp),color=if(i==sample)tint else Color.White,fontSize=18.sp)
                        }
                    }
                    Column(Modifier.padding(28.dp)){
                        Text("Design Studio",fontSize=28.sp,fontWeight=FontWeight.Bold,color=d.paint(StudioInk,Color.White))
                        Text("Appearance     Profiles     Navigation     Home",Modifier.padding(vertical=24.dp),color=d.tint(WindowTabs,tint))
                        listOf("Theme & color","Settings window","Dialogs & popups","Quick menus").forEachIndexed{i,name->
                            Text(name,Modifier.padding(vertical=5.dp).fillMaxWidth().background(if(sample%4==i)tint.copy(alpha=.28f) else d.rowFill(tint),RoundedCornerShape(12.dp)).padding(18.dp),color=d.paint(StudioInk,Color.White),fontSize=19.sp)
                        }
                        Box(Modifier.width(42.dp).height(24.dp).background(d.tint(WindowSwitch,tint),RoundedCornerShape(50)).padding(3.dp)) {
                            Box(Modifier.align(Alignment.CenterEnd).size(18.dp).background(Color.White,RoundedCornerShape(50)))
                        }
                    }
                }
            }
        }
        26,27,31->{
            Box(Modifier.fillMaxSize().background(d.profileFill))
            Column(Modifier.align(Alignment.Center),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(36.dp)){
                if(d[ProfileHeading]!=3) Text(d.caption(ProfileHeading),fontSize=30.sp,color=d.paint(ProfileInk,Color.White),fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(d.faceGap)) {
                    listOf("Alex","River","Sky","Sam").forEachIndexed{i,name->
                        val active=i==sample%4
                        val anim=remember(index,d[FaceMotion],d[SceneSpeed],d[ReduceMotion]){Animatable(0f)}
                        LaunchedEffect(anim){anim.animateTo(1f,tween(if(d[FaceMotion]==3)0 else d.duration(240)))}
                        Column(Modifier.width(150.dp).graphicsLayer {
                            if(active) {
                                val p=anim.value
                                if(d[FaceMotion]==1) alpha=p
                                if(d[FaceMotion]==2) translationX=(1-p)*size.width
                                scaleX=d.faceScale*(if(d[FaceMotion]==0) .75f+.25f*p else 1f)
                                scaleY=scaleX
                            }
                        },horizontalAlignment=Alignment.CenterHorizontally){
                            Box(Modifier.size(d.faceSize).background(listOf(Color(0xFF315599),Color(0xFF814165),Color(0xFF246758),Color(0xFF624A8B))[i],d.faceShape)
                                .border(5.dp,if(active)d.tint(FaceAccent,primary) else Color.Transparent,d.faceShape)){
                                Text(name.take(1),Modifier.align(Alignment.Center),fontSize=40.sp,color=d.paint(ProfileInk,Color.White))
                                if(i==1) Text("PIN",Modifier.align(Alignment.BottomEnd).background(Color.DarkGray,d.lockShape).padding(7.dp),color=d.paint(ProfileInk,Color.White),fontSize=12.sp)
                            }
                            Text(name,Modifier.padding(top=12.dp),fontSize=d.faceText,color=d.paint(ProfileInk,Color.White))
                        }
                    }
                }
                Text("Manage profiles",Modifier.background(d.manageFill,RoundedCornerShape(24.dp)).border(1.dp,Color.Gray,RoundedCornerShape(24.dp)).padding(14.dp),color=d.paint(ProfileInk,Color.White))
            }
        }
        28->{
            Box(Modifier.fillMaxSize().background(d.loadingFill))
            Column(Modifier.align(Alignment.Center),horizontalAlignment=Alignment.CenterHorizontally) {
                Text("Afterlight",color=d.paint(SourceText,Color.White),fontSize=36.sp,fontWeight=FontWeight.Bold)
                if(sample==3 || sample==4) Text(if(sample==3)"No sources found" else "Provider unavailable",d.emptyFrame(),color=d.paint(SourceText,Color.White))
                else SourceStatus(d,d.caption(LoadLabel),2+sample,6,42+sample*12,true)
            }
        }
        else->{
            Box(Modifier.fillMaxSize().background(d.sourceDim))
            Column(Modifier.align(if(d[SourceSide]==0)Alignment.CenterStart else Alignment.CenterEnd).fillMaxWidth(1f-d.panelWidth),horizontalAlignment=Alignment.CenterHorizontally){
                if(d[SourceLogo]!=2) Text(if(d[SourceLogo]==0)"A F T E R L I G H T" else "Afterlight",color=d.paint(SourceText,Color.White),fontSize=29.sp,fontWeight=FontWeight.Bold)
                if(d[SourceEpisode]==0) Text("S1 E2   ·   The crossing",color=d.paint(SourceText,Color.White),fontSize=19.sp)
            }
            Column(Modifier.align(if(d[SourceSide]==0)Alignment.CenterEnd else Alignment.CenterStart).then(d.sourcePanel()).padding(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Text("Resume from 01:04",color=d.paint(SourceText,Color.White),fontSize=15.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    listOf("↻","All","Orion","Atlas","Nova").forEachIndexed { i,name ->
                        val chip=RoundedCornerShape(18.dp)
                        Text(name,Modifier.background(if(i==1)focus else d.paint(SourceBadge,Color.Black),chip)
                            .border(1.dp,Color(0x66FFFFFF),chip).padding(horizontal=14.dp,vertical=8.dp),
                            color=d.paint(SourceText,Color.White),fontSize=15.sp)
                    }
                }
                if(d[SourceCount]==1) Text("3 of 3 streams",color=d.paint(SourceMeta,Color.LightGray))
                if(d[SourceActive]==1) Text("Checking Orion and Atlas",color=d.paint(SourceMeta,Color.LightGray))
                Row(verticalAlignment=Alignment.CenterVertically){
                    val best=d.tint(BestAccent,focus)
                    if(d[BestMode]!=3) Column(Modifier.weight(1f).then(d.bestFrame(best)).padding(12.dp)){
                        val ink=if(d[BestMode]==1 && best.luminance()>.36f) Color.Black else Color.White
                        Text("▶   "+d.caption(BestName),color=ink,fontWeight=FontWeight.Bold)
                        if(d[BestSummary]==0) Text("1080p   ·   HEVC   ·   2.4 GB",color=ink,fontSize=14.sp)
                    }
                    Text(if(d[BestTools]==0)"     ⇅       ☷" else "    Sort    Filters",color=d.paint(SourceText,Color.White),fontSize=17.sp)
                }
                repeat(3){ i->
                    val shape=RoundedCornerShape(listOf(12,0,24)[d[StreamShape]].dp)
                    Row(Modifier.fillMaxWidth().background(d.cardFill,shape).border(3.dp,if(i==sample%3) focus else Color.Transparent,shape)
                        .padding(horizontal=14.dp,vertical=listOf(13,7,18)[d[StreamDensity]].dp),verticalAlignment=Alignment.CenterVertically){
                        if(d[SourcePlay]==1) Text("▶   ",color=d.paint(SourceText,Color.White))
                        Column(Modifier.weight(1f)){
                            Text(listOf("Full HD","Ultra HD","HD")[i],color=d.paint(SourceText,Color.White),fontSize=18.sp,fontWeight=FontWeight.Bold)
                            if(d[SourceQuality]==0) Text("HEVC   ·   DD 5.1   ·   EN",color=d.paint(SourceMeta,Color.White),fontSize=14.sp)
                            if(d[SourceFile]==0) Text("Afterlight.S01E02.mkv",color=d.paint(SourceMeta,Color.LightGray),fontSize=14.sp)
                        }
                        if(d[SourceProvider]==0) Text(listOf("Orion","Atlas","Nova")[i],color=d.paint(SourceText,Color.White))
                    }
                }
            }
        }
    }
}

internal fun ShieldStyle.rowFill(accent:Color)=when(this[WindowRows]){
    1->Color.Black
    2->accent.copy(alpha=.14f)
    3->Color.White.copy(alpha=.16f)
    else->Color.White.copy(alpha=.055f)
}
internal fun ShieldStyle.dialogSurface(theme:Color)=tone(DialogTone,theme).copy(alpha=opacity(DialogTone,listOf(1f,.9f,.75f)[this[DialogAlpha]]))
