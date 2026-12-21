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
    fun applyingLanguageUpdatesMokoAndDateLocaleState() {
        val originalLanguage = AppLanguageLocalization.currentLanguage
        try {
            AppLanguageLocalization.apply(AppLanguage.English)
            assertEquals(AppLanguage.English, AppLanguageLocalization.currentLanguage)
            assertIs<StringDesc.LocaleType.Custom>(StringDesc.localeType)
            assertEquals("en", AppLanguage.English.mokoLanguageCode)

            AppLanguageLocalization.apply(AppLanguage.SpanishEs)
            assertEquals(AppLanguage.SpanishEs, AppLanguageLocalization.currentLanguage)
            assertIs<StringDesc.LocaleType.Custom>(StringDesc.localeType)
            assertEquals("es", AppLanguage.SpanishEs.mokoLanguageCode)

            AppLanguageLocalization.apply(AppLanguage.System)
            assertEquals(StringDesc.LocaleType.System, StringDesc.localeType)
        } finally {
            AppLanguageLocalization.apply(originalLanguage)
        }
    }
}
