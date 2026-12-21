package hu.kocsisgeri.betterneptun.localization.service

import android.content.Context
import hu.kocsisgeri.betterneptun.domain.initializable.Initializable
import hu.kocsisgeri.betterneptun.domain.model.localization.Language
import hu.kocsisgeri.betterneptun.domain.model.localization.LocalizationDictionary
import hu.kocsisgeri.betterneptun.domain.repository.localization.LocalizationRepository
import hu.kocsisgeri.betterneptun.domain.repository.settings.SettingsRepository
import hu.kocsisgeri.betterneptun.domain.localization.Localization
import hu.kocsisgeri.betterneptun.domain.localization.LocalizationService
import hu.kocsisgeri.betterneptun.domain.localization.Localizer
import hu.kocsisgeri.betterneptun.localization.preview.PreviewLocalizationServiceImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.Singleton

@Singleton
internal class LocalizationServiceImpl(
    context: Context,
    private val localizationRepository: LocalizationRepository,
    private val settingsRepository: SettingsRepository,
): LocalizationService, Localizer, Initializable {

    private val localDictionaries = PreviewLocalizationServiceImpl
        .loadLocalizationFromAssets(context)

    private val allDictionaries = MutableStateFlow(
        localDictionaries.values.toList()
    )

    private val currentDictionary = MutableStateFlow(
        localDictionaries.getOrElse("hu") {
            LocalizationDictionary("", emptyMap())
        }
    )

    override val languages = MutableStateFlow(emptyList<Language>())

    override val update = MutableStateFlow(0)

    override suspend fun initialize() : Boolean {
        val storedLanguage = settingsRepository.storedLanguage.firstOrNull()
        val availableLanguages = localizationRepository.getLanguages()

        languages.value = availableLanguages
        allDictionaries.value = availableLanguages.map { language ->
            localizationRepository.getLocalizationDictionary(language)
        }

        (storedLanguage?: availableLanguages.find { it.isDefault }?.key)?.let { language ->
            changeLanguage(language)
        }

        return currentDictionary.value.localizations.isNotEmpty().also {
            triggerUpdate()
        }
    }

    override suspend fun changeLanguage(languageKey: String) {
        languages.value = languages.value.map {
            it.copy(isSelected = it.key == languageKey)
        }
        allDictionaries.value.find { it.language == languageKey }?.let { dictionary ->
            currentDictionary.value = dictionary
        }
        settingsRepository.saveLanguage(languageKey)

        triggerUpdate()
    }

    override fun localized(key: Localization): String {
        val localizedString = currentDictionary.value
            .localizations[key.key]
            ?.format(*key.args)
            ?.replace("\\n", "\n")

        return localizedString?: key.key
    }

    private fun triggerUpdate() {
        update.update { it + 1 }
    }
}
