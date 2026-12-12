package com.akari.uicomponents.dialog

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/**
 * Texto de UI que se resuelve **al momento de dibujar**, no al momento de crearlo.
 *
 * Así la lógica (ViewModel, etc.) puede describir un texto sin necesitar un `Context`,
 * y el resultado respeta siempre el idioma vigente.
 *
 * Los argumentos (`args`) pueden ser cualquier valor aceptado por `String.format`
 * (String, Int, ...) o incluso otro [AkariTextSource], que se resuelve primero.
 *
 * ```
 * UiText.Plain("Hola")
 * UiText.Resource(R.string.delete_message, link.name, link.url)
 * UiText.Resource(R.string.greeting, AkariTextSource.Resource(R.string.guest))
 * UiText.Plural(R.plurals.links, quantity = 3)
 * ```
 */
@Immutable
sealed interface AkariTextSource {

    /** Texto ya resuelto, sin traducción. */
    data class Plain(val value: String) : AkariTextSource

    /** Recurso `string` con argumentos opcionales (`%1$s`, `%2$d`, ...). */
    data class Resource(
        @StringRes val id: Int,
        val args: List<Any>
    ) : AkariTextSource {
        constructor(@StringRes id: Int, vararg args: Any) : this(id, args.toList())
    }

    /**
     * Recurso `plurals`.
     *
     * Convención: [quantity] se pasa SIEMPRE como primer argumento de formato (`%1$d`),
     * y los [args] adicionales empiezan en `%2$`.
     */
    data class Plural(
        @PluralsRes val id: Int,
        val quantity: Int,
        val args: List<Any>
    ) : AkariTextSource {
        constructor(@PluralsRes id: Int, quantity: Int, vararg args: Any) :
            this(id, quantity, args.toList())
    }

    /** Resuelve el texto con un [Context] (útil fuera de Compose). */
    fun asString(context: Context): String = when (this) {
        is Plain -> value
        is Resource -> context.getString(id, *args.resolved(context))
        is Plural -> context.resources.getQuantityString(
            id,
            quantity,
            quantity,
            *args.resolved(context)
        )
    }

    /** Resuelve el texto dentro de una composición, reaccionando a cambios de idioma. */
    @Composable
    @ReadOnlyComposable
    fun asString(): String {
        // Leer la configuración hace que se recomponga si cambia el idioma.
        LocalConfiguration.current
        return asString(LocalContext.current)
    }
}

/** Atajo: `"Hola".toUiText()`. */
fun String.toAkariTextSource(): AkariTextSource = AkariTextSource.Plain(this)

private fun List<Any>.resolved(context: Context): Array<Any> =
    map { if (it is AkariTextSource) it.asString(context) else it }.toTypedArray()

