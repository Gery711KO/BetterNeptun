package hu.kocsisgeri.betterneptun.ui.navigation.di

import androidx.compose.material3.Text
import androidx.navigation3.runtime.NavKey
import hu.kocsisgeri.betterneptun.ui.navigation.Navigator
import hu.kocsisgeri.betterneptun.ui.navigation.destination.LoadingDestination
import hu.kocsisgeri.betterneptun.ui.navigation.registry.NavigationRegistry
import hu.kocsisgeri.betterneptun.ui.navigation.registry.navEntryInstaller
import kotlinx.serialization.Serializable
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Qualifier
import org.koin.core.annotation.Single

@Module
@Configuration
class NavigationModule {

    @Single
    fun provideNavigator(
        registry: NavigationRegistry,
    ): Navigator = Navigator.createNavigator(
        startDestination = LoadingDestination,
        navigationEntryInstallers = registry.navigationEntries,
    )
}

@Module
internal class SampleModule {

    @Serializable
    class SampleDestination: NavKey

    /**
     * **IMPORTANT**: Always annotate with [Single] and [Qualifier] in the DI module.
     */
    @Single @Qualifier(SampleDestination::class)
    fun sampleScreen() = navEntryInstaller<SampleDestination> {
        Text("Preview content")
    }
}
