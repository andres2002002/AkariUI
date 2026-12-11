package com.akari.uicomponents.dialog

import androidx.compose.runtime.Immutable

/**
 * Apariencia de un botón de acción. Es SOLO apariencia: no implica significado ni orden.
 *
 * Los cuatro estilos de fábrica se resuelven con los botones de Material 3.
 * [Custom] permite definir estilos propios: la config (fase 2) mapea cada `key`
 * a sus colores/forma.
 */
@Immutable
interface AkariActionStyle {
    data object Filled : AkariActionStyle
    data object Tonal : AkariActionStyle
    data object Outlined : AkariActionStyle
    data object Text : AkariActionStyle

    data class Custom(val key: String) : AkariActionStyle
}
