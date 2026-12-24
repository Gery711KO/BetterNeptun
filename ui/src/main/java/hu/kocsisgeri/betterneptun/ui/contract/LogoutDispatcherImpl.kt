package hu.kocsisgeri.betterneptun.ui.contract

import hu.kocsisgeri.betterneptun.domain.auth.LogoutDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.core.annotation.Singleton

@Singleton
class LogoutDispatcherImpl: LogoutDispatcher {

    private val onLogoutChannel = Channel<Unit>(Channel.BUFFERED)
    override val onLogoutFlow = onLogoutChannel.receiveAsFlow()

    override fun dispatch() {
        onLogoutChannel.trySend(Unit)
    }
}
