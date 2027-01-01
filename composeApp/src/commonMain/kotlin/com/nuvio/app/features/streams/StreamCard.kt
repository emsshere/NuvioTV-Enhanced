package com.nuvio.app.features.streams

import com.nuvio.app.*
import com.nuvio.app.RailOption as R14
import com.nuvio.app.tvEntry
import com.nuvio.app.tvPlainText
import com.nuvio.app.tvPassive
import com.nuvio.app.shieldPress
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.nuvio.app.core.ui.SkeletonBlock
import com.nuvio.app.features.debrid.DebridProviders
import androidx.compose.ui.graphics.compositeOver
import com.nuvio.app.core.ui.glass.ambientLiquidGlass
import com.nuvio.app.core.ui.glass.isAmbientLiquidGlassActive
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import com.nuvio.app.features.usenet.isLabelBadge
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.streams_last_used
import org.jetbrains.compose.resources.stringResource

internal val LocalStreamHighlight = staticCompositionLocalOf<(StreamItem) -> String?> { { null } }

internal val LocalLastUsedStream = staticCompositionLocalOf<(StreamItem) -> Boolean> { { false } }

internal data class SharedStream(
    val label: String,
    val stream: StreamItem,
)

internal val LocalSharedStream = staticCompositionLocalOf<SharedStream?> { null }

@Composable
internal fun StreamCard(
    stream: StreamItem,
    enabled: Boolean,
    appendInstantServiceToDefaultName: Boolean,
    showFileSizeBadges: Boolean,
    showAddonLogo: Boolean,
    badgePlacement: StreamBadgePlacement,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    isCurrent: Boolean = false,
    currentLabel: String? = null,
    outlined: Boolean = false,
    showLastUsedWhenCurrent: Boolean = false,
) {
    val partyLabel = if (isCurrent) null else LocalStreamHighlight.current(stream)
    val lastUsed = (!isCurrent || showLastUsedWhenCurrent) && LocalLastUsedStream.current(stream)
    val tv = com.nuvio.app.LocalSourceToolbar.current
    val design=com.nuvio.app.LocalShieldStyle.current
    val densityKey=design[com.nuvio.app.RailOption.StreamDensity]
    val cardShape = RoundedCornerShape(listOf(12,0,24)[design[com.nuvio.app.RailOption.StreamShape]].dp)
    val badgeImages = stream.badges.filter { it.imageURL.isNotBlank() }
    val labelBadges = stream.badges.filter { it.isLabelBadge() }
    val hasBadges = badgeImages.isNotEmpty() || labelBadges.isNotEmpty() ||
        (showFileSizeBadges && stream.behaviorHints.videoSize != null)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (tv) listOf(82,64,98)[densityKey].dp else 68.dp)
            .shadow(
                elevation = if (tv) 0.dp else 2.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.04f),
            )
            .clip(cardShape)
            .then(if(tv) Modifier else Modifier.ambientLiquidGlass(
                shape = cardShape,
                tint = if (isCurrent) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        .compositeOver(Color.Black.copy(alpha = StreamGlassTintAlpha))
                } else {
                    StreamGlassTint
                },
                fallback = if (isCurrent) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                } else {
                    Color.White.copy(alpha = 0.05f)
                },
                blurRadius = 18.dp,
                staticFromBackdrop = true,
            ))
            .then(if (tv) Modifier.background(design.cardFill) else Modifier)
            .then(
                if (isCurrent || outlined) {
                    Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.52f),
                        shape = cardShape,
                    )
                } else {
                    Modifier
                },
            )
            .tvEntry(enabled, com.nuvio.app.LocalShieldEntry.current)
            .shieldPress(if (tv && enabled) onClick else null, if (tv && enabled) onLongClick else null)
            .combinedClickable(
                enabled = enabled,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = if (tv) 18.dp else 14.dp, vertical = if (tv) listOf(10,5,16)[densityKey].dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (tv && enabled && design[R14.SourcePlay]==1) {
            Box(Modifier.size(36.dp).background(Color.White.copy(alpha = .09f),
                    androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
                androidx.compose.material3.Icon(Icons.Rounded.PlayArrow, contentDescription = null,
                    modifier = Modifier.size(22.dp), tint = Color.White)
            }
            Spacer(Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            if (!tv && hasBadges && badgePlacement == StreamBadgePlacement.TOP) {
                StreamCardBadgeRow(
                    badgeImages = badgeImages,
                    labelBadges = labelBadges,
                    stream = stream,
                    showFileSizeBadges = showFileSizeBadges,
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            StreamNameWithInstantService(
                stream = stream,
                appendInstantServiceToDefaultName = appendInstantServiceToDefaultName,
            ) {
                if (isCurrent && !currentLabel.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    CurrentStreamBadge(label = currentLabel)
                }
                if (lastUsed) {
                    Spacer(modifier = Modifier.width(8.dp))
                    LastUsedStreamBadge()
                }
                if (partyLabel != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = partyLabel,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (tv && design[R14.SourceQuality]==0) {
                val facts = remember(stream, showFileSizeBadges) {
                    SmartStreamQuality.cached(stream).tvSourceSummary("Instant", showFileSizeBadges)
                }
                if (facts.isNotBlank()) Text(
                    text = facts, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold,
                    color = design.paint(R14.SourceMeta,Color(0xFFE1E2F0)), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            val subtitle = stream.streamSubtitle
            if (!subtitle.isNullOrBlank() && (!tv || design[R14.SourceFile]==0)) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (tv) subtitle.tvPlainText().lineSequence().map { it.trim() }
                        .firstOrNull { it.isNotBlank() }.orEmpty() else subtitle.tvPlainText(),
                    maxLines = if (tv) 1 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        shadow = streamGlassTextShadow(),
                    ),
                    color = if (tv) design.paint(R14.SourceMeta,Color(0xFFB4B6C7)) else Color.White,
                )
            }

            if (!tv && hasBadges && badgePlacement == StreamBadgePlacement.BOTTOM) {
                Spacer(modifier = Modifier.height(5.dp))
                StreamCardBadgeRow(
                    badgeImages = badgeImages,
                    labelBadges = labelBadges,
                    stream = stream,
                    showFileSizeBadges = showFileSizeBadges,
                )
            }
        }

        if (if(tv) design[R14.SourceProvider]==0 else showAddonLogo) {
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = if (tv) Modifier.width(92.dp) else Modifier,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!stream.addonLogo.isNullOrBlank()) {
                    AsyncImage(
                        model = stream.addonLogo,
                        contentDescription = stream.displayAddonName(),
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        contentScale = ContentScale.Fit,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stream.usenetLabel ?: stream.displayAddonName(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = if (tv) 12.sp else 10.sp, shadow = streamGlassTextShadow()),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun StreamCardSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.55f), height = 14.dp, cornerRadius = 4.dp)
        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.85f), height = 10.dp, cornerRadius = 4.dp)
    }
}

@Composable
private fun StreamCardBadgeRow(
    badgeImages: List<StreamBadge>,
    labelBadges: List<StreamBadge>,
    stream: StreamItem,
    showFileSizeBadges: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.tvPassive().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        labelBadges.forEach { badge ->
            StreamLabelBadge(badge = badge)
        }
        badgeImages.forEach { badge ->
            StreamBadgeImage(badge = badge)
        }
        if (showFileSizeBadges) {
            StreamFileSizeBadge(stream = stream)
        }
    }
}

@Composable
private fun StreamNameWithInstantService(
    stream: StreamItem,
    appendInstantServiceToDefaultName: Boolean,
    trailingContent: @Composable RowScope.() -> Unit = {},
) {
    val nameStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = if (com.nuvio.app.LocalSourceToolbar.current) 17.sp else 14.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        shadow = streamGlassTextShadow(),
    )
    val instantLabel = if (appendInstantServiceToDefaultName) {
        stream.instantServiceLabel()
    } else {
        null
    }
    val showInstantLabel = instantLabel != null
    val visibleState = remember(stream.streamLabel) {
        MutableTransitionState(showInstantLabel)
    }
    visibleState.targetState = showInstantLabel

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stream.streamLabel.tvPlainText(),
            maxLines = if (com.nuvio.app.LocalSourceToolbar.current) 1 else Int.MAX_VALUE,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
            style = nameStyle,
            color = Color.White,
        )
        AnimatedVisibility(
            visibleState = visibleState,
            enter = fadeIn(animationSpec = tween(durationMillis = 260)) +
                expandHorizontally(
                    animationSpec = tween(durationMillis = 260),
                    expandFrom = Alignment.Start,
                ),
            exit = fadeOut(animationSpec = tween(durationMillis = 120)) +
                shrinkHorizontally(
                    animationSpec = tween(durationMillis = 120),
                    shrinkTowards = Alignment.Start,
                ),
            label = "streamNameInstantService",
        ) {
            Text(
                text = " ${instantLabel.orEmpty()}",
                style = nameStyle,
                color = Color.White,
            )
        }
        trailingContent()
    }
}

@Composable
private fun CurrentStreamBadge(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LastUsedStreamBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(LastUsedBadgeColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = stringResource(Res.string.streams_last_used).uppercase(),
            color = Color.Black,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            maxLines = 1,
        )
    }
}

private val LastUsedBadgeColor = Color(0xFFF5C84C)

internal const val StreamGlassTintAlpha = 0.45f

internal val StreamGlassTint: Color = Color.White.copy(alpha = 0.05f)
    .compositeOver(Color.Black.copy(alpha = StreamGlassTintAlpha))

private val StreamGlassTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.6f),
    offset = Offset(0f, 1f),
    blurRadius = 4f,
)

@Composable
internal fun streamGlassTextShadow(): Shadow? =
    if (isAmbientLiquidGlassActive()) StreamGlassTextShadow else null

private fun StreamItem.instantServiceLabel(): String? {
    val status = debridCacheStatus ?: return null
    if (status.state != StreamDebridCacheState.CACHED) return null
    val providerLabel = DebridProviders.shortName(status.providerId)
        .ifBlank { status.providerName.trim() }
        .ifBlank { DebridProviders.displayName(status.providerId) }
    return "- $providerLabel Instant"
}


internal fun SmartStreamInfo.tvSourceSummary(instantLabel: String, includeSize: Boolean = true): String {
    val spoken = languages.codes.map { it.uppercase() }.distinct()
    val language = spoken.take(2).joinToString(" / ") +
        if (spoken.size > 2) " +${spoken.size - 2}" else ""
    return listOfNotNull(
        resolution?.label, hdr?.label, codec?.takeIf { it != SmartCodec.OTHER }?.label,
        audio.firstOrNull()?.label, if (includeSize) sizeBytes?.let(::formatSmartSize) else null,
        instantLabel.takeIf { instant == SmartInstant.YES }, language.takeIf { it.isNotBlank() }
    ).distinct().joinToString("   ·   ")
}
