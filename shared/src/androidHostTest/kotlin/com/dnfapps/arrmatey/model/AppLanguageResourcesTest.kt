package com.dnfapps.arrmatey.model

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.utils.format
import dev.icerock.moko.resources.desc.PluralFormatted
import dev.icerock.moko.resources.desc.Resource
import dev.icerock.moko.resources.desc.ResourceFormatted
import dev.icerock.moko.resources.desc.StringDesc
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppLanguageResourcesTest {
    @Test
    fun explicitAppLanguageControlsDateLocaleAndOrder() {
        val previousLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("en-US"))
            LocaleList.setDefault(LocaleList(Locale.forLanguageTag("en-US")))
            AppLanguageLocalization.apply(AppLanguage.SpanishEs)
            assertEquals("5 ene 2026", LocalDate(2026, 1, 5).format("MMM d, yyyy"))

            AppLanguageLocalization.apply(AppLanguage.English)
            assertEquals("Jan 5, 2026", LocalDate(2026, 1, 5).format("MMM d, yyyy"))
        } finally {
            Locale.setDefault(previousLocale)
            LocaleList.setDefault(LocaleList(previousLocale))
            AppLanguageLocalization.apply(AppLanguage.System)
        }
    }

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
    fun spanishPreferenceResolvesLocalizedStringsAndPlurals() {
        val context = spanishContext()
        try {
            AppLanguageLocalization.apply(AppLanguage.SpanishEs)

            assertEquals("Idioma de la aplicación", StringDesc.Resource(MR.strings.app_language).toString(context))
            assertEquals(
                "Versión 1.2.3",
                StringDesc.ResourceFormatted(MR.strings.version_label, listOf("1.2.3")).toString(context),
            )
            assertEquals(
                "1 episodio",
                StringDesc.PluralFormatted(MR.plurals.episodes, 1, listOf(1)).toString(context),
            )
            assertEquals(
                "2 episodios",
                StringDesc.PluralFormatted(MR.plurals.episodes, 2, listOf(2)).toString(context),
            )
            assertEquals("Tu cola está vacía", StringDesc.Resource(MR.strings.queue_empty).toString(context))
            assertEquals(
                "2 páginas",
                StringDesc.PluralFormatted(MR.plurals.pages_count, 2, listOf(2)).toString(context),
            )
            assertEquals(
                "2 de 5 episodios vistos (40%)",
                StringDesc.ResourceFormatted(
                    MR.strings.episodes_watched_summary,
                    listOf(2, 5, 40),
                ).toString(context),
            )
            assertEquals("enero", StringDesc.Resource(MR.strings.month_january).toString(context))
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
