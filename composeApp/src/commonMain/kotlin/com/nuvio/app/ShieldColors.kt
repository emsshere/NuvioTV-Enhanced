package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.focus.*
import com.nuvio.app.core.ui.HsvColor
import com.nuvio.app.core.ui.nuvio

internal fun Int.hexCode()=toUInt().toString(16).padStart(8,'0').uppercase()
internal fun String.argbOrNull():Int? {
    val digits=removePrefix("#")
    if(digits.length!=6 && digits.length!=8 || digits.any { it.digitToIntOrNull(16)==null }) return null
    return (if(digits.length==6) "FF$digits" else digits).toUIntOrNull(16)?.toInt()
}

@Composable
internal fun StudioColorDialog(option:RailOption,design:ShieldStyle,close:()->Unit,
    accept:(ShieldStyle)->Unit,preview:@Composable (ShieldStyle)->Unit) {
    val base=design.colors[option.ordinal] ?: design.defaultInk(option).toArgb()
    var value by remember(option){mutableStateOf(base)}
    var hex by remember(option){mutableStateOf(value.hexCode())}
    var hsv by remember(option){mutableStateOf(HsvColor.fromRgb(value))}
    var stars by remember(option){mutableStateOf(design.favorites)}
    val files=LocalStudioFiles.current
    var clip by remember { mutableStateOf(files?.read("paintClipboard")?.toIntOrNull()) }
    val start=remember{FocusRequester()}
    val use=remember{FocusRequester()}
    fun setSwatch(v:Int,updateHsv:Boolean=true) {
        value=v
        hex=v.hexCode()
        if(updateHsv) hsv=HsvColor.fromRgb(v)
    }
    fun shift(channel:Int,delta:Int){
        val n=((value ushr channel and 255)+delta).coerceIn(0,255)
        setSwatch((value and (255 shl channel).inv()) or (n shl channel))
    }
    val trial=design.copy(colors=design.colors+(option.ordinal to value),favorites=stars)
    Dialog(onDismissRequest=close,properties=DialogProperties(usePlatformDefaultWidth=false)){
        LaunchedEffect(Unit){ withFrameNanos{}; runCatching { start.requestFocus() } }
        MaterialTheme(colorScheme=androidx.compose.material3.darkColorScheme(primary=Color(0xFFFF66AB))) {
            Row(Modifier.fillMaxSize().background(Color(0xF2090910)).padding(24.dp),horizontalArrangement=Arrangement.spacedBy(24.dp)){
                Column(Modifier.weight(.46f).fillMaxHeight().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
                    Text(option.title,color=Color.White,fontSize=22.sp)
                    Box(Modifier.fillMaxWidth().height(16.dp).background(Brush.horizontalGradient((0..6).map{ Color.hsv(it*60f,1f,1f) })))
                    Line("Hue",hsv.hue.toInt().toString(),modifier=Modifier.fillMaxWidth().focusRequester(start),change={
                        hsv=hsv.copy(hue=(hsv.hue+it+360f)%360f)
                        setSwatch((value and -16777216) or hsv.toRgb(),false)
                    }){runCatching { use.requestFocus() }}
                    Line("Saturation",(hsv.saturation*100).toInt().toString()+"%",modifier=Modifier.fillMaxWidth(),change={
                        hsv=hsv.copy(saturation=(hsv.saturation+it*.01f).coerceIn(0f,1f))
                        setSwatch((value and -16777216) or hsv.toRgb(),false)
                    }){runCatching { use.requestFocus() }}
                    Line("Brightness",(hsv.brightness*100).toInt().toString()+"%",modifier=Modifier.fillMaxWidth(),change={
                        hsv=hsv.copy(brightness=(hsv.brightness+it*.01f).coerceIn(0f,1f))
                        setSwatch((value and -16777216) or hsv.toRgb(),false)
                    }){runCatching { use.requestFocus() }}
                    listOf("Opacity","Red","Green","Blue").forEachIndexed{i,name->
                        val bits=24-i*8
                        val n=value ushr bits and 255
                        Line(name,if(i==0) ((n*100+127)/255).toString()+"%" else n.toString(),
                            modifier=Modifier.fillMaxWidth(),change={shift(bits,it)}){runCatching { use.requestFocus() }}
                    }
                    OutlinedTextField(value=hex,onValueChange={raw->
                        val v=raw.removePrefix("#").uppercase()
                        if(v.length<=8 && v.all{it.digitToIntOrNull(16)!=null}){
                            hex=v
                            v.argbOrNull()?.let { value=it; hsv=HsvColor.fromRgb(it) }
                        }
                    },label={ Text("HEX · RRGGBB or AARRGGBB") },singleLine=true,modifier=Modifier.fillMaxWidth().tvControl())
                    Line("Copy color"){ clip=value; files?.write("paintClipboard",value.toString()) }
                    clip?.let { v->Line("Paste",v.hexCode()){ setSwatch(v) } }
                    Line(if(value in stars)"Remove favorite" else "Favorite color"){
                        stars=if(value in stars) stars-value else (listOf(value)+stars).take(16)
                    }
                    for((label,items) in listOf("Favorites" to stars,"Recent" to design.recentColors)) {
                        if(items.isNotEmpty()) Text(label,color=Color.White)
                        items.forEach{v->Line("#"+v.hexCode(),swatch=Color(v),modifier=Modifier.fillMaxWidth()){setSwatch(v)}}
                    }
                }
                Column(Modifier.weight(.54f),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f),contentAlignment=Alignment.Center){preview(trial)}
                    Row(Modifier.fillMaxWidth().height(42.dp)){
                        listOf(Color.Black,Color.White).forEach { bg->
                            Box(Modifier.weight(1f).fillMaxHeight().background(bg).background(Color(value)))
                        }
                    }
                    Text("#"+value.hexCode()+"   ·   ← / → adjust    OK review",color=Color.White)
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        Line("Use color",modifier=Modifier.weight(1f).focusRequester(use)){if(hex.argbOrNull()!=null)accept(trial.copy(recentColors=(listOf(value)+design.recentColors).distinct().take(12)))}
                        Line("Reset",modifier=Modifier.weight(1f)){accept(design.copy(colors=design.colors-option.ordinal))}
                        Line("Cancel",modifier=Modifier.weight(1f)){close()}
                    }
                    if(hex.argbOrNull()==null) Text("Enter six or eight hex digits",color=Color.White)
                }
            }
        }
    }
}

@Composable
internal fun ShieldStyle.defaultInk(o:RailOption):Color {
    val c=MaterialTheme.nuvio.colors
    return when(o) {
        RailOption.HomeTitleInk,RailOption.HomeDetailsInk,RailOption.ThumbInk -> Color.White
        RailOption.HomeHeadingInk -> c.textPrimary
        RailOption.HomePlotInk -> Color(0xFFE2E3EA)
        RailOption.HomeGround,RailOption.NavBackground,RailOption.NavOpenFill -> c.background
        RailOption.HomeShadeInk,RailOption.ThumbFill -> Color.Black
        RailOption.PaintBackground -> c.background
        RailOption.PaintBackgroundAmoled -> c.backgroundAmoled
        RailOption.PaintSurface -> c.surface
        RailOption.PaintSurfaceElevated -> c.surfaceElevated
        RailOption.PaintSurfaceCard -> c.surfaceCard
        RailOption.PaintSurfaceSheet -> c.surfaceSheet
        RailOption.PaintSurfaceDialog -> c.surfaceDialog
        RailOption.PaintSurfacePopover -> c.surfacePopover
        RailOption.PaintNativeChrome -> c.nativeChrome
        RailOption.PaintTextPrimary -> c.textPrimary
        RailOption.PaintTextSecondary -> c.textSecondary
        RailOption.PaintTextMuted -> c.textMuted
        RailOption.PaintTextDisabled -> c.textDisabled
        RailOption.PaintTextInverse -> c.textInverse
        RailOption.PaintAccent -> c.accent
        RailOption.PaintAccentStrong -> c.accentStrong
        RailOption.PaintOnAccent -> c.onAccent
        RailOption.PaintFocusRing -> c.focusRing
        RailOption.PaintFocusBackground -> c.focusBackground
        RailOption.PaintBorderSubtle -> c.borderSubtle
        RailOption.PaintBorderDefault -> c.borderDefault
        RailOption.PaintBorderStrong -> c.borderStrong
        RailOption.PaintBorderFocus -> c.borderFocus
        RailOption.PaintBorderSelected -> c.borderSelected
        RailOption.PaintSuccess -> c.success
        RailOption.PaintWarning -> c.warning
        RailOption.PaintDanger -> c.danger
        RailOption.PaintInfo -> c.info
        RailOption.PaintNeutral -> c.neutral
        RailOption.PaintOverlayScrim -> c.overlayScrim
        RailOption.PaintOverlayHover -> c.overlayHover
        RailOption.PaintOverlayPressed -> c.overlayPressed
        RailOption.PaintOverlaySelected -> c.overlaySelected
        RailOption.PaintOverlayDisabled -> c.overlayDisabled
        RailOption.PaintShimmer -> c.shimmer
        RailOption.PaintSkeleton -> c.skeleton
        RailOption.PaintPlayerControlsBackground -> c.playerControlsBackground
        RailOption.PaintPlayerControlsForeground -> c.playerControlsForeground
        RailOption.PaintPlayerTimelineTrack -> c.playerTimelineTrack
        RailOption.PaintPlayerTimelineFill -> c.playerTimelineFill
        RailOption.PaintPlayerSubtitlePreview -> c.playerSubtitlePreview
        RailOption.PaintPlayerBuffering -> c.playerBuffering
        RailOption.PaintParentalGuide -> c.parentalGuide
        RailOption.WindowTone,RailOption.ProfileTone,RailOption.DialogTone,RailOption.LoadTone,RailOption.SourceTone -> tone(o,c.surface)
        else -> tint(o,MaterialTheme.colorScheme.primary)
    }
}

@Composable
internal fun PaletteExample(style:ShieldStyle,field:RailOption?) {
    val option=field ?: RailOption.PaintAccent
    val swatch=style.paint(option,style.defaultInk(option))
    val surface=style.paint(RailOption.PaintSurface,MaterialTheme.colorScheme.surface)
    val ink=style.paint(RailOption.PaintTextPrimary,Color.White)
    val accent=style.paint(RailOption.PaintAccent,MaterialTheme.colorScheme.primary)
    Column(Modifier.fillMaxSize().background(style.paint(RailOption.PaintBackground,Color.Black)).padding(50.dp),
        verticalArrangement=Arrangement.spacedBy(24.dp)){
        Text(option.title,color=ink,fontSize=32.sp)
        Row(Modifier.fillMaxWidth().background(surface,RoundedCornerShape(24.dp)).padding(30.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(30.dp)){
            Box(Modifier.size(200.dp).background(Brush.horizontalGradient(listOf(Color.White,Color.Black)),RoundedCornerShape(20.dp))
                .background(swatch,RoundedCornerShape(20.dp)))
            Column(verticalArrangement=Arrangement.spacedBy(20.dp)){
                Text("#"+swatch.toArgb().hexCode(),color=ink,fontSize=34.sp)
                Text("Afterlight     ·     S1 E2",color=style.paint(RailOption.PaintTextMuted,Color.LightGray),fontSize=22.sp)
                Text("▶   Resume",Modifier.background(accent,RoundedCornerShape(12.dp)).padding(16.dp),
                    color=style.paint(RailOption.PaintOnAccent,Color.White),fontSize=24.sp)
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            listOf(surface,ink,accent,swatch).forEach { Box(Modifier.weight(1f).height(42.dp).background(it,RoundedCornerShape(9.dp))) }
        }
    }
}

internal val LocalSamplePoster=staticCompositionLocalOf { -1 }

@Composable
internal fun CardExample(style:ShieldStyle,panel:Int,art:String?,sample:Int) {
    val poster by com.nuvio.app.core.ui.PosterCardStyleRepository.uiState.collectAsState()
    val content=LocalShieldTargets.current?.preview
    val names=listOf(content?.title?.take(26) ?: "Afterlight","Orbit","Echo")
    val active=sample.mod(3)
    Column(Modifier.fillMaxSize().background(Color(0xAA060610)).padding(42.dp),
        verticalArrangement=Arrangement.Center) {
        Text(if(panel==14)"Continue Watching" else "Featured",color=Color.White,fontSize=28.sp)
        Spacer(Modifier.height(24.dp))
        if(panel==13) {
            val landscape=poster.catalogLandscapeModeEnabled
            Row(horizontalArrangement=Arrangement.spacedBy(20.dp)){
                names.forEachIndexed { i,name ->
                    CompositionLocalProvider(LocalShieldNavigation provides true,LocalShieldCoverFocus provides (active==i),
                        LocalSamplePoster provides i, LocalShieldRatingItem provides null) {
                        com.nuvio.app.core.ui.NuvioPosterCard(title=name,imageUrl=art.takeIf{i==0},
                            shape=if(landscape) com.nuvio.app.core.ui.NuvioPosterShape.Landscape else com.nuvio.app.core.ui.NuvioPosterShape.Poster,
                            detailLine=(2026-i).toString(),showTitleBelow=style[RailOption.PosterText]==0,
                            bottomLeftText=name.takeIf{landscape && poster.alwaysShowLandscapeClearlogo},
                            isWatched=i==1,isInLibrary=i==0 && poster.showLibraryBadge)
                    }
                }
            }
        } else {
            val prefs by com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesRepository.uiState.collectAsState()
            val cards by com.nuvio.app.features.watchprogress.ContinueWatchingCardDisplayRepository.uiState.collectAsState()
            val ink=style.paint(RailOption.ProgressText,Color.White)
            if(!prefs.isVisible) Text("Row hidden",color=ink,fontSize=22.sp)
            else Row(horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                names.forEachIndexed { i,name ->
                    val shape=RoundedCornerShape(poster.cornerRadiusDp.dp)
                    Box((if(prefs.style.name=="Poster") Modifier.width(150.dp).aspectRatio(2f/3)
                        else Modifier.weight(1f).aspectRatio(if(prefs.style.name=="Wide") 2.15f else 16f/9)).background(Color(0xFF202131),shape)
                        .border(3.dp,if(i==active)style.accent(MaterialTheme.colorScheme.primary) else Color.Transparent,shape)
                        .padding(4.dp)) {
                        if(prefs.useEpisodeThumbnails && !(prefs.blurNextUp && i==1)) ShieldBackdrop(art)
                        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent,Color.Black))))
                        if(cards.showStatusBadge) Text(if(i==1)"Up next" else "24m left",Modifier.align(Alignment.TopEnd).padding(10.dp)
                            .background(Color(0xCC000000),RoundedCornerShape(5.dp)).padding(6.dp),color=ink,fontSize=14.sp)
                        Column(Modifier.align(Alignment.BottomStart).padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                            if(cards.showTitle) Text(name,color=ink,fontSize=18.sp,maxLines=1)
                            if(i!=1) com.nuvio.app.core.ui.NuvioProgressBar(if(i==0).64f else .24f,
                                trackColor=Color(0x66FFFFFF),fillColor=MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
