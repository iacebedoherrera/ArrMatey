package com.dnfapps.arrmatey.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.dnfapps.arrmatey.compose.utils.SortOrder
import com.dnfapps.arrmatey.discover.model.DiscoverCategory
import com.dnfapps.arrmatey.discover.model.DiscoverListScope
import com.dnfapps.arrmatey.discover.model.SavedDiscoverFilter
import com.dnfapps.arrmatey.discover.model.SavedDiscoverList
import com.dnfapps.arrmatey.discover.model.SavedDiscoverSortBy
import com.dnfapps.arrmatey.model.AppColor
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SavedDiscoverListsStoreTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun createEditDeleteAndReorderStayInsideTheirScope() = runBlocking {
        val dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val file = temporaryFolder.newFile("scoped-lists.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(scope = dataStoreScope) { file }
            val store = preferencesStore(dataStore)
            val scope = DiscoverListScope(instanceId = 1, userId = 11, source = DiscoverCategory.TRENDING)
            val otherUser = scope.copy(userId = 12)
            val otherSource = scope.copy(source = DiscoverCategory.POPULAR_MOVIES)
            val otherInstance = scope.copy(instanceId = 2)
            val first = SavedDiscoverList(id = "first", name = "First", scope = scope, position = 0)
            val second = SavedDiscoverList(id = "second", name = "Second", scope = scope, position = 1)
            val otherUserList = SavedDiscoverList(id = "other-user", name = "Private", scope = otherUser)
            val otherSourceList = SavedDiscoverList(id = "other-source", name = "Movies", scope = otherSource)
            val otherInstanceList = SavedDiscoverList(id = "other-instance", name = "Other Seerr", scope = otherInstance)

            store.saveDiscoverList(first)
            store.saveDiscoverList(second)
            store.saveDiscoverList(otherUserList)
            store.saveDiscoverList(otherSourceList)
            store.saveDiscoverList(otherInstanceList)
            store.saveDiscoverList(
                first.copy(
                    name = "Action 2022",
                    filter = SavedDiscoverFilter(
                        sortBy = SavedDiscoverSortBy.RATING,
                        sortOrder = SortOrder.Desc,
                        selectedYear = 2022,
                        minimumVoteCount = 100,
                    ),
                ),
            )

            store.reorderDiscoverLists(scope, listOf("second", "first"))

            val scopedLists = store.observeDiscoverLists(scope).first()
            assertEquals(listOf("second", "first"), scopedLists.map { it.id })
            assertEquals("Action 2022", scopedLists.last().name)
            assertEquals(2022, scopedLists.last().filter.selectedYear)
            assertEquals(100, scopedLists.last().filter.minimumVoteCount)
            assertEquals(listOf(otherUserList), store.observeDiscoverLists(otherUser).first())
            assertEquals(listOf(otherSourceList), store.observeDiscoverLists(otherSource).first())
            assertEquals(listOf(otherInstanceList), store.observeDiscoverLists(otherInstance).first())
            assertEquals(emptyList(), store.observeDiscoverLists(scope.copy(userId = 0)).first())

            var rejectedScopeChange = false
            try {
                store.saveDiscoverList(first.copy(scope = otherUser))
            } catch (_: IllegalArgumentException) {
                rejectedScopeChange = true
            }
            assertTrue(rejectedScopeChange)

            store.deleteDiscoverList("first", otherUser)
            assertEquals(listOf("second", "first"), store.observeDiscoverLists(scope).first().map { it.id })
            assertEquals(listOf(otherUserList), store.observeDiscoverLists(otherUser).first())

            store.deleteDiscoverList("first", scope)
            val remaining = store.observeDiscoverLists(scope).first()
            assertEquals(listOf("second"), remaining.map { it.id })
            assertEquals(0, remaining.single().position)
            assertEquals(listOf(otherUserList), store.observeDiscoverLists(otherUser).first())
            assertEquals(listOf(otherSourceList), store.observeDiscoverLists(otherSource).first())
            assertEquals(listOf(otherInstanceList), store.observeDiscoverLists(otherInstance).first())
        } finally {
            dataStoreScope.cancel()
        }
    }

    @Test
    fun restoresListsAndOrderFromDataStoreAfterRecreatingStore() = runBlocking {
        val file = temporaryFolder.newFile("restart-lists.preferences_pb")
        val listScope = DiscoverListScope(instanceId = 4, userId = 21, source = DiscoverCategory.POPULAR_SERIES)
        val expected = listOf(
            SavedDiscoverList(
                id = "series-2",
                name = "Mejor valoradas",
                scope = listScope,
                filter = SavedDiscoverFilter(
                    sortBy = SavedDiscoverSortBy.RATING,
                    sortOrder = SortOrder.Desc,
                    selectedGenreId = 18,
                    selectedYear = 2024,
                    minimumVoteCount = 250,
                ),
                position = 0,
            ),
            SavedDiscoverList(
                id = "series-1",
                name = "En inglés",
                scope = listScope,
                filter = SavedDiscoverFilter(selectedLanguage = "en"),
                position = 1,
            ),
        )
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val firstStore = preferencesStore(
                PreferenceDataStoreFactory.create(scope = firstScope) { file },
            )
            expected.forEach { firstStore.saveDiscoverList(it) }
            firstStore.observeDiscoverLists(listScope).first()
        } finally {
            firstScope.cancel()
            firstScope.coroutineContext[Job]?.join()
        }

        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val secondStore = preferencesStore(
                PreferenceDataStoreFactory.create(scope = secondScope) { file },
            )
            assertEquals(expected.sortedBy { it.position }, secondStore.observeDiscoverLists(listScope).first())
        } finally {
            secondScope.cancel()
        }
    }

    private fun preferencesStore(dataStore: DataStore<Preferences>): PreferencesStore {
        val factory = mockk<DataStoreFactory>()
        every { factory.provideDataStore() } returns dataStore
        every { factory.defaultAppColor } returns AppColor.ArrMatey
        return PreferencesStore(factory)
    }
}
