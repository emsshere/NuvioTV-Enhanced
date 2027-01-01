package com.nuvio.app.features.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.features.cloud.WebDavRepository
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.foundation.lazy.LazyListScope
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.compose_settings_page_debrid
import nuvio.composeapp.generated.resources.compose_settings_page_live_tv
import nuvio.composeapp.generated.resources.compose_settings_page_mdblist_ratings
import nuvio.composeapp.generated.resources.compose_settings_page_omdb
import nuvio.composeapp.generated.resources.compose_settings_page_tmdb_enrichment
import nuvio.composeapp.generated.resources.settings_integrations_debrid_description
import nuvio.composeapp.generated.resources.settings_integrations_live_tv_description
import nuvio.composeapp.generated.resources.settings_integrations_mdblist_description
import nuvio.composeapp.generated.resources.settings_integrations_omdb_description
import nuvio.composeapp.generated.resources.settings_integrations_section_title
import nuvio.composeapp.generated.resources.settings_integrations_tmdb_description
import nuvio.composeapp.generated.resources.compose_settings_page_usenet
import nuvio.composeapp.generated.resources.settings_integrations_usenet_description
import nuvio.composeapp.generated.resources.compose_settings_page_webdav
import nuvio.composeapp.generated.resources.settings_integrations_webdav_description
import com.nuvio.app.features.usenet.UsenetRepository
import org.jetbrains.compose.resources.stringResource

internal fun LazyListScope.integrationsContent(
    isTablet: Boolean,
    onDebridClick: () -> Unit,
    onTmdbClick: () -> Unit,
    onMdbListClick: () -> Unit,
    onOmdbClick: () -> Unit,
    onLiveTvClick: () -> Unit,
    onUsenetClick: () -> Unit,
    onWebDavClick: () -> Unit,
    accountCount:Int=0,
    onTrackingClick:(()->Unit)?=null,
) {
    if(onTrackingClick!=null) {
        item(key="accounts") {
            SettingsNavigationRow(title="Connected services",description=null,icon=Icons.Rounded.CloudQueue,
                isTablet=true,trailingContent={ ServiceState(if(accountCount>0) "$accountCount configured" else "Set up") },onClick=onDebridClick)
        }
        if(UsenetRepository.isSupported) item(key="usenet") {
            val state by remember { UsenetRepository.ensureLoaded(); UsenetRepository.uiState }.collectAsStateWithLifecycle()
            SettingsNavigationRow(title="Usenet",description=null,icon=Icons.Rounded.Newspaper,isTablet=true,
                trailingContent={ ServiceState(when {
                    state.error -> "Check setup"
                    !state.loaded -> "Loading…"
                    state.sources.ready -> "Enabled"
                    !state.sources.enabled && state.sources.providers.isNotEmpty() -> "Off"
                    else -> "Set up"
                }) },onClick=onUsenetClick)
        }
        item(key="webdav") {
            val connections by WebDavRepository.connections.collectAsStateWithLifecycle()
            SettingsNavigationRow(title="WebDAV",description=null,icon=Icons.Rounded.FolderShared,isTablet=true,
                trailingContent={ ServiceState(if(connections.isEmpty()) "Set up" else connections.size.toString()+" saved") },onClick=onWebDavClick)
        }
        item(key="metadata") {
            SettingsNavigationRow(title="Metadata",description=null,iconPainter=integrationLogoPainter(IntegrationLogo.Tmdb),
                isTablet=true,trailingContent={ ServiceState("TMDB, MDBList, OMDb") },onClick=onTmdbClick)
        }
        item(key="tracking") {
            SettingsNavigationRow(title=stringResource(SettingsPage.TraktAuthentication.titleRes),description=null,
                icon=SettingsPage.TraktAuthentication.icon,isTablet=true,onClick=onTrackingClick)
        }
        item(key="livetv") {
            SettingsNavigationRow(title=stringResource(Res.string.compose_settings_page_live_tv),description=null,
                icon=Icons.Rounded.LiveTv,isTablet=true,onClick=onLiveTvClick)
        }
        return
    }
    item {
        SettingsSection(
            title = stringResource(Res.string.settings_integrations_section_title),
            isTablet = isTablet,
        ) {
            SettingsGroup(isTablet = isTablet) {
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_debrid),
                    description = stringResource(Res.string.settings_integrations_debrid_description),
                    icon = Icons.Rounded.CloudQueue,
                    isTablet = isTablet,
                    onClick = onDebridClick,
                )
                if (UsenetRepository.isSupported) {
                    SettingsGroupDivider(isTablet = isTablet)
                    SettingsNavigationRow(
                        title = stringResource(Res.string.compose_settings_page_usenet),
                        description = stringResource(Res.string.settings_integrations_usenet_description),
                        icon = Icons.Rounded.Newspaper,
                        isTablet = isTablet,
                        onClick = onUsenetClick,
                    )
                }
                SettingsGroupDivider(isTablet = isTablet)
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_webdav),
                    description = stringResource(Res.string.settings_integrations_webdav_description),
                    icon = Icons.Rounded.FolderShared,
                    isTablet = isTablet,
                    onClick = onWebDavClick,
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_tmdb_enrichment),
                    description = stringResource(Res.string.settings_integrations_tmdb_description),
                    iconPainter = integrationLogoPainter(IntegrationLogo.Tmdb),
                    isTablet = isTablet,
                    onClick = onTmdbClick,
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_mdblist_ratings),
                    description = stringResource(Res.string.settings_integrations_mdblist_description),
                    iconPainter = integrationLogoPainter(IntegrationLogo.MdbList),
                    isTablet = isTablet,
                    onClick = onMdbListClick,
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_omdb),
                    description = stringResource(Res.string.settings_integrations_omdb_description),
                    icon = Icons.Rounded.Theaters,
                    isTablet = isTablet,
                    onClick = onOmdbClick,
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_live_tv),
                    description = stringResource(Res.string.settings_integrations_live_tv_description),
                    icon = Icons.Rounded.LiveTv,
                    isTablet = isTablet,
                    onClick = onLiveTvClick,
                )
            }
        }
    }
}

@Composable
private fun ServiceState(status:String) {
    Text(status,color=MaterialTheme.colorScheme.onSurfaceVariant)
    Icon(Icons.Default.ChevronRight,null,Modifier.padding(start=10.dp))
}
