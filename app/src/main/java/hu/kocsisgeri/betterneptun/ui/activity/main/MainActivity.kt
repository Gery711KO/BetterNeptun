package hu.kocsisgeri.betterneptun.ui.activity.main

import android.app.UiModeManager
import android.os.Bundle
import androidx.activity.SystemBarStyle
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
import com.gery711k.destinator.Destinator
import com.gery711k.destinator.DestinatorHost
import com.gery711k.destinator.rememberDestinator
import hu.kocsisgeri.betterneptun.domain.auth.LogoutDispatcher
import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.localization.Localizer
import hu.kocsisgeri.betterneptun.domain.model.ThemeMode
import hu.kocsisgeri.betterneptun.localization.ProvideLocalization
import hu.kocsisgeri.betterneptun.localization.rememberLocalizationProviderScope
import hu.kocsisgeri.betterneptun.ui.core.permission.PermissionHandler
import hu.kocsisgeri.betterneptun.ui.error.ErrorHost
import hu.kocsisgeri.betterneptun.ui.navigation.destination.LoadingDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.LoginDestination
import hu.kocsisgeri.betterneptun.ui.theme.BetterNeptunTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.android.inject
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by inject()
    private val registry: Destinator.Registry by inject()
    private val errorBus: ErrorBus by inject()
    private val logoutDispatcher: LogoutDispatcher by inject()

    private val permissionHandler: PermissionHandler by inject()

    private val localizer: Localizer by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        val initialThemeMode = runBlocking {
            viewModel.themeMode.first()
        }

        val splashScreen = installSplashScreen()
        splashScreen.setOnExitAnimationListener { it.remove() }
        super.onCreate(savedInstanceState)

        permissionHandler.getPermissions(this).launchIn(lifecycleScope)

        setContent {
            val navigator = rememberDestinator(LoadingDestination)

            LaunchedEffect(Unit) {
                logoutDispatcher.onLogoutFlow.collect {
                    navigator.resetTo(LoginDestination)
                }
            }

            NonContentExtras(navigator)
            MainContent(initialThemeMode, navigator)
        }
    }

    @Composable
    private fun NonContentExtras(navigator: Destinator) {
        LaunchedEffect(navigator.currentDestination) {
            Timber.tag("Navigation").d("BackStack: ${navigator.backStack.toList()}")
        }
    }

    @Composable
    private fun MainContent(
        initialTheme: ThemeMode,
        navigator: Destinator
    ) {
        val localizationProviderScope = rememberLocalizationProviderScope(localizer)
        val themeMode by viewModel.themeMode.collectAsStateWithLifecycle(initialTheme)

        LaunchedEffect(themeMode) {
            applyOsNightMode(themeMode)
        }

        val useDarkTheme = when (themeMode) {
            ThemeMode.AUTO -> isSystemInDarkTheme()
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }

        LaunchedEffect(useDarkTheme) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                ) { useDarkTheme },
                navigationBarStyle = SystemBarStyle.auto(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                ) { useDarkTheme }
            )
        }

        BetterNeptunTheme {
            localizationProviderScope.ProvideLocalization {
                ErrorHost(
                    navigator = navigator,
                    errorBus = errorBus
                ) {
                    DestinatorHost(
                        destinator = navigator,
                        registry = registry
                    )
                }
            }
        }
    }

    private fun applyOsNightMode(themeMode: ThemeMode) {
        val uiModeManager = getSystemService(UI_MODE_SERVICE) as UiModeManager
        val osMode = when (themeMode) {
            ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
            ThemeMode.AUTO -> UiModeManager.MODE_NIGHT_AUTO
        }
        uiModeManager.setApplicationNightMode(osMode)
    }
}
