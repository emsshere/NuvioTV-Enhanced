package com.nuvio.app.core.ui

import com.nuvio.app.dialogSurface
import com.nuvio.app.RailOption
import com.nuvio.app.LocalShieldStyle

import com.nuvio.app.shieldMenuKeys
import com.nuvio.app.tvControl
import com.nuvio.app.tvPanel
import com.nuvio.app.tvPassive

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.nuvio.app.core.ui.background.appGlassBackdrop
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

enum class DialogButtonStyle {
    Primary,
    Secondary,
    Destructive,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogSurface(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = !com.nuvio.app.LocalShieldNavigation.current && com.nuvio.app.LocalShieldSettings.current == null),
    scrollContent: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    val design = LocalShieldStyle.current
    val settings = com.nuvio.app.LocalShieldSettings.current != null
    val styled= settings || com.nuvio.app.LocalShieldNavigation.current
    BasicAlertDialog(onDismissRequest = onDismissRequest, properties = properties) {
        RefreshPopupWindowSize()
        // Popup rows have their own focus history and cannot jump to the underlying rail.
        val modalGroup = androidx.compose.runtime.remember(settings) {
            if (settings) com.nuvio.app.ShieldSettingsTargets() else null
        }
        androidx.compose.runtime.CompositionLocalProvider(com.nuvio.app.LocalShieldSettings provides modalGroup) {
            val popupShape = if(!styled || design[RailOption.Popup]==0) tokens.shapes.dialog else
                androidx.compose.foundation.shape.RoundedCornerShape(listOf(0,0,14,30)[design[RailOption.Popup]].dp)
            Surface(
                modifier = modifier
                    .then(if (styled) Modifier.padding(vertical = 16.dp).widthIn(max = listOf(556,480,680)[design[RailOption.PopupWidth]].dp).fillMaxWidth()
                        else Modifier.fillMaxWidth().widthIn(max = tokens.components.dialogMaxWidth))
                    .appGlassBackdrop(popupShape),
                shape = popupShape,
                color = if(styled) design.dialogSurface(tokens.colors.surfaceDialog) else tokens.colors.surfaceDialog,
                contentColor = tokens.colors.textPrimary,
                border = if (styled) {
                    when(design[RailOption.PopupBorder]) {
                        1 -> BorderStroke(tokens.borders.thin, SurfaceEdge)
                        2 -> BorderStroke(2.dp,tokens.colors.accent)
                        3 -> null
                        else -> BorderStroke(tokens.borders.thin, tokens.colors.accent.copy(alpha = 0.52f))
                    }
                } else {
                    BorderStroke(tokens.borders.thin, SurfaceEdge)
                },
            ) {
                Column(
                    modifier = Modifier
                        .shieldMenuKeys().tvPanel().then(if (scrollContent) Modifier.tvPassive().verticalScroll(rememberScrollState()) else Modifier)
                        .padding(tokens.spacing.dialogPadding),
                    verticalArrangement = Arrangement.spacedBy(tokens.spacing.listGap),
                ) {
                    if (title != null) {
                        if (settings) Spacer(Modifier.size(42.dp, 3.dp).background(tokens.colors.accent))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.colors.textPrimary,
                        )
                    }
                    if (message != null) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.colors.textSecondary,
                        )
                    }
                    content()
                }
            }
        }
    }
}

@Composable
fun DialogButtons(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        content = content,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = NuvioTokens.Space.s8),
    ) { measurables, constraints ->
        val gap = NuvioTokens.Space.s10.roundToPx()
        val width = constraints.maxWidth
        val totalGap = gap * (measurables.size - 1).coerceAtLeast(0)
        val itemWidth = (width - totalGap) / measurables.size.coerceAtLeast(1)
        if (measurables.all { it.maxIntrinsicWidth(constraints.maxHeight) <= itemWidth }) {
            val placeables = measurables.map { it.measure(Constraints.fixedWidth(itemWidth)) }
            layout(width, placeables.maxOfOrNull { it.height } ?: 0) {
                placeables.forEachIndexed { index, placeable ->
                    placeable.placeRelative(index * (itemWidth + gap), 0)
                }
            }
        } else {
            val placeables = measurables.map { it.measure(Constraints.fixedWidth(width)) }.asReversed()
            layout(width, placeables.sumOf { it.height } + totalGap) {
                var y = 0
                placeables.forEach { placeable ->
                    placeable.placeRelative(0, y)
                    y += placeable.height + gap
                }
            }
        }
    }
}

@Composable
fun DialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: DialogButtonStyle = DialogButtonStyle.Secondary,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val tokens = MaterialTheme.nuvio
    val containerColor = when (style) {
        DialogButtonStyle.Primary -> tokens.colors.accent
        DialogButtonStyle.Secondary -> tokens.colors.textPrimary.copy(alpha = tokens.opacity.hover)
        DialogButtonStyle.Destructive -> tokens.colors.danger
    }
    val contentColor = if (style == DialogButtonStyle.Secondary) tokens.colors.textPrimary else tokens.colors.onAccent
    Button(
        onClick = onClick,
        modifier = modifier.tvControl().heightIn(min = NuvioTokens.Space.s48),
        enabled = enabled && !loading,
        shape = tokens.shapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = containerColor.alpha * tokens.opacity.disabled),
            disabledContentColor = contentColor.copy(alpha = tokens.opacity.disabled),
        ),
        contentPadding = PaddingValues(horizontal = NuvioTokens.Space.s16),
    ) {
        if (loading) {
            NuvioLoadingIndicator(
                modifier = Modifier.size(tokens.icons.sm),
                color = contentColor,
            )
            Spacer(modifier = Modifier.width(NuvioTokens.Space.s8))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DialogOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    role: Role = Role.RadioButton,
    leading: (@Composable () -> Unit)? = null,
) {
    val tokens = MaterialTheme.nuvio
    Row(
        modifier = modifier.tvControl()
            .heightIn(min = 48.dp)
            .fillMaxWidth()
            .clip(tokens.shapes.compactCard)
            .background(
                if (selected) {
                    tokens.colors.accent.copy(alpha = tokens.opacity.selected)
                } else {
                    tokens.colors.textPrimary.copy(alpha = tokens.opacity.subtle)
                },
            )
            .selectable(selected = selected, enabled = enabled, role = role, onClick = onClick)
            .padding(horizontal = NuvioTokens.Space.s14, vertical = NuvioTokens.Space.s12),
        horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s2),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else null,
                color = if (enabled) tokens.colors.textPrimary else tokens.colors.textDisabled,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.colors.textMuted,
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = tokens.colors.accent,
                modifier = Modifier.size(tokens.icons.md),
            )
        }
    }
}
