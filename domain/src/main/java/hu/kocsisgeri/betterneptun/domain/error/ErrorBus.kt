package hu.kocsisgeri.betterneptun.domain.error

import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface for centralizing error handling, reporting, and event broadcasting across the application.
 */
interface ErrorBus {

    /**
     * Stream of raw error events to be displayed to the user (Snackbars, PopUps, FullScreen).
     */
    val errorEvents: SharedFlow<ErrorContent>

    /**
     * Stream of active full-screen error states.
     */
    val errorContent: StateFlow<ErrorContent.FullScreen?>

    /**
     * Sends an error content item to be handled by the UI.
     */
    fun send(error: ErrorContent)

    /**
     * Sets the active full-screen error content.
     */
    fun setErrorContent(errorContent: ErrorContent.FullScreen)

    /**
     * Clears every pending error from the [ErrorBus].
     */
    fun clearPendingErrors()

    /**
     * Intercepts emissions from a flow and registers error emissions to the error bus.
     */
    fun <T> Flow<T>.registerToGeneralErrors(
        contentResolver: suspend (T) -> ErrorContent?
    ): Flow<T>
}
