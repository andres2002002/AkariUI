package com.akari.uicomponents.dialog.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import com.akari.uicomponents.dialog.AkariActionContentSlot
import com.akari.uicomponents.dialog.AkariActionStyle
import com.akari.uicomponents.dialog.AkariActionsLayout
import com.akari.uicomponents.dialog.AkariDialogAction
import com.akari.uicomponents.dialog.AkariDialogStyle

/**
 * Zona de botones por defecto. Muestra las acciones en el orden de la lista
 * (de izquierda a derecha en `Flow`, de arriba abajo en `Stacked`).
 * Si hay slot `actionContent`, cada botón lo dibuja el slot.
 */
@Composable
internal fun AkariDialogActions(
    actions: List<AkariDialogAction>,
    style: AkariDialogStyle,
    resolved: AkariResolvedDialogStyle,
    actionContent: AkariActionContentSlot?,
    onAction: (AkariDialogAction) -> Unit
) {
    val stacked = style.actionsLayout == AkariActionsLayout.Stacked

    val button: @Composable (AkariDialogAction) -> Unit = { action ->
        val onClick = { onAction(action) }
        if (actionContent != null) {
            actionContent(action, onClick)
        } else {
            AkariActionButton(
                action = action,
                style = style,
                resolved = resolved,
                onClick = onClick,
                modifier = if (stacked) Modifier.fillMaxWidth() else Modifier
            )
        }
    }

    if (stacked) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(style.actionSpacing)
        ) {
            actions.forEach { action -> key(action.id) { button(action) } }
        }
    } else {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(style.actionSpacing, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(style.actionSpacing)
        ) {
            actions.forEach { action -> key(action.id) { button(action) } }
        }
    }
}

/**
 * Un botón según el [AkariActionStyle] de la acción. Para `Custom(key)` se busca la definición
 * en `style.customActionStyles`; parte de su estilo base y aplica lo que se haya definido.
 * Un `Custom` sin definición se dibuja como `Text`.
 */
@Composable
private fun AkariActionButton(
    action: AkariDialogAction,
    style: AkariDialogStyle,
    resolved: AkariResolvedDialogStyle,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val custom = (action.style as? AkariActionStyle.Custom)
        ?.let { style.customActionStyles[it.key] }

    val kind: AkariActionStyle = when (val base = custom?.base ?: action.style) {
        AkariActionStyle.Filled, AkariActionStyle.Tonal, AkariActionStyle.Outlined -> base
        else -> AkariActionStyle.Text
    }

    val defaultContainer = when (kind) {
        AkariActionStyle.Filled -> scheme.primary
        AkariActionStyle.Tonal -> scheme.secondaryContainer
        else -> Color.Transparent
    }
    val defaultContent = when (kind) {
        AkariActionStyle.Filled -> scheme.onPrimary
        AkariActionStyle.Tonal -> scheme.onSecondaryContainer
        else -> scheme.primary
    }
    val container = custom?.containerColor?.takeIf { it.isSpecified } ?: defaultContainer
    val content = custom?.contentColor?.takeIf { it.isSpecified } ?: defaultContent
    val border = custom?.border
    val padding = resolved.actionContentPadding

    val label: @Composable RowScope.() -> Unit = {
        Text(text = action.label.asString(), style = resolved.actionTextStyle)
    }

    when (kind) {
        AkariActionStyle.Filled -> Button(
            onClick = onClick,
            modifier = modifier,
            enabled = action.enabled,
            shape = custom?.shape ?: ButtonDefaults.shape,
            colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
            border = border,
            contentPadding = padding,
            content = label
        )

        AkariActionStyle.Tonal -> FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            enabled = action.enabled,
            shape = custom?.shape ?: ButtonDefaults.filledTonalShape,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = container,
                contentColor = content
            ),
            border = border,
            contentPadding = padding,
            content = label
        )

        AkariActionStyle.Outlined -> {
            val shape = custom?.shape ?: ButtonDefaults.outlinedShape
            val colors = ButtonDefaults.outlinedButtonColors(
                containerColor = container,
                contentColor = content
            )
            // Sin borde propio se deja el borde por defecto del OutlinedButton.
            if (border != null) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = modifier,
                    enabled = action.enabled,
                    shape = shape,
                    colors = colors,
                    border = border,
                    contentPadding = padding,
                    content = label
                )
            } else {
                OutlinedButton(
                    onClick = onClick,
                    modifier = modifier,
                    enabled = action.enabled,
                    shape = shape,
                    colors = colors,
                    contentPadding = padding,
                    content = label
                )
            }
        }

        else -> TextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = action.enabled,
            shape = custom?.shape ?: ButtonDefaults.textShape,
            colors = ButtonDefaults.textButtonColors(containerColor = container, contentColor = content),
            border = border,
            contentPadding = padding,
            content = label
        )
    }
}
