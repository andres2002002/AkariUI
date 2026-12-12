package com.akari.akariui.ui.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.akari.uicomponents.dialog.AkariActionStyle
import com.akari.uicomponents.dialog.AkariAlertDialog
import com.akari.uicomponents.dialog.AkariActionsLayout
import com.akari.uicomponents.dialog.AkariDialogHost
import com.akari.uicomponents.dialog.AkariDialogSpec
import com.akari.uicomponents.dialog.AkariIconPlacement
import com.akari.uicomponents.dialog.AkariVariant
import com.akari.uicomponents.dialog.akariDialogConfig
import com.akari.uicomponents.dialog.akariDialogSpec
import com.akari.uicomponents.dialog.rememberAkariDialogState
import com.akari.uicomponents.dialog.toAkariTextSource
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun DialogExample() {
    // Forma local: el estado vive en la pantalla, sin ViewModel.
    val dialog = rememberAkariDialogState()

    // Forma con spec: aquí simula al ViewModel, que emite el spec (null = sin diálogo).
    var emitted by remember { mutableStateOf<AkariDialogSpec?>(null) }
    val stackedConfig = remember {
        akariDialogConfig {
            style {
                iconPlacement = AkariIconPlacement.Inline
                actionsLayout = AkariActionsLayout.Stacked
            }
        }
    }

    // Atajo de una línea: solo un Boolean.
    var showAlert by remember { mutableStateOf(false) }

    var lastAction by remember { mutableStateOf("-") }

    // El diálogo de carga no es descartable por el usuario: se cierra solo.
    LaunchedEffect(dialog.visible, dialog.spec) {
        if (dialog.visible && dialog.spec?.variant == AkariVariant.Loading) {
            delay(2000.milliseconds)
            dialog.dismiss()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            // Datos que solo se conocen en tiempo de uso.
            val name = "Mi blog"
            val url = "https://miblog.com"
            dialog.show {
                variant = AkariVariant.Warning
                title("Eliminar enlace")
                message("Se eliminará $name ($url)")
                action("cancel", "Cancelar") { lastAction = "cancel" }
                action("archive", "Archivar", AkariActionStyle.Tonal) { lastAction = "archive" }
                action("delete", "Eliminar", AkariActionStyle.Filled) { lastAction = "delete" }
            }
        }) { Text("Local: Warning con lambdas") }

        Button(onClick = {
            dialog.show {
                variant = AkariVariant.Loading
                message("Cargando...")
            }
        }) { Text("Local: Loading (se cierra solo)") }

        Button(onClick = {
            emitted = akariDialogSpec("sync_error") {
                variant = AkariVariant.Error
                title("No se pudo sincronizar")
                message("Revisa tu conexión e inténtalo de nuevo.")
                action("retry", "Reintentar", AkariActionStyle.Filled)
                action("ignore", "Ignorar", AkariActionStyle.Outlined)
            }
        }) { Text("Spec: Error (como lo emitiría un ViewModel)") }

        Button(onClick = { showAlert = true }) { Text("Atajo: AkariAlertDialog") }

        Text("Última acción: $lastAction")
    }

    AkariAlertDialog(
        visible = showAlert,
        variant = AkariVariant.Confirmation,
        title = "Cerrar sesión".toAkariTextSource(),
        message = "¿Quieres cerrar tu sesión?".toAkariTextSource(),
        confirmText = "Cerrar sesión".toAkariTextSource(),
        dismissText = "Cancelar".toAkariTextSource(),
        onResult = { result ->
            showAlert = false
            lastAction = "alert/${result.name}"
        }
    )

    AkariDialogHost(state = dialog)

    AkariDialogHost(
        spec = emitted,
        onAction = { dialogId, actionId ->
            lastAction = "$dialogId/$actionId"
            emitted = null   // quien es dueño del estado lo cierra
        },
        onDismiss = { emitted = null },
        config = stackedConfig
    )
}
