package hu.kocsisgeri.betterneptun.ui.navigation.registry

import androidx.compose.material3.Text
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
import kotlinx.serialization.Serializable
import org.koin.core.annotation.Module
import org.koin.core.annotation.Qualifier
import org.koin.core.annotation.Single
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
 * @param metadata Optional builder block to configure additional navigation metadata.
 * @param content The composable content to render for destination [T].
 *
 * @sample SampleModule
 */
inline fun <reified T : NavKey> navEntryInstaller(
    noinline metadata: (T) -> Map<String, Any> = { emptyMap() },
    noinline content: @Composable NavEntryScope.(T) -> Unit
) = navEntryInstaller(
    clazz = T::class,
    metadata = metadata,
    content = content
)

/**
 * Creates a [NavEntryInstaller] for the specified navigation key class [clazz].
 *
 * @param T The type of [NavKey] representing the destination.
 * @param clazz The [KClass] of the navigation key.
 * @param metadata Optional builder block to configure additional navigation metadata.
 * @param content The composable content to render for destination [T].
 *
 * @sample SampleModule
 */
fun <T : NavKey> navEntryInstaller(
    clazz: KClass<T>,
    metadata: (T) -> Map<String, Any> = { emptyMap() },
    content: @Composable NavEntryScope.(T) -> Unit
): NavEntryInstaller {
    return NavEntryInstallerImpl(
        entry = { navigator ->
            addEntryProvider(
                clazz = clazz,
                metadata = { key ->
                    metadata(key) + metadata {
                        put(NavArgKey, key)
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
