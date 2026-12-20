package hu.kocsisgeri.betterneptun.ui.error

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.LifecycleStartEffect
import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorAction
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import hu.kocsisgeri.betterneptun.localization.localized
import hu.kocsisgeri.betterneptun.ui.designsystem.composable.snackbar.StackedSnackbarAnimation
import hu.kocsisgeri.betterneptun.ui.designsystem.composable.snackbar.StackedSnackbarDuration
import hu.kocsisgeri.betterneptun.ui.designsystem.composable.snackbar.StackedSnackbarHost
import hu.kocsisgeri.betterneptun.ui.designsystem.composable.snackbar.rememberStackedSnackbarHostState
import hu.kocsisgeri.betterneptun.ui.navigation.Navigator
import hu.kocsisgeri.betterneptun.ui.navigation.destination.GeneralErrorDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.HomeDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.LoadingDestination
import hu.kocsisgeri.betterneptun.ui.theme.BetterNeptunTheme.typography
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import timber.log.Timber

@Composable
fun ErrorHost(
    errorBus: ErrorBus,
    navigator: Navigator,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = rememberStackedSnackbarHostState(
        maxStack = 5,
        animation = StackedSnackbarAnimation.Bounce
    )
    var activePopUp by remember { mutableStateOf<ErrorContent.PopUp?>(null) }

    LifecycleStartEffect(Unit) {
        val errorJob = scope.launch {
            errorBus.errorEvents.buffer(Channel.UNLIMITED)
                .flatMapConcat { error ->
                    val errorSource = navigator.currentScreen

                    snapshotFlow { navigator.isNavigationAllowed().value }
                        .filter { it }
                        .take(1)
                        .map { error to errorSource }
                        .onEach { (error, source) ->
                            Timber.tag("ErrorHost").d("[$source] - Currently processing: $error")
                        }
                }
                .collect { (errorContent, source) ->
                    val canNavigateToError = source::class == navigator.currentScreen::class

                    if (!canNavigateToError && errorContent is ErrorContent.FullScreen) {
                        Timber.tag("ErrorHost").d("[$source] - Navigation is not possible to: $errorContent")
                    }

                    Timber.tag("ErrorHost").d("[${navigator.currentScreen}] - Error received: $errorContent")

                    when (errorContent) {
                        is ErrorContent.FullScreen -> {
                            if (navigator.currentScreen != GeneralErrorDestination) {
                                errorBus.setErrorContent(errorContent)
                                navigator.push(GeneralErrorDestination)
                            }
                        }

                        is ErrorContent.Snackbar -> {
                            snackbarHostState.showWarningSnackbar(
                                title = errorContent.text,
                                duration = StackedSnackbarDuration.Short
                            )
                        }

                        is ErrorContent.PopUp -> {
                            activePopUp = errorContent
                        }
                    }
                }
        }

        onStopOrDispose {
            errorJob.cancel()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { StackedSnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        padding // Inner content processes screen-specific padding.
        content()

        activePopUp?.let { popUp ->
            AlertDialog(
                onDismissRequest = { activePopUp = null },
                title = {
                    Text(
                        text = popUp.title.localized(),
                        style = typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = popUp.description.localized(),
                        style = typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            activePopUp = null
                            when (popUp.button.destination) {
                                ErrorAction.Navigate.Destination.Back -> navigator.pop()
                                ErrorAction.Navigate.Destination.Loading -> navigator.resetTo(
                                    LoadingDestination
                                )

                                ErrorAction.Navigate.Destination.Home -> navigator.pop(
                                    toScreen = HomeDestination
                                )
                            }
                        }
                    ) {
                        Text(popUp.button.label.localized())
                    }
                }
            )
        }
    }
}
