package hu.kocsisgeri.betterneptun.ui.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

abstract class ComposeViewModel : ViewModel() {

    protected fun <T> Flow<T>.stateWhileSubscribed(default: T, timeout: Duration = 5.seconds) =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(timeout), default)

    protected fun <T> StateFlow<T>.stateWhileSubscribed(timeout: Duration = 5.seconds) =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(timeout), value)
}
