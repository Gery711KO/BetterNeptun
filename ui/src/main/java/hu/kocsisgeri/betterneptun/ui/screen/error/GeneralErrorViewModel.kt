package hu.kocsisgeri.betterneptun.ui.screen.error

import androidx.lifecycle.viewModelScope
import hu.kocsisgeri.betterneptun.common.utils.launchReportingErrors
import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorAction
import hu.kocsisgeri.betterneptun.ui.core.ComposeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.KoinViewModel
import kotlin.time.Duration.Companion.seconds

@KoinViewModel
class GeneralErrorViewModel(private val errorBus: ErrorBus) : ComposeViewModel() {

    private val mutex = Mutex()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.stateWhileSubscribed()

    private val _errorNavigation = MutableSharedFlow<ErrorAction.Navigate.Destination>(
        replay = 0,
        extraBufferCapacity = 1
    )

    val errorNavigation = _errorNavigation.asSharedFlow()

    val latestErrorContent = errorBus.errorContent
        .stateWhileSubscribed()

    fun launchAction(errorAction: ErrorAction) {
        if (mutex.isLocked) return

        viewModelScope.launchReportingErrors {
            mutex.withLock {
                when (errorAction) {
                    is ErrorAction.Navigate -> {
                        _errorNavigation.emit(errorAction.destination)
                    }
                    is ErrorAction.Retry -> {
                        _isLoading.value = true
                        delay(1.seconds)
                        val result = errorAction.onRetry()
                        if (result) {
                            _errorNavigation.emit(errorAction.onRetrySuccess)
                        }
                    }
                }
            }
        }.invokeOnCompletion {
            _isLoading.value = false
        }
    }

    fun clearPendingErrors() {
        errorBus.clearPendingErrors()
    }
}
