package com.dnfapps.arrmatey.model

import dev.icerock.moko.resources.desc.StringDesc
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable

internal expect fun currentSystemLanguageTag(): String?

/** Language used to resolve the application's own interface resources. */
@Serializable
enum class AppLanguage(
    val storageCode: String,
    val mokoLanguageCode: String?,
) {
    System("system", null),
    SpanishEs("es-ES", "es"),
    English("en", "en"),
    ;

    companion object {
        fun fromStorageCode(code: String?): AppLanguage = entries.firstOrNull { it.storageCode == code } ?: System
    }

    fun toMokoLocaleType(): StringDesc.LocaleType = mokoLanguageCode?.let { StringDesc.LocaleType.Custom(it) } ?: StringDesc.LocaleType.System

    /** Returns the metadata locale that matches this interface language and its available resources. */
    fun toSeerrLanguageCode(systemLanguageCode: String? = null): String = when (this) {
        SpanishEs -> "es-ES"
        English -> "en-US"
        System -> {
            val resolvedSystemLanguage =
                systemLanguageCode ?: currentSystemLanguageTag() ?: StringDesc.localeType.systemLocale?.language
            val languageCode = resolvedSystemLanguage?.replace('_', '-')?.substringBefore('-')
            if (languageCode.equals("es", ignoreCase = true)) {
                "es-ES"
            } else {
                "en-US"
            }
        }
    }
}

/** Applies the interface preference to MOKO; metadata clients read the same selected language. */
object AppLanguageLocalization {
    private val _currentLanguage = MutableStateFlow(AppLanguage.System)
    val currentLanguage: AppLanguage
        get() = _currentLanguage.value

    private val _currentSeerrLanguageCode = MutableStateFlow(AppLanguage.System.toSeerrLanguageCode())
    val currentSeerrLanguageCodeFlow: StateFlow<String> = _currentSeerrLanguageCode.asStateFlow()

    val currentSeerrLanguageCode: String
        get() = _currentSeerrLanguageCode.value

    fun apply(
        language: AppLanguage,
        systemLanguageCode: String? = null,
    ) {
        StringDesc.localeType = language.toMokoLocaleType()
        _currentLanguage.value = language
        _currentSeerrLanguageCode.value = language.toSeerrLanguageCode(systemLanguageCode)
    }
}
