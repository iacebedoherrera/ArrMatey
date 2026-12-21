package com.dnfapps.arrmatey.utils

import android.app.Application
import android.graphics.drawable.ColorDrawable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.room.Room
import com.dnfapps.arrmatey.App
import com.dnfapps.arrmatey.androidModule
import com.dnfapps.arrmatey.database.ArrMateyDatabase
import com.dnfapps.arrmatey.datastore.DataStoreFactory
import com.dnfapps.arrmatey.datastore.PreferencesStore
import com.dnfapps.arrmatey.di.appModules
import com.dnfapps.arrmatey.features.ReleaseNotes
import com.dnfapps.arrmatey.model.AppColor
import com.dnfapps.arrmatey.model.AppLanguage
import com.dnfapps.arrmatey.model.AppLanguageLocalization
import com.dnfapps.arrmatey.model.AppTheme
import com.dnfapps.arrmatey.navigation.NavigationManager
import com.dnfapps.arrmatey.navigation.SettingsScreen
import dev.icerock.moko.resources.desc.StringDesc
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "es-rES-w420dp-h900dp")
class AppLanguageComposeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val files = TemporaryFolder()

    private val dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val preferenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var preferencesFile: File
    private lateinit var navigation: NavigationManager
    private var database: ArrMateyDatabase? = null

    @Before
    fun setUp() {
        preferencesFile = files.root.resolve("app.preferences_pb")
        val dataStore = openDataStore(preferencesFile)
        runBlocking {
            withTimeout(5_000) {
                dataStore.edit {
                    it[booleanPreferencesKey("isFirstLaunch")] = false
                    it[booleanPreferencesKey("dashboardFirstLaunchKey")] = false
                    it[intPreferencesKey("lastReleaseNotes")] = ReleaseNotes.latestUpdate.buildCode
                    it[stringPreferencesKey("appLanguage")] = AppLanguage.English.storageCode
                }
            }
        }
        val preferences = preferencesUsing(dataStore)
        AppLanguageLocalization.apply(AppLanguage.System)
        val context = RuntimeEnvironment.getApplication()
        shadowOf(context.packageManager).setApplicationIcon(context.packageName, ColorDrawable())
        initializeNetworkUtils(context)

        val testDatabase = Room.inMemoryDatabaseBuilder(context, ArrMateyDatabase::class.java).build()
        database = testDatabase
        val testModule =
            module {
                single<PreferencesStore> { preferences }
                single { testDatabase }
            }
        val koin =
            startKoin {
                androidContext(context)
                modules(appModules() + androidModule + testModule)
            }.koin
        navigation = koin.get()
    }

    @After
    fun tearDown() {
        stopKoin()
        database?.close()
        preferenceScope.cancel()
        dataStoreScope.cancel()
        AppLanguageLocalization.apply(AppLanguage.System)
    }

    @Test
    fun languageSelectionKeepsNavigationAndFormAndPersistsToDisk() {
        assertEquals("es", RuntimeEnvironment.getApplication().resources.configuration.locales[0].language)
        composeRule.setContent { App() }
        composeRule.runOnIdle { navigation.openSettings() }
        waitForText("User Interface")
        composeRule.onNodeWithText("User Interface").performClick()

        waitForText("English")
        composeRule.runOnIdle { assertEquals("en", StringDesc.localeType.systemLocale?.language) }

        composeRule.onNodeWithText("Theme").performClick()
        composeRule.onNodeWithText("Dark").performClick()
        waitForText("Dark")

        selectLanguage("App language", "System default", "Idioma del sistema")
        composeRule.runOnIdle { assertEquals(StringDesc.LocaleType.System, StringDesc.localeType) }
        selectLanguage("Idioma de la aplicación", "English", "English")
        composeRule.runOnIdle { assertEquals("en", StringDesc.localeType.systemLocale?.language) }
        selectLanguage("App language", "Español (España)", "Español (España)")
        composeRule.runOnIdle {
            assertEquals("es", StringDesc.localeType.systemLocale?.language)
            assertEquals(
                listOf(SettingsScreen.Landing, SettingsScreen.UserInterface),
                navigation.settings.backStack.toList(),
            )
        }
        composeRule.onNodeWithText("Idioma de la aplicación").assertExists()
        composeRule.onNodeWithText("Oscuro").assertExists()

        // Open a separate DataStore on a snapshot of the flushed file to verify the on-disk value.
        val savedFile = preferencesFile.copyTo(files.root.resolve("saved.preferences_pb"))
        val persisted = preferencesUsing(openDataStore(savedFile))
        runBlocking {
            withTimeout(5_000) {
                assertEquals(AppLanguage.SpanishEs, persisted.appLanguage.first())
                assertEquals(AppTheme.Dark, persisted.appTheme.first())
            }
        }
    }

    private fun openDataStore(file: File): DataStore<Preferences> = PreferenceDataStoreFactory.create(scope = dataStoreScope) { file }

    private fun preferencesUsing(dataStore: DataStore<Preferences>): PreferencesStore {
        val factory =
            mockk<DataStoreFactory> {
                every { defaultAppColor } returns AppColor.ArrMatey
                every { provideDataStore() } returns dataStore
            }
        return PreferencesStore(factory, preferenceScope)
    }

    private fun selectLanguage(settingLabel: String, optionLabel: String, selectedLabel: String) {
        composeRule.onNodeWithText(settingLabel).performClick()
        composeRule.onNodeWithText(optionLabel).performClick()
        waitForText(selectedLabel)
    }

    private fun waitForText(label: String) {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
