package com.nuvio.app

import kotlin.test.*

class RpcCardsTest {
    private val art="https://image.tmdb.org/t/p/w500/poster.jpg"
    private fun example(c:RpcSpec,i:Int)=RpcCards.render(c,i,"Arrival","S2 E6 - Arrival","2016","Drama · Mystery",
        art,"https://www.imdb.com/title/tt2543164/",65000L,3600000L)

    @Test fun profilesAndBadPayloads(){
        val design=RpcDesign()
        assertEquals(design,RpcCards.decode(RpcCards.encode(design)))
        assertEquals(design,RpcCards.decode(""))
        assertTrue(RpcCards.decode("broken").cards.none {it.enabled})
        assertTrue(RpcCards.decode("""{"cards":[]}""").cards.none {it.enabled})
        assertEquals("Project",design.cards.first().action)
        assertEquals("Frozen",design.cards.last().timer)
    }

    @Test fun eachModePublishesItsOwnIcon(){
        listOf("browse","film","series","pause","pause").forEachIndexed { i,image->
            val result=example(RpcCards.defaults(i).copy(badge="Automatic"),i)
            assertTrue(result.badge.endsWith("/"+image+".png"))
        }
        assertEquals("",example(RpcSpec(art="Off"),1).badge)
        assertEquals("",example(RpcSpec(badge="Off"),2).badge)
        assertEquals("Arrival (2016)",example(RpcSpec(),1).details)
        assertTrue(example(RpcCards.defaults(4),4).details.endsWith("01:05 / 1:00:00"))
    }

    @Test fun templatesAndLinks(){
        val card=example(RpcSpec(details="{title} · {year}",state="{season} · {subtitle}",action="Off",
            action2="Custom",url2="https://example.com/library",label2="Library"),2)
        assertEquals("Arrival · 2016",card.details)
        assertEquals("S2 E6 · Arrival",card.state)
        assertEquals("",card.url)
        assertEquals("https://example.com/library",card.url2)
        assertEquals("",RpcCards.clean("https://example.com/media"))
        listOf("http://example.com/a","https://127.0.0.1/a","https://user@example.com/",
            "https://example.com/auth?token=abc","file:///data","https://shield.local/path").forEach{
            assertFalse(RpcCards.publicUrl(it))
        }
        val text=RpcCards.clean("🎬".repeat(33))
        assertEquals(124,text.encodeToByteArray().size)
        assertEquals("🎬".repeat(31),text)
    }
}
