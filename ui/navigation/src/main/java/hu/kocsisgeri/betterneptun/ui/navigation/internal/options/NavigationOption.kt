package hu.kocsisgeri.betterneptun.ui.navigation.internal.options

import androidx.navigation3.runtime.NavKey

internal sealed interface NavigationOption {

    data object Inclusive : NavigationOption
    data object SingleTop : NavigationOption
    data class PopDestination(val to: NavKey, val inclusive: Boolean) : NavigationOption
}
