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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.nuvio.app.core.ui.PosterZoomOverlayAction

@Composable
internal fun ShieldQuickMenu(title:String,subtitle:String?,art:String?,actions:List<PosterZoomOverlayAction>,dismiss:()->Unit) {
    var closing by remember { mutableStateOf(false) }
    Dialog(onDismissRequest={ if(!closing) dismiss() },properties=DialogProperties(usePlatformDefaultWidth=false)) {
        QuickMenuFace(LocalShieldStyle.current,title,subtitle,art,actions,0) { action ->
            if(!closing) {
                closing=true
                // The home callbacks still need the original selection during dispatch.
                action.onSelected()
                dismiss()
            }
        }
    }
}

@Composable
internal fun QuickMenuExample(style:ShieldStyle,art:String?,sample:Int) {
    val items=remember { listOf(
        PosterZoomOverlayAction(Icons.Default.Info,"Go to details") {},
        PosterZoomOverlayAction(Icons.Default.PlayArrow,"Play manually") {},
        PosterZoomOverlayAction(Icons.Default.Replay,"Start from beginning") {},
        PosterZoomOverlayAction(Icons.Default.CheckCircle,"Mark as watched") {},
        PosterZoomOverlayAction(Icons.Default.DeleteOutline,"Remove",isDestructive=true) {}
    ) }
    QuickMenuFace(style,"Afterlight","S1 E2  ·  The crossing",art,items,sample.mod(items.size),null)
}

@Composable
private fun QuickMenuFace(style:ShieldStyle,title:String,subtitle:String?,art:String?,
    actions:List<PosterZoomOverlayAction>,sample:Int,select:((PosterZoomOverlayAction)->Unit)?) {
    val accent=style.accent(MaterialTheme.colorScheme.primary)
    val align=when(style[RailOption.MenuPosition]) { 1->Alignment.CenterStart;2->Alignment.CenterEnd;else->Alignment.Center }
    val dark=when(style[RailOption.MenuTone]) {
        1->Color.Black
        2->Color(0xDB181925)
        3->MaterialTheme.colorScheme.surface
        else->Color(0xFF101118)
    }
    val ink=style.paint(RailOption.MenuInk,if(style[RailOption.MenuTone]==3) MaterialTheme.colorScheme.onSurface else Color.White)
    val border=when(style[RailOption.PopupBorder]) { 1->ink.copy(alpha=.28f);2->accent;3->Color.Transparent;else->accent.copy(alpha=.6f) }
    val radius=listOf(20,0,14,30)[style[RailOption.Popup]]
    val panel=RoundedCornerShape(radius.dp)
    val shape=RoundedCornerShape((radius/2).dp)
    val step=listOf(49,41,57)[style[RailOption.MenuDensity]]
    val focus=style[RailOption.MenuFocus]
    val live=select!=null
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=listOf(.40f,.16f,.72f)[style[RailOption.MenuShade]]))
        .padding(horizontal=34.dp,vertical=18.dp),contentAlignment=align) {
        Column(Modifier.width(listOf(462,364,590)[style[RailOption.PopupWidth]].dp)
            .clip(panel).background(style.paint(RailOption.MenuFill,dark)).border(if(style[RailOption.PopupBorder]==2) 2.dp else 1.dp,border,panel)
            .then(if(live) Modifier.shieldMenuKeys().tvPanel().tvScrollContainer().verticalScroll(rememberScrollState()) else Modifier)
            .padding(16.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth().padding(6.dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                if(style[RailOption.MenuArt]==0 && (!art.isNullOrBlank() || !live)) {
                    Box(Modifier.size(58.dp,76.dp).clip(shape).background(ink.copy(alpha=.08f)),contentAlignment=Alignment.Center) {
                        if(art.isNullOrBlank()) Icon(Icons.Default.PlayArrow,null,tint=ink)
                        else AsyncImage(model=art,contentDescription=null,modifier=Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(title,color=ink,fontWeight=FontWeight.Bold,fontSize=listOf(22,18,26)[style[RailOption.MenuTitle]].sp,
                        lineHeight=28.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
                    if(style[RailOption.MenuCaption]==0 && !subtitle.isNullOrBlank()) {
                        Text(subtitle,color=ink.copy(alpha=.77f),fontSize=15.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha=.14f)))
            actions.forEachIndexed { index,action ->
                var focused by remember { mutableStateOf(false) }
                val active=if(live) focused else index==sample
                val fill=when {
                    !active -> ink.copy(alpha=.042f)
                    focus==1 -> accent
                    else -> accent.copy(alpha=.19f)
                }
                val foreground=if(active && focus==1) {
                    if((accent.red*.299f+accent.green*.587f+accent.blue*.114f)>.62f) Color.Black else Color.White
                } else if(action.isDestructive) Color(0xFFFF8B9F) else ink
                Column(Modifier.fillMaxWidth().clip(shape).background(fill)
                    .then(if(active && focus==0) Modifier.border(2.dp,accent,shape) else Modifier)
                    .then(if(select!=null) Modifier.onFocusChanged { focused=it.isFocused }.clickable { select(action) } else Modifier)) {
                    Row(Modifier.fillMaxWidth().heightIn(min=step.dp).padding(horizontal=15.dp,vertical=5.dp),
                        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(13.dp)) {
                        if(style[RailOption.MenuIcons]==0) Icon(action.icon,null,Modifier.size(21.dp),tint=foreground)
                        Text(action.label,color=foreground,fontSize=16.sp,lineHeight=20.sp,fontWeight=FontWeight.Medium,
                            maxLines=2,overflow=TextOverflow.Ellipsis)
                    }
                    if(focus==2) Spacer(Modifier.fillMaxWidth().height(2.dp).background(if(active) accent else Color.Transparent))
                }
            }
        }
    }
}
