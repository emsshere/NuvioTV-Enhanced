package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage

internal class RpcDesk(private val owner:String,private val driver:DiscordDriver?) {
    private var saved by mutableStateOf(RpcCards.decode(driver?.readCards(owner).orEmpty()))
    var draft by mutableStateOf(saved)
        private set
    var moveIntoEditor=false
    var sample by mutableStateOf(1)
    var message by mutableStateOf("")
    val dirty get()=draft!=saved
    val undo=mutableStateListOf<RpcDesign>()
    fun edit(i:Int,value:RpcSpec){
        if(draft.cards[i]==value) return
        if(undo.size>=30) undo.removeAt(0)
        undo.add(draft)
        draft=RpcDesign(draft.cards.toMutableList().apply { set(i,value) })
        message=""
    }
    fun revert(){ draft=saved; message=""; undo.clear() }
    fun stepBack(){ if(undo.isNotEmpty()){draft=undo.removeAt(undo.lastIndex);message=""} }
    fun save():Boolean {
        draft.cards.forEachIndexed { index,c ->
            val warning=RpcCards.problem(c)
            if(warning!=null){message=RpcCards.modes[index]+" · "+warning;return false}
        }
        if(!DiscordTv.valid(owner) || driver!=DiscordTv.driver || driver?.saveCards(owner,RpcCards.encode(draft))!=true){
            message="Select a synced profile on this TV to save."
            return false
        }
        saved=draft
        undo.clear()
        message="Discord cards saved to this profile"
        return true
    }
}

private data class EditField(val label:String,val initial:String,val limit:Int,val template:Boolean,
    val url:Boolean,val apply:(String)->Unit)
private val muted=Color(0xFFB5B8C6)
private val white=Color(0xFFF2F3F5)
private const val demoPoster="https://image.tmdb.org/t/p/w500/demo.jpg"

@Composable
private fun RpcTextDialog(field:EditField,close:()->Unit){
    var input by remember(field){mutableStateOf(field.initial)}
    val target=remember { FocusRequester() }
    Dialog(onDismissRequest=close){
        Column(Modifier.width(470.dp).background(Color(0xFF101118),RoundedCornerShape(20.dp)).padding(18.dp)
            .tvScrollContainer().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){
            Text(field.label,color=white,fontSize=20.sp,fontWeight=FontWeight.Bold)
            ShieldField(input,"Value",{input=it.take(field.limit)},Modifier.focusRequester(target),
                if(field.url) KeyboardType.Uri else KeyboardType.Text)
            if(field.template){
                Text("Select a field to add it. Default restores the original formatting.",fontSize=13.sp,color=muted)
                listOf("default","title","episode","season","subtitle","year","genres","position","duration",
                    "remaining","app","status").chunked(3).forEach { group ->
                    Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){
                        group.forEach { tag ->
                            Line("{$tag}",modifier=Modifier.weight(1f)){
                                val next=if(tag=="default" || input.isBlank() || input=="{default}") "{$tag}" else input+" · {"+tag+"}"
                                if(next.length<=field.limit) input=next
                            }
                        }
                    }
                }
            }
            if(field.url) Text("Use a public HTTPS link without sign-in, a query string or a private token. Images load in Studio and can be seen by Discord viewers.",color=muted,fontSize=14.sp)
            val ok=when {
                field.url -> RpcCards.publicUrl(input.trim())
                input.isBlank() -> field.label=="Second line" || field.label.contains("tooltip")
                else -> RpcCards.clean(input).isNotBlank()
            }
            if(!ok) Text(if(field.url) "Enter a valid public URL." else "Enter text without a link.",fontSize=13.sp,color=Color(0xFFFFBFA8))
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                Line("Clear",modifier=Modifier.weight(1f)){input=""}
                Line("Cancel",modifier=Modifier.weight(1f),run=close)
                if(ok) Line("Done",modifier=Modifier.weight(1f)){field.apply(input.trim());close()}
            }
        }
        LaunchedEffect(Unit){withFrameNanos{};runCatching{target.requestFocus()}}
    }
}

@Composable
private fun Artwork(url:String,modifier:Modifier) {
    Box(modifier.background(Brush.linearGradient(listOf(Color(0xFF22273A),Color(0xFF935779),Color(0xFFF2B089)))),contentAlignment=Alignment.Center){
        if(url==demoPoster) {
            Canvas(Modifier.fillMaxSize()){
                drawCircle(Color(0xFFFFE6B9),size.width*.21f,androidx.compose.ui.geometry.Offset(size.width*.61f,size.height*.38f))
                drawCircle(Color(0xFF222131),size.width*.81f,androidx.compose.ui.geometry.Offset(size.width*.18f,size.height*1.41f))
                drawCircle(Color(0xFF343147),size.width*.68f,androidx.compose.ui.geometry.Offset(size.width*.99f,size.height*1.22f))
            }
        } else AsyncImage(model=url,contentDescription=null,modifier=Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
    }
}

@Composable
private fun DiscordExample(c:RpcSpec,slot:Int,wide:Boolean=false){
    val view=remember(c,slot){
        RpcCards.render(c,slot,if(slot==1 || slot==3) "Afterlight" else "Northern Lights",
            "S1 E2 - The Crossing","2026",if(slot==0) "" else "Drama · Mystery · Adventure",
            if(slot==0) "" else demoPoster,RpcCards.project,if(slot==0) 0L else 428000L,if(slot==0) 0L else 3120000L)
    }
    val shape=RoundedCornerShape(15.dp)
    val size=if(wide) 84.dp else 62.dp
    Column(Modifier.fillMaxWidth().background(Color(0xFF1E1E20),shape).border(1.dp,Color(0xFF2C2C30),shape)
        .padding(if(wide) 22.dp else 15.dp),verticalArrangement=Arrangement.spacedBy(if(wide) 16.dp else 10.dp)){
        Text((if(view.kind=="Listening") "Listening to" else view.kind)+" "+view.name,color=white,
            fontSize=if(wide) 20.sp else 15.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(15.dp)){
            if(view.art.isNotEmpty()) Box(Modifier.size(size)){
                Artwork(view.art,Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp)))
                if(view.badge.isNotEmpty()) Artwork(view.badge,Modifier.align(Alignment.BottomEnd)
                    .offset(4.dp,4.dp).size(size*.43f).clip(CircleShape).border(3.dp,Color(0xFF1E1E20),CircleShape))
            }
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                Text(view.details,color=white,fontWeight=FontWeight.Bold,fontSize=if(wide) 21.sp else 16.sp,
                    lineHeight=if(wide) 24.sp else 19.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
                if(view.state.isNotEmpty()) Text(view.state,fontSize=if(wide) 18.sp else 14.sp,lineHeight=18.sp,
                    color=Color(0xFFDBDEE1),maxLines=2,overflow=TextOverflow.Ellipsis)
                if(view.timer=="Elapsed" || view.timer=="Progress") RpcClock(slot,view.timer)
            }
        }
        listOf(view.label to view.url,view.label2 to view.url2).forEach { (text,url)->
            if(url.isNotEmpty() && text.isNotBlank()) Box(Modifier.fillMaxWidth()
                .background(Color(0xFF2D2D30),RoundedCornerShape(7.dp)).height(if(wide) 48.dp else 36.dp),contentAlignment=Alignment.Center){
                Text(text,color=white,fontWeight=FontWeight.SemiBold,fontSize=if(wide) 18.sp else 15.sp,maxLines=1)
            }
        }
    }
}

@Composable
private fun RpcClock(slot:Int,timer:String){
    var seconds by remember(slot,timer){mutableStateOf(if(slot==0) 7 else 428)}
    LaunchedEffect(slot,timer) { while(true){ kotlinx.coroutines.delay(1000L);seconds=(seconds+1)%3120 } }
    val green=Color(0xFF57B982)
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
        Canvas(Modifier.size(14.dp)) {
            drawRoundRect(green,size=androidx.compose.ui.geometry.Size(size.width,size.height*.7f),
                cornerRadius=androidx.compose.ui.geometry.CornerRadius(2f))
            drawLine(green,androidx.compose.ui.geometry.Offset(size.width*.18f,size.height*.9f),
                androidx.compose.ui.geometry.Offset(size.width*.82f,size.height*.9f),1.5.dp.toPx())
        }
        Text(RpcCards.clock(seconds*1000L)+(if(timer=="Progress") " / 52:00" else ""),fontSize=14.sp,color=green,fontWeight=FontWeight.SemiBold)
    }
}

@Composable
internal fun RpcWorkspace(panel:Int,desk:RpcDesk,body:FocusRequester,list:LazyListState,change:(Int)->Unit){
    val overview=panel==41
    val slot=if(overview) desk.sample else panel-42
    val c=desk.draft.cards[slot]
    LaunchedEffect(panel) {
        if(panel!=41 && desk.moveIntoEditor) {
            desk.moveIntoEditor=false
            withFrameNanos { }
            runCatching { body.requestFocus() }
        }
    }
    val browse=slot==0
    var field by remember(panel){mutableStateOf<EditField?>(null)}
    var large by remember { mutableStateOf(false) }
    fun set(next:RpcSpec){desk.edit(slot,next)}
    @Composable fun choice(label:String,value:String,values:List<String>,write:(String)->Unit) {
        fun choose(step:Int){write(values[(values.indexOf(value)+step).mod(values.size)])}
        Line(label,value,modifier=Modifier.fillMaxWidth(),change=::choose){choose(1)}
    }
    @Composable fun entry(label:String,value:String,limit:Int=160,template:Boolean=false,url:Boolean=false,write:(String)->Unit){
        Line(label,if(url) (if(value.isEmpty()) "Set URL" else "Edit URL") else value.ifBlank{"Hidden"},modifier=Modifier.fillMaxWidth()){
            field=EditField(label,value,limit,template,url,write)
        }
    }
    field?.let { RpcTextDialog(it){field=null} }
    if(large) Dialog(onDismissRequest={large=false},properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false)){
        Box(Modifier.fillMaxSize().background(Color(0xFF111214)).tvPanel().clickable {large=false},contentAlignment=Alignment.Center){
            Box(Modifier.width(540.dp)){ DiscordExample(c,slot,true) }
        }
    }
    Row(Modifier.fillMaxWidth().fillMaxHeight(),horizontalArrangement=Arrangement.spacedBy(18.dp)){
        LazyColumn(Modifier.weight(.48f).fillMaxHeight().focusRequester(body).focusGroup().tvScrollContainer(),
            state=list,verticalArrangement=Arrangement.spacedBy(6.dp)){
            if(overview) {
                itemsIndexed(RpcCards.modes){ i,label->
                    Line(label,if(desk.draft.cards[i].enabled) "Edit" else "Hidden",desk.sample==i,
                        Modifier.fillMaxWidth(),onFocus={desk.sample=i}){desk.sample=i;desk.moveIntoEditor=true;change(42+i)}
                }
                item { Text("Select a card to edit it. Link your account under Services → Discord.",color=muted,fontSize=14.sp) }
                item {Column(verticalArrangement=Arrangement.spacedBy(6.dp)){ DiscordTv.StudioPrivacy() }}
            } else {
                item {Line("Show this activity",if(c.enabled)"On" else "Off",modifier=Modifier.fillMaxWidth()){set(c.copy(enabled=!c.enabled))}}
                item {choice("Activity",c.type,RpcCards.activityTypes){set(c.copy(type=it))}}
                item {entry("App name",c.name,64){set(c.copy(name=it))}}
                item {Line("MireuRPC preset",modifier=Modifier.fillMaxWidth()){
                    set(c.copy(type="Watching",name="Powered by MireuRPC",
                        details=when{browse->"Browsing Nuvio";slot>=3->"Paused · {title}";else->"{title}"},
                        state=when(slot){0->"Choosing what to watch";1,3->"{year} · {genres}";else->"{episode}"},
                        art=if(browse) "Nuvio" else "Poster",badge="Automatic",
                        badgeText="{status}",timer=if(slot>=3) "Frozen" else "Elapsed",
                        action=if(browse) "Project" else "FindIt",label=if(browse) "Nuvio TV" else "👀 FindIt",action2="Off"))
                }}
                item {entry("First line",c.details,template=true){set(c.copy(details=it))}}
                item {entry("Second line",c.state,template=true){set(c.copy(state=it))}}
                if(!browse) item {choice("Genres",c.genres.toString(),listOf("0","1","2","3")){set(c.copy(genres=it.toInt()))}}
                item {choice("Time",c.timer,when {browse->listOf("Off","Elapsed");slot>=3->listOf("Frozen","Off");else->listOf("Progress","Elapsed","Off")}){set(c.copy(timer=it))}}
                item {choice("Cover",c.art,if(browse) RpcCards.images-"Poster" else RpcCards.images){set(c.copy(art=it))}}
                if(c.art=="Custom") item {entry("Cover image",c.customArt,256,url=true){set(c.copy(customArt=it))}}
                if(c.art!="Off"){
                    item {entry("Cover tooltip",c.artText,template=true){set(c.copy(artText=it))}}
                    item {choice("Small icon",c.badge,if(browse) RpcCards.images-"Poster" else RpcCards.images){set(c.copy(badge=it))}}
                    if(c.badge=="Custom") item {entry("Icon image",c.customBadge,256,url=true){set(c.copy(customBadge=it))}}
                    if(c.badge!="Off") item {entry("Icon tooltip",c.badgeText,template=true){set(c.copy(badgeText=it))}}
                }
                item {choice("First button",c.action,if(browse) RpcCards.actions-"FindIt" else RpcCards.actions){set(c.copy(action=it))}}
                if(c.action!="Off") item {entry("First button label",c.label,32){set(c.copy(label=it))}}
                if(c.action=="Custom") item {entry("First button link",c.url,256,url=true){set(c.copy(url=it))}}
                item {choice("Second button",c.action2,if(browse) RpcCards.actions-"FindIt" else RpcCards.actions){set(c.copy(action2=it))}}
                if(c.action2!="Off") item {entry("Second button label",c.label2,32){set(c.copy(label2=it))}}
                if(c.action2=="Custom") item {entry("Second button link",c.url2,256,url=true){set(c.copy(url2=it))}}
                item {Line("Reset this card",modifier=Modifier.fillMaxWidth()){set(RpcCards.defaults(slot))}}
            }
        }
        Column(Modifier.weight(.52f).fillMaxHeight().tvScrollContainer().verticalScroll(rememberScrollState()),
            verticalArrangement=Arrangement.spacedBy(7.dp)){
            Text("Discord preview   /   "+RpcCards.modes[slot]+if(desk.dirty) "   •   Unsaved" else "",
                color=white,fontSize=16.sp,fontWeight=FontWeight.Bold)
            if(!large) DiscordExample(c,slot)
            Text(RpcCards.problem(c) ?: desk.message.ifBlank { if(!c.enabled) "This activity will be hidden." else DiscordTv.cardNotice(slot) },
                color=muted,fontSize=13.sp,lineHeight=16.sp)
            Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){
                Line("Save cards",active=desk.dirty,modifier=Modifier.weight(1.3f)){desk.save()}
                Line("Undo",modifier=Modifier.weight(1f)){desk.stepBack()}
                Line("Enlarge",modifier=Modifier.weight(1f)){large=true}
            }
            if(!overview && !browse && (c.art=="Poster" || c.badge=="Poster" || c.action=="FindIt" || c.action2=="FindIt"))
                Text("Artwork and FindIt can reveal the title even when text is hidden.",fontSize=12.sp,lineHeight=15.sp,color=muted)
            if(desk.dirty) Line("Discard card edits",modifier=Modifier.fillMaxWidth()){desk.revert()}
            Text("Discord controls the final layout and can show its registered app name. Preview buttons are inactive.",fontSize=12.sp,lineHeight=16.sp,color=muted)
        }
    }
}
