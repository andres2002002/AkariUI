package com.akari.uicomponents.dialog

import androidx.compose.runtime.Immutable

/**
 * Identidad del diálogo (advertencia, error, carga...).
 *
 * Aquí solo se describe QUÉ es; el icono y los colores concretos se resuelven
 * contra `MaterialTheme` al dibujar (fase 2/3), así que no hay colores fijos.
 *
 * Es una interfaz abierta: además de las de fábrica puedes usar [Custom] y darle
 * apariencia desde la config.
 */
@Immutable
interface AkariVariant {

    /** Clave estable; la config usa esta clave para asociar icono y colores. */
    val key: String

    /** Si, por defecto, el usuario puede cerrar este diálogo con atrás o tocando fuera. */
    val dismissibleByDefault: Boolean get() = true

    data object Info : AkariVariant { override val key = "info" }
    data object Success : AkariVariant { override val key = "success" }
    data object Warning : AkariVariant { override val key = "warning" }
    data object Error : AkariVariant { override val key = "error" }
    data object Confirmation : AkariVariant { override val key = "confirmation" }

    /** Diálogo de progreso: sin acciones y no descartable por defecto. */
    data object Loading : AkariVariant {
        override val key = "loading"
        override val dismissibleByDefault = false
    }

    data class Custom(
        override val key: String,
        override val dismissibleByDefault: Boolean = true
    ) : AkariVariant
}
