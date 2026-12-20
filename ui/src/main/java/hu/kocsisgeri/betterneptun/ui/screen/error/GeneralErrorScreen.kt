package hu.kocsisgeri.betterneptun.ui.screen.error

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorAction
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorGraphic
import hu.kocsisgeri.betterneptun.domain.localization.Localization
import hu.kocsisgeri.betterneptun.localization.localized
import hu.kocsisgeri.betterneptun.ui.designsystem.R
import hu.kocsisgeri.betterneptun.ui.designsystem.composable.LoadingLottie
import hu.kocsisgeri.betterneptun.ui.theme.BetterNeptunPreview
import hu.kocsisgeri.betterneptun.ui.theme.BetterNeptunTheme.dimens
import hu.kocsisgeri.betterneptun.ui.theme.BetterNeptunTheme.typography
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun GeneralErrorScreen(
    viewModel: GeneralErrorViewModel = koinViewModel(),
    onBack: () -> Unit,
    onRetryAppStart: () -> Unit,
    onSetStartDestinationToHome: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val content by viewModel.latestErrorContent.collectAsStateWithLifecycle()

    LifecycleStartEffect(Unit) {
        scope.launch {
            viewModel.errorNavigation.collect { destination ->
                when (destination) {
                    ErrorAction.Navigate.Destination.Back -> onBack()
                    ErrorAction.Navigate.Destination.Loading -> onRetryAppStart()
                    ErrorAction.Navigate.Destination.Home -> onSetStartDestinationToHome()
                }
            }
        }
        onStopOrDispose {  }
    }

    BackHandler {
        // Keep user on error screen.
    }

    AnimatedContent(
        modifier = Modifier.fillMaxSize(),
        targetState = content,
        transitionSpec = {
            fadeIn(tween(300)) togetherWith fadeOut(tween(300))
        }
    ) { content ->
        ErrorScreenContent(
            content = content,
            isLoading = isLoading,
            onLaunchAction = viewModel::launchAction
        )
    }
}

@Composable
private fun ErrorScreenContent(
    content: ErrorContent.FullScreen?,
    isLoading: Boolean,
    onLaunchAction: (ErrorAction) -> Unit,
) {
    content?.let { content ->
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(dimens.screenPadding),
                    contentAlignment = Alignment.Center
                ) {
                    BoxWithConstraints(
                        modifier = Modifier.widthIn(max = 560.dp)
                    ) {
                        val isWide = maxWidth >= 480.dp
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(dimens.itemSpacing)
                            ) {
                                content.secondaryAction?.let { cta ->
                                    OutlinedButton(
                                        modifier = Modifier.weight(1f),
                                        enabled = !isLoading,
                                        onClick = { onLaunchAction(cta) }
                                    ) {
                                        Text(
                                            text = cta.label.localized(),
                                            style = typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Button(
                                    modifier = Modifier.weight(1f),
                                    enabled = !isLoading,
                                    onClick = { onLaunchAction(content.primaryAction) }
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(dimens.itemSpacing),
                                        modifier = Modifier.animateContentSize()
                                    ) {
                                        Text(
                                            text = content.primaryAction.label.localized(),
                                            style = typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        AnimatedVisibility(visible = isLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(dimens.medium),
                                                color = ButtonDefaults.buttonColors().disabledContentColor
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(dimens.itemSpacing)
                            ) {
                                Button(
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isLoading,
                                    onClick = { onLaunchAction(content.primaryAction) }
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(dimens.itemSpacing),
                                        modifier = Modifier.animateContentSize()
                                    ) {
                                        Text(
                                            text = content.primaryAction.label.localized(),
                                            style = typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        AnimatedVisibility(visible = isLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(dimens.medium),
                                                color = ButtonDefaults.buttonColors().disabledContentColor
                                            )
                                        }
                                    }
                                }
                                content.secondaryAction?.let { cta ->
                                    OutlinedButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !isLoading,
                                        onClick = { onLaunchAction(cta) }
                                    ) {
                                        Text(
                                            text = cta.label.localized(),
                                            style = typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            val lottieRes = when (content.graphic) {
                ErrorGraphic.Generic -> R.raw.error_lottie
                ErrorGraphic.Network -> R.raw.network_error_lottie
                ErrorGraphic.Server -> R.raw.error_lottie
            }
            val composition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(lottieRes)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(dimens.itemSpacing),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .padding(dimens.screenPadding)
                ) {
                    Spacer(Modifier.weight(1f))
                    Crossfade(isLoading) { loading ->
                        if (loading) LoadingLottie()
                        else LottieAnimation(
                            composition = composition,
                            modifier = Modifier.size(dimens.logoSizeSmall)
                        )
                    }
                    Text(
                        text = content.title.localized(),
                        style = typography.headlineSmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = content.description.localized(),
                        style = typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.weight(2f))
                }
            }
        }
    }
}

@BetterNeptunPreview
@Composable
private fun GeneralErrorScreenPreview() {
    ErrorScreenContent(
        isLoading = false,
        content = ErrorContent.FullScreen(
            graphic = ErrorGraphic.Generic,
            title = Localization.fromString("Hiba"),
            description = Localization.fromString("Valami hiba történt, próbáld újra később."),
            primaryAction = ErrorAction.Navigate(
                label = Localization.fromString("Újra"),
                destination = ErrorAction.Navigate.Destination.Home
            )
        ),
        onLaunchAction = { }
    )
}