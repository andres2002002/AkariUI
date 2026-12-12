package com.akari.uicomponents.dialog

import androidx.compose.runtime.Immutable

/**
 * Descripción de QUÉ mostrar en un diálogo. Es solo datos: sin composables ni lambdas.
 * Por eso es seguro guardarlo en un ViewModel (StateFlow, mutableStateOf, SavedStateHandle...).
 *
 * El CÓMO se ve se define aparte, en la config del diálogo (fase 2).
 *
 * @param id identifica el diálogo; se entrega en `onAction(dialogId, actionId)`.
 * @param variant identidad del diálogo (icono, colores, descartable por defecto).
 * @param title título opcional.
 * @param message mensaje principal opcional.
 * @param details información secundaria opcional (por ejemplo, una URL larga).
 * @param actions botones, en el orden en que deben mostrarse. Los `id` no pueden repetirse.
 * @param behaviorOverride ajustes de comportamiento solo para este diálogo.
 */
@Immutable
data class AkariDialogSpec(
    val id: String,
    val variant: AkariVariant = AkariVariant.Info,
    val title: AkariTextSource? = null,
    val message: AkariTextSource? = null,
    val details: AkariTextSource? = null,
    val actions: List<AkariDialogAction> = emptyList(),
    val behaviorOverride: AkariDialogBehaviorOverride = AkariDialogBehaviorOverride()
) {
    init {
        require(id.isNotBlank()) { "AkariDialogSpec.id no puede estar vacío" }
        val duplicated = actions.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
        require(duplicated.isEmpty()) {
            "AkariDialogSpec '$id' tiene acciones con id repetido: $duplicated"
        }
    }
}

/**
 * Comportamiento que un spec puede forzar para sí mismo.
 * `null` significa "no opino, usa lo de la variante o la config".
 *
 * Orden de prioridad: este override, luego la variante
 * ([AkariVariant.dismissibleByDefault]), luego la config global.
 */
@Immutable
data class AkariDialogBehaviorOverride(
    val dismissOnBackPress: Boolean? = null,
    val dismissOnClickOutside: Boolean? = null
)
