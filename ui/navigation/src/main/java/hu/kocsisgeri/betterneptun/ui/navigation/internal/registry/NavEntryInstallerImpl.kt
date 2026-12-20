package hu.kocsisgeri.betterneptun.ui.navigation.internal.registry

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import hu.kocsisgeri.betterneptun.ui.navigation.Navigator
import hu.kocsisgeri.betterneptun.ui.navigation.registry.NavEntryInstaller

internal class NavEntryInstallerImpl(
    val entry: EntryProviderScope<NavKey>.(Navigator) -> Unit
) : NavEntryInstaller {

    override fun install(
        navigator: Navigator,
        scope: EntryProviderScope<NavKey>
    ) {
        with(scope) { entry(navigator) }
    }
}
