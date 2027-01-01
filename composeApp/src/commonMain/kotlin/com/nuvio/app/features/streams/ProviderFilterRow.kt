package com.nuvio.app.features.streams

import com.nuvio.app.*
import com.nuvio.app.RailOption as R14
import com.nuvio.app.tvPassive

import com.nuvio.app.tvRing
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.foundation.layout.widthIn

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import com.nuvio.app.paint
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.features.usenet.BUILT_IN_USENET_GROUP_ID
import com.nuvio.app.core.ui.NuvioBottomSheetActionRow
import com.nuvio.app.core.ui.NuvioBottomSheetDivider
import com.nuvio.app.core.ui.NuvioModalBottomSheet
import com.nuvio.app.core.ui.dismissNuvioBottomSheet
import com.nuvio.app.core.ui.nuvioSafeBottomPadding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.nuvio.app.core.ui.backdropControlColor
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.collections_tab_all
import nuvio.composeapp.generated.resources.streams_pin_source
import nuvio.composeapp.generated.resources.streams_pinned_source
import nuvio.composeapp.generated.resources.streams_refresh
import nuvio.composeapp.generated.resources.streams_unpin_source
import org.jetbrains.compose.resources.stringResource
import com.nuvio.app.core.ui.glass.ambientLiquidGlass

internal fun List<AddonStreamGroup>.sourceTabs() =
    chipGroups().filter { it.streams.isNotEmpty() || it.isLoading }.distinctBy { it.addonId }

internal class TvProviderTabs(val ids: List<String?>) {
    val targets = ids.associateWith { FocusRequester() }
    fun focus(id: String?) = runCatching { targets[id]?.requestFocus() == true }.getOrDefault(false)
}

internal fun Modifier.tvProviderKeys(tabs: TvProviderTabs?, current: String?, fromList: Boolean): Modifier {
    if (tabs == null) return this
    return onPreviewKeyEvent { event ->
        val delta = when (event.key) {
            Key.DirectionLeft -> -1
            Key.DirectionRight -> 1
            else -> return@onPreviewKeyEvent false
        }
        val index = tabs.ids.indexOf(current).coerceAtLeast(0)
        val next = index + delta
        // Allow Left on All to reach Refresh. Never navigate out of a source row.
        if (next < 0 && !fromList) return@onPreviewKeyEvent false
        if (event.type == KeyEventType.KeyDown && next in tabs.ids.indices) {
            val id = tabs.ids[next]
            // Move focus before the old list is replaced, even if the new list is empty.
            if (tabs.focus(id)) StreamsRepository.selectFilter(id)
        }
        true
    }
}

@Composable
internal fun ProviderFilterRow(
    groups: List<AddonStreamGroup>,
    selectedFilter: String?,
    onFilterSelected: (String?) -> Unit,
    onRefresh: (() -> Unit)? = null,
    isRefreshing: Boolean = groups.any { it.isLoading },
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    spacing: Dp = 8.dp,
    refreshChip: @Composable (Boolean, () -> Unit) -> Unit = { isLoading, onClick ->
        RefreshChip(isLoading = isLoading, onClick = onClick)
    },
    tvTabs: TvProviderTabs? = null,
    filterChip: (@Composable (AddonStreamGroup?, Boolean, () -> Unit) -> Unit)? = null,
) {
    val addonGroups = if (tvTabs != null) groups.sourceTabs()
        else groups.chipGroups().filter { it.streams.isNotEmpty() || it.isLoading }
    // Only on entry. Loading more sources must not steal focus from results.
    val liveTabs by androidx.compose.runtime.rememberUpdatedState(tvTabs)
    LaunchedEffect(Unit) {
        if (tvTabs != null) {
            androidx.compose.runtime.withFrameNanos { }
            val current = liveTabs ?: return@LaunchedEffect
            if (!current.focus(selectedFilter)) current.focus(null)
        }
    }
    val pinnedSourceIds by rememberPinnedStreamSourceIds()
    var pinSheetTarget by remember { mutableStateOf<PinTarget?>(null) }
    val chip: @Composable (AddonStreamGroup?, Boolean, () -> Unit) -> Unit =
        filterChip ?: { group, isSelected, onClick ->
            FilterChip(
                label = group?.displayName() ?: stringResource(Res.string.collections_tab_all),
                isSelected = isSelected,
                isPinned = group != null && group.soleSourcePin()?.key in pinnedSourceIds,
                onClick = onClick,
                onLongClick = group?.let { pinnedGroup -> { pinSheetTarget = pinnedGroup.soleSourcePin() } },
            )
        }
    LaunchedEffect(addonGroups, selectedFilter) {
        if (selectedFilter != null && addonGroups.none { it.addonId == selectedFilter }) {
            tvTabs?.focus(null)
            onFilterSelected(null)
        }
    }
    if (addonGroups.isEmpty() && onRefresh == null) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .tvPassive().horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        if (onRefresh != null) {
            refreshChip(isRefreshing, onRefresh)
        }
        if (tvTabs != null) {
            Box(Modifier.focusRequester(tvTabs.targets.getValue(null)).tvProviderKeys(tvTabs, null, false)) {
                chip(null, selectedFilter == null) { onFilterSelected(null) }
            }
        } else chip(null, selectedFilter == null) { onFilterSelected(null) }
        addonGroups.forEach { group ->
            androidx.compose.runtime.key(group.addonId) {
                if (tvTabs == null) chip(group, selectedFilter == group.addonId) { onFilterSelected(group.addonId) }
                else Box(Modifier.focusRequester(tvTabs.targets.getValue(group.addonId))
                    .tvProviderKeys(tvTabs, group.addonId, false)) {
                    chip(group, selectedFilter == group.addonId) { onFilterSelected(group.addonId) }
                }
            }
        }
    }

    StreamSourcePinSheet(
        target = pinSheetTarget,
        onDismiss = { pinSheetTarget = null },
    )
}

@Composable
internal fun rememberPinnedStreamSourceIds(): State<List<String>> {
    LaunchedEffect(Unit) { PinnedStreamSourcesRepository.ensureLoaded() }
    return PinnedStreamSourcesRepository.pinnedSourceIds.collectAsStateWithLifecycle()
}

internal fun AddonStreamGroup.soleSourcePin(): PinTarget? {
    if (addonId.startsWith("debrid:") || addonId.startsWith("$BUILT_IN_USENET_GROUP_ID:") || addonId == DOWNLOADED_ADDON_ID) return null
    val playableStreams = streams.filterNot { it.isAddonDebridCandidate && it.isDirectDebridStream }
    val sourceNames = playableStreams
        .map { it.sourceName?.trim()?.takeIf(String::isNotEmpty) }
        .distinct()
    if (sourceNames.size > 1) return null
    val sourceName = sourceNames.firstOrNull()
    return PinTarget(
        key = PinnedStreamSourcesRepository.sourceKeyFor(addonId = addonId, sourceName = sourceName),
        label = sourceName ?: addonName,
    )
}

internal data class PinTarget(val key: String, val label: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StreamSourcePinSheet(
    target: PinTarget?,
    onDismiss: () -> Unit,
) {
    if (target == null) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val pinnedSourceIds by rememberPinnedStreamSourceIds()
    val isPinned = target.key in pinnedSourceIds

    NuvioModalBottomSheet(
        onDismissRequest = {
            coroutineScope.launch {
                dismissNuvioBottomSheet(sheetState = sheetState, onDismiss = onDismiss)
            }
        },
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = nuvioSafeBottomPadding(16.dp)),
        ) {
            Text(
                text = target.label,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            NuvioBottomSheetDivider()
            NuvioBottomSheetActionRow(
                icon = Icons.Rounded.PushPin,
                title = stringResource(
                    if (isPinned) Res.string.streams_unpin_source else Res.string.streams_pin_source,
                ),
                onClick = {
                    PinnedStreamSourcesRepository.setPinned(target.key, !isPinned)
                    coroutineScope.launch {
                        dismissNuvioBottomSheet(sheetState = sheetState, onDismiss = onDismiss)
                    }
                },
            )
        }
    }
}

@Composable
internal fun rememberRefreshRotation(isLoading: Boolean): Animatable<Float, AnimationVector1D> {
    val rotation = remember { Animatable(0f) }
    var hasCompletedFullRotation by remember { mutableStateOf(false) }
    LaunchedEffect(isLoading) {
        if (isLoading) {
            delay(100)
            hasCompletedFullRotation = false
            rotation.animateTo(360f, remainingTurn(rotation.value))
            hasCompletedFullRotation = true
            rotation.snapTo(0f)
            rotation.animateTo(360f, infiniteRepeatable(tween(durationMillis = 1000, easing = LinearEasing)))
        } else {
            if (hasCompletedFullRotation && rotation.value > 0f) {
                rotation.animateTo(360f, remainingTurn(rotation.value))
            }
            rotation.snapTo(0f)
            hasCompletedFullRotation = false
        }
    }
    return rotation
}

private fun remainingTurn(rotation: Float) =
    tween<Float>(durationMillis = ((360f - rotation) / 360f * 1000).toInt(), easing = LinearEasing)

@Composable
private fun RefreshChip(
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    val rotation = rememberRefreshRotation(isLoading)
    FilterChip(
        icon = Icons.Rounded.Refresh,
        contentDescription = stringResource(Res.string.streams_refresh),
        iconModifier = Modifier.graphicsLayer { rotationZ = rotation.value },
        isSelected = false,
        onClick = onClick,
    )
}

@Composable
private fun FilterChip(
    label: String? = null,
    icon: ImageVector? = null,
    contentDescription: String? = null,
    iconModifier: Modifier = Modifier,
    isSelected: Boolean,
    isPinned: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val tv = com.nuvio.app.LocalSourceToolbar.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 140),
        label = "filter_chip_scale",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            backdropControlColor(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
        },
        animationSpec = tween(durationMillis = 180),
        label = "filter_chip_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 180),
        label = "filter_chip_content",
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(if (tv) 40.dp else 36.dp)
            .then(if (tv) Modifier.widthIn(max = 226.dp) else Modifier)
            .clip(RoundedCornerShape(16.dp))
            .ambientLiquidGlass(
                shape = RoundedCornerShape(16.dp),
                tint = if (isSelected) containerColor else StreamGlassTint,
                fallback = containerColor,
                blurRadius = 14.dp,
                refractionHeight = 8.dp,
                staticFromBackdrop = true,
            )
            .then(if (tv) Modifier.background(if (isSelected) MaterialTheme.colorScheme.primary
                else com.nuvio.app.LocalShieldStyle.current.paint(com.nuvio.app.RailOption.SourceBadge,androidx.compose.ui.graphics.Color.Black)).border(1.dp,androidx.compose.ui.graphics.Color.White.copy(alpha=.32f),RoundedCornerShape(16.dp)) else Modifier)
            .tvRing(16).combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp).then(iconModifier),
                )
            }
            if (isPinned) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = stringResource(Res.string.streams_pinned_source),
                    tint = contentColor,
                    modifier = Modifier.size(14.dp),
                )
            }
            if (label != null) {
                Text(
                    text = if (tv) label.replace(Regex("""^\[[^\]]+\]\s*(?=\S)"""), "") else label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        letterSpacing = 0.1.sp,
                    ),
                    color = contentColor,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}
