package com.akari.uicomponents.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/** Resultado de un [AkariAlertDialog]. */
enum class AkariAlertResult {
    /** Se pulsó el botón de confirmar. */
    Confirmed,

    /** Se pulsó el botón de descartar, o se cerró con atrás / tocando fuera. */
    Dismissed
}

private const val ConfirmId = "confirm"
private const val DismissId = "dismiss"

/**
 * Atajo para el caso más común: una confirmación o aviso con uno o dos botones.
 * Sin spec, sin state ni DSL; el componente es stateless: tú decides cuándo mostrarlo
 * ([visible]) y lo cierras en [onResult].
 *
 * ```
 * var show by remember { mutableStateOf(false) }
 *
 * AkariAlertDialog(
 *     visible = show,
 *     variant = AkariVariant.Warning,
 *     title = AkariTextSource.Resource(R.string.delete_title),
 *     message = AkariTextSource.Resource(R.string.delete_message, link.name, link.url),
 *     confirmText = AkariTextSource.Resource(R.string.delete),
 *     dismissText = AkariTextSource.Resource(R.string.cancel),
 *     onResult = { result ->
 *         show = false
 *         if (result == AkariAlertResult.Confirmed) deleteLink()
 *     }
 * )
 * ```
 *
 * Los botones se muestran descartar primero y confirmar después. Si [confirmText] o
 * [dismissText] es `null`, ese botón no aparece. Para más de dos botones, o ids propios,
 * usa [AkariDialogHost].
 *
 * @param onResult se llama al pulsar un botón, y con `Dismissed` al cerrar con atrás o tocando fuera.
 */
@Composable
fun AkariAlertDialog(
    visible: Boolean,
    onResult: (AkariAlertResult) -> Unit,
    modifier: Modifier = Modifier,
    variant: AkariVariant = AkariVariant.Confirmation,
    title: AkariTextSource? = null,
    message: AkariTextSource? = null,
    confirmText: AkariTextSource? = null,
    dismissText: AkariTextSource? = null,
    confirmStyle: AkariActionStyle = AkariActionStyle.Filled,
    dismissStyle: AkariActionStyle = AkariActionStyle.Text,
    config: AkariDialogConfig = LocalAkariDialogConfig.current
) {
    val spec = remember(variant, title, message, confirmText, dismissText, confirmStyle, dismissStyle) {
        AkariDialogSpec(
            id = "alert",
            variant = variant,
            title = title,
            messages = listOfNotNull(message?.let { AkariDialogMessage(it) }),
            actions = buildList {
                dismissText?.let { add(AkariDialogAction(DismissId, it, dismissStyle)) }
                confirmText?.let { add(AkariDialogAction(ConfirmId, it, confirmStyle)) }
            }
        )
    }

    AkariDialog(
        spec = spec,
        onAction = { action ->
            onResult(
                if (action.id == ConfirmId) AkariAlertResult.Confirmed else AkariAlertResult.Dismissed
            )
        },
        onDismissRequest = { onResult(AkariAlertResult.Dismissed) },
        modifier = modifier,
        config = config,
        visible = visible
    )
}
