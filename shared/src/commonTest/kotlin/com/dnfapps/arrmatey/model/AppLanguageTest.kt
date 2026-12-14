package com.dnfapps.arrmatey.model

import dev.icerock.moko.resources.desc.StringDesc
import kotlin.test.Test
import kotlin.test.assertEquals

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
    fun applyingLanguageOnlyChangesMokoLocaleSelection() {
        val originalLocale = StringDesc.localeType
        try {
            AppLanguageLocalization.apply(AppLanguage.English)
            assertEquals(AppLanguage.English.toMokoLocaleType(), StringDesc.localeType)

            AppLanguageLocalization.apply(AppLanguage.SpanishEs)
            assertEquals(AppLanguage.SpanishEs.toMokoLocaleType(), StringDesc.localeType)

            AppLanguageLocalization.apply(AppLanguage.System)
            assertEquals(StringDesc.LocaleType.System, StringDesc.localeType)
        } finally {
            StringDesc.localeType = originalLocale
        }
    }
}
