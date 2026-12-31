package com.nuvio.app

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal enum class RailOption(val title: String, vararg val values: String) {
    Labels("Labels", "Expand on focus", "Icons only", "Always visible"),
    Width("Width", "Standard", "Slim", "Wide"),
    Size("Icon size", "Medium", "Small", "Large"),
    Spacing("Spacing", "Standard", "Compact", "Roomy"),
    Anchor("Vertical position", "Center", "Top", "Bottom"),
    Shape("Button shape", "Pill", "Rounded", "Square"),
    Highlight("Focus", "Filled", "Outline"),
    Tint("Accent", "Use theme", "Ice", "Mint", "Lilac", "Gold", "Coral", "White"),
    Opacity("Background opacity", "100%", "85%", "65%", "40%", "0%"),
    Order("Tab order", "Default", "Home · Library · Search", "Library first", "Search first", "Settings first"),
}

internal data class ShieldStyle(private val indices: Map<RailOption, Int> = emptyMap()) {
    operator fun get(option: RailOption) = indices[option] ?: 0
    fun next(option: RailOption) = ShieldStyle(indices + (option to (this[option] + 1) % option.values.size))
    fun encode() = RailOption.entries.joinToString(",") { this[it].toString() }
    val pinned get() = this[RailOption.Labels] == 2
    val compactWidth get() = listOf(64, 56, 76)[this[RailOption.Width]].dp
    val wideWidth get() = listOf(198, 164, 232)[this[RailOption.Width]].dp
    val inset get() = if (pinned) wideWidth else compactWidth
    fun accent(theme: Color) = when (this[RailOption.Tint]) {
        1 -> Color(0xFF81CEFF)
        2 -> Color(0xFF72EDC0)
        3 -> Color(0xFFC1A6FF)
        4 -> Color(0xFFFFD174)
        5 -> Color(0xFFFF978A)
        6 -> Color.White
        else -> theme
    }
    companion object {
        fun decode(raw: String?): ShieldStyle {
            val parts = raw.orEmpty().split(',')
            return ShieldStyle(RailOption.entries.associateWith { option ->
                parts.getOrNull(option.ordinal)?.toIntOrNull()?.takeIf { it in option.values.indices } ?: 0
            })
        }
    }
}

internal val LocalShieldStyle = compositionLocalOf { ShieldStyle() }
internal val LocalUpdateShieldStyle = compositionLocalOf<(ShieldStyle) -> Unit> { {} }

@Composable
internal fun ShieldStyleHost(read: () -> String?, write: (String) -> Unit, content: @Composable () -> Unit) {
    var style by remember { mutableStateOf(ShieldStyle.decode(read())) }
    val update: (ShieldStyle) -> Unit = remember { { next -> style = next; write(next.encode()) } }
    CompositionLocalProvider(LocalShieldStyle provides style, LocalUpdateShieldStyle provides update, content = content)
}
