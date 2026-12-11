package com.akari.uicomponents.dialog.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.akari.uicomponents.dialog.AkariVariant

/**
 * Iconos de fábrica de las variantes, dibujados con ImageVector.Builder.
 * Así la librería no depende de `material-icons-extended`.
 */
internal object AkariDialogIcons {

    val Info: ImageVector by lazy {
        build(
            "AkariInfo",
            "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,17h-2v-6h2v6zM13,9h-2L11,7h2v2z"
        )
    }

    val Error: ImageVector by lazy {
        build(
            "AkariError",
            "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,17h-2v-2h2v2zM13,13h-2L11,7h2v6z"
        )
    }

    val Warning: ImageVector by lazy {
        build("AkariWarning", "M1,21h22L12,2 1,21zM13,18h-2v-2h2v2zM13,14h-2v-4h2v4z")
    }

    val Success: ImageVector by lazy {
        build(
            "AkariSuccess",
            "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM10,17l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z"
        )
    }

    val Confirmation: ImageVector by lazy {
        build(
            "AkariConfirmation",
            "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,19h-2v-2h2v2zM15.07,11.25l-0.9,0.92C13.45,12.9 13,13.5 13,15h-2v-0.5c0,-1.1 0.45,-2.1 1.17,-2.83l1.24,-1.26c0.37,-0.36 0.59,-0.86 0.59,-1.41 0,-1.1 -0.9,-2 -2,-2s-2,0.9 -2,2L8,9c0,-2.21 1.79,-4 4,-4s4,1.79 4,4c0,0.88 -0.36,1.68 -0.93,2.25z"
        )
    }

    /** Icono de fábrica de una variante; `null` si la variante no lleva icono (Loading). */
    fun forVariant(variant: AkariVariant): ImageVector? = when (variant) {
        AkariVariant.Info -> Info
        AkariVariant.Error -> Error
        AkariVariant.Warning -> Warning
        AkariVariant.Success -> Success
        AkariVariant.Confirmation -> Confirmation
        AkariVariant.Loading -> null
        else -> Info
    }

    private fun build(name: String, pathData: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).addPath(
            pathData = addPathNodes(pathData),
            fill = SolidColor(Color.Black)
        ).build()
}
