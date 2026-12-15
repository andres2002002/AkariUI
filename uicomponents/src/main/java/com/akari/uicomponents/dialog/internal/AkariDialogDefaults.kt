package com.akari.uicomponents.dialog.internal


import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.akari.uicomponents.dialog.AkariDialogBehavior
import com.akari.uicomponents.dialog.AkariDialogSpec
import com.akari.uicomponents.dialog.AkariDialogStyle
import com.akari.uicomponents.dialog.AkariMessageStyle
import com.akari.uicomponents.dialog.AkariTextSource
import com.akari.uicomponents.dialog.AkariVariant

/**
 * Valores del estilo ya resueltos: lo que el usuario no definió se completa
 * con el MaterialTheme VIGENTE al dibujar, así un cambio de tema se refleja solo.
 * Solo incluye lo que depende del tema; el resto del estilo se lee directo de [AkariDialogStyle].
 */
@Immutable
internal data class AkariResolvedDialogStyle(
    val shape: Shape,
    val containerColor: Color,
    val contentColor: Color,
    val elevation: Dp,
    val contentPadding: PaddingValues,
    val titleStyle: TextStyle,
    val messageStyle: TextStyle,
    val textAlign: TextAlign,
    val actionTextStyle: TextStyle,
    val actionContentPadding: PaddingValues
)
 
@Immutable
internal data class AkariResolvedVariantStyle(
    val icon: ImageVector?,
    val tint: Color,
    val contentDescription: AkariTextSource?
)
 
/** Comportamiento final de cierre para un diálogo concreto. */
@Immutable
internal data class AkariResolvedBehavior(
    val dismissOnBackPress: Boolean,
    val dismissOnClickOutside: Boolean
)
 
@Composable
internal fun AkariDialogStyle.resolved(): AkariResolvedDialogStyle {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    return AkariResolvedDialogStyle(
        shape = shape ?: MaterialTheme.shapes.extraLarge,
        containerColor = if (containerColor.isSpecified) containerColor else colors.surfaceContainerHigh,
        contentColor = if (contentColor.isSpecified) contentColor else colors.onSurface,
        elevation = if (elevation.isSpecified) elevation else 6.dp,
        contentPadding = contentPadding ?: PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        titleStyle = titleStyle ?: typography.titleLarge,
        messageStyle = messageStyle
            ?: typography.bodyMedium.copy(color = colors.onSurfaceVariant),
        textAlign = textAlign ?: TextAlign.Center,
        actionTextStyle = actionTextStyle ?: typography.labelLarge,
        actionContentPadding = actionContentPadding
            ?: PaddingValues(horizontal = 20.dp, vertical = 10.dp)
    )
}
 
/**
 * Icono y color de una variante: lo definido en `variantStyles` manda;
 * lo que falte se completa con el icono de fábrica y un color del tema.
 * Las variantes sin estilo propio (Custom) se dibujan como Info.
 */
@Composable
internal fun AkariDialogStyle.resolveVariant(variant: AkariVariant): AkariResolvedVariantStyle {
    val custom = variantStyles[variant.key]
    val colors = MaterialTheme.colorScheme
    val defaultTint = when (variant) {
        AkariVariant.Error -> colors.error
        AkariVariant.Warning -> colors.secondary
        AkariVariant.Success -> colors.tertiary
        else -> colors.primary
    }
    return AkariResolvedVariantStyle(
        icon = custom?.icon ?: AkariDialogIcons.forVariant(variant),
        tint = custom?.iconTint?.takeIf { it.isSpecified } ?: defaultTint,
        contentDescription = custom?.contentDescription
    )
}
 
/** Apariencia final de UN mensaje: la de su tag sobre la de por defecto. */
@Immutable
internal data class AkariResolvedMessage(
    val textStyle: TextStyle,
    val textAlign: TextAlign,
    val spacingBefore: Dp
)
 
/**
 * Resuelve cómo se dibuja un mensaje. Sin tag, o con una tag que la config no conoce, se usa
 * el estilo por defecto. Con tag conocida, su textStyle se mezcla sobre el de por defecto y
 * lo que no defina (alineación, espacio) se hereda.
 */
internal fun AkariResolvedDialogStyle.forMessage(
    tags: Map<String, AkariMessageStyle>,
    tag: String?,
    defaultSpacing: Dp
): AkariResolvedMessage {
    val custom = tag?.let { tags[it] }
    return AkariResolvedMessage(
        textStyle = custom?.textStyle?.let { messageStyle.merge(it) } ?: messageStyle,
        textAlign = custom?.textAlign ?: textAlign,
        spacingBefore = custom?.spacingBefore?.takeIf { it.isSpecified } ?: defaultSpacing
    )
}
 
/**
 * Decide si el diálogo se puede cerrar con atrás / tocando fuera. Prioridad:
 *  1. `spec.behaviorOverride` (si no es null).
 *  2. La variante: si no es descartable por defecto (Loading), no se cierra.
 *  3. La config global.
 */
internal fun AkariDialogBehavior.resolveFor(spec: AkariDialogSpec): AkariResolvedBehavior {
    val variantAllowsDismiss = spec.variant.dismissibleByDefault
    return AkariResolvedBehavior(
        dismissOnBackPress = spec.behaviorOverride.dismissOnBackPress
            ?: (variantAllowsDismiss && dismissOnBackPress),
        dismissOnClickOutside = spec.behaviorOverride.dismissOnClickOutside
            ?: (variantAllowsDismiss && dismissOnClickOutside)
    )
}
