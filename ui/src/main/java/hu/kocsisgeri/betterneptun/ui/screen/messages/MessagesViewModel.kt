package hu.kocsisgeri.betterneptun.ui.screen.messages

import androidx.lifecycle.viewModelScope
import hu.kocsisgeri.betterneptun.common.utils.launchReportingErrors
import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorAction
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorGraphic
import hu.kocsisgeri.betterneptun.domain.model.neptun.MessagesPager
import hu.kocsisgeri.betterneptun.domain.usecase.messages.GetMessagesPagerUseCase
import hu.kocsisgeri.betterneptun.domain.usecase.messages.LoadMoreMessagesUseCase
import hu.kocsisgeri.betterneptun.domain.usecase.messages.RefreshMessagesUseCase
import hu.kocsisgeri.betterneptun.localization.LocalizationKey
import hu.kocsisgeri.betterneptun.ui.core.ErrorHandlingComposeViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MessagesViewModel(
    private val getMessagesPagerUseCase: GetMessagesPagerUseCase,
    private val refreshMessagesUseCase: RefreshMessagesUseCase,
    private val loadMoreMessagesUseCase: LoadMoreMessagesUseCase,
    errorBus: ErrorBus,
) : ErrorHandlingComposeViewModel(errorBus) {

    private val _selectedMessageId = MutableStateFlow<String?>(null)
    val selectedMessageId = _selectedMessageId.asStateFlow()

    val listItems = getMessagesPagerUseCase()
        .registerToGeneralErrors { pager ->
            if (pager.messages.isEmpty()) ErrorContent.FullScreen(
                graphic = ErrorGraphic.Generic,
                title = LocalizationKey.ERROR_FETCH_MESSAGES,
                description = LocalizationKey.ERROR_FETCH_DESCRIPTION,
                primaryAction = ErrorAction.Retry(
                    label = LocalizationKey.ERROR_BUTTON_RETRY,
                    onRetrySuccess = ErrorAction.Navigate.Destination.Back,
                    onRetry = {
                        refreshMessagesUseCase(force = true)
                        getMessagesPagerUseCase().first().error == null
                    }
                ),
                secondaryAction = ErrorAction.Navigate(
                    label = LocalizationKey.ERROR_BUTTON_BACKTOHOME,
                    destination = ErrorAction.Navigate.Destination.Home
                )
            ) else {
                ErrorContent.Snackbar(text = LocalizationKey.ERROR_FETCH_LOADMORE)
            }.takeIf { pager.error != null }
        }
        .stateWhileSubscribed(MessagesPager())

    init {
        viewModelScope.launchReportingErrors {
            refreshMessagesUseCase()
        }
    }

    fun loadMore() {
        viewModelScope.launchReportingErrors {
            loadMoreMessagesUseCase()
        }
    }

    fun selectMessage(id: String?) {
        _selectedMessageId.value = id
    }
}
