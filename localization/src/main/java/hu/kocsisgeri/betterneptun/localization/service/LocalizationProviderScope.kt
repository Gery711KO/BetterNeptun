package hu.kocsisgeri.betterneptun.localization.service

import hu.kocsisgeri.betterneptun.domain.localization.Localizer

/**
 * Scope class that provides access to the [Localizer].
 *
 * This class is typically used as a receiver in DSL-style localization builders
 * or scoped operations to provide convenient access to string localization.
 *
 * @property localizer The [Localizer] instance used for resolving localized strings.
 */
class LocalizationProviderScope(val localizer: Localizer)
