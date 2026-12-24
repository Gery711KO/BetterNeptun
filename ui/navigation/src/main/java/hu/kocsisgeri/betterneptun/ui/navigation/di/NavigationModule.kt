package hu.kocsisgeri.betterneptun.ui.navigation.di

import com.gery711k.destinator.Destinator
import com.gery711k.destinator.deeplink.DeeplinkResolver
import com.gery711k.destinator.entry.NavEntryInstaller
import hu.kocsisgeri.betterneptun.ui.navigation.destination.LoadingDestination
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import org.koin.core.annotation.Singleton

@Module
@Configuration
class NavigationModule {

    @Single
    fun provideDestinatorRegistry(installer: List<NavEntryInstaller>) =
        Destinator.Registry(installer)

    @Single
    fun provideNavigator() =
        Destinator.create(startDestination = LoadingDestination)

    @Singleton
    fun provideDeeplinkResolver(registry: Destinator.Registry) =
        DeeplinkResolver(registry.deeplinkRegistry)
}
