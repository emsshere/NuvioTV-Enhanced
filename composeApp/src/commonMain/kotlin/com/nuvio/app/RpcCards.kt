package com.nuvio.app

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class RpcSpec(
    val enabled:Boolean=true, val type:String="Watching", val name:String="Nuvio TV Enhanced",
    val details:String="{default}", val state:String="{default}", val genres:Int=3,
    val art:String="Poster", val customArt:String="", val artText:String="{details}",
    val badge:String="Nuvio", val customBadge:String="", val badgeText:String="Nuvio TV Enhanced",
    val timer:String="Progress", val action:String="FindIt", val label:String="👀 FindIt", val url:String="",
    val action2:String="Off", val label2:String="Project", val url2:String=""
)

@Serializable
data class RpcDesign(val cards:List<RpcSpec> = List(5){ RpcCards.defaults(it) })

data class RpcView(val kind:String, val name:String, val details:String, val state:String,
    val art:String,val artText:String,val badge:String,val badgeText:String,
    val label:String,val url:String,val label2:String,val url2:String,val timer:String)

object RpcCards {
    const val project="https://github.com/emsshere/NuvioTV-Enhanced"
    const val icon="https://raw.githubusercontent.com/emsshere/NuvioTV-Enhanced/ff7de83652ca38c69971384ee6f371f9672e5d08/iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png"
    private const val badges="https://raw.githubusercontent.com/emsshere/NuvioTV-Enhanced/573f76399ddd0feec6f63ef4081aef90b5bcf79b/artwork/rpc/"
    val modes=listOf("Browsing","Movie","Series","Paused movie","Paused series")
    val images=listOf("Poster","Nuvio","Automatic","Play","Pause","Film","Series","Browse","Heart","Custom","Off")
    val actions=listOf("FindIt","Project","Custom","Off")
    val activityTypes=listOf("Watching","Playing","Listening")
    private val json=Json { ignoreUnknownKeys=true; encodeDefaults=true }
    private val token=Regex("""\{([a-z]+)\}""")
    private val host=Regex("""https://(?:[a-zA-Z0-9][a-zA-Z0-9-]{0,62}\.)+[A-Za-z]{2,24}(?:/[A-Za-z0-9_~./%+!(),=-]*)?""")
    private val tmdb=Regex("""https://image\.tmdb\.org/t/p/[a-zA-Z0-9_-]+/[a-zA-Z0-9_.-]+""")
    fun publicUrl(value:String):Boolean {
        if(value.length>256 || !host.matches(value)) return false
        val domain=value.removePrefix("https://").substringBefore('/').lowercase()
        return listOf(".local",".internal",".localhost",".lan",".home",".onion",".invalid").none {domain.endsWith(it)}
    }
    fun defaults(i:Int):RpcSpec = when(i) {
        0 -> RpcSpec(art="Nuvio",badge="Off",timer="Off",action="Project",label="NuvioTV on GitHub",artText="Nuvio TV Enhanced")
        3,4 -> RpcSpec(timer="Frozen")
        else -> RpcSpec()
    }
    fun problem(c:RpcSpec):String? = when {
        c.name.isBlank() || c.details.isBlank() -> "Enter an app name and a first line."
        c.name.length>64 || listOf(c.details,c.state,c.artText,c.badgeText).any { it.length>160 } -> "Shorten the text."
        c.genres !in 0..3 || c.type !in activityTypes || c.timer !in listOf("Off","Elapsed","Progress","Frozen") -> "Reset this card."
        c.art !in images || c.badge !in images || c.action !in actions || c.action2 !in actions -> "Unknown card option."
        c.art=="Custom" && !publicUrl(c.customArt) -> "Enter a public HTTPS cover URL."
        c.art!="Off" && c.badge=="Custom" && !publicUrl(c.customBadge) -> "Enter a public HTTPS badge URL."
        c.action=="Custom" && !publicUrl(c.url) || c.action2=="Custom" && !publicUrl(c.url2) -> "Enter a public HTTPS button URL."
        c.action!="Off" && c.label.isBlank() || c.action2!="Off" && c.label2.isBlank() -> "Enter a button label."
        else -> null
    }
    fun encode(d:RpcDesign)=json.encodeToString(d)
    fun decode(raw:String):RpcDesign {
        if(raw.isBlank()) return RpcDesign()
        return runCatching {
            require(raw.length<=48000)
            json.decodeFromString<RpcDesign>(raw).also { require(it.cards.size==5 && it.cards.all { c->problem(c)==null }) }
        }.getOrElse { RpcDesign(List(5){defaults(it).copy(enabled=false)}) }
    }
    fun clean(value:String,limit:Int=126):String {
        val raw=value.filterNot { it.isISOControl() }.trim()
        if(raw.contains("://") || raw.contains("magnet:",true)) return ""
        var i=0
        var n=0
        while(i<raw.length){
            val ch=raw[i]
            val pair=ch.isHighSurrogate() && raw.getOrNull(i+1)?.isLowSurrogate()==true
            n+=when {pair->4; ch.code<128->1; ch.code<2048->2; else->3}
            if(n>limit) break
            i+=if(pair) 2 else 1
        }
        return raw.take(i).trim()
    }
    fun clock(millis:Long):String {
        val seconds=millis.coerceAtLeast(0L)/1000L
        fun two(v:Long)=v.toString().padStart(2,'0')
        return (if(seconds>=3600) (seconds/3600).toString()+":" else "")+two(seconds/60%60)+":"+two(seconds%60)
    }
    fun render(c:RpcSpec,index:Int,rawTitle:String,episode:String,year:String,genres:String,poster:String,
               find:String,pos:Long,duration:Long):RpcView {
        val browsing=index==0
        val movie=index==1 || index==3
        val paused=index>=3
        val name=clean(c.name,64).ifBlank { "Nuvio TV Enhanced" }
        val title=if(browsing) "Browsing Nuvio TV Enhanced" else clean(rawTitle)
        val tags=genres.split(" · ").take(c.genres.coerceIn(0,3)).joinToString(" · ")
        val yr=year.takeIf { it.length==4 && it.all { ch -> ch.isDigit() } }.orEmpty()
        val ep=if(movie || browsing) "" else clean(episode).ifBlank { "Series" }
        val time=if(browsing) "" else clock(pos)
        val length=if(duration in 1L..604800000L) clock(duration) else ""
        val frozen=if(length.isEmpty()) time else time+" / "+length
        fun join(a:String,b:String)=listOf(a,b).filter { it.isNotBlank() }.joinToString(" · ")
        var first=title
        if(movie && yr.isNotBlank() && !title.contains(yr)) first+=" ("+yr+")"
        var second=if(browsing) "Powered by MireuRPC" else join(ep,tags).ifBlank {if(movie) "Movie" else "Powered by MireuRPC"}
        if(paused) first="⏸ Paused · "+first
        else if(ep.isNotEmpty() && tags.isNotEmpty()){first=join(first,tags);second=ep}
        val vars=mutableMapOf("title" to title,"episode" to ep,"year" to yr,"genres" to tags,
            "position" to time,"duration" to length,"status" to modes[index],"app" to name,
            "remaining" to if(length.isEmpty()) "" else clock(duration-pos),
            "season" to ep.substringBefore(" - "),"subtitle" to ep.substringAfter(" - ",""))
        fun format(s:String,standard:String)=clean(token.replace(s) { m ->
            val k=m.groupValues[1]
            if(k=="default") standard else vars[k].orEmpty()
        }.trim(' ','·','-'))
        var details=format(c.details,first).ifBlank { name }
        if(paused && c.timer=="Frozen" && !c.details.contains("{position}")) details=clean(join(details,frozen))
        if(details.encodeToByteArray().size<2) details+=" ·"
        vars["details"]=details
        val state=format(c.state,second).takeIf { it!=details && it.encodeToByteArray().size>=2 }.orEmpty()
        fun image(kind:String,url:String)=when(kind){
            "Off" -> ""
            "Nuvio" -> icon
            "Poster" -> poster.takeIf { tmdb.matches(it) } ?: icon
            "Automatic" -> badges+when{browsing->"browse";paused->"pause";movie->"film";else->"series"}+".png"
            "Custom" -> url.takeIf {publicUrl(it)}.orEmpty()
            else -> badges+kind.lowercase()+".png"
        }
        fun destination(mode:String,url:String)=when(mode){
            "FindIt" -> if(browsing) project else find
            "Project" -> project
            "Custom" -> url.takeIf { publicUrl(it) }.orEmpty()
            else -> ""
        }
        val large=image(c.art,c.customArt)
        val small=if(large.isEmpty()) "" else image(c.badge,c.customBadge)
        val u=destination(c.action,c.url)
        val v=destination(c.action2,c.url2)
        return RpcView(c.type,name,details,state,large,format(c.artText,details),small,format(c.badgeText,name),
            clean(c.label,32),u,clean(c.label2,32),v,c.timer)
    }
}
