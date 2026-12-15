package com.akari.uicomponents.dialog

import androidx.annotation.StringRes
 
/**
 * Crea un [AkariDialogSpec] con el DSL. Sin lambdas: es solo datos, pensado para la lógica
 * (ViewModel) que emite el diálogo.
 *
 * ```
 * val spec = akariDialogSpec("delete_link") {
 *     variant = AkariVariant.Warning
 *     title(R.string.delete_title)
 *     message(R.string.delete_message, link.name)
 *     message(link.path, tag = "path")
 *     action("cancel", R.string.cancel)
 *     action("delete", R.string.delete, AkariActionStyle.Filled)
 * }
 * ```
 */
fun akariDialogSpec(id: String, block: AkariDialogSpecBuilder.() -> Unit): AkariDialogSpec =
    AkariDialogSpecBuilder(id).apply(block).build()
 
@AkariDialogDsl
open class AkariDialogSpecBuilder internal constructor(private val dialogId: String) {
 
    var variant: AkariVariant = AkariVariant.Info
    var title: AkariTextSource? = null
    var behaviorOverride: AkariDialogBehaviorOverride = AkariDialogBehaviorOverride()
 
    private val messages = mutableListOf<AkariDialogMessage>()
    private val actions = mutableListOf<AkariDialogAction>()
 
    // --- Título -----------------------------------------------------------------------------
 
    fun title(text: String) { title = AkariTextSource.Plain(text) }
    fun title(@StringRes id: Int, vararg args: Any) { title = AkariTextSource.Resource(id, *args) }
 
    // --- Mensajes: se muestran en el orden en que se declaran. La tag es opcional ---------------
 
    fun message(text: AkariTextSource, tag: String? = null) {
        messages += AkariDialogMessage(text, tag)
    }
 
    fun message(text: String, tag: String? = null) =
        message(AkariTextSource.Plain(text), tag)
 
    fun message(@StringRes id: Int, vararg args: Any, tag: String? = null) =
        message(AkariTextSource.Resource(id, *args), tag)
 
    // --- Acciones (datos puros). El orden de llamada es el orden en pantalla ------------------
 
    fun action(
        id: String,
        label: AkariTextSource,
        style: AkariActionStyle = AkariActionStyle.Text,
        enabled: Boolean = true,
        dismissOnClick: Boolean = true
    ) {
        actions += AkariDialogAction(id, label, style, enabled, dismissOnClick)
    }
 
    fun action(
        id: String,
        label: String,
        style: AkariActionStyle = AkariActionStyle.Text,
        enabled: Boolean = true,
        dismissOnClick: Boolean = true
    ) = action(id, AkariTextSource.Plain(label), style, enabled, dismissOnClick)
 
    fun action(
        id: String,
        @StringRes label: Int,
        style: AkariActionStyle = AkariActionStyle.Text,
        enabled: Boolean = true,
        dismissOnClick: Boolean = true
    ) = action(id, AkariTextSource.Resource(label), style, enabled, dismissOnClick)
 
    internal fun build() = AkariDialogSpec(
        id = dialogId,
        variant = variant,
        title = title,
        messages = messages.toList(),
        actions = actions.toList(),
        behaviorOverride = behaviorOverride
    )
}

/**
 * Variante del DSL para uso local con [AkariDialogState.show]: además de las acciones de datos,
 * cada `action` puede llevar su lambda. Las lambdas se guardan en el state, NO en el spec,
 * así que el spec resultante sigue siendo datos puros.
 */
@AkariDialogDsl
class AkariDialogStateBuilder internal constructor(dialogId: String) :
    AkariDialogSpecBuilder(dialogId) {

    private val handlers = mutableMapOf<String, () -> Unit>()

    fun action(
        id: String,
        label: AkariTextSource,
        style: AkariActionStyle = AkariActionStyle.Text,
        enabled: Boolean = true,
        dismissOnClick: Boolean = true,
        onClick: () -> Unit
    ) {
        action(id, label, style, enabled, dismissOnClick)
        handlers[id] = onClick
    }

    fun action(
        id: String,
        label: String,
        style: AkariActionStyle = AkariActionStyle.Text,
        enabled: Boolean = true,
        dismissOnClick: Boolean = true,
        onClick: () -> Unit
    ) = action(id, AkariTextSource.Plain(label), style, enabled, dismissOnClick, onClick)

    fun action(
        id: String,
        @StringRes label: Int,
        style: AkariActionStyle = AkariActionStyle.Text,
        enabled: Boolean = true,
        dismissOnClick: Boolean = true,
        onClick: () -> Unit
    ) = action(id, AkariTextSource.Resource(label), style, enabled, dismissOnClick, onClick)

    internal fun handlers(): Map<String, () -> Unit> = handlers.toMap()
}
