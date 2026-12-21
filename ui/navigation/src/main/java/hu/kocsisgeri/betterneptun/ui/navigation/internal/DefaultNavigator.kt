package hu.kocsisgeri.betterneptun.ui.navigation.internal

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import androidx.navigationevent.NavigationEvent
import hu.kocsisgeri.betterneptun.ui.navigation.Navigator
import hu.kocsisgeri.betterneptun.ui.navigation.internal.decorators.rememberSavedStateHandleArgsNavEntryDecorator
import hu.kocsisgeri.betterneptun.ui.navigation.internal.decorators.rememberScreenLifecycleStateNavEntryDecorator
import hu.kocsisgeri.betterneptun.ui.navigation.internal.options.NavigationOption
import hu.kocsisgeri.betterneptun.ui.navigation.options.PopOptions
import hu.kocsisgeri.betterneptun.ui.navigation.registry.NavEntryInstaller
import hu.kocsisgeri.betterneptun.ui.navigation.strategy.BottomSheetSceneStrategy
import hu.kocsisgeri.betterneptun.ui.navigation.transition.DetailTransition
import hu.kocsisgeri.betterneptun.ui.navigation.transition.ErrorTransition
import hu.kocsisgeri.betterneptun.ui.navigation.transition.SharedBoundsTransition
import hu.kocsisgeri.betterneptun.ui.navigation.transition.SplashTransition
import hu.kocsisgeri.betterneptun.ui.navigation.transition.Transition
import hu.kocsisgeri.betterneptun.ui.navigation.utils.isSubclassOf
import hu.kocsisgeri.betterneptun.ui.theme.ProvideSharedTransitionScope
import kotlin.collections.forEach

@Immutable
internal class DefaultNavigator(
    val startDestination: NavKey,
    val navigationEntryInstallers: Collection<NavEntryInstaller>,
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
            navigationEntryInstallers = navigationEntryInstallers,
            transitionSpec = { findTransition(isPopTransition = false) },
            popTransitionSpec = { findTransition(isPopTransition = true) },
            predictivePopTransitionSpec = { findTransition(isPopTransition = true) },
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
    }

    override fun push(
        screen: NavKey,
        singleTop: Boolean,
        popOptions: PopOptions?
    ) {
        val currentEntry = _backStack.lastOrNull()
        val options = listOfNotNull(
            NavigationOption.SingleTop.takeIf { singleTop },
            popOptions?.let {
                NavigationOption.PopDestination(to = it.popTo, inclusive = it.inclusive)
            },
        )
        if (singleTop && currentEntry == screen) return

        if (currentEntry?.canNavigate == true) {
            _backStack.add(
                BackstackEntry(
                    key = screen,
                    navigationOptions = options,
                )
            )
        }
    }

    override fun pop(): Boolean {
        val backEntry = _backStack.lastOrNull()
        if (backEntry?.canNavigate == false) return false

        val popOptions = backEntry
            ?.navigationOptions
            ?.filterIsInstance<NavigationOption.PopDestination>()
            ?.firstOrNull()

        if (popOptions != null) {
            val targetIndex = backStack.indexOfLast { it == popOptions.to }
            if (targetIndex != -1) {
                val list = _backStack.subList(0, targetIndex)

                _backStack.removeAll(_backStack - list.toSet())
            }

            if (backEntry.navigationOptions.contains(NavigationOption.Inclusive)) {
                _backStack.removeLastOrNull()
            }
        } else {
            _backStack.removeLastOrNull()
        }

        return true
    }

    override fun pop(
        toScreen: NavKey,
        inclusive: Boolean
    ): Boolean {
        val backEntry = _backStack.lastOrNull()
        if (backEntry?.canNavigate == false) return false

        val options = listOfNotNull(
            NavigationOption.Inclusive.takeIf { inclusive }
        )

        val toDestination = _backStack.find { it.key == toScreen }
        if (toDestination != null) {
            val targetIndex = backStack.indexOfLast { it == toScreen }
            if (targetIndex != -1) {
                val list = _backStack.subList(0, targetIndex)

                _backStack.removeAll(_backStack - list.toSet())
            }
        } else {
            return false
        }

        if (options.contains(NavigationOption.Inclusive)) {
            _backStack.removeLastOrNull()
        }

        return true
    }

    override fun replaceTop(with: NavKey) {
        _backStack.removeLastOrNull()
        _backStack.add(BackstackEntry(key = with))
    }

    override fun resetTo(vararg screen: NavKey) {
        val newStack = screen.toList().map { key ->
            BackstackEntry(key)
        }
        _backStack.clear()
        _backStack.addAll(newStack)
    }

    override fun isNavigationAllowed(): State<Boolean> = derivedStateOf {
        _backStack.last().canNavigate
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
        val isDetail = initialState.isSubclassOf(
            DetailTransition::class
        ) || targetState.isSubclassOf(DetailTransition::class)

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

            isDetail -> {
                if (isPopTransition) Transition.popSlideTransition(this)
                else Transition.slideTransition(this)
            }

            else -> {
                Transition.crossFadeTransition(this)
            }
        }
    }

    @Composable
    private fun DefaultNavDisplay(
        modifier: Modifier,
        navigator: Navigator,
        entryDecorators: List<NavEntryDecorator<NavKey>> = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
            rememberResultEventBusNavEntryDecorator(),
            rememberSavedStateHandleArgsNavEntryDecorator(),
            rememberScreenLifecycleStateNavEntryDecorator(this)

        ),
        transitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform =
            defaultTransitionSpec(),
        popTransitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform =
            defaultPopTransitionSpec(),
        predictivePopTransitionSpec: AnimatedContentTransitionScope<Scene<NavKey>>.(
            @NavigationEvent.SwipeEdge Int
        ) -> ContentTransform = defaultPredictivePopTransitionSpec(),
        navigationEntryInstallers: Collection<NavEntryInstaller>,
    ) {
        SharedTransitionLayout {
            ProvideSharedTransitionScope {
                NavDisplay(
                    sharedTransitionScope = this,
                    backStack = navigator.backStack,
                    onBack = navigator::pop,
                    entryDecorators = entryDecorators,
                    sceneStrategies = listOf(BottomSheetSceneStrategy()),
                    transitionSpec = transitionSpec,
                    popTransitionSpec = popTransitionSpec,
                    predictivePopTransitionSpec = predictivePopTransitionSpec,
                    modifier = modifier,
                    entryProvider = entryProvider {
                        navigationEntryInstallers.forEach { installer ->
                            installer.install(this@DefaultNavigator,  this)
                        }
                    },
                )
            }
        }
    }
}
