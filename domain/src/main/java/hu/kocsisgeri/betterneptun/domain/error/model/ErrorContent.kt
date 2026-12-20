package hu.kocsisgeri.betterneptun.domain.error.model

import hu.kocsisgeri.betterneptun.domain.localization.Localization

sealed interface ErrorContent {

    data class FullScreen(
        val graphic: ErrorGraphic = ErrorGraphic.Generic,
        val title: Localization,
        val description: Localization,
        val primaryAction: ErrorAction,
        val secondaryAction: ErrorAction? = null,
    ) : ErrorContent

    data class PopUp(
        val title: Localization,
        val description: Localization,
        val button: ErrorAction.Navigate,
    ) : ErrorContent

    data class Snackbar(val text: Localization) : ErrorContent

    companion object
}
