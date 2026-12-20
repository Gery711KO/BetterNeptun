package hu.kocsisgeri.betterneptun.ui.activity.main

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.model.ThemeMode
import hu.kocsisgeri.betterneptun.domain.localization.Localizer
import hu.kocsisgeri.betterneptun.localization.ProvideLocalization
import hu.kocsisgeri.betterneptun.localization.rememberLocalizationProviderScope
import hu.kocsisgeri.betterneptun.ui.core.permission.PermissionHandler
import hu.kocsisgeri.betterneptun.ui.error.ErrorHost
import hu.kocsisgeri.betterneptun.ui.navigation.Navigator
import hu.kocsisgeri.betterneptun.ui.theme.BetterNeptunTheme
import kotlinx.coroutines.flow.launchIn
import org.koin.android.ext.android.inject
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by inject()
    private val navigator: Navigator by inject()
    private val errorBus: ErrorBus by inject()

    private val permissionHandler: PermissionHandler by inject()

    private val localizer: Localizer by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setOnExitAnimationListener { it.remove() }
        super.onCreate(savedInstanceState)

        permissionHandler.getPermissions(this).launchIn(lifecycleScope)

        enableEdgeToEdge()
        setContent {
            NonContentExtras()
            MainContent()
        }
    }

    @Composable
    private fun NonContentExtras() {
        LaunchedEffect(navigator.currentScreen) {
            Timber.tag("Navigation").d("BackStack: ${navigator.backStack.toList()}")
        }
    }

    @Composable
    private fun MainContent() {
        val localizationProviderScope = rememberLocalizationProviderScope(localizer)
        val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

        BetterNeptunTheme(
            darkTheme = when (themeMode) {
                ThemeMode.AUTO -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
        ) {
            localizationProviderScope.ProvideLocalization {
                ErrorHost(
                    navigator = navigator,
                    errorBus = errorBus
                ) {
                    navigator.Content()
                }
            }
        }
    }
}
