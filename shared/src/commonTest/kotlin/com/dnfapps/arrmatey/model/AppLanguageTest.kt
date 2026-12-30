package com.dnfapps.arrmatey.model

import dev.icerock.moko.resources.desc.StringDesc
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AppLanguageTest {
    @Test
    fun storageCodesMapToMokoLocalesAndUnknownValuesDefaultToSystem() {
        assertEquals(AppLanguage.System, AppLanguage.fromStorageCode("system"))
        assertEquals(AppLanguage.SpanishEs, AppLanguage.fromStorageCode("es-ES"))
        assertEquals(AppLanguage.English, AppLanguage.fromStorageCode("en"))
        assertEquals(AppLanguage.System, AppLanguage.fromStorageCode(null))
        assertEquals(AppLanguage.System, AppLanguage.fromStorageCode("invalid"))

        assertEquals(null, AppLanguage.System.mokoLanguageCode)
        assertEquals("es", AppLanguage.SpanishEs.mokoLanguageCode)
        assertEquals("en", AppLanguage.English.mokoLanguageCode)
    }

    @Test
    fun seerrLanguageCodeMatchesTheSelectedInterfaceLanguage() {
        assertEquals("es-ES", AppLanguage.SpanishEs.toSeerrLanguageCode())
        assertEquals("en-US", AppLanguage.English.toSeerrLanguageCode())
        assertEquals("es-ES", AppLanguage.System.toSeerrLanguageCode("es-MX"))
        assertEquals("en-US", AppLanguage.System.toSeerrLanguageCode("fr-FR"))
    }

    @Test
    fun applyingLanguageUpdatesMokoAndDateLocaleState() {
        val originalLanguage = AppLanguageLocalization.currentLanguage
        try {
            AppLanguageLocalization.apply(AppLanguage.English)
            assertEquals(AppLanguage.English, AppLanguageLocalization.currentLanguage)
            assertEquals("en-US", AppLanguageLocalization.currentSeerrLanguageCode)
            assertIs<StringDesc.LocaleType.Custom>(StringDesc.localeType)
            assertEquals("en", AppLanguage.English.mokoLanguageCode)

            AppLanguageLocalization.apply(AppLanguage.SpanishEs)
            assertEquals(AppLanguage.SpanishEs, AppLanguageLocalization.currentLanguage)
            assertEquals("es-ES", AppLanguageLocalization.currentSeerrLanguageCode)
            assertIs<StringDesc.LocaleType.Custom>(StringDesc.localeType)
            assertEquals("es", AppLanguage.SpanishEs.mokoLanguageCode)

            AppLanguageLocalization.apply(AppLanguage.System)
            assertEquals(StringDesc.LocaleType.System, StringDesc.localeType)
            val systemLanguage = StringDesc.localeType.systemLocale?.language
            assertEquals(
                AppLanguage.System.toSeerrLanguageCode(systemLanguage),
                AppLanguageLocalization.currentSeerrLanguageCode,
            )
        } finally {
            AppLanguageLocalization.apply(originalLanguage)
        }
    }
}
