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
}

/** Applies an explicit interface preference to MOKO without changing provider preferences. */
object AppLanguageLocalization {
    var currentLanguage: AppLanguage = AppLanguage.System
        private set

    fun apply(language: AppLanguage) {
        currentLanguage = language
        StringDesc.localeType = language.toMokoLocaleType()
    }
}
