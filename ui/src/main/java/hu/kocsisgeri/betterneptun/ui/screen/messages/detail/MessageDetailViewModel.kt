package hu.kocsisgeri.betterneptun.ui.screen.messages.detail

import androidx.lifecycle.SavedStateHandle
import hu.kocsisgeri.betterneptun.domain.usecase.messages.GetMessageDetailUseCase
import hu.kocsisgeri.betterneptun.ui.core.ComposeViewModel
import hu.kocsisgeri.betterneptun.ui.navigation.destination.MessageDetailDestination
import hu.kocsisgeri.betterneptun.ui.navigation.utils.toNavKey
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MessageDetailViewModel(
    messageId: String?,
    getMessageDetailUseCase: GetMessageDetailUseCase,
    savedStateHandle: SavedStateHandle,
) : ComposeViewModel() {

    private val args = messageId ?: savedStateHandle.toNavKey<MessageDetailDestination>().messageId

    val message = getMessageDetailUseCase(args).stateWhileSubscribed(null)
}
