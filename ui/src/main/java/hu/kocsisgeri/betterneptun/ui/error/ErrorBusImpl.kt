package hu.kocsisgeri.betterneptun.ui.error

import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.onEach
import org.koin.core.annotation.Single

@Single
class ErrorBusImpl : ErrorBus {

    override val errorEvents = MutableSharedFlow<ErrorContent>(
        extraBufferCapacity = 64
    )

    override val errorContent = MutableSharedFlow<ErrorContent.FullScreen>(
        replay = 1,
        extraBufferCapacity = 1
    )

    override fun <T> Flow<T>.registerToGeneralErrors(
        contentResolver: suspend (T) -> ErrorContent?
    ): Flow<T> = onEach { value ->
        contentResolver(value)?.let { error ->
            send(error)
        }
    }

    override fun send(error: ErrorContent) {
        errorEvents.tryEmit(error)
    }

    override fun setErrorContent(errorContent: ErrorContent.FullScreen) {
        this.errorContent.tryEmit(errorContent)
    }

    override fun clearPendingErrors() {
        errorEvents.resetReplayCache()
        errorContent.resetReplayCache()
    }
}
