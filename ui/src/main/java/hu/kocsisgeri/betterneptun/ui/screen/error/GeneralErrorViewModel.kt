package hu.kocsisgeri.betterneptun.ui.screen.error

import androidx.lifecycle.viewModelScope
import hu.kocsisgeri.betterneptun.common.utils.launchReportingErrors
import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorAction
import hu.kocsisgeri.betterneptun.ui.core.ComposeViewModel
import hu.kocsisgeri.betterneptun.ui.navigation.Navigator
import hu.kocsisgeri.betterneptun.ui.navigation.destination.HomeDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.LoadingDestination
import hu.kocsisgeri.betterneptun.ui.navigation.options.NavigationOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.KoinViewModel
import kotlin.time.Duration.Companion.seconds

@KoinViewModel
class GeneralErrorViewModel(
    private val navigator: Navigator,
    private val errorBus: ErrorBus,
) : ComposeViewModel() {

    private val mutex = Mutex()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.stateWhileSubscribed()

    val latestErrorContent = errorBus.errorContent
        .stateWhileSubscribed(null)

    fun launchAction(errorAction: ErrorAction) {
        if (mutex.isLocked) return

        viewModelScope.launchReportingErrors {
            mutex.withLock {
                when (errorAction) {
                    is ErrorAction.Navigate -> errorAction.destination.handle()
                    is ErrorAction.Retry -> {
                        _isLoading.value = true
                        delay(1.seconds)
                        val result = errorAction.onRetry?.invoke() ?: true
                        if (result) {
                            errorBus.clearPendingErrors()
                            errorAction.onRetrySuccess.handle()
                        }
                    }
                }
            }
        }.invokeOnCompletion {
            _isLoading.value = false
        }
    }

    private fun ErrorAction.Navigate.Destination.handle() {
        when (this) {
            ErrorAction.Navigate.Destination.Back -> navigator.navigateBack()
            ErrorAction.Navigate.Destination.Loading -> navigator.navigate(
                to = LoadingDestination,
                options = NavigationOptions(overrideBackStack = emptyList())
            )
            ErrorAction.Navigate.Destination.Home -> navigator.navigateBack(to = HomeDestination)
        }
    }
}
