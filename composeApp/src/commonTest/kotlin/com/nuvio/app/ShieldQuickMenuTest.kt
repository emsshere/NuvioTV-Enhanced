package com.nuvio.app

import androidx.compose.ui.input.key.Key
import com.nuvio.app.features.player.seekScale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ShieldQuickMenuTest {
    @Test
    fun openingHoldCannotSelectFirstRow() {
        for(key in listOf(Key.DirectionCenter,Key.Enter,Key.NumPadEnter)) {
            val gate=ShieldSelectGate()
            repeat(8) { assertTrue(gate.consume(key,true,true)) }
            assertTrue(gate.consume(key,false,false))
            assertFalse(gate.consume(Key.DirectionDown,true,false))
            assertFalse(gate.consume(key,true,false))
            assertTrue(gate.consume(key,true,true))
            assertFalse(gate.consume(key,false,false))
            assertTrue(gate.consume(key,false,false))
        }
    }

    @Test
    fun releaseWithoutPressAndAnotherRemoteKeyAreIgnored() {
        val gate=ShieldSelectGate()
        assertTrue(gate.consume(Key.DirectionCenter,false,false))
        assertFalse(gate.consume(Key.Enter,true,false))
        assertTrue(gate.consume(Key.NumPadEnter,false,false))
        assertTrue(gate.consume(Key.Enter,false,false))
    }

    @Test
    fun oldPlayerDesignsAndQuickMenuPreferencesRoundTrip() {
        assertEquals(139,RailOption.Action22.ordinal)
        val old=ShieldStyle.parse("v2|139:3,2139:2|139|")
        assertEquals(3,old[RailOption.Action22])
        val updated=old.copy(lane=2).set(RailOption.MenuTone,2)
            .set(RailOption.EpisodeFlow,1).set(RailOption.DetailPlot,3)
        val restored=ShieldStyle.parse(updated.encode())
        assertEquals(2,restored[RailOption.MenuTone])
        assertEquals(1,restored[RailOption.EpisodeFlow])
        assertEquals(3,restored[RailOption.DetailPlot])
        assertEquals(2,restored.copy(lane=2)[RailOption.Action22])
        assertEquals(3,restored[RailOption.Action22])
        assertEquals(setOf(139),restored.stars)
    }

    @Test
    fun studioRoundTripPreservesExistingIdsAndLabels() {
        assertEquals(139,RailOption.Action22.ordinal)
        assertEquals(166,RailOption.EpisodeCount.ordinal)
        val old=ShieldStyle.parse("v2|10:3,166:1|10|")
        val edited=old.set(RailOption.SourceAlpha,2).withLabel(RailOption.ProfileHeading,"Welcome")
        val restored=ShieldStyle.parse(edited.encode())
        assertEquals(edited,restored)
        assertEquals(3,restored[RailOption.Edge])
        assertEquals(1,restored[RailOption.EpisodeCount])
        assertEquals("Welcome",ShieldStyle().withDevice(restored).caption(RailOption.ProfileHeading))
        assertEquals(0,ShieldStyle().withDevice(restored)[RailOption.SourceAlpha])
    }

    @Test
    fun deviceMergeOnlyReplacesChooserSettings() {
        val profile = ShieldStyle()
            .set(RailOption.Edge, 3)
            .set(RailOption.ProfileTone, 1)
            .set(RailOption.FaceZoom, 2)
            .withLabel(RailOption.HomeName, "Discover")
            .copy(colors = mapOf(RailOption.CardFocus.ordinal to 101, RailOption.ProfileInk.ordinal to 102))
        val device = ShieldStyle()
            .set(RailOption.Edge, 1)
            .set(RailOption.ProfileTone, 3)
            .withLabel(RailOption.ProfileHeading, "Welcome")
            .copy(colors = mapOf(RailOption.CardFocus.ordinal to 201, RailOption.ProfileInk.ordinal to 202))
        val merged = profile.withDevice(device)
        assertEquals(3, merged[RailOption.ProfileTone])
        assertEquals(0, merged[RailOption.FaceZoom])
        assertEquals(3, merged[RailOption.Edge])
        assertEquals("Welcome", merged.caption(RailOption.ProfileHeading))
        assertEquals("Discover", merged.caption(RailOption.HomeName))
        assertEquals(mapOf(RailOption.CardFocus.ordinal to 101, RailOption.ProfileInk.ordinal to 202), merged.colors)
        assertEquals(merged, ShieldStyle.parse(merged.encode()))
    }

    @Test
    fun customPaintSurvivesOlderDesignMigrationAndReset() {
        val old=ShieldStyle.parse("v2|10:3,166:1|10|")
        val color=0x80123456.toInt()
        assertEquals(color,"#80123456".argbOrNull())
        assertEquals(-1,"FFFFFF".argbOrNull())
        assertEquals(null,"#12FG".argbOrNull())
        val style=old.copy(colors=mapOf(RailOption.CardFocus.ordinal to color),
            favorites=listOf(color),recentColors=listOf(-1))
        assertEquals(style,ShieldStyle.parse(style.encode()))
        assertTrue(style.reset(RailOption.CardFocus).colors.isEmpty())
        assertEquals(3,style[RailOption.Edge])
    }

    @Test
    fun inlineActionsRespectVisibilityAndAvailability() {
        val layout=com.nuvio.app.features.player.PlayerToolbarLayout.Default
        val style=ShieldStyle()
        val extras=listOf("Watch party")
        assertEquals(listOf("More"),com.nuvio.app.features.player.inlineTools(layout,extras,style,false))
        assertEquals(listOf("Less","Watch party"),com.nuvio.app.features.player.inlineTools(layout,extras,style,true))
        assertEquals(extras,com.nuvio.app.features.player.inlineTools(layout,extras,style.set(RailOption.ExtraParty,1),false))
        assertTrue(com.nuvio.app.features.player.inlineTools(layout,extras,style.set(RailOption.ExtraParty,2),true).isEmpty())
        assertTrue(com.nuvio.app.features.player.inlineTools(layout,emptyList(),style,true).isEmpty())
    }

    @Test
    fun pillAndSeekDefaultsSurviveMigration() {
        val old=ShieldStyle.parse("v2|10:0,166:1|10|")
        assertEquals(330,RailOption.StudioOutline.ordinal)
        assertEquals(0,old[RailOption.NavFrame])
        assertEquals(0,old[RailOption.NavStroke])
        assertEquals(androidx.compose.ui.layout.ContentScale.Crop,old.seekScale())
        assertEquals(androidx.compose.ui.layout.ContentScale.Fit,old.set(RailOption.ThumbFit,1).seekScale())
        val ltr=androidx.compose.ui.unit.LayoutDirection.Ltr
        assertTrue(old.contentInset(true).calculateLeftPadding(ltr)>old.contentInset(false).calculateLeftPadding(ltr))
        assertEquals(0f,old.set(RailOption.Push,1).contentInset(true).calculateLeftPadding(ltr).value)
        val style=old.set(RailOption.NavOpenAlpha,2).set(RailOption.HomeMode,2)
            .set(RailOption.ThumbRatio,1).copy(colors=mapOf(RailOption.HomeLineInk.ordinal to 0x7F445588))
        assertEquals(75,style.steps(RailOption.NavOpenAlpha))
        assertEquals(style,ShieldStyle.parse(style.encode()))
    }
}
