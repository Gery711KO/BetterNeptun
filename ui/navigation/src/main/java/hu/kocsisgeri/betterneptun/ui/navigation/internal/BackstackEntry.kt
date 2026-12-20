package hu.kocsisgeri.betterneptun.ui.navigation.internal

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.navigation3.runtime.NavKey
import hu.kocsisgeri.betterneptun.ui.navigation.internal.options.NavigationOption

internal data class BackstackEntry<T : NavKey>(
    val key: T,
    internal val navigationOptions: List<NavigationOption> = listOf(NavigationOption.SingleTop)
) {

    var isPredictiveBackInProgress by mutableStateOf(false)
    var lifecycleState: Lifecycle.State by mutableStateOf(Lifecycle.State.INITIALIZED)

    val canNavigate by derivedStateOf {
        lifecycleState.isAtLeast(Lifecycle.State.RESUMED) || isPredictiveBackInProgress
    }
}
