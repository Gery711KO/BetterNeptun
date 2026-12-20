package hu.kocsisgeri.betterneptun.ui.navigation.utils

import androidx.lifecycle.SavedStateHandle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import hu.kocsisgeri.betterneptun.common.utils.serialization.Serialization
import hu.kocsisgeri.betterneptun.ui.navigation.internal.registry.NavArgKey
import hu.kocsisgeri.betterneptun.ui.navigation.transition.Transition
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

/**
 * Checks if the [NavKey] of this [Scene] is a subclass of or the same class as the specified
 * [transition] class.
 *
 * @param transition The [KClass] to check against the scene's key.
 * @return `true` if the scene's key can be assigned to the given [transition] class,
 * `false` otherwise.
 */
fun <T : @Serializable Transition> Scene<NavKey>.isSubclassOf(transition: KClass<T>): Boolean {
    val navKey = requireNotNull(metadata[NavArgKey])
    return transition.java.isAssignableFrom(navKey::class.java)
}

inline fun <reified T : NavKey> SavedStateHandle.toNavKey(): T {
    val raw = checkNotNull(get<String>("nav_key_json"))
    return Serialization.instance.decodeFromString<T>(raw)
}

internal fun NavEntry<NavKey>.getNavKey() = requireNotNull(metadata[NavArgKey])

