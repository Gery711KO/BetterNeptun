package hu.kocsisgeri.betterneptun.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.navigation3.runtime.NavKey
import hu.kocsisgeri.betterneptun.ui.navigation.internal.DefaultNavigator
import hu.kocsisgeri.betterneptun.ui.navigation.options.PopOptions
import hu.kocsisgeri.betterneptun.ui.navigation.registry.NavEntryInstaller

/**
 * Interface defining the navigation operations and state management for the application.
 *
 * It manages a backstack of [NavKey]s and provides methods for forward and backward
 * navigation, as well as high-level UI rendering via the [Content] composable.
 */
@Stable
interface Navigator {

    /**
     * The current stack of navigation keys representing the history of screens.
     * The last element in the list represents the currently active screen.
     */
    val backStack: List<NavKey>

    /**
     * Represents the key of the screen currently at the top of the [backStack].
     */
    val currentScreen: NavKey

    /**
     * Renders the UI content corresponding to the current state of the navigation backstack.
     *
     * This function acts as the primary entry point for displaying screens, managing
     * their lifecycle, and applying the appropriate transitions between destinations.
     */
    @Composable
    fun Content()

    /**
     * Navigates to a new destination by adding the provided [NavKey] to the backstack.
     * The navigation only occurs if the current state allows navigation (e.g., the current screen is loaded).
     *
     * @param screen The key representing the destination screen to navigate to.
     * @param singleTop If true the same screen can only be on top once. Otherwise, there can be multiple
     * instances of the same screen on top of the backstack.
     * @param popOptions Sets the [PopOptions] for [screen] that is used when calling [Navigator.pop].
     */
    fun push(
        screen: NavKey,
        singleTop: Boolean = true,
        popOptions: PopOptions? = null
    )

    /**
     * Navigates one step back in the backstack or to a specific destination.
     *
     * @return `true` if the backstack was successfully modified, `false` if the
     * backstack contains only the start destination or if navigation is currently disabled.
     */
    fun pop(): Boolean

    /**
     * Navigates one step back in the backstack or to a specific destination.
     *
     * @param toScreen The optional [NavKey] to navigate back to. If provided, the backstack is
     * popped until this destination is reached. If null, only the top entry is removed.
     * @param inclusive Whether to also pop the [toScreen] screen when navigating back.
     * @return `true` if the backstack was successfully modified, `false` if the
     * backstack contains only the start destination or if navigation is currently disabled.
     */
    fun pop(
        toScreen: NavKey,
        inclusive: Boolean = false,
    ): Boolean

    /**
     * Replaces the current screen at the top of the backstack [with] the provided [NavKey].
     *
     * This operation removes the last entry and adds the new one, ensuring the backstack
     * size remains the same.
     *
     * @param with The key representing the new destination screen.
     */
    fun replaceTop(with: NavKey)

    /**
     * Resets the entire navigation stack and puts [screen] on top in order.
     *
     * @param screen screen or list of screens to put on the navigation stack.
     */
    fun resetTo(vararg screen: NavKey)

    /**
     * Returns whether navigation is allowed on [currentScreen] or not.
     */
    fun isNavigationAllowed(): State<Boolean>

    companion object {

        /**
         * Creates and returns an instance of the [Navigator] with the specified starting destination
         * and available navigation entries.
         *
         * @param startDestination The initial [NavKey] to be placed on the backstack.
         * @param navigationEntryInstallers A collection of [NavEntryInstaller] objects that provides the
         * installation for registered destinations.
         * @return A new [Navigator] instance initialized with the provided configuration.
         */
        fun createNavigator(
            startDestination: NavKey,
            navigationEntryInstallers: Collection<NavEntryInstaller>,
        ): Navigator = DefaultNavigator(
            startDestination = startDestination,
            navigationEntryInstallers = navigationEntryInstallers,
        )
    }
}
