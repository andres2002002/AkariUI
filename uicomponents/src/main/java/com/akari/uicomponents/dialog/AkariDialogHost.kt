package com.akari.uicomponents.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * Host para uso local, con [AkariDialogState]. Colócalo una vez en la pantalla.
 * Cierra el diálogo solo al pulsar una acción con `dismissOnClick = true`,
 * con atrás o tocando fuera (según el comportamiento).
 */
@Composable
fun AkariDialogHost(
    state: AkariDialogState,
    modifier: Modifier = Modifier,
    config: AkariDialogConfig = LocalAkariDialogConfig.current
) {
    val spec = state.spec ?: return
    AkariDialog(
        spec = spec,
        onAction = state::dispatch,
        onDismissRequest = state::dismiss,
        modifier = modifier,
        config = config,
        visible = state.visible
    )
}

/**
 * Host para el flujo con spec: la lógica (ViewModel) decide qué mostrar emitiendo un
 * [AkariDialogSpec], y `null` significa "sin diálogo".
 *
 * - [onAction] recibe `(dialogId, actionId)` al pulsarse CUALQUIER botón. Un único callback
 *   para todas las acciones: el `when` sobre `actionId` lo escribes tú.
 * - [onDismiss] es atrás del sistema o toque fuera (no viene de un botón).
 * - Este host NO cierra el diálogo por sí mismo ni aplica `dismissOnClick`: lo cierra quien
 *   es dueño del estado, poniendo el spec en `null`. Si una acción no debe cerrarlo
 *   (p. ej. "Reintentar"), simplemente no se pone en `null`, o se emite otro spec.
 * - Cuando el spec pasa a `null` se reproduce la animación de salida con el último spec.
 */
@Composable
fun AkariDialogHost(
    spec: AkariDialogSpec?,
    onAction: (dialogId: String, actionId: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    config: AkariDialogConfig = LocalAkariDialogConfig.current
) {
    // Se recuerda el último spec no nulo para poder dibujarlo mientras se anima la salida.
    val last = remember { LastSpec() }
    if (spec != null) last.value = spec
    val shown = last.value ?: return

    AkariDialog(
        spec = shown,
        onAction = { action -> onAction(shown.id, action.id) },
        onDismissRequest = onDismiss,
        modifier = modifier,
        config = config,
        visible = spec != null
    )
}

private class LastSpec {
    var value: AkariDialogSpec? = null
}
