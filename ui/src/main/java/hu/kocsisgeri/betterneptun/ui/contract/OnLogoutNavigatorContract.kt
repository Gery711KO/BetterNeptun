package hu.kocsisgeri.betterneptun.ui.contract

import hu.kocsisgeri.betterneptun.domain.auth.LogoutDispatcher
import hu.kocsisgeri.betterneptun.domain.auth.LogoutRegistry
import hu.kocsisgeri.betterneptun.domain.auth.OnLogoutCallback
import org.koin.core.annotation.Singleton

@Singleton(createdAtStart = true)
class OnLogoutNavigatorContract(
    val logoutDispatcher: LogoutDispatcher,
    logoutRegistry: LogoutRegistry
) : OnLogoutCallback {

    init {
        logoutRegistry.register(this)
    }

    override suspend fun onLogout() {
        logoutDispatcher.dispatch()
    }
}
