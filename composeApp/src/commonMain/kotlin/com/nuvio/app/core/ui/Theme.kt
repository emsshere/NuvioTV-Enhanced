package com.nuvio.app.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Typography
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import com.nuvio.app.LocalShieldStyle
import com.nuvio.app.RailOption
import com.nuvio.app.paint
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.jetbrains_sans_bold
import nuvio.composeapp.generated.resources.jetbrains_sans_regular
import nuvio.composeapp.generated.resources.jetbrains_sans_semibold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Font

val LocalAppTheme = staticCompositionLocalOf { AppTheme.WHITE }
val LocalThemePalette = staticCompositionLocalOf { ThemeColors.White }

val MaterialTheme.themePalette: ThemeColorPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalThemePalette.current

val MaterialTheme.appTheme: AppTheme
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTheme.current

private fun contentColorFor(background: Color): Color =
    if (background.luminance() > 0.5f) Color(0xFF111111) else Color(0xFFF5F7F8)

private fun buildColorScheme(palette: ThemeColorPalette, amoled: Boolean = false) = darkColorScheme(
    primary = palette.secondary,
    onPrimary = palette.onSecondary,
    primaryContainer = palette.focusBackground,
    onPrimaryContainer = contentColorFor(palette.focusBackground),
    secondary = palette.secondaryVariant,
    onSecondary = palette.onSecondaryVariant,
    background = if (amoled) Color.Black else palette.background,
    onBackground = Color(0xFFF5F7F8),
    surface = palette.backgroundElevated,
    onSurface = Color(0xFFF5F7F8),
    surfaceVariant = palette.backgroundCard,
    onSurfaceVariant = Color(0xFF969CA3),
    outline = Color(0xFF252A2A),
    error = Color(0xFFE36A8A),
    onError = Color(0xFFFCE5EC),
)

private val JetBrainsSans: FontFamily
    @Composable
    get() = LocalCustomAppFontFamily.current ?: FontFamily(
        Font(Res.font.jetbrains_sans_bold, FontWeight.Bold, FontStyle.Normal),
        Font(Res.font.jetbrains_sans_semibold, FontWeight.SemiBold, FontStyle.Normal),
        Font(Res.font.jetbrains_sans_regular, FontWeight.Normal, FontStyle.Normal),
    )

private val NuvioTypography: Typography
    @Composable
    get() {
        val defaults = Typography()
        return Typography(
        displayLarge = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.pageDisplay,
            lineHeight = NuvioTokens.LineHeight.pageDisplay,
            fontWeight = FontWeight.Bold,
            letterSpacing = NuvioTokens.LetterSpacing.pageDisplay,
        ),
        displayMedium = defaults.displayMedium.copy(fontFamily = JetBrainsSans),
        displaySmall = defaults.displaySmall.copy(fontFamily = JetBrainsSans),
        headlineLarge = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.headline,
            lineHeight = NuvioTokens.LineHeight.headline,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = NuvioTokens.LetterSpacing.headline,
        ),
        headlineMedium = defaults.headlineMedium.copy(fontFamily = JetBrainsSans),
        headlineSmall = defaults.headlineSmall.copy(fontFamily = JetBrainsSans),
        titleLarge = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.titleSm,
            lineHeight = NuvioTokens.LineHeight.materialTitleLarge,
            fontWeight = FontWeight.SemiBold,
        ),
        titleMedium = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.bodyLg,
            lineHeight = NuvioTokens.LineHeight.bodyMd,
            fontWeight = FontWeight.SemiBold,
        ),
        titleSmall = defaults.titleSmall.copy(fontFamily = JetBrainsSans),
        bodyLarge = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.bodyApp,
            lineHeight = NuvioTokens.LineHeight.bodyApp,
            fontWeight = FontWeight.Normal,
        ),
        bodyMedium = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.bodyMd,
            lineHeight = NuvioTokens.LineHeight.bodyMd,
            fontWeight = FontWeight.Normal,
        ),
        bodySmall = defaults.bodySmall.copy(fontFamily = JetBrainsSans),
        labelLarge = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.bodyMd,
            lineHeight = NuvioTokens.LineHeight.bodySm,
            fontWeight = FontWeight.SemiBold,
        ),
        labelSmall = defaults.labelSmall.copy(fontFamily = JetBrainsSans),
        labelMedium = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.labelSm,
            lineHeight = NuvioTokens.LineHeight.labelXs,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = NuvioTokens.LetterSpacing.label,
        ),
        )
    }

private val NuvioTypeTokens: NuvioTypeScale
    @Composable
    get() = NuvioTypeScale(
        labelXs = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.labelXs,
            lineHeight = NuvioTokens.LineHeight.labelXs,
            fontWeight = FontWeight.SemiBold,
        ),
        labelSm = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.labelSm,
            lineHeight = NuvioTokens.LineHeight.labelSm,
            fontWeight = FontWeight.SemiBold,
        ),
        bodySm = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.bodySm,
            lineHeight = NuvioTokens.LineHeight.bodySm,
            fontWeight = FontWeight.Normal,
        ),
        bodyMd = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.bodyMd,
            lineHeight = NuvioTokens.LineHeight.bodyMd,
            fontWeight = FontWeight.Normal,
        ),
        bodyLg = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.bodyLg,
            lineHeight = NuvioTokens.LineHeight.bodyLg,
            fontWeight = FontWeight.Normal,
        ),
        titleSm = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.titleSm,
            lineHeight = NuvioTokens.LineHeight.titleSm,
            fontWeight = FontWeight.SemiBold,
        ),
        titleMd = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.titleMd,
            lineHeight = NuvioTokens.LineHeight.titleMd,
            fontWeight = FontWeight.SemiBold,
        ),
        titleLg = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.titleLg,
            lineHeight = NuvioTokens.LineHeight.titleLg,
            fontWeight = FontWeight.SemiBold,
        ),
        displaySm = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.displaySm,
            lineHeight = NuvioTokens.LineHeight.displaySm,
            fontWeight = FontWeight.Bold,
        ),
        displayMd = TextStyle(
            fontFamily = JetBrainsSans,
            fontSize = NuvioTokens.Type.displayMd,
            lineHeight = NuvioTokens.LineHeight.displayMd,
            fontWeight = FontWeight.Bold,
        ),
    )

private val NuvioRippleConfiguration = RippleConfiguration(
    color = Color.Black,
)

@Composable
fun NuvioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appTheme: AppTheme = AppTheme.WHITE,
    amoled: Boolean = false,
    customThemeColors: CustomThemeColors = CustomThemeColors.Default,
    content: @Composable () -> Unit,
) {
    val fontRevision by AppFont.revision.collectAsState()
    val customFont by produceState<FontFamily?>(null, fontRevision) {
        value = withContext(Dispatchers.Default) { AppFont.loadFamily() }
    }
    CompositionLocalProvider(LocalCustomAppFontFamily provides customFont) {
        NuvioThemeContent(
            darkTheme = darkTheme,
            appTheme = appTheme,
            amoled = amoled,
            customThemeColors = customThemeColors,
            content = content,
        )
    }
}

@Composable
private fun NuvioThemeContent(
    darkTheme: Boolean,
    appTheme: AppTheme,
    amoled: Boolean,
    customThemeColors: CustomThemeColors,
    content: @Composable () -> Unit,
) {
    val palette = remember(appTheme, customThemeColors) {
        ThemeColors.getColorPalette(appTheme, customThemeColors)
    }
    val design=LocalShieldStyle.current
    val original=remember(palette,amoled) { buildColorScheme(palette,amoled) }
    val colorScheme=remember(original,design.colors,amoled) { original.copy(
        primary=design.paint(RailOption.PaintAccent,original.primary),onPrimary=design.paint(RailOption.PaintOnAccent,original.onPrimary),
        surface=design.paint(RailOption.PaintSurface,original.surface),onSurface=design.paint(RailOption.PaintTextPrimary,original.onSurface),
        onBackground=design.paint(RailOption.PaintTextPrimary,original.onBackground),
        onSurfaceVariant=design.paint(RailOption.PaintTextMuted,original.onSurfaceVariant),
        surfaceVariant=design.paint(RailOption.PaintSurfaceCard,original.surfaceVariant),
        background=design.paint(if(amoled) RailOption.PaintBackgroundAmoled else RailOption.PaintBackground,original.background),
        outline=design.paint(RailOption.PaintBorderDefault,original.outline),error=design.paint(RailOption.PaintDanger,original.error)) }
    val tokens=remember(palette,amoled,colorScheme,design.colors) {
        val t=defaultNuvioThemeTokens(palette, amoled = amoled, colorScheme = colorScheme)
        val c=t.colors
        t.copy(colors=c.copy(
            background=design.paint(RailOption.PaintBackground,c.background),
            backgroundAmoled=design.paint(RailOption.PaintBackgroundAmoled,c.backgroundAmoled),
            surface=design.paint(RailOption.PaintSurface,c.surface),
            surfaceElevated=design.paint(RailOption.PaintSurfaceElevated,c.surfaceElevated),
            surfaceCard=design.paint(RailOption.PaintSurfaceCard,c.surfaceCard),
            surfaceSheet=design.paint(RailOption.PaintSurfaceSheet,c.surfaceSheet),
            surfaceDialog=design.paint(RailOption.PaintSurfaceDialog,c.surfaceDialog),
            surfacePopover=design.paint(RailOption.PaintSurfacePopover,c.surfacePopover),
            nativeChrome=design.paint(RailOption.PaintNativeChrome,c.nativeChrome),
            textPrimary=design.paint(RailOption.PaintTextPrimary,c.textPrimary),
            textSecondary=design.paint(RailOption.PaintTextSecondary,c.textSecondary),
            textMuted=design.paint(RailOption.PaintTextMuted,c.textMuted),
            textDisabled=design.paint(RailOption.PaintTextDisabled,c.textDisabled),
            textInverse=design.paint(RailOption.PaintTextInverse,c.textInverse),
            accent=design.paint(RailOption.PaintAccent,c.accent),
            accentStrong=design.paint(RailOption.PaintAccentStrong,c.accentStrong),
            onAccent=design.paint(RailOption.PaintOnAccent,c.onAccent),
            focusRing=design.paint(RailOption.PaintFocusRing,c.focusRing),
            focusBackground=design.paint(RailOption.PaintFocusBackground,c.focusBackground),
            borderSubtle=design.paint(RailOption.PaintBorderSubtle,c.borderSubtle),
            borderDefault=design.paint(RailOption.PaintBorderDefault,c.borderDefault),
            borderStrong=design.paint(RailOption.PaintBorderStrong,c.borderStrong),
            borderFocus=design.paint(RailOption.PaintBorderFocus,c.borderFocus),
            borderSelected=design.paint(RailOption.PaintBorderSelected,c.borderSelected),
            success=design.paint(RailOption.PaintSuccess,c.success),
            warning=design.paint(RailOption.PaintWarning,c.warning),
            danger=design.paint(RailOption.PaintDanger,c.danger),
            info=design.paint(RailOption.PaintInfo,c.info),
            neutral=design.paint(RailOption.PaintNeutral,c.neutral),
            overlayScrim=design.paint(RailOption.PaintOverlayScrim,c.overlayScrim),
            overlayHover=design.paint(RailOption.PaintOverlayHover,c.overlayHover),
            overlayPressed=design.paint(RailOption.PaintOverlayPressed,c.overlayPressed),
            overlaySelected=design.paint(RailOption.PaintOverlaySelected,c.overlaySelected),
            overlayDisabled=design.paint(RailOption.PaintOverlayDisabled,c.overlayDisabled),
            shimmer=design.paint(RailOption.PaintShimmer,c.shimmer),
            skeleton=design.paint(RailOption.PaintSkeleton,c.skeleton),
            playerControlsBackground=design.paint(RailOption.PaintPlayerControlsBackground,c.playerControlsBackground),
            playerControlsForeground=design.paint(RailOption.PaintPlayerControlsForeground,c.playerControlsForeground),
            playerTimelineTrack=design.paint(RailOption.PaintPlayerTimelineTrack,c.playerTimelineTrack),
            playerTimelineFill=design.paint(RailOption.PaintPlayerTimelineFill,c.playerTimelineFill),
            playerSubtitlePreview=design.paint(RailOption.PaintPlayerSubtitlePreview,c.playerSubtitlePreview),
            playerBuffering=design.paint(RailOption.PaintPlayerBuffering,c.playerBuffering),
            parentalGuide=design.paint(RailOption.PaintParentalGuide,c.parentalGuide),
        ))
    }

    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = 1f,
        ),
        LocalNuvioThemeTokens provides tokens,
        LocalNuvioTypeScale provides NuvioTypeTokens,
        LocalRippleConfiguration provides NuvioRippleConfiguration,
        LocalAppTheme provides appTheme,
        LocalThemePalette provides palette,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NuvioTypography,
        ) {
            SharedCardStylesProvider {
                SkeletonAnimationProvider(content = content)
            }
        }
    }
}
