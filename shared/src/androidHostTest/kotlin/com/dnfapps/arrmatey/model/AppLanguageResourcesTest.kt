package com.dnfapps.arrmatey.model

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import dev.icerock.moko.resources.desc.PluralFormatted
import dev.icerock.moko.resources.desc.Resource
import dev.icerock.moko.resources.desc.ResourceFormatted
import dev.icerock.moko.resources.desc.StringDesc
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppLanguageResourcesTest {
    @Test
    fun explicitEnglishResolvesBaseEvenWhenSystemLocaleIsSpanish() {
        val context = spanishContext()
        val previousLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("es-ES"))
            LocaleList.setDefault(LocaleList(Locale.forLanguageTag("es-ES")))
            AppLanguageLocalization.apply(AppLanguage.English)

            assertEquals("App language", StringDesc.Resource(MR.strings.app_language).toString(context))
            assertEquals(
                "Version 1.2.3",
                StringDesc.ResourceFormatted(MR.strings.version_label, listOf("1.2.3")).toString(context),
            )
            assertEquals(
                "2 episodes",
                StringDesc.PluralFormatted(MR.plurals.episodes, 2, listOf(2)).toString(context),
            )
        } finally {
            Locale.setDefault(previousLocale)
            LocaleList.setDefault(LocaleList(previousLocale))
            AppLanguageLocalization.apply(AppLanguage.System)
        }
    }

    @Test
    fun spanishPreferenceWithoutCatalogUsesEnglishBaseResources() {
        val context = spanishContext()
        try {
            AppLanguageLocalization.apply(AppLanguage.SpanishEs)

            val label = StringDesc.Resource(MR.strings.app_language).toString(context)
            assertEquals("App language", label)
            assertFalse(label.contains("app_language"))
            assertEquals(
                "1 episode",
                StringDesc.PluralFormatted(MR.plurals.episodes, 1, listOf(1)).toString(context),
            )
        } finally {
            AppLanguageLocalization.apply(AppLanguage.System)
        }
    }

    private fun spanishContext(): Context {
        val spanish = Locale.forLanguageTag("es-ES")
        val configuration = Configuration(RuntimeEnvironment.getApplication().resources.configuration).apply {
            setLocale(spanish)
            setLocales(LocaleList(spanish))
        }
        return RuntimeEnvironment.getApplication().createConfigurationContext(configuration)
    }
}
