package com.akari.uicomponents.dialog

import androidx.compose.runtime.Immutable

/**
 * Un botón del diálogo, descrito como datos puros (sin lambdas).
 *
 * No hay roles fijos (confirmar, cancelar...): tú decides el vocabulario de [id]
 * ("delete", "archive", "open_url", ...) y qué hace cada uno al recibirlo en `onAction`.
 *
 * @param id identificador que recibirá `onAction(dialogId, actionId)`. Único dentro del diálogo.
 * @param label texto del botón.
 * @param style apariencia del botón.
 * @param enabled si el botón puede pulsarse.
 * @param dismissOnClick si el diálogo se cierra automáticamente tras pulsarlo.
 */
@Immutable
data class AkariDialogAction(
    val id: String,
    val label: AkariTextSource,
    val style: AkariActionStyle = AkariActionStyle.Text,
    val enabled: Boolean = true,
    val dismissOnClick: Boolean = true
) {
    init {
        require(id.isNotBlank()) { "AkariDialogAction.id no puede estar vacío" }
    }
}
