package hu.kocsisgeri.betterneptun.domain.localization

import kotlinx.coroutines.flow.StateFlow

interface Localizer {

    /**
     * Update flow for invalidating current localizations to update to new ones.
     */
    val update: StateFlow<Int>

    /**
     * Retrieves the localized string for a given [Localization] key.
     * @param key The [Localization] object containing the key.
     * @return The translated string, or the key if no translation is found.
     */
    fun localized(key: Localization): String
}