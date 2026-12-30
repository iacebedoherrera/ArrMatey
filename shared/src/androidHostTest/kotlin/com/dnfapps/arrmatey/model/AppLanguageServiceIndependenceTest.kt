package com.dnfapps.arrmatey.model

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.dnfapps.arrmatey.arr.api.model.ListenarrConfiguration
import com.dnfapps.arrmatey.arr.usecase.GetAudiobookMetadataUseCase
import com.dnfapps.arrmatey.datastore.DataStoreFactory
import com.dnfapps.arrmatey.datastore.PreferencesStore
import com.dnfapps.arrmatey.instances.repository.ArrInstanceRepository
import com.dnfapps.arrmatey.instances.repository.SeerrInstanceRepository
import com.dnfapps.arrmatey.seerr.api.model.ApprovalStatus
import com.dnfapps.arrmatey.seerr.usecase.SetRequestApprovalStatusUseCase
import com.dnfapps.networking.NetworkResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class AppLanguageServiceIndependenceTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun uiLanguageKeepsMetadataSettingsAndServiceLanguageProfile() = kotlinx.coroutines.runBlocking {
        val dataStoreFactory = mockk<DataStoreFactory>()
        val dataStore = PreferenceDataStoreFactory.create {
            temporaryFolder.newFile("app-language-service-independence.preferences_pb")
        }
        every { dataStoreFactory.provideDataStore() } returns dataStore
        every { dataStoreFactory.defaultAppColor } returns AppColor.ArrMatey

        val preferenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val preferencesStore = PreferencesStore(dataStoreFactory, preferenceScope)
            val metadataConfiguration = ListenarrConfiguration(
                defaultSearchLanguage = "French",
                defaultSearchRegion = "CA",
            )
            val listenarrRepository = mockk<ArrInstanceRepository>()
            every { listenarrRepository.listenarrConfiguration } returns MutableStateFlow(metadataConfiguration)
            var requestedMetadataRegion: String? = null
            coEvery { listenarrRepository.getMetadata("B012345678", any()) } coAnswers {
                requestedMetadataRegion = secondArg()
                NetworkResult.Success(mockk(relaxed = true))
            }

            val seerrRepository = mockk<SeerrInstanceRepository>()
            coEvery {
                seerrRepository.setRequestStatus(12L, ApprovalStatus.Approve, 3L, "/movies", 7L, listOf(1, 2))
            } returns NetworkResult.Success(mockk(relaxed = true))

            preferencesStore.setAppLanguage(AppLanguage.SpanishEs)
            awaitWrites(preferenceScope)
            assertEquals(AppLanguage.SpanishEs, preferencesStore.appLanguage.first())
            assertEquals(metadataConfiguration, listenarrRepository.listenarrConfiguration.value)

            val metadata = GetAudiobookMetadataUseCase()("B012345678", listenarrRepository).first()
            assertNotNull(metadata)
            assertEquals("CA", requestedMetadataRegion)

            SetRequestApprovalStatusUseCase()(
                requestId = 12L,
                approvalStatus = ApprovalStatus.Approve,
                repository = seerrRepository,
                profileId = 3L,
                rootFolder = "/movies",
                languageProfileId = 7L,
                seasons = listOf(1, 2),
            )
            coVerify(exactly = 1) {
                seerrRepository.setRequestStatus(12L, ApprovalStatus.Approve, 3L, "/movies", 7L, listOf(1, 2))
            }
        } finally {
            AppLanguageLocalization.apply(AppLanguage.System)
            preferenceScope.cancel()
        }
    }

    private suspend fun awaitWrites(scope: CoroutineScope) {
        scope.coroutineContext.job.children.toList().forEach { it.join() }
    }
}
