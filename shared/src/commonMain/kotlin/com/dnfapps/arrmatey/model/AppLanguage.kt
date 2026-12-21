package com.dnfapps.arrmatey.model

import dev.icerock.moko.resources.desc.StringDesc
import kotlinx.serialization.Serializable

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
    fun toSeerrLanguageCode(systemLanguageCode: String? = null): String =
        when (this) {
            SpanishEs -> "es-ES"
            English -> "en-US"
            System -> {
                val resolvedSystemLanguage =
                    systemLanguageCode ?: StringDesc.localeType.systemLocale?.language
                if (resolvedSystemLanguage?.substringBefore('-')?.equals("es", ignoreCase = true) == true) {
                    "es-ES"
                } else {
                    "en-US"
                }
            }
        }
}

/** Applies the interface preference to MOKO; metadata clients read the same selected language. */
object AppLanguageLocalization {
    var currentLanguage: AppLanguage = AppLanguage.System
        private set

    val currentSeerrLanguageCode: String
        get() = currentLanguage.toSeerrLanguageCode()

    fun apply(language: AppLanguage) {
        currentLanguage = language
        StringDesc.localeType = language.toMokoLocaleType()
    }
}
