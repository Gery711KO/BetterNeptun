package hu.kocsisgeri.betterneptun.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import androidx.navigationevent.NavigationEvent
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import hu.kocsisgeri.betterneptun.ui.navigation.destination.GeneralErrorDestination
import hu.kocsisgeri.betterneptun.ui.navigation.options.NavigationOptions
import hu.kocsisgeri.betterneptun.ui.navigation.providers.SavedStateHandleArgsProvider
import hu.kocsisgeri.betterneptun.ui.navigation.providers.ScreenLifecycleStateProvider
import hu.kocsisgeri.betterneptun.ui.navigation.registry.NavigationEntry
import hu.kocsisgeri.betterneptun.ui.navigation.transition.ErrorTransition
import hu.kocsisgeri.betterneptun.ui.navigation.transition.SharedBoundsTransition
import hu.kocsisgeri.betterneptun.ui.navigation.transition.SplashTransition
import hu.kocsisgeri.betterneptun.ui.navigation.transition.Transition
import hu.kocsisgeri.betterneptun.ui.navigation.utils.isSubclassOf
import hu.kocsisgeri.betterneptun.ui.theme.ProvideSharedTransitionScope
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

/**
 * Interface defining the navigation operations and state management for the application.
 *
 * It manages a backstack of [NavKey]s and provides methods for forward and backward
 * navigation, as well as high-level UI rendering via the [Content] composable.
 */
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
     * @param to The key representing the destination screen to navigate to.
     * @param options The options for the current navigation.
     */
    fun navigate(
        to: NavKey,
        options: NavigationOptions = NavigationOptions()
    )

    /**
     * Navigates one step back in the backstack or to a specific destination.
     *
     * @param to The optional [NavKey] to navigate back to. If provided, the backstack is
     * popped until this destination is reached. If null, only the top entry is removed.
     * @param options The options for the current navigation.
     * @return `true` if the backstack was successfully modified, `false` if the
     * backstack contains only the start destination or if navigation is currently disabled.
     */
    fun navigateBack(
        to: NavKey? = null,
        options: NavigationOptions? = null
    ): Boolean

    /**
     * Replaces the current screen at the top of the backstack with the provided [NavKey].
     *
     * This operation removes the last entry and adds the new one, ensuring the backstack
     * size remains the same.
     *
     * @param with The key representing the new destination screen.
     */
    fun replaceCurrent(with: NavKey)

    fun showError(errorContent: ErrorContent.FullScreen)

    companion object {

        /**
         * Creates and returns an instance of the [Navigator] with the specified starting destination
         * and available navigation entries.
         *
         * @param startDestination The initial [NavKey] to be placed on the backstack.
         * @param navigationEntries A collection of [NavigationEntry] objects that define the mapping
         * between keys and their respective Composable screens.
         * @return A new [Navigator] instance initialized with the provided configuration.
         */
        fun createNavigator(
            startDestination: NavKey,
            navigationEntries: Collection<NavigationEntry>,
        ): Navigator = DefaultNavigator(
            startDestination = startDestination,
            navigationEntries = navigationEntries,
        )
    }
}

@Immutable
internal class DefaultNavigator(
    val startDestination: NavKey,
    val navigationEntries: Collection<NavigationEntry>,
) : Navigator {

    private val _backStack = mutableStateListOf(
        BackstackEntry(key = startDestination)
    )

    override val backStack: List<NavKey> by derivedStateOf { _backStack.map { it.key } }
    override val currentScreen: NavKey by derivedStateOf { _backStack.last().key }

    internal fun backstackEntry(entry: NavKey) =
        _backStack.find { it.key == entry }

    @Composable
    override fun Content() {
        DefaultNavDisplay(
            navigator = this,
            navigationEntries = navigationEntries,
            transitionSpec = { findTransition(isPopTransition = false) },
            popTransitionSpec = { findTransition(isPopTransition = true) },
            predictivePopTransitionSpec = { findTransition(isPopTransition = true) },
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
    }

    override fun navigate(
        to: NavKey,
        options: NavigationOptions
    ) {
        if (options.isSingleTop && backStack.contains(to)) {
            val index = _backStack.indexOfFirst { it.key == to }
            val entry = _backStack[index]
            _backStack[index] = entry.copy(navigationOptions = options)

            return
        }

        val currentEntry = _backStack.lastOrNull()

        if (currentEntry?.canNavigate == true) {
            _backStack.add(
                BackstackEntry(
                    key = to,
                    navigationOptions = options,
                )
            )

            handleBackStackOverrideOption(
                topEntry = to,
                options = options
            )
        }
    }

    override fun navigateBack(
        to: NavKey?,
        options: NavigationOptions?
    ): Boolean {
        val backEntry = _backStack.lastOrNull()
        if (backEntry?.canNavigate == false) return false

        val toDestination = _backStack.find { it.key == to }
        if (toDestination != null) {
            val targetIndex = backStack.indexOfLast { it == to }
            if (targetIndex != -1) {
                val list = _backStack.subList(0, targetIndex)

                _backStack.removeAll(_backStack - list.toSet())
            }
        } else {
            _backStack.removeLastOrNull()
        }

        val finalOptions = options ?: toDestination?.navigationOptions

        handleBackStackOverrideOption(
            topEntry = _backStack.last().key,
            options = finalOptions
        )

        if (finalOptions?.isInclusive == true) {
            _backStack.removeLastOrNull()
        }

        return true
    }

    override fun replaceCurrent(with: NavKey) {
        _backStack.removeLastOrNull()
        _backStack.add(BackstackEntry(key = with))
    }

    override fun showError(errorContent: ErrorContent.FullScreen) {
        val options = if (errorContent.inclusive) {
            NavigationOptions(overrideBackStack = emptyList())
        } else {
            NavigationOptions()
        }

        _backStack.add(
            BackstackEntry(
                key = GeneralErrorDestination,
                navigationOptions = options
            )
        )

        handleBackStackOverrideOption(
            topEntry = _backStack.last().key,
            options = options
        )
    }

    private fun handleBackStackOverrideOption(
        topEntry: NavKey,
        options: NavigationOptions?
    ) {
        if (options?.overrideBackStack != null) {
            val newBackStack = options.overrideBackStack.map { key ->
                BackstackEntry(key = key)
            }

            _backStack.removeAll { it.key != topEntry }
            _backStack.addAll(0, newBackStack)
        }
    }

    private fun AnimatedContentTransitionScope<Scene<NavKey>>.findTransition(
        isPopTransition: Boolean
    ): ContentTransform {
        val isToSplash = targetState.isSubclassOf(SplashTransition::class)
        val isFromSplash = initialState.isSubclassOf(SplashTransition::class)
        val isToShared = targetState.isSubclassOf(SharedBoundsTransition::class)
        val isFromShared = initialState.isSubclassOf(SharedBoundsTransition::class)
        val isError = initialState.isSubclassOf(
            ErrorTransition::class
        ) || targetState.isSubclassOf(ErrorTransition::class)

        return when {
            isError -> {
                Transition.crossFadeTransition(this)
            }

            isToSplash && isFromSplash -> {
                if (isPopTransition) Transition.popSplashTransition(this)
                else Transition.splashTransition(this)
            }

            isToShared && isFromShared -> {
                Transition.sharedTransition(this)
            }

            else -> {
                if (isPopTransition) Transition.popSlideTransition(this)
                else Transition.slideTransition(this)
            }
        }
    }

    @Composable
    private fun DefaultNavDisplay(
        modifier: Modifier,
        navigator: Navigator,
        entryDecorators: List<NavEntryDecorator<NavKey>> = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        transitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform =
            defaultTransitionSpec(),
        popTransitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform =
            defaultPopTransitionSpec(),
        predictivePopTransitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.(
            @NavigationEvent.SwipeEdge Int
        ) -> ContentTransform = defaultPredictivePopTransitionSpec(),
        navigationEntries: Collection<NavigationEntry>,
    ) {
        SharedTransitionLayout {
            ProvideSharedTransitionScope {
                NavDisplay(
                    sharedTransitionScope = this,
                    backStack = navigator.backStack,
                    onBack = { navigator.navigateBack() },
                    entryDecorators = entryDecorators,
                    transitionSpec = transitionSpec,
                    popTransitionSpec = popTransitionSpec,
                    predictivePopTransitionSpec = predictivePopTransitionSpec,
                    modifier = modifier,
                    entryProvider = entryProvider {
                        navigationEntries.forEach { destination ->
                            destinationEntry(
                                navigator = this@DefaultNavigator,
                                clazz = destination.key,
                                content = { screen ->
                                    destination.content(screen)
                                }
                            )
                        }
                    },
                )
            }
        }
    }
}

internal inline fun <reified K : @Serializable NavKey> EntryProviderScope<NavKey>.destinationEntry(
    navigator: DefaultNavigator,
    clazz: KClass<out K>,
    crossinline content: @Composable (K) -> Unit,
) {
    addEntryProvider(
        clazz = clazz,
        clazzContentKey = { clazz.java },
        content = { args ->
            ScreenLifecycleStateProvider(args, navigator)
            SavedStateHandleArgsProvider(args, content)
        }
    )
}

internal data class BackstackEntry<T : NavKey>(
    val key: T,
    internal val navigationOptions: NavigationOptions = NavigationOptions()
) {

    var isPredictiveBackInProgress by mutableStateOf(false)
    var lifecycleState: Lifecycle.State by mutableStateOf(Lifecycle.State.INITIALIZED)

    val canNavigate by derivedStateOf {
        lifecycleState.isAtLeast(Lifecycle.State.RESUMED) || isPredictiveBackInProgress
    }
}
