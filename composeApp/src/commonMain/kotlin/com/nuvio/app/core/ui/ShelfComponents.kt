package com.nuvio.app.core.ui

import com.nuvio.app.tvControl

import com.nuvio.app.tvScrollContainer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.border
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.graphicsLayer
import com.nuvio.app.*
import coil3.compose.AsyncImage
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.home_view_all
import nuvio.composeapp.generated.resources.poster_logo_content_description
import org.jetbrains.compose.resources.stringResource

enum class NuvioPosterShape {
    Poster,
    Square,
    Landscape,
}

enum class NuvioViewAllPillSize {
    Default,
    Compact,
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> NuvioShelfSection(
    title: String,
    entries: List<T>,
    modifier: Modifier = Modifier,
    headerHorizontalPadding: Dp = 0.dp,
    rowContentPadding: PaddingValues = PaddingValues(0.dp),
    rowModifier: Modifier = Modifier,
    itemSpacing: Dp = 10.dp,
    onViewAllClick: (() -> Unit)? = null,
    viewAllPillSize: NuvioViewAllPillSize = NuvioViewAllPillSize.Default,
    key: ((T) -> Any)? = null,
    animatePlacement: Boolean = false,
    state: LazyListState = rememberLazyListState(),
    itemContent: @Composable (T) -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    val design=LocalShieldStyle.current
    val home=LocalHomeShelves.current
    val rowGap=if(home && design[RailOption.HomeRowGap]!=0) design.steps(RailOption.HomeRowGap).dp else tokens.spacing.controlGap+NuvioTokens.Space.s2
    val cardGap=if(home && design[RailOption.HomeCardGap]!=0) design.steps(RailOption.HomeCardGap).dp else itemSpacing
    ScreenActivityEffect(state) { active ->
        if (!active) state.stopScroll()
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(rowGap),
    ) {
        if (title.isNotBlank()) {
            NuvioShelfSectionHeader(
                title = title,
                modifier = Modifier.padding(horizontal = headerHorizontalPadding),
                onViewAllClick = onViewAllClick,
                viewAllPillSize = viewAllPillSize,
            )
        }
        LazyRow(
            modifier = rowModifier.tvScrollContainer().nuvioHorizontalScrollBleed(LocalVerticalBarPadding.current),
            state = state,
            contentPadding = rowContentPadding.withVerticalBar(),
            horizontalArrangement = Arrangement.spacedBy(cardGap),
            cacheWindow = ShelfRowCacheWindow,
        ) {
            if (key != null) {
                items(
                    items = entries.withDuplicateSafeLazyKeys(key),
                    key = { entry -> entry.lazyKey },
                ) { keyedEntry ->
                    if (animatePlacement) {
                        Box(modifier = Modifier.animateItem()) { itemContent(keyedEntry.value) }
                    } else {
                        itemContent(keyedEntry.value)
                    }
                }
            } else {
                items(entries) { entry ->
                    if (animatePlacement) {
                        Box(modifier = Modifier.animateItem()) { itemContent(entry) }
                    } else {
                        itemContent(entry)
                    }
                }
            }
        }
    }
}

@Composable
fun NuvioPosterCard(
    title: String,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    fallbackImageUrl: String? = null,
    shape: NuvioPosterShape = NuvioPosterShape.Poster,
    detailLine: String? = null,
    showTitleBelow: Boolean = true,
    bottomLeftLogoUrl: String? = null,
    bottomLeftText: String? = null,
    isWatched: Boolean = false,
    isInLibrary: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val posterCardStyle = rememberPosterCardStyleUiState()
    val tokens = MaterialTheme.nuvio
    val cardWidth = shape.cardWidth(basePosterWidthDp = posterCardStyle.widthDp)
    val cardShape = RoundedCornerShape(posterCardStyle.cornerRadiusDp.dp)
    val catalogLogoOverlaySize = catalogLogoOverlaySize(
        basePosterWidthDp = posterCardStyle.widthDp,
        shape = shape,
    )
    val shouldShowTitleBelow = showTitleBelow && !posterCardStyle.hideLabelsEnabled

    val tvCard = com.nuvio.app.LocalShieldNavigation.current
    val d = LocalShieldStyle.current
    val badgeEdge = when(d[RailOption.CardBadge]) {
        1 -> Alignment.TopEnd
        2 -> Alignment.BottomStart
        3 -> Alignment.BottomEnd
        else -> Alignment.TopStart
    }
    val ratio = if(!tvCard) shape.aspectRatio else when(d[RailOption.CardRatio]){
        1 -> 2f/3f
        2 -> 1f
        3 -> 16f/9
        4 -> .8f
        5 -> cardWidth.value/RailOption.CardHeight.values[d[RailOption.CardHeight]].toFloat()
        else -> shape.aspectRatio
    }
    val stroke = RailOption.CardStroke.values[d[RailOption.CardStroke]].toInt().dp
    val focused = remember { androidx.compose.runtime.mutableStateOf(false) }
    val ring = tvCard && (focused.value || com.nuvio.app.LocalShieldCoverFocus.current)
    Column(
        modifier = (if (tvCard) Modifier.onFocusChanged { focused.value = it.hasFocus }.then(modifier) else modifier).width(cardWidth),
        verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s6),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if(tvCard) Modifier.padding(horizontal=(d[RailOption.CardSpacing]*3).dp) else Modifier)
                .aspectRatio(ratio)
                .then(if(ring) Modifier.graphicsLayer {
                    val zoom = when(d[RailOption.CardZoom]) { 1 -> 1f; 2 -> 1.05f; 3 -> 1.1f; else -> 1.02f }
                    scaleX=zoom
                    scaleY=zoom
                    this.shape=cardShape
                    shadowElevation=(d[RailOption.CardShadow]*8).dp.toPx()
                } else Modifier)
                .then(if (ring) Modifier.border(stroke, d.paint(RailOption.CardFocus,MaterialTheme.colorScheme.primary), cardShape).padding(stroke) else Modifier)
                .clip(cardShape)
                .background(tokens.colors.surface)
                .nuvioCardDepth(
                    shape = cardShape,
                    surface = NuvioCardDepthSurface.Posters,
                )
                .posterCardClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                    zoomImageUrl = imageUrl,
                    zoomCornerRadius = posterCardStyle.cornerRadiusDp.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            val sample=LocalSamplePoster.current
            if (imageUrl != null) {
                val platformContext = coil3.compose.LocalPlatformContext.current
                val hasFallback = !fallbackImageUrl.isNullOrBlank() && fallbackImageUrl != imageUrl
                val imageModel = remember(imageUrl, fallbackImageUrl, platformContext) {
                    posterImageModel(
                        platformContext = platformContext,
                        imageUrl = imageUrl,
                        fallbackImageUrl = fallbackImageUrl.takeIf { hasFallback },
                    )
                }
                AsyncImage(
                    model = imageModel,
                    contentDescription = title,
                    modifier = Modifier.matchParentSize(),
                    contentScale = when(if(tvCard) d[RailOption.CardFit] else 0) {
                        1 -> ContentScale.Fit
                        2 -> ContentScale.FillBounds
                        else -> ContentScale.Crop
                    },
                )
            } else {
                if(sample>=0) {
                    val tint=when(sample){ 0->Color(0xFFFF8B72);1->Color(0xFF61C5CA);else->Color(0xFFAA7AFF) }
                    androidx.compose.foundation.Canvas(Modifier.matchParentSize()){
                        drawRect(Brush.verticalGradient(listOf(tint,Color(0xFF101124))))
                        val r=size.minDimension
                        drawCircle(Color(0xAAFFF2D3),r*.21f,androidx.compose.ui.geometry.Offset(size.width*.69f,size.height*.28f))
                        drawCircle(Color(0x770D0D23),size.width*.83f,androidx.compose.ui.geometry.Offset(size.width*.18f,size.height*.96f))
                        drawCircle(Color(0x99050917),size.width*.77f,androidx.compose.ui.geometry.Offset(size.width*.92f,size.height*1.12f))
                    }
                }
                Text(
                    text = title,
                    modifier = Modifier.padding(horizontal = NuvioTokens.Space.s14),
                    style = MaterialTheme.typography.titleMedium,
                    color = if(sample>=0) Color.White else tokens.colors.textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if(tvCard && d[RailOption.CardDim]!=0) Box(Modifier.matchParentSize().background(
                Color.Black.copy(alpha=listOf(0f,.1f,.25f,.40f,.60f)[d[RailOption.CardDim]])))
            val overlay = !bottomLeftLogoUrl.isNullOrBlank() || !bottomLeftText.isNullOrBlank()
            if (overlay || (tvCard && d[RailOption.CardGradient]==1)) {
                // Gradient scrim for readability — matching NuvioTV Modern Home style
                if(!tvCard || d[RailOption.CardGradient]!=2) Box(
                    modifier = Modifier
                        .matchParentSize()
                        .drawWithCache {
                            val gradient = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.58f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.75f)
                                )
                            )
                            onDrawBehind { drawRect(gradient) }
                        }
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = NuvioTokens.Space.s10, vertical = NuvioTokens.Space.s10),
                ) {
                    if (!bottomLeftLogoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = bottomLeftLogoUrl,
                            contentDescription = stringResource(Res.string.poster_logo_content_description, title),
                            modifier = Modifier
                                .width(catalogLogoOverlaySize.width)
                                .height(catalogLogoOverlaySize.height),
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.CenterStart,
                        )
                    } else {
                        Text(
                            text = bottomLeftText.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = catalogLogoOverlaySize.textMaxWidth),
                        )
                    }
                }
            }

            if(!tvCard) NuvioPosterWatchedOverlay(isWatched = isWatched, isInLibrary = isInLibrary)
            else if((isWatched && d[RailOption.CardWatched]==0) || isInLibrary) {
                val label=listOfNotNull("✓".takeIf { isWatched && d[RailOption.CardWatched]==0 }, "+".takeIf { isInLibrary }).joinToString(" ")
                Text(label,Modifier.align(badgeEdge).padding(6.dp)
                    .background(d.paint(RailOption.CardBadgeFill, Color(0xCC07070A)),RoundedCornerShape(6.dp))
                    .padding(horizontal=6.dp,vertical=2.dp),color=d.paint(RailOption.CardBadgeInk,Color.White),
                    style=MaterialTheme.typography.labelMedium)
            }
            if(sample==2 && d[RailOption.CardScore]==0)
                Text("★ 8.6",Modifier.align(Alignment.TopStart).padding(6.dp)
                    .background(Color(0xCC0D0C18),RoundedCornerShape(6.dp)).padding(4.dp),
                    color=Color.White,style=MaterialTheme.typography.labelSmall)
            val ratingItem = com.nuvio.app.LocalShieldRatingItem.current
            if (tvCard && ratingItem != null && d[RailOption.CardScore]==0) {
                val nav = com.nuvio.app.LocalShieldTargets.current
                val meta = when {
                    !ring -> null
                    nav != null && nav.currentTab == com.nuvio.app.AppScreenTab.Home && nav.bannerEnabled ->
                        nav.bannerRating?.takeIf { it.first == ratingItem.type + ":" + ratingItem.id }?.second
                    else -> com.nuvio.app.shieldMetadata(ratingItem.type, ratingItem.id, ratingItem.imdbRating)
                }
                com.nuvio.app.features.details.components.ShieldRatings(
                    ratingItem, meta, Modifier.align(if(badgeEdge==Alignment.TopStart && (isWatched || isInLibrary)) Alignment.TopEnd else Alignment.TopStart).padding(5.dp), compact = true,
                )
            }
        }
        if (shouldShowTitleBelow) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = d.paint(RailOption.CardLabel,if (ring) MaterialTheme.colorScheme.primary else tokens.colors.textPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!detailLine.isNullOrBlank() && (!tvCard || d[RailOption.CardYear]==0)) {
                Text(
                    text = detailLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Box(modifier = Modifier.height(NuvioTokens.Space.none))
            }
        } else {
            Box(modifier = Modifier.height(NuvioTokens.Space.none))
        }
    }
}

@Composable
internal fun NuvioShelfSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    onViewAllClick: (() -> Unit)? = null,
    viewAllPillSize: NuvioViewAllPillSize = NuvioViewAllPillSize.Default,
) {
    val tokens = MaterialTheme.nuvio
    val showAccent = rememberShowCatalogAccentEnabled()
    val d=LocalShieldStyle.current
    val home=LocalHomeShelves.current
    if(home && d[RailOption.HomeHeading]==1 && onViewAllClick==null) return
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(tokens.spacing.controlGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if(home && d[RailOption.HomeHeading]==1) "" else title,
                modifier = Modifier.weight(1f),
                style = if(home && d[RailOption.HomeHeadingSize]!=0) MaterialTheme.typography.titleLarge.copy(
                    fontSize=listOf(20,16,20,24)[d[RailOption.HomeHeadingSize]].sp) else MaterialTheme.typography.titleLarge,
                color = if(home) d.paint(RailOption.HomeHeadingInk,tokens.colors.textPrimary) else tokens.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val viewAllPlaceholderModifier = if (onViewAllClick == null) {
                Modifier
                    .alpha(0f)
                    .clearAndSetSemantics { }
            } else {
                Modifier
            }
            NuvioViewAllPill(
                onClick = onViewAllClick,
                size = viewAllPillSize,
                modifier = viewAllPlaceholderModifier,
            )
        }
        val line=if(!home) showAccent else when(d[RailOption.HomeLine]) {
            1 -> true
            2 -> false
            else -> showAccent
        }
        if (line && (!home || d[RailOption.HomeHeading]==0)) {
            val width=if(!home) Modifier.width(60.dp) else if(d[RailOption.HomeLineWidth]==5) Modifier.fillMaxWidth()
                else Modifier.width(d.steps(RailOption.HomeLineWidth).dp)
            val brush=if(home && RailOption.HomeLineInk.ordinal in d.colors)
                androidx.compose.ui.graphics.SolidColor(d.paint(RailOption.HomeLineInk,MaterialTheme.colorScheme.primary))
                else MaterialTheme.themePalette.accentBrush()
            Box(
                modifier = Modifier
                    .padding(top = NuvioTokens.Space.s6)
                    .then(width)
                    .height(if(home) d.steps(RailOption.HomeLineHeight).dp else NuvioTokens.Space.s4)
                    .background(brush = brush, shape = if(home && d[RailOption.HomeLineStyle]==1) androidx.compose.ui.graphics.RectangleShape else tokens.shapes.chip),
            )
        }
    }
}

@Composable
private fun NuvioViewAllPill(
    onClick: (() -> Unit)?,
    size: NuvioViewAllPillSize,
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.nuvio
    val actionSize = if (size == NuvioViewAllPillSize.Compact) NuvioTokens.Space.s32 else NuvioTokens.Space.s40
    val iconSize = if (size == NuvioViewAllPillSize.Compact) NuvioTokens.Icon.sm else tokens.icons.md
    val viewAllText = stringResource(Res.string.home_view_all)

    Box(
        modifier = modifier
            .size(actionSize)
            .background(
                color = tokens.colors.surface,
                shape = RoundedCornerShape(NuvioTokens.Radius.xl),
            )
            .then(if (onClick != null) Modifier.tvControl().clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = viewAllText,
            tint = tokens.colors.textMuted,
            modifier = Modifier.size(iconSize),
        )
    }
}

internal val NuvioPosterShape.aspectRatio: Float
    get() = when (this) {
        NuvioPosterShape.Poster -> 0.675f
        NuvioPosterShape.Square -> 1f
        NuvioPosterShape.Landscape -> PosterLandscapeAspectRatio
    }

private data class CatalogLogoOverlaySize(
    val width: Dp,
    val height: Dp,
    val textMaxWidth: Dp,
)

private fun catalogLogoOverlaySize(
    basePosterWidthDp: Int,
    shape: NuvioPosterShape,
): CatalogLogoOverlaySize =
    if (shape == NuvioPosterShape.Landscape) {
        when {
            basePosterWidthDp <= 108 -> CatalogLogoOverlaySize(width = 92.dp, height = 24.dp, textMaxWidth = 120.dp)
            basePosterWidthDp <= 120 -> CatalogLogoOverlaySize(width = 104.dp, height = 28.dp, textMaxWidth = 132.dp)
            basePosterWidthDp <= 132 -> CatalogLogoOverlaySize(width = 116.dp, height = 30.dp, textMaxWidth = 144.dp)
            else -> CatalogLogoOverlaySize(width = 128.dp, height = 34.dp, textMaxWidth = 156.dp)
        }
    } else {
        when {
            basePosterWidthDp <= 108 -> CatalogLogoOverlaySize(width = 72.dp, height = 18.dp, textMaxWidth = 92.dp)
            basePosterWidthDp <= 120 -> CatalogLogoOverlaySize(width = 80.dp, height = 20.dp, textMaxWidth = 104.dp)
            basePosterWidthDp <= 132 -> CatalogLogoOverlaySize(width = 88.dp, height = 22.dp, textMaxWidth = 112.dp)
            else -> CatalogLogoOverlaySize(width = 96.dp, height = 24.dp, textMaxWidth = 124.dp)
        }
    }

internal fun NuvioPosterShape.cardWidth(basePosterWidthDp: Int): Dp =
    when (this) {
        NuvioPosterShape.Poster -> basePosterWidthDp.dp
        NuvioPosterShape.Square -> basePosterWidthDp.dp
        NuvioPosterShape.Landscape -> landscapePosterWidth(basePosterWidthDp)
    }
