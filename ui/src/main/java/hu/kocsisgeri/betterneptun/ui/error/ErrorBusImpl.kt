package hu.kocsisgeri.betterneptun.ui.error

import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.core.annotation.Single

@Single
internal class ErrorBusImpl(val scope: CoroutineScope) : ErrorBus {

    override val errorEvents = MutableSharedFlow<ErrorContent>(
        replay = 1,
        extraBufferCapacity = 64
    )

    override val errorContent = MutableStateFlow<ErrorContent.FullScreen?>(null)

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
        this.errorContent.value = errorContent
    }

    override fun clearPendingErrors() {
        this@ErrorBusImpl.errorContent.value = null
        errorEvents.resetReplayCache()
    }
}
