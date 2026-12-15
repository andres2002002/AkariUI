package com.akari.uicomponents.dialog

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * La config describe CÓMO se ve y se comporta el diálogo. Se define una sola vez
 * (normalmente en la raíz de la app) y sirve para todos los diálogos.
 * Qué se muestra (título, mensaje, botones) lo describe AkariDialogSpec.
 *
 * Tres grupos, igual que AkariTextField:
 *  - slots:    piezas de UI que puedes reemplazar por tu propio composable.
 *  - style:    apariencia (forma, colores, tamaños, icono...).
 *  - behavior: comportamiento (cerrar con atrás, animaciones...).
 *
 * Todo lo que no definas toma su valor por defecto del MaterialTheme al dibujar.
 */

// ---------------------------------------------------------------------------------------------
// Slots
// ---------------------------------------------------------------------------------------------

/** Reemplaza la tarjeta que envuelve el contenido. Debes dibujar [content] dentro. */
typealias AkariContainerSlot = @Composable (content: @Composable () -> Unit) -> Unit

/** Reemplaza el icono de la variante. */
typealias AkariIconSlot = @Composable (variant: AkariVariant) -> Unit

/** Reemplaza el título; recibe el texto ya descrito en el spec. */
typealias AkariTextSlot = @Composable (text: AkariTextSource) -> Unit

/** Reemplaza UN mensaje del cuerpo; recibe el mensaje completo, con su tag. Se llama una vez por mensaje. */
typealias AkariMessageSlot = @Composable (message: AkariDialogMessage) -> Unit

/** Contenido extra entre los textos y los botones, según el spec que se está mostrando. */
typealias AkariExtraContentSlot = @Composable ColumnScope.(spec: AkariDialogSpec) -> Unit

/**
 * Reemplaza TODA la zona de botones.
 * [onAction] recibe el `id` de la acción pulsada y aplica la lógica de cierre del diálogo.
 */
typealias AkariActionsSlot =
    @Composable (actions: List<AkariDialogAction>, onAction: (actionId: String) -> Unit) -> Unit

/** Reemplaza UN botón. Llama a [onClick] cuando se pulse. */
typealias AkariActionContentSlot =
    @Composable (action: AkariDialogAction, onClick: () -> Unit) -> Unit

/**
 * Piezas reemplazables. Un slot en `null` usa el diseño por defecto.
 * Orden de dibujo: icono, título, mensajes, extraContent, acciones.
 */
@Immutable
data class AkariDialogSlots(
    val container: AkariContainerSlot? = null,
    val icon: AkariIconSlot? = null,
    val title: AkariTextSlot? = null,
    val message: AkariMessageSlot? = null,
    val extraContent: AkariExtraContentSlot? = null,
    val actions: AkariActionsSlot? = null,
    val actionContent: AkariActionContentSlot? = null
)

// ---------------------------------------------------------------------------------------------
// Style
// ---------------------------------------------------------------------------------------------

/** Dónde se dibuja el icono de la variante. */
enum class AkariIconPlacement {
    /** Sobresale por arriba de la tarjeta (como en Linkarium). */
    Overlapping,

    /** Dentro de la tarjeta, arriba del título. */
    Inline,

    /** Sin icono. */
    None
}

/** Cómo se acomodan los botones. */
enum class AkariActionsLayout {
    /** En fila, alineados al final, con salto de línea si no caben. */
    Flow,

    /** En columna, cada botón a todo el ancho. */
    Stacked
}

/**
 * Apariencia de una variante. Los campos sin definir usan el valor por defecto
 * de esa variante (icono propio y color del tema).
 *
 * @param contentDescription descripción para accesibilidad; `null` = icono decorativo.
 */
@Immutable
data class AkariVariantStyle(
    val icon: ImageVector? = null,
    val iconTint: Color = Color.Unspecified,
    val contentDescription: AkariTextSource? = null
)

/**
 * Estilo para acciones con [AkariActionStyle.Custom]. Parte de uno de los cuatro
 * estilos base ([base]) y sobreescribe lo que definas.
 */
@Immutable
data class AkariCustomActionStyle(
    val base: AkariActionStyle = AkariActionStyle.Filled,
    val containerColor: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
    val shape: Shape? = null,
    val border: BorderStroke? = null
)

/**
 * Apariencia de los mensajes que llevan una tag concreta. Lo que no se define se hereda
 * del estilo por defecto de los mensajes.
 *
 * @param textStyle se MEZCLA sobre `messageStyle`: solo cambia lo que especifiques.
 * @param textAlign alineación de este mensaje; `null` = la alineación por defecto.
 * @param spacingBefore espacio antes de este mensaje; `Unspecified` = `titleSpacing`.
 */
@Immutable
data class AkariMessageStyle(
    val textStyle: TextStyle? = null,
    val textAlign: TextAlign? = null,
    val spacingBefore: Dp = Dp.Unspecified
)

/**
 * Apariencia. Convenciones:
 *  - `null` / `Color.Unspecified` / `Dp.Unspecified` = usar el valor por defecto del tema.
 *  - Los valores numéricos (anchos, espacios) ya traen un valor concreto por defecto.
 */
@Immutable
data class AkariDialogStyle(
    // Contenedor
    val shape: Shape? = null,
    val containerColor: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
    val elevation: Dp = Dp.Unspecified,
    val contentPadding: PaddingValues? = null,

    // Tamaño
    /** Distancia mínima entre el diálogo y los bordes de la pantalla. */
    val horizontalMargin: Dp = 24.dp,
    val minWidth: Dp = 280.dp,
    val maxWidth: Dp = 560.dp,
    /** `Unspecified` = límite automático según la pantalla; el contenido que no cabe hace scroll. */
    val maxHeight: Dp = Dp.Unspecified,

    // Textos
    val titleStyle: TextStyle? = null,
    /** Estilo por defecto de los mensajes (sin tag, o con una tag que no está en [messageTags]). */
    val messageStyle: TextStyle? = null,
    /** Alineación por defecto de los textos. */
    val textAlign: TextAlign? = null,
    /** Estilos por tag de mensaje, indexados por `AkariDialogMessage.tag`. */
    val messageTags: Map<String, AkariMessageStyle> = emptyMap(),
    /** Espacio por defecto entre bloques (título, mensajes, contenido extra). */
    val titleSpacing: Dp = 12.dp,
    /** Espacio entre el contenido y los botones. */
    val actionsSpacing: Dp = 20.dp,

    // Icono
    val iconPlacement: AkariIconPlacement = AkariIconPlacement.Overlapping,
    val iconSize: Dp = 64.dp,
    /** Fracción del icono que sobresale fuera de la tarjeta (solo con `Overlapping`). */
    val iconOverlap: Float = 0.4f,
    /** Apariencia por variante, indexada por `AkariVariant.key`. */
    val variantStyles: Map<String, AkariVariantStyle> = emptyMap(),

    // Acciones
    val actionsLayout: AkariActionsLayout = AkariActionsLayout.Flow,
    val actionSpacing: Dp = 8.dp,
    val actionTextStyle: TextStyle? = null,
    val actionContentPadding: PaddingValues? = null,
    /** Estilos para `AkariActionStyle.Custom(key)`, indexados por `key`. */
    val customActionStyles: Map<String, AkariCustomActionStyle> = emptyMap()
) {
    init {
        require(iconOverlap in 0f..1f) { "iconOverlap debe estar entre 0 y 1" }
        require(minWidth <= maxWidth) { "minWidth no puede ser mayor que maxWidth" }
    }
}

// ---------------------------------------------------------------------------------------------
// Behavior
// ---------------------------------------------------------------------------------------------

/**
 * Comportamiento global. Un spec puede forzar el suyo con `behaviorOverride`,
 * y una variante puede ser no descartable (p. ej. Loading); ver [resolveFor].
 */
@Immutable
data class AkariDialogBehavior(
    val dismissOnBackPress: Boolean = true,
    val dismissOnClickOutside: Boolean = true,
    /** Si el contenido puede hacer scroll cuando no cabe en pantalla. */
    val scrollableContent: Boolean = true,
    val enter: EnterTransition = fadeIn(animationSpec = tween(200)) +
        scaleIn(animationSpec = tween(200), initialScale = 0.8f),
    val exit: ExitTransition = fadeOut(animationSpec = tween(150)) +
        scaleOut(animationSpec = tween(150), targetScale = 0.8f)
)

// ---------------------------------------------------------------------------------------------
// Config
// ---------------------------------------------------------------------------------------------

@Immutable
data class AkariDialogConfig(
    val slots: AkariDialogSlots = AkariDialogSlots(),
    val style: AkariDialogStyle = AkariDialogStyle(),
    val behavior: AkariDialogBehavior = AkariDialogBehavior()
)

/**
 * Config vigente para los diálogos de esta parte del árbol. Por defecto, la config de fábrica.
 * Provéela una vez con [ProvideAkariDialogConfig] y todos los hosts la usarán.
 */
val LocalAkariDialogConfig = staticCompositionLocalOf { AkariDialogConfig() }

@Composable
fun ProvideAkariDialogConfig(
    config: AkariDialogConfig,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAkariDialogConfig provides config, content = content)
}
