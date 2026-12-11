package com.akari.uicomponents.dialog.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

/**
 * Coloca una tarjeta con un icono que sobresale por arriba.
 *
 * - El icono queda centrado horizontalmente y se dibuja ENCIMA de la tarjeta.
 * - Una fracción [overlap] del icono queda fuera de la tarjeta; el diálogo completo
 *   (tarjeta + parte que sobresale) se mide como una sola pieza, así que se centra bien en pantalla.
 * - [card] debe emitir un único nodo.
 */
@Composable
internal fun AkariIconOverlapLayout(
    iconSize: Dp,
    overlap: Float,
    icon: @Composable () -> Unit,
    card: @Composable () -> Unit
) {
    Layout(
        content = {
            card()
            Box(modifier = Modifier.size(iconSize)) { icon() }
        }
    ) { measurables, constraints ->
        val overlapPx = (iconSize.toPx() * overlap).roundToInt()

        val cardConstraints = constraints.copy(
            minHeight = 0,
            maxHeight = if (constraints.hasBoundedHeight) {
                (constraints.maxHeight - overlapPx).coerceAtLeast(0)
            } else {
                Constraints.Infinity
            }
        )
        val cardPlaceable = measurables[0].measure(cardConstraints)
        val iconPlaceable = measurables[1].measure(Constraints())

        val width = cardPlaceable.width
        val height = cardPlaceable.height + overlapPx

        layout(width, height) {
            // Se coloca primero la tarjeta y después el icono, para que quede encima.
            cardPlaceable.placeRelative(x = 0, y = overlapPx)
            iconPlaceable.placeRelative(x = (width - iconPlaceable.width) / 2, y = 0)
        }
    }
}
