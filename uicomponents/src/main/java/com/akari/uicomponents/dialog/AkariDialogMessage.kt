package com.akari.uicomponents.dialog

import androidx.compose.runtime.Immutable

/**
 * Un texto del cuerpo del diálogo, con una tag opcional.
 *
 * La tag solo es una clave: el estilo (texto, alineación, espacio) lo define la config en
 * `style { messageTag("clave") { ... } }`. Sin tag, o con una tag que la config no conoce,
 * se usa el estilo por defecto de los mensajes.
 */
@Immutable
data class AkariDialogMessage(
    val text: AkariTextSource,
    val tag: String? = null
) {
    init {
        require(tag == null || tag.isNotBlank()) { "AkariDialogMessage.tag no puede estar vacía" }
    }
}
