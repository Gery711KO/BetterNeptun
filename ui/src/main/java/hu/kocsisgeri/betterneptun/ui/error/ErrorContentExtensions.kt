package hu.kocsisgeri.betterneptun.ui.error

import hu.kocsisgeri.betterneptun.domain.error.model.ErrorAction
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorGraphic
import hu.kocsisgeri.betterneptun.domain.service.Localization

/**
 * Creates a standard full-screen error content with default generic graphic.
 */
fun ErrorContent.Companion.fullScreen(
    title: Localization,
    description: Localization,
    primaryAction: ErrorAction,
    secondaryAction: ErrorAction? = null,
    graphic: ErrorGraphic = ErrorGraphic.Generic,
    inclusive: Boolean = false,
) = ErrorContent.FullScreen(
    graphic = graphic,
    title = title,
    description = description,
    primaryAction = primaryAction,
    secondaryAction = secondaryAction,
    inclusive = inclusive,
)
