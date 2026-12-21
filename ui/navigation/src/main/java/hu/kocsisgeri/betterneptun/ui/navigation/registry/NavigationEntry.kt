package hu.kocsisgeri.betterneptun.ui.navigation.registry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.MetadataScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import hu.kocsisgeri.betterneptun.ui.navigation.Navigator
import hu.kocsisgeri.betterneptun.ui.navigation.internal.registry.NavArgKey
import hu.kocsisgeri.betterneptun.ui.navigation.internal.registry.NavEntryInstallerImpl
import hu.kocsisgeri.betterneptun.ui.navigation.internal.registry.NavEntryScopeImpl
import kotlin.reflect.KClass

/**
 * Installer interface for registering navigation entries within an [EntryProviderScope].
 */
interface NavEntryInstaller {
    /**
     * Installs navigation entries into the given [scope].
     */
    fun install(
        navigator: Navigator,
        scope: EntryProviderScope<NavKey>
    )
}

/**
 * Scope that is available inside a [NavEntryInstaller]'s install block.
 *
 * @property navigator Navigator used for navigation between screens.
 */
interface NavEntryScope {

    val navigator: Navigator
}

/**
 * Creates a [NavEntryInstaller] for the reified navigation key type [T].
 *
 * @param T The type of [NavKey] representing the destination.
 * @param metadataScope Optional builder block to configure additional navigation metadata.
 * @param content The composable content to render for destination [T].
 *
 * @sample hu.kocsisgeri.betterneptun.ui.navigation.di.SampleModule
 */
inline fun <reified T : NavKey> navEntryInstaller(
    noinline metadataScope: MetadataScope.(T) -> Unit = {},
    noinline content: @Composable NavEntryScope.(T) -> Unit
) = navEntryInstaller(
    clazz = T::class,
    metadataScope = metadataScope,
    content = content
)

/**
 * Creates a [NavEntryInstaller] for the specified navigation key class [clazz].
 *
 * @param T The type of [NavKey] representing the destination.
 * @param clazz The [KClass] of the navigation key.
 * @param metadataScope Optional builder block to configure additional navigation metadata.
 * @param content The composable content to render for destination [T].
 *
 * @sample hu.kocsisgeri.betterneptun.ui.navigation.di.SampleModule
 */
fun <T : NavKey> navEntryInstaller(
    clazz: KClass<T>,
    metadataScope: MetadataScope.(T) -> Unit = {},
    content: @Composable NavEntryScope.(T) -> Unit
): NavEntryInstaller {
    return NavEntryInstallerImpl(
        entry = { navigator ->
            addEntryProvider(
                clazz = clazz,
                metadata = { key ->
                    metadata {
                        put(key = NavArgKey, value = key)
                        metadataScope(key)
                    }
                },
                content = {
                    val scope = remember(navigator) {
                        NavEntryScopeImpl(navigator)
                    }
                    content(scope, it)
                }
            )
        }
    )
}
