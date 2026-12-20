package hu.kocsisgeri.betterneptun.localization.service

import android.content.Context
import hu.kocsisgeri.betterneptun.domain.initializable.Initializable
import hu.kocsisgeri.betterneptun.domain.model.localization.Language
import hu.kocsisgeri.betterneptun.domain.model.localization.LocalizationDictionary
import hu.kocsisgeri.betterneptun.domain.repository.localization.LocalizationRepository
import hu.kocsisgeri.betterneptun.domain.repository.settings.SettingsRepository
import hu.kocsisgeri.betterneptun.domain.service.Localization
import hu.kocsisgeri.betterneptun.domain.service.LocalizationService
import hu.kocsisgeri.betterneptun.localization.preview.PreviewLocalizationServiceImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import org.koin.core.annotation.Singleton

@Singleton
internal class LocalizationServiceImpl(
    context: Context,
    private val localizationRepository: LocalizationRepository,
    private val settingsRepository: SettingsRepository,
): LocalizationService, Initializable {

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

        return currentDictionary.value.localizations.isNotEmpty()
    }

    override suspend fun changeLanguage(languageKey: String) {
        languages.value = languages.value.map {
            it.copy(isSelected = it.key == languageKey)
        }
        allDictionaries.value.find { it.language == languageKey }?.let { dictionary ->
            currentDictionary.value = dictionary
        }
        settingsRepository.saveLanguage(languageKey)
    }

    override fun localized(key: Localization): String {
        val localizedString = currentDictionary.value
            .localizations[key.key]
            ?.format(*key.args)
            ?.replace("\\n", "\n")

        return localizedString?: key.key
    }
}
