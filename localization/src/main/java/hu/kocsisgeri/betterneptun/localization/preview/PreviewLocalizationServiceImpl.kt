package hu.kocsisgeri.betterneptun.localization.preview

import android.content.Context
import android.content.res.Resources
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.ConfigurationCompat
import hu.kocsisgeri.betterneptun.domain.model.localization.Language
import hu.kocsisgeri.betterneptun.domain.model.localization.LocalizationDictionary
import hu.kocsisgeri.betterneptun.domain.localization.Localization
import hu.kocsisgeri.betterneptun.domain.localization.LocalizationService
import hu.kocsisgeri.betterneptun.domain.localization.Localizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import java.util.Locale

internal class PreviewLocalizationServiceImpl(private val context: Context): LocalizationService, Localizer {

    private val dictionaries = loadLocalizationFromAssets(context)

    override val languages = MutableStateFlow(emptyList<Language>())

    override val update = MutableStateFlow(0)

    override suspend fun changeLanguage(languageKey: String) {
        // NO OP
    }

    override fun localized(key: Localization): String {
        val currentLocale = ConfigurationCompat.getLocales(
            context.resources.configuration
        ).get(0)?.language ?: "hu"

        val localizedString =  dictionaries[currentLocale]
            ?.localizations[key.key]
            ?.format(*key.args)
            ?.replace("\\n", "\n")

        return localizedString ?: key.key
    }


    companion object {
        internal fun loadLocalizationFromAssets(context: Context): Map<String, LocalizationDictionary> {
            val jsonString =
                context.assets.open("default_localizations.json")
                    .bufferedReader().use { it.readText() }

            val rawMap =
                Json.decodeFromString<Map<String, Map<String, String>>>(jsonString)

            return rawMap.map { (lang, translations) ->
                LocalizationDictionary(
                    language = lang,
                    localizations = translations
                )
            }.associateBy { it.language }
        }
    }
}
