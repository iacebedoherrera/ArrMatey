package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.database.migrations.migrations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationHistoryRepositoryTest {
    @Test
    fun savingSameEventAgainUpdatesOneStoredEntry() = runTest {
        val dao = FakeNotificationHistoryDao()
        val repository = NotificationHistoryRepository(dao)

        repository.save(entry("radarr:main:event", title = "First title"))
        repository.save(entry("radarr:main:event", title = "Updated title"))

        assertEquals(1, dao.entries.value.size)
        assertEquals("Updated title", dao.entries.value.single().mediaTitle)
    }

    @Test
    fun historyKeepsNewestEntriesWithinLimit() = runTest {
        val dao = FakeNotificationHistoryDao()
        val repository = NotificationHistoryRepository(dao)

        repeat(NotificationHistoryRepository.MAX_ENTRIES + 1) { index ->
            repository.save(entry("event-$index", receivedAt = index.toLong()))
        }

        assertEquals(NotificationHistoryRepository.MAX_ENTRIES, dao.entries.value.size)
        assertEquals(
            NotificationHistoryRepository.MAX_ENTRIES.toLong(),
            dao.entries.value.first().receivedAtEpochMillis,
        )
        assertEquals(1L, dao.entries.value.last().receivedAtEpochMillis)
    }

    @Test
    fun toggleReadChangesPersistedState() = runTest {
        val dao = FakeNotificationHistoryDao()
        val repository = NotificationHistoryRepository(dao)
        repository.save(entry("radarr:main:event"))

        repository.toggleRead("radarr:main:event")
        assertTrue(dao.findByEventKey("radarr:main:event")?.isRead == true)

        repository.toggleRead("radarr:main:event")
        assertFalse(dao.findByEventKey("radarr:main:event")?.isRead == true)
    }

    @Test
    fun filtersCombineReadStateAndEventType() {
        val entries = listOf(
            entry("grab", eventType = "Grab"),
            entry("import-unread", eventType = "Import"),
            entry("import-read", eventType = "Import", isRead = true),
        )

        assertEquals(
            listOf("import-unread"),
            entries.filterNotificationHistory(NotificationHistoryReadFilter.UNREAD, "Import").map { it.eventKey },
        )
        assertEquals(
            listOf("grab", "import-unread", "import-read"),
            entries.filterNotificationHistory(NotificationHistoryReadFilter.ALL).map { it.eventKey },
        )
    }

    @Test
    fun migrationIncludesRoomVersion19To20() {
        assertTrue(migrations.any { it.startVersion == 19 && it.endVersion == 20 })
    }

    private fun entry(
        eventKey: String,
        title: String? = "Dune",
        eventType: String = "Import",
        receivedAt: Long = 1,
        isRead: Boolean = false,
    ) = NotificationHistoryEntry(
        eventKey = eventKey,
        source = "radarr",
        remoteInstanceId = "main",
        eventId = eventKey.substringAfterLast(':'),
        mediaTitle = title,
        eventType = eventType,
        occurredAtEpochMillis = receivedAt,
        receivedAtEpochMillis = receivedAt,
        isRead = isRead,
    )

    private class FakeNotificationHistoryDao : NotificationHistoryDao {
        val entries = MutableStateFlow<List<NotificationHistoryEntry>>(emptyList())

        override fun observeLatest(limit: Int): Flow<List<NotificationHistoryEntry>> = entries.map { current ->
            current.sortedWith(
                compareByDescending<NotificationHistoryEntry> { it.receivedAtEpochMillis }
                    .thenByDescending { it.eventKey },
            )
                .take(limit)
        }

        override suspend fun findByEventKey(eventKey: String): NotificationHistoryEntry? =
            entries.value.firstOrNull { it.eventKey == eventKey }

        override suspend fun upsert(entry: NotificationHistoryEntry) {
            entries.value = entries.value.filterNot { it.eventKey == entry.eventKey } + entry
        }

        override suspend fun removeOlderThanLimit(limit: Int) {
            entries.value = entries.value
                .sortedWith(
                    compareByDescending<NotificationHistoryEntry> { it.receivedAtEpochMillis }
                        .thenByDescending { it.eventKey },
                )
                .take(limit)
        }

        override suspend fun setRead(
            eventKey: String,
            isRead: Boolean,
        ) {
            entries.value = entries.value.map { if (it.eventKey == eventKey) it.copy(isRead = isRead) else it }
        }

        override suspend fun toggleRead(eventKey: String) {
            val current = findByEventKey(eventKey) ?: return
            setRead(eventKey, !current.isRead)
        }
    }
}
