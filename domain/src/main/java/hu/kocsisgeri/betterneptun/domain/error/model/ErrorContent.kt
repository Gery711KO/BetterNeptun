package hu.kocsisgeri.betterneptun.domain.error.model

import hu.kocsisgeri.betterneptun.domain.service.Localization

sealed interface ErrorContent {

    companion object {}

    data class FullScreen(
        val graphic: ErrorGraphic = ErrorGraphic.Generic,
        val title: Localization,
        val description: Localization,
        val primaryAction: ErrorAction,
        val secondaryAction: ErrorAction? = null,
        val inclusive: Boolean = false,
    ) : ErrorContent

    data class PopUp(
        val title: Localization,
        val description: Localization,
        val button: ErrorAction.Navigate,
    ) : ErrorContent

    data class Snackbar(val text: Localization) : ErrorContent
}
