package hu.kocsisgeri.betterneptun.ui.navigation.options

import androidx.navigation3.runtime.NavKey

data class PopOptions(
    val popTo: NavKey,
    val inclusive: Boolean = false
)