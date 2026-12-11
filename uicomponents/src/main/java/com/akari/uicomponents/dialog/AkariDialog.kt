package com.akari.uicomponents.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.DialogProperties
import com.akari.uicomponents.dialog.internal.AkariDialogActions
import com.akari.uicomponents.dialog.internal.AkariIconOverlapLayout
import com.akari.uicomponents.dialog.internal.AkariResolvedDialogStyle
import com.akari.uicomponents.dialog.internal.AkariResolvedVariantStyle
import com.akari.uicomponents.dialog.internal.resolveFor
import com.akari.uicomponents.dialog.internal.resolveVariant
import com.akari.uicomponents.dialog.internal.resolved

/**
 * Diálogo completo: ventana + animación de entrada/salida + contenido.
 * No guarda estado: quien lo llama decide cuándo mostrarlo ([visible]) y qué hacer con los eventos.
 *
 * @param spec qué mostrar.
 * @param onAction se llama con la acción pulsada. El núcleo NO cierra el diálogo por sí mismo
 *  (ni mira `dismissOnClick`): eso lo decide quien lo usa (el host, en la fase 4).
 * @param onDismissRequest atrás del sistema o toque fuera, si el comportamiento lo permite.
 * @param visible al pasar a `false` se reproduce la animación de salida y, al terminar,
 *  la ventana se quita de la composición.
 * @param config apariencia y comportamiento; por defecto la de [LocalAkariDialogConfig].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AkariDialog(
    spec: AkariDialogSpec,
    onAction: (AkariDialogAction) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    config: AkariDialogConfig = LocalAkariDialogConfig.current,
    visible: Boolean = true
) {
    // Empieza en false y pasa a `visible` tras la primera composición: así se reproduce la entrada.
    val transitionState = remember { MutableTransitionState(false) }
    LaunchedEffect(visible) { transitionState.targetState = visible }

    // Mientras la salida está en curso, currentState sigue en true y la ventana se mantiene.
    if (transitionState.currentState || transitionState.targetState) {
        val behavior = config.behavior.resolveFor(spec)
        BasicAlertDialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                dismissOnBackPress = behavior.dismissOnBackPress,
                dismissOnClickOutside = behavior.dismissOnClickOutside,
                usePlatformDefaultWidth = false
            )
        ) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = config.behavior.enter,
                exit = config.behavior.exit
            ) {
                AkariDialogContent(
                    spec = spec,
                    onAction = onAction,
                    modifier = modifier,
                    config = config
                )
            }
        }
    }
}

/**
 * Solo el contenido del diálogo (tarjeta, icono, textos y botones), sin ventana ni animación.
 * Es lo que usa [AkariDialog]; también sirve para previews o para incrustarlo en otra pantalla.
 */
@Composable
fun AkariDialogContent(
    spec: AkariDialogSpec,
    onAction: (AkariDialogAction) -> Unit,
    modifier: Modifier = Modifier,
    config: AkariDialogConfig = LocalAkariDialogConfig.current
) {
    val style = config.style
    val slots = config.slots
    val resolved = style.resolved()
    val variantStyle = style.resolveVariant(spec.variant)
    val iconSlot = slots.icon

    // ¿Hay icono que dibujar y dónde?
    val hasIcon = iconSlot != null ||
        (spec.variant != AkariVariant.Loading && variantStyle.icon != null)
    val showIcon = style.iconPlacement != AkariIconPlacement.None && hasIcon
    val overlapping = showIcon && style.iconPlacement == AkariIconPlacement.Overlapping
    val inlineIcon = showIcon && !overlapping

    // Parte del icono que sobresale por arriba y parte que queda dentro de la tarjeta.
    val overlapDp: Dp = if (overlapping) style.iconSize * style.iconOverlap else 0.dp
    val insideDp: Dp = if (overlapping) style.iconSize - overlapDp else 0.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = style.horizontalMargin),
        contentAlignment = Alignment.Center
    ) {
        val maxCardHeight = if (style.maxHeight.isSpecified) style.maxHeight else maxHeight * 0.85f
        val cardModifier = Modifier
            .widthIn(min = style.minWidth, max = style.maxWidth)
            .heightIn(max = (maxCardHeight - overlapDp).coerceAtLeast(0.dp))

        val card: @Composable () -> Unit = {
            Box(modifier = cardModifier, propagateMinConstraints = true) {
                val body: @Composable () -> Unit = {
                    AkariDialogBody(
                        spec = spec,
                        config = config,
                        resolved = resolved,
                        variantStyle = variantStyle,
                        inlineIcon = inlineIcon,
                        topInset = insideDp,
                        onAction = onAction
                    )
                }
                val container = slots.container
                if (container != null) {
                    container(body)
                } else {
                    Surface(
                        shape = resolved.shape,
                        color = resolved.containerColor,
                        contentColor = resolved.contentColor,
                        shadowElevation = resolved.elevation
                    ) { body() }
                }
            }
        }

        if (overlapping) {
            AkariIconOverlapLayout(
                iconSize = style.iconSize,
                overlap = style.iconOverlap,
                icon = {
                    AkariVariantIcon(
                        spec = spec,
                        iconSlot = iconSlot,
                        variantStyle = variantStyle,
                        size = style.iconSize
                    )
                },
                card = card
            )
        } else {
            card()
        }
    }
}

@Composable
private fun AkariDialogBody(
    spec: AkariDialogSpec,
    config: AkariDialogConfig,
    resolved: AkariResolvedDialogStyle,
    variantStyle: AkariResolvedVariantStyle,
    inlineIcon: Boolean,
    topInset: Dp,
    onAction: (AkariDialogAction) -> Unit
) {
    val style = config.style
    val slots = config.slots
    val direction = LocalLayoutDirection.current

    // El padding superior suma la parte del icono que queda dentro de la tarjeta.
    val base = resolved.contentPadding
    val padding = PaddingValues(
        start = base.calculateStartPadding(direction),
        top = base.calculateTopPadding() + topInset,
        end = base.calculateEndPadding(direction),
        bottom = base.calculateBottomPadding()
    )

    val scrollState = rememberScrollState()
    val scrollModifier =
        if (config.behavior.scrollableContent) Modifier.verticalScroll(scrollState) else Modifier

    // Loading dibuja un indicador de progreso en lugar del icono, salvo que haya slot de icono.
    val showLoading = spec.variant == AkariVariant.Loading && slots.icon == null
    val extraContent = slots.extraContent
    val hasBody = showLoading || spec.title != null || spec.message != null ||
        spec.details != null || extraContent != null
    val gap = style.titleSpacing

    Column(
        modifier = Modifier.padding(padding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (inlineIcon) {
            AkariVariantIcon(
                spec = spec,
                iconSlot = slots.icon,
                variantStyle = variantStyle,
                size = style.iconSize
            )
            if (hasBody) Spacer(Modifier.height(gap))
        }

        if (hasBody) {
            // Zona con scroll: todo menos los botones, que quedan siempre visibles.
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .then(scrollModifier),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var previous = false

                if (showLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        strokeWidth = 4.dp
                    )
                    previous = true
                }

                spec.title?.let { title ->
                    if (previous) Spacer(Modifier.height(gap))
                    val titleSlot = slots.title
                    if (titleSlot != null) {
                        titleSlot(title)
                    } else {
                        Text(
                            text = title.asString(),
                            style = resolved.titleStyle,
                            textAlign = resolved.textAlign,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { heading() }
                        )
                    }
                    previous = true
                }

                spec.message?.let { message ->
                    if (previous) Spacer(Modifier.height(gap))
                    val messageSlot = slots.message
                    if (messageSlot != null) {
                        messageSlot(message)
                    } else {
                        Text(
                            text = message.asString(),
                            style = resolved.messageStyle,
                            textAlign = resolved.textAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    previous = true
                }

                spec.details?.let { details ->
                    if (previous) Spacer(Modifier.height(gap))
                    val detailsSlot = slots.details
                    if (detailsSlot != null) {
                        detailsSlot(details)
                    } else {
                        Text(
                            text = details.asString(),
                            style = resolved.detailsStyle,
                            textAlign = resolved.textAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    previous = true
                }

                extraContent?.let { extra ->
                    if (previous) Spacer(Modifier.height(gap))
                    extra(this, spec)
                }
            }
        }

        if (spec.actions.isNotEmpty()) {
            if (hasBody || inlineIcon) Spacer(Modifier.height(style.actionsSpacing))

            val actionsSlot = slots.actions
            if (actionsSlot != null) {
                actionsSlot(spec.actions) { actionId ->
                    spec.actions.firstOrNull { it.id == actionId }?.let(onAction)
                }
            } else {
                AkariDialogActions(
                    actions = spec.actions,
                    style = style,
                    resolved = resolved,
                    actionContent = slots.actionContent,
                    onAction = onAction
                )
            }
        }
    }
}

/** Icono de la variante: el del slot si existe; si no, el de la variante resuelto contra el tema. */
@Composable
private fun AkariVariantIcon(
    spec: AkariDialogSpec,
    iconSlot: AkariIconSlot?,
    variantStyle: AkariResolvedVariantStyle,
    size: Dp
) {
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        if (iconSlot != null) {
            iconSlot(spec.variant)
        } else {
            variantStyle.icon?.let { icon ->
                Icon(
                    imageVector = icon,
                    contentDescription = variantStyle.contentDescription?.asString(),
                    tint = variantStyle.tint,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
