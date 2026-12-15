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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akari.uicomponents.dialog.AkariActionStyle
import com.akari.uicomponents.dialog.AkariActionsLayout
import com.akari.uicomponents.dialog.AkariAlertDialog
import com.akari.uicomponents.dialog.AkariDialogHost
import com.akari.uicomponents.dialog.AkariDialogSpec
import com.akari.uicomponents.dialog.AkariIconPlacement
import com.akari.uicomponents.dialog.AkariTextSource
import com.akari.uicomponents.dialog.AkariVariant
import com.akari.uicomponents.dialog.akariDialogConfig
import com.akari.uicomponents.dialog.akariDialogSpec
import com.akari.uicomponents.dialog.rememberAkariDialogState
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun DialogExample() {
    // Forma local: estado de la pantalla, sin ViewModel. Usa la config por defecto.
    val dialog = rememberAkariDialogState()

    // Forma con spec: aquí simula al ViewModel, que emite el spec (null = sin diálogo).
    var emitted by remember { mutableStateOf<AkariDialogSpec?>(null) }

    // Config con tags de mensaje: tag -> estilo.
    val taggedConfig = remember {
        akariDialogConfig {
            style {
                iconPlacement = AkariIconPlacement.Inline
                actionsLayout = AkariActionsLayout.Stacked
                messageTag("path") {
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    textAlign = TextAlign.Start
                    spacingBefore = 8.dp
                }
                messageTag("warning") {
                    textStyle = TextStyle(fontWeight = FontWeight.Bold, color = Color(0xFFB3261E))
                    spacingBefore = 12.dp
                }
            }
        }
    }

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
            val name = "Mi blog"
            val url = "https://miblog.com"
            dialog.show {
                variant = AkariVariant.Warning
                title("Eliminar enlace")
                message("Se eliminará $name")
                // Esta config no define la tag "path": cae al estilo por defecto.
                message(url, tag = "path")
                action("cancel", "Cancelar") { lastAction = "cancel" }
                action("archive", "Archivar", AkariActionStyle.Tonal) { lastAction = "archive" }
                action("delete", "Eliminar", AkariActionStyle.Filled) { lastAction = "delete" }
            }
        }) { Text("Local: Warning (tag sin definir)") }

        Button(onClick = {
            dialog.show {
                variant = AkariVariant.Loading
                message("Cargando...")
            }
        }) { Text("Local: Loading (se cierra solo)") }

        Button(onClick = {
            emitted = akariDialogSpec("delete_file") {
                variant = AkariVariant.Error
                title("No se pudo eliminar")
                message("El archivo está en uso.")
                message("/storage/emulated/0/Download/blog.zip", tag = "path")
                message("Esta acción no se puede deshacer.", tag = "warning")
                action("ignore", "Ignorar", AkariActionStyle.Outlined)
                action("retry", "Reintentar", AkariActionStyle.Filled)
            }
        }) { Text("Spec: Error con tags definidas") }

        Button(onClick = { showAlert = true }) { Text("Atajo: AkariAlertDialog") }

        Text("Última acción: $lastAction")
    }

    AkariDialogHost(state = dialog)

    AkariDialogHost(
        spec = emitted,
        onAction = { dialogId, actionId ->
            lastAction = "$dialogId/$actionId"
            emitted = null   // quien es dueño del estado lo cierra
        },
        onDismiss = { emitted = null },
        config = taggedConfig
    )

    AkariAlertDialog(
        visible = showAlert,
        variant = AkariVariant.Confirmation,
        title = AkariTextSource.Plain("Cerrar sesión"),
        message = AkariTextSource.Plain("¿Quieres cerrar tu sesión?"),
        confirmText = AkariTextSource.Plain("Cerrar sesión"),
        dismissText = AkariTextSource.Plain("Cancelar"),
        onResult = { result ->
            showAlert = false
            lastAction = "alert/${result.name}"
        }
    )
}
