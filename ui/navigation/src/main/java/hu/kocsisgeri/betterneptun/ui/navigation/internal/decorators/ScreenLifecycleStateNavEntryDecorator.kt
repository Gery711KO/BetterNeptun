package hu.kocsisgeri.betterneptun.ui.navigation.internal.decorators

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import hu.kocsisgeri.betterneptun.ui.navigation.internal.BackstackEntry
import hu.kocsisgeri.betterneptun.ui.navigation.internal.DefaultNavigator
import hu.kocsisgeri.betterneptun.ui.navigation.utils.getNavKey

@Composable
internal fun rememberScreenLifecycleStateNavEntryDecorator(
    navigator: DefaultNavigator
) = remember(navigator) {
    ScreenLifecycleStateNavEntryDecorator(navigator)
}

internal class ScreenLifecycleStateNavEntryDecorator(val navigator: DefaultNavigator) : NavEntryDecorator<NavKey>(
    decorate = { entry ->
        val args = entry.getNavKey()

        val lifecycle = LocalLifecycleOwner.current.lifecycle
        val currentState by lifecycle.currentStateAsState()
        val currentScreen by remember(navigator.backStack) {
            computedStateOf { navigator.backstackEntry(args) }
        }

        SyncPredictiveBackState(currentScreen, navigator)

        LaunchedEffect(currentState, currentScreen) {
            currentScreen?.lifecycleState = currentState
        }

        entry.Content()
    }
)

@Composable
private fun SyncPredictiveBackState(
    entry: BackstackEntry<NavKey>?,
    navigator: DefaultNavigator
) {
    val dispatcherOwner = LocalNavigationEventDispatcherOwner.current ?: return
    val dispatcher = dispatcherOwner.navigationEventDispatcher

    LaunchedEffect(dispatcher, navigator) {
        dispatcher.transitionState.collect { state ->
            entry?.isPredictiveBackInProgress = state is NavigationEventTransitionState.InProgress
        }
    }
}
