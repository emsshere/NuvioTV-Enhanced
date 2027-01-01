package com.nuvio.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nuvio.app.features.home.HomeCatalogSettingsRepository as Home
import com.nuvio.app.features.home.HomeCatalogRowPlacement as Placement

@Composable
internal fun StudioCatalogs(sources:Boolean, list:LazyListState, preview:(Int)->Unit, mode:Int, activate:()->Unit) {
    val home by Home.uiState.collectAsState()
    var editing by remember(sources) { mutableStateOf<String?>(null) }
    var resetting by remember { mutableStateOf(false) }
    val rows=remember(home.items,sources) { if(sources) home.items.filterNot { it.isCollection } else home.items }
    val count=remember(rows) { rows.count { it.heroSourceEnabled } }
    val maxSources=Home.HERO_SOURCE_SELECTION_LIMIT
    val current=rows.firstOrNull { it.key==editing }
    val ink=LocalShieldStyle.current.paint(RailOption.StudioInk,Color.White)
    LazyColumn(Modifier.fillMaxSize().tvScrollContainer(),state=list,verticalArrangement=Arrangement.spacedBy(6.dp)) {
        if(sources) {
            item {
                Text("Choose up to $maxSources catalogs. $count selected. Choices save immediately.",color=ink,fontSize=14.sp)
                if(mode==0) Line("Use featured sources","Apply to activate",modifier=Modifier.fillMaxWidth(),run=activate)
            }
        } else {
            item {
                Text("Select a row to rename, move, pin or hide it. Changes save immediately.",color=ink,fontSize=14.sp)
            }
            item { Line("Show catalog type",if(home.showCatalogType) "On" else "Off",modifier=Modifier.fillMaxWidth()) { Home.setShowCatalogType(!home.showCatalogType) } }
            item { Line("Hide unreleased",if(home.hideUnreleasedContent) "On" else "Off",modifier=Modifier.fillMaxWidth()) { Home.setHideUnreleasedContent(!home.hideUnreleasedContent) } }
            item { Line("Follow add-on order",if(home.followAddonsOrder) "On" else "Off",modifier=Modifier.fillMaxWidth()) { Home.setFollowAddonsOrder(!home.followAddonsOrder) } }
        }
        item { Line("Refresh add-ons",modifier=Modifier.fillMaxWidth()) { com.nuvio.app.features.addons.AddonRepository.refreshAll() } }
        if(!sources) item { Line("Reset Home preferences",modifier=Modifier.fillMaxWidth()){resetting=true} }
        if(rows.isEmpty()) item { Text("No catalogs available for this profile.",color=ink,fontSize=15.sp) }
        itemsIndexed(rows,key={_,entry->entry.key}) { i,entry ->
            val value=when {
                sources && entry.heroSourceEnabled -> "On"
                sources && count>=maxSources -> "Limit reached"
                sources -> "Off"
                !entry.enabled -> "Hidden"
                entry.rowPlacement==Placement.PINNED_TOP || entry.isPinnedToTop -> "Top"
                entry.rowPlacement==Placement.PINNED_BOTTOM -> "Bottom"
                else -> "Visible"
            }
            Line(entry.displayTitle+if(entry.addonName.isBlank()) "" else " · "+entry.addonName,
                value,modifier=Modifier.fillMaxWidth(),onFocus={preview(i)}) {
                if(!sources) editing=entry.key
                else if(entry.heroSourceEnabled || count<maxSources) Home.setHeroSourceEnabled(entry.key,!entry.heroSourceEnabled)
            }
        }
    }
    if(resetting) Dialog(onDismissRequest={resetting=false}){
        val cancel=remember { FocusRequester() }
        Column(Modifier.width(410.dp).background(Color(0xFF12131C),RoundedCornerShape(18.dp)).padding(18.dp),
            verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text("Reset this profile’s hero, trailer settings, sources, row names, visibility and order? Studio styling stays in place.",color=Color.White,fontSize=16.sp)
            Line("Cancel",modifier=Modifier.fillMaxWidth().focusRequester(cancel)){resetting=false}
            Line("Reset Home preferences",modifier=Modifier.fillMaxWidth()){Home.resetToDefaults();resetting=false}
        }
        LaunchedEffect(Unit){cancel.requestFocus()}
    }
    if(current!=null) Dialog(onDismissRequest={editing=null}) {
        val focus=remember { FocusRequester() }
        var name by remember(current.key) { mutableStateOf(current.customTitle) }
        val siblings=home.items.filter { it.enabled==current.enabled }
        val index=siblings.indexOfFirst { it.key==current.key }
        fun move(delta:Int) {
            val to=index+delta
            if(to in siblings.indices) {
                Home.moveByVisibilityIndex(index,to,current.enabled)
                preview(Home.uiState.value.items.indexOfFirst { it.key==current.key })
            }
        }
        LazyColumn(Modifier.width(420.dp).background(Color(0xFF12131C),RoundedCornerShape(18.dp))
            .padding(16.dp).tvScrollContainer(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            item { Text(current.defaultTitle,color=Color.White,fontSize=18.sp,maxLines=2) }
            item {
                Line("Show row",if(current.enabled) "On" else "Off",modifier=Modifier.fillMaxWidth().focusRequester(focus)){
                    Home.setEnabled(current.key,!current.enabled)
                }
            }
            item {
                Line("Position",when(current.rowPlacement) {
                    Placement.PINNED_TOP -> "Top"
                    Placement.PINNED_BOTTOM -> "Bottom"
                    else -> "Normal"
                },modifier=Modifier.fillMaxWidth()){
                    Home.setRowPlacement(current.key,when(current.rowPlacement) {
                        Placement.PINNED_TOP -> Placement.PINNED_BOTTOM
                        Placement.PINNED_BOTTOM -> Placement.NORMAL
                        else -> Placement.PINNED_TOP
                    })
                }
            }
            if(current.canReorder) item {
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    Line("Move up",modifier=Modifier.weight(1f)){move(-1)}
                    Line("Move down",modifier=Modifier.weight(1f)){move(1)}
                }
            }
            item {
                OutlinedTextField(value=name,onValueChange={name=it},singleLine=true,
                    label={Text("Custom name")},modifier=Modifier.fillMaxWidth().tvControl())
            }
            item {
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    Line("Save name",modifier=Modifier.weight(1f)){Home.setCustomTitle(current.key,name.trim());editing=null}
                    Line("Reset name",modifier=Modifier.weight(1f)){Home.setCustomTitle(current.key,"");editing=null}
                    Line("Close",modifier=Modifier.weight(1f)){editing=null}
                }
            }
        }
        LaunchedEffect(Unit) { focus.requestFocus() }
    }
}
