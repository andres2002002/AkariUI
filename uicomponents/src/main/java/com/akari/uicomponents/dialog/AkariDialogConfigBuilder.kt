package com.akari.uicomponents.dialog

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp

/** Evita que un bloque del DSL llame por error a funciones de un bloque exterior. */
@DslMarker
annotation class AkariDialogDsl

/**
 * Crea una config con el DSL. Úsala fuera de composición (por ejemplo, un valor global).
 *
 * ```
 * val config = akariDialogConfig {
 *     slots { title = { Text(it.asString(), fontWeight = FontWeight.Bold) } }
 *     style {
 *         shape = RoundedCornerShape(12.dp)
 *         iconPlacement = AkariIconPlacement.Inline
 *         variant(AkariVariant.Warning) { iconTint = Color(0xFFF9A825) }
 *     }
 *     behavior { dismissOnClickOutside = false }
 * }
 * ```
 */
fun akariDialogConfig(block: AkariDialogConfigBuilder.() -> Unit): AkariDialogConfig =
    AkariDialogConfigBuilder().apply(block).build()

/**
 * Igual que [akariDialogConfig] pero recordada en la composición.
 * Si dentro del bloque usas valores que pueden cambiar (por ejemplo, del tema),
 * pásalos en [keys] para que la config se reconstruya cuando cambien.
 */
@Composable
fun rememberAkariDialogConfig(
    vararg keys: Any?,
    block: AkariDialogConfigBuilder.() -> Unit
): AkariDialogConfig = remember(*keys) { akariDialogConfig(block) }

@AkariDialogDsl
class AkariDialogConfigBuilder {
    private val slotsBuilder = AkariDialogSlotsBuilder()
    private val styleBuilder = AkariDialogStyleBuilder()
    private val behaviorBuilder = AkariDialogBehaviorBuilder()

    fun slots(block: AkariDialogSlotsBuilder.() -> Unit) {
        slotsBuilder.apply(block)
    }

    fun style(block: AkariDialogStyleBuilder.() -> Unit) {
        styleBuilder.apply(block)
    }

    fun behavior(block: AkariDialogBehaviorBuilder.() -> Unit) {
        behaviorBuilder.apply(block)
    }

    internal fun build() = AkariDialogConfig(
        slots = slotsBuilder.build(),
        style = styleBuilder.build(),
        behavior = behaviorBuilder.build()
    )
}

@AkariDialogDsl
class AkariDialogSlotsBuilder {
    var container: AkariContainerSlot? = null
    var icon: AkariIconSlot? = null
    var title: AkariTextSlot? = null
    var message: AkariMessageSlot? = null
    var extraContent: AkariExtraContentSlot? = null
    var actions: AkariActionsSlot? = null
    var actionContent: AkariActionContentSlot? = null

    internal fun build() = AkariDialogSlots(
        container = container,
        icon = icon,
        title = title,
        message = message,
        extraContent = extraContent,
        actions = actions,
        actionContent = actionContent
    )
}

@AkariDialogDsl
class AkariDialogStyleBuilder {
    private val defaults = AkariDialogStyle()

    // Contenedor
    var shape: Shape? = defaults.shape
    var containerColor: Color = defaults.containerColor
    var contentColor: Color = defaults.contentColor
    var elevation: Dp = defaults.elevation
    var contentPadding: PaddingValues? = defaults.contentPadding

    // Tamaño
    var horizontalMargin: Dp = defaults.horizontalMargin
    var minWidth: Dp = defaults.minWidth
    var maxWidth: Dp = defaults.maxWidth
    var maxHeight: Dp = defaults.maxHeight

    // Textos
    var titleStyle: TextStyle? = defaults.titleStyle
    var messageStyle: TextStyle? = defaults.messageStyle
    var textAlign: TextAlign? = defaults.textAlign
    var titleSpacing: Dp = defaults.titleSpacing
    var actionsSpacing: Dp = defaults.actionsSpacing

    // Icono
    var iconPlacement: AkariIconPlacement = defaults.iconPlacement
    var iconSize: Dp = defaults.iconSize
    var iconOverlap: Float = defaults.iconOverlap

    // Acciones
    var actionsLayout: AkariActionsLayout = defaults.actionsLayout
    var actionSpacing: Dp = defaults.actionSpacing
    var actionTextStyle: TextStyle? = defaults.actionTextStyle
    var actionContentPadding: PaddingValues? = defaults.actionContentPadding

    private val variantStyles = mutableMapOf<String, AkariVariantStyle>()
    private val messageTags = mutableMapOf<String, AkariMessageStyle>()
    private val customActionStyles = mutableMapOf<String, AkariCustomActionStyle>()

    /** Define la apariencia de una variante (de fábrica o propia). */
    fun variant(variant: AkariVariant, block: AkariVariantStyleBuilder.() -> Unit) {
        variantStyles[variant.key] = AkariVariantStyleBuilder().apply(block).build()
    }

    /**
     * Define el estilo de los mensajes con la tag [tag] (`message("...", tag = "clave")`).
     * Lo que no definas se hereda del estilo por defecto de los mensajes.
     */
    fun messageTag(tag: String, block: AkariMessageStyleBuilder.() -> Unit) {
        messageTags[tag] = AkariMessageStyleBuilder().apply(block).build()
    }

    /** Define el estilo de las acciones con `AkariActionStyle.Custom(key)`. */
    fun customAction(key: String, block: AkariCustomActionStyleBuilder.() -> Unit) {
        customActionStyles[key] = AkariCustomActionStyleBuilder().apply(block).build()
    }

    internal fun build() = AkariDialogStyle(
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation,
        contentPadding = contentPadding,
        horizontalMargin = horizontalMargin,
        minWidth = minWidth,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        titleStyle = titleStyle,
        messageStyle = messageStyle,
        textAlign = textAlign,
        messageTags = messageTags.toMap(),
        titleSpacing = titleSpacing,
        actionsSpacing = actionsSpacing,
        iconPlacement = iconPlacement,
        iconSize = iconSize,
        iconOverlap = iconOverlap,
        variantStyles = variantStyles.toMap(),
        actionsLayout = actionsLayout,
        actionSpacing = actionSpacing,
        actionTextStyle = actionTextStyle,
        actionContentPadding = actionContentPadding,
        customActionStyles = customActionStyles.toMap()
    )
}

@AkariDialogDsl
class AkariVariantStyleBuilder {
    var icon: ImageVector? = null
    var iconTint: Color = Color.Unspecified
    var contentDescription: AkariTextSource? = null

    internal fun build() = AkariVariantStyle(
        icon = icon,
        iconTint = iconTint,
        contentDescription = contentDescription
    )
}

@AkariDialogDsl
class AkariCustomActionStyleBuilder {
    var base: AkariActionStyle = AkariActionStyle.Filled
    var containerColor: Color = Color.Unspecified
    var contentColor: Color = Color.Unspecified
    var shape: Shape? = null
    var border: BorderStroke? = null

    internal fun build() = AkariCustomActionStyle(
        base = base,
        containerColor = containerColor,
        contentColor = contentColor,
        shape = shape,
        border = border
    )
}

@AkariDialogDsl
class AkariMessageStyleBuilder {
    var textStyle: TextStyle? = null
    var textAlign: TextAlign? = null
    var spacingBefore: Dp = Dp.Unspecified

    internal fun build() = AkariMessageStyle(
        textStyle = textStyle,
        textAlign = textAlign,
        spacingBefore = spacingBefore
    )
}

@AkariDialogDsl
class AkariDialogBehaviorBuilder {
    private val defaults = AkariDialogBehavior()

    var dismissOnBackPress: Boolean = defaults.dismissOnBackPress
    var dismissOnClickOutside: Boolean = defaults.dismissOnClickOutside
    var scrollableContent: Boolean = defaults.scrollableContent
    var enter: EnterTransition = defaults.enter
    var exit: ExitTransition = defaults.exit

    internal fun build() = AkariDialogBehavior(
        dismissOnBackPress = dismissOnBackPress,
        dismissOnClickOutside = dismissOnClickOutside,
        scrollableContent = scrollableContent,
        enter = enter,
        exit = exit
    )
}
