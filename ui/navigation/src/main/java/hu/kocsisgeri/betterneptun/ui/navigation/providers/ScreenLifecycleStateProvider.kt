package hu.kocsisgeri.betterneptun.ui.navigation.providers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import hu.kocsisgeri.betterneptun.ui.navigation.BackstackEntry
import hu.kocsisgeri.betterneptun.ui.navigation.DefaultNavigator


@Composable
internal fun ScreenLifecycleStateProvider(
    key: NavKey,
    navigator: DefaultNavigator,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentState by lifecycle.currentStateAsState()
    val currentScreen by remember(navigator.backStack) {
        computedStateOf { navigator.backstackEntry(key) }
    }

    SyncPredictiveBackState(currentScreen, navigator)

    LaunchedEffect(currentState, currentScreen) {
        currentScreen?.lifecycleState = currentState
    }
}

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