package hu.kocsisgeri.betterneptun.ui.error

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
import hu.kocsisgeri.betterneptun.ui.navigation.options.NavigationOptions
import hu.kocsisgeri.betterneptun.ui.theme.BetterNeptunTheme.typography
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.buffer
import org.koin.compose.koinInject
import timber.log.Timber

@Composable
fun ErrorHost(
    modifier: Modifier = Modifier,
    errorBus: ErrorBus = koinInject(),
    navigator: Navigator = koinInject(),
    content: @Composable () -> Unit
) {
    val snackbarHostState = rememberStackedSnackbarHostState(
        maxStack = 5,
        animation = StackedSnackbarAnimation.Bounce
    )
    var activePopUp by remember { mutableStateOf<ErrorContent.PopUp?>(null) }

    LaunchedEffect(Unit) {
        errorBus.errorEvents
            .buffer(Channel.UNLIMITED)
            .collect { errorContent ->
                Timber.tag("ERROR-GATE").d("[${navigator.currentScreen}] - Error received: $errorContent")
                when (errorContent) {
                    is ErrorContent.FullScreen -> {
                        if (navigator.currentScreen != GeneralErrorDestination) {
                            errorBus.setErrorContent(errorContent)
                            navigator.showError(errorContent)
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
                                ErrorAction.Navigate.Destination.Back -> navigator.navigateBack()
                                ErrorAction.Navigate.Destination.Loading -> navigator.navigate(
                                    to = LoadingDestination,
                                    options = NavigationOptions(overrideBackStack = emptyList())
                                )
                                ErrorAction.Navigate.Destination.Home -> navigator.navigateBack(
                                    to = HomeDestination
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
