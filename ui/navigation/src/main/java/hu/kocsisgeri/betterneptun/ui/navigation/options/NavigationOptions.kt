package hu.kocsisgeri.betterneptun.ui.navigation.options

import androidx.navigation3.runtime.NavKey

data class NavigationOptions(
    val isInclusive: Boolean = false,
    val isSingleTop: Boolean = true,
    val overrideBackStack: List<NavKey>? = null
)
