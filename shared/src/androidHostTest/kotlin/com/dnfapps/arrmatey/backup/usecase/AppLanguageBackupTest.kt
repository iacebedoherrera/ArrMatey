package com.dnfapps.arrmatey.backup.usecase

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.dnfapps.arrmatey.arr.api.client.ListenarrInstantSerializer
import com.dnfapps.arrmatey.backup.TransportEncryptor
import com.dnfapps.arrmatey.backup.model.BackupExport
import com.dnfapps.arrmatey.backup.model.GlobalPreferencesExport
import com.dnfapps.arrmatey.database.dao.CustomWebpageDao
import com.dnfapps.arrmatey.database.dao.InstanceDao
import com.dnfapps.arrmatey.datastore.DataStoreFactory
import com.dnfapps.arrmatey.datastore.InstancePreferenceStoreRepository
import com.dnfapps.arrmatey.datastore.PreferencesStore
import com.dnfapps.arrmatey.downloadclient.database.DownloadClientDao
import com.dnfapps.arrmatey.model.AppLanguage
import com.dnfapps.arrmatey.model.AppLanguageLocalization
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class AppLanguageBackupTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val json = Json {
        ignoreUnknownKeys = true
        serializersModule = SerializersModule {
            contextual(Instant::class, ListenarrInstantSerializer)
        }
    }

    private val encryptor = object : TransportEncryptor {
        override fun encrypt(data: String, password: String): String = data

        override fun decrypt(encryptedData: String, password: String): String = encryptedData
    }

    @Test
    fun appLanguageExportsImportsAndLegacyBackupsRemainCompatible() = kotlinx.coroutines.runBlocking {
        val dataStoreFactory = mockk<DataStoreFactory>()
        val dataStore = PreferenceDataStoreFactory.create {
            temporaryFolder.newFile("app-language-backup.preferences_pb")
        }
        every { dataStoreFactory.provideDataStore() } returns dataStore
        every { dataStoreFactory.defaultAppColor } returns com.dnfapps.arrmatey.model.AppColor.ArrMatey

        val preferenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val preferencesStore = PreferencesStore(dataStoreFactory, preferenceScope)
            val instances = mockk<InstanceDao>(relaxed = true)
            val downloadClients = mockk<DownloadClientDao>(relaxed = true)
            val webpages = mockk<CustomWebpageDao>(relaxed = true)
            coEvery { instances.getAllInstances() } returns emptyList()
            coEvery { downloadClients.getAllDownloadClients() } returns emptyList()
            coEvery { webpages.getAllWebpagesList() } returns emptyList()

            preferencesStore.setAppLanguage(AppLanguage.SpanishEs)
            awaitWrites(preferenceScope)

            val exporter = ExportDataUseCase(
                instanceDao = instances,
                downloadClientDao = downloadClients,
                customWebpageDao = webpages,
                instancePreferenceStoreRepository = InstancePreferenceStoreRepository(dataStoreFactory),
                preferencesStore = preferencesStore,
                transportEncryptor = encryptor,
            )
            val exportedJson = exporter(
                password = "test",
                selectedInstanceIds = emptySet(),
                selectedDownloadClientIds = emptySet(),
                includeInstancePreferences = false,
                includeTabPreferences = false,
                includeUiPreferences = true,
                includeIntegrationsPreferences = false,
            )
            val exportedBackup = json.decodeFromString<BackupExport>(exportedJson)
            assertEquals(AppLanguage.SpanishEs, exportedBackup.globalPreferences?.appLanguage)
            assertTrue(exportedBackup.globalPreferences?.hasUiPreferences == true)
            assertTrue(GlobalPreferencesExport(appLanguage = AppLanguage.English).hasUiPreferences)

            val legacyBackup = json.decodeFromString<BackupExport>(
                """{"globalPreferences":{"appTheme":"Dark"}}""",
            )
            assertNull(legacyBackup.globalPreferences?.appLanguage)
            assertTrue(legacyBackup.globalPreferences?.hasUiPreferences == true)

            val importer = ImportDataUseCase(
                instanceDao = instances,
                downloadClientDao = downloadClients,
                customWebpageDao = webpages,
                instancePreferenceStoreRepository = InstancePreferenceStoreRepository(dataStoreFactory),
                preferencesStore = preferencesStore,
                transportEncryptor = encryptor,
                json = json,
            )
            preferencesStore.setAppLanguage(AppLanguage.English)
            awaitWrites(preferenceScope)
            importer.importSelected(
                backup = exportedBackup,
                selectedInstanceIndices = emptySet(),
                selectedDownloadClientIndices = emptySet(),
                importTabPreferences = false,
                importUiPreferences = true,
                importIntegrationsPreferences = false,
            )
            awaitWrites(preferenceScope)
            assertEquals(AppLanguage.SpanishEs, preferencesStore.appLanguage.first())

            preferencesStore.setAppLanguage(AppLanguage.English)
            awaitWrites(preferenceScope)
            importer.importSelected(
                backup = exportedBackup,
                selectedInstanceIndices = emptySet(),
                selectedDownloadClientIndices = emptySet(),
                importTabPreferences = false,
                importUiPreferences = false,
                importIntegrationsPreferences = false,
            )
            awaitWrites(preferenceScope)
            assertEquals(AppLanguage.English, preferencesStore.appLanguage.first())
        } finally {
            AppLanguageLocalization.apply(AppLanguage.System)
            preferenceScope.cancel()
        }
    }

    private suspend fun awaitWrites(scope: CoroutineScope) {
        scope.coroutineContext.job.children.toList().forEach { it.join() }
    }
}
