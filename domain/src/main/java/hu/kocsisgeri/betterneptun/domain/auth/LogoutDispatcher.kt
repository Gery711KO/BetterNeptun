package hu.kocsisgeri.betterneptun.domain.auth

import kotlinx.coroutines.flow.Flow

interface LogoutDispatcher {

    val onLogoutFlow: Flow<Unit>

    fun dispatch()
}
