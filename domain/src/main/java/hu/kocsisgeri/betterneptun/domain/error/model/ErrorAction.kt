package hu.kocsisgeri.betterneptun.domain.error.model

import hu.kocsisgeri.betterneptun.domain.service.Localization

sealed interface ErrorAction {

    val label: Localization

    data class Retry(
        override val label: Localization,
        val onRetrySuccess: Navigate.Destination,
        val onRetry: (suspend () -> Boolean)? = null
    ) : ErrorAction

    data class Navigate(
        override val label: Localization,
        val destination: Destination
    ) : ErrorAction {
        enum class Destination {
            Back,
            Loading,
            Home,
        }
    }
}
