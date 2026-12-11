package com.akari.uicomponents.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Estado local de un diálogo, para usarlo SIN ViewModel ni StateFlow.
 * Va junto con `AkariDialogHost(state)`, que lo dibuja.
 *
 * ```
 * val dialog = rememberAkariDialogState()
 *
 * Button(onClick = {
 *     dialog.show {
 *         variant = AkariVariant.Warning
 *         title("Eliminar")
 *         message("¿Seguro?")
 *         action("cancel", "Cancelar")
 *         action("delete", "Eliminar", AkariActionStyle.Filled) { deleteLink() }
 *     }
 * }) { Text("Borrar") }
 *
 * AkariDialogHost(state = dialog)   // una sola vez en la pantalla
 * ```
 *
 * Un solo diálogo a la vez: un `show` nuevo reemplaza al actual.
 */
@Stable
class AkariDialogState internal constructor() {

    /** Último spec mostrado. Se conserva tras cerrar para que la animación de salida lo dibuje. */
    var spec: AkariDialogSpec? by mutableStateOf(null)
        private set

    /** `true` mientras el diálogo debe estar abierto. */
    var visible: Boolean by mutableStateOf(false)
        private set

    private var handlers: Map<String, () -> Unit> = emptyMap()
    private var onAnyAction: ((actionId: String) -> Unit)? = null

    /**
     * Muestra un spec ya construido. [onAction] (opcional) recibe el `id` de cualquier acción pulsada.
     */
    fun show(spec: AkariDialogSpec, onAction: ((actionId: String) -> Unit)? = null) {
        present(spec, emptyMap(), onAction)
    }

    /**
     * Construye y muestra un diálogo con el DSL. Cada `action` puede llevar su lambda.
     * [id] solo identifica el diálogo (útil para depurar); por defecto `"dialog"`.
     */
    fun show(id: String = "dialog", block: AkariLocalDialogBuilder.() -> Unit) {
        val builder = AkariLocalDialogBuilder(id).apply(block)
        present(builder.build(), builder.handlers(), null)
    }

    /** Cierra el diálogo (con animación de salida). */
    fun dismiss() {
        visible = false
    }

    private fun present(
        spec: AkariDialogSpec,
        handlers: Map<String, () -> Unit>,
        onAnyAction: ((String) -> Unit)?
    ) {
        this.handlers = handlers
        this.onAnyAction = onAnyAction
        this.spec = spec
        visible = true
    }

    /** Lo llama el host al pulsarse una acción. */
    internal fun dispatch(action: AkariDialogAction) {
        // Se leen ANTES de cerrar: si la lambda abre otro diálogo (show), este reemplaza a los
        // handlers actuales, y no debe quedar cerrado por el dismiss de la acción anterior.
        val handler = handlers[action.id]
        val any = onAnyAction
        if (action.dismissOnClick) dismiss()
        handler?.invoke()
        any?.invoke(action.id)
    }
}

@Composable
fun rememberAkariDialogState(): AkariDialogState = remember { AkariDialogState() }
