package hu.kocsisgeri.betterneptun.domain.localization

import hu.kocsisgeri.betterneptun.domain.model.localization.Language
import kotlinx.coroutines.flow.StateFlow

/**
 * Service for managing application-wide localization and string translations.
 */
interface LocalizationService {

    /**
     * A [StateFlow] of currently available languages.
     */
    val languages: StateFlow<List<Language>>

    /**
     * Changes the current application language.
     * @param languageKey The unique identifier of the language to switch to (e.g., "en", "hu").
     */
    suspend fun changeLanguage(languageKey: String)
}
