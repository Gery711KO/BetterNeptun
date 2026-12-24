package hu.kocsisgeri.betterneptun.ui.navigation.transition

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import com.gery711k.destinator.transition.Transition

/**
 * Defines the navigation transition specific to the splash screen sequence.
 *
 * This interface serves as a contract for implementing animations and transitions
 * that occur when moving from the splash screen to the application's main content or
 * back to a splash screen.
 */
data object SplashTransition: Transition {
    override fun transition(scope: AnimatedContentTransitionScope<Scene<NavKey>>): ContentTransform {
        return with(scope) {
            fadeIn(animationSpec = tween(500)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(500, 300)
            ) + scaleIn(
                initialScale = 0.6f,
                animationSpec = tween(500, 300)
            ) togetherWith slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(500, 300),
            ) + scaleOut(
                targetScale = 0.6f,
                animationSpec = tween(500)
            ) + fadeOut(animationSpec = tween(500, 500))
        }
    }

    override fun popTransition(scope: AnimatedContentTransitionScope<Scene<NavKey>>): ContentTransform {
        return pop(scope)
    }

    override fun predictivePopTransition(
        navigationEvent: Int,
        scope: AnimatedContentTransitionScope<Scene<NavKey>>
    ): ContentTransform {
        return pop(scope)
    }

    private fun pop(scope: AnimatedContentTransitionScope<Scene<NavKey>>) = with(scope) {
        fadeIn(animationSpec = tween(500)) + slideIntoContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Up,
            animationSpec = tween(500, 300)
        ) + scaleIn(
            initialScale = 0.6f,
            animationSpec = tween(500, 300)
        ) togetherWith slideOutOfContainer(
            towards = AnimatedContentTransitionScope.SlideDirection.Down,
            animationSpec = tween(500, 300),
        ) + scaleOut(
            targetScale = 0.6f,
            animationSpec = tween(500)
        ) + fadeOut(animationSpec = tween(500, 500))
    }
}
