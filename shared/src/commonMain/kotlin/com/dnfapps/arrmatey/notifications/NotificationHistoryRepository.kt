package com.dnfapps.arrmatey.notifications

import kotlinx.coroutines.flow.Flow

class NotificationHistoryRepository(
    private val dao: NotificationHistoryDao,
) {
    fun observeLatest(): Flow<List<NotificationHistoryEntry>> = dao.observeLatest(MAX_ENTRIES)

    suspend fun find(eventKey: String): NotificationHistoryEntry? = dao.findByEventKey(eventKey)

    suspend fun save(entry: NotificationHistoryEntry) = dao.upsertAndTrim(entry, MAX_ENTRIES)

    suspend fun setRead(
        eventKey: String,
        isRead: Boolean,
    ) = dao.setRead(eventKey, isRead)

    suspend fun toggleRead(eventKey: String) = dao.toggleRead(eventKey)

    companion object {
        const val MAX_ENTRIES = 200
    }
}

enum class NotificationHistoryReadFilter {
    ALL,
    UNREAD,
}

fun List<NotificationHistoryEntry>.filterNotificationHistory(
    readFilter: NotificationHistoryReadFilter,
    eventType: String? = null,
): List<NotificationHistoryEntry> = filter { entry ->
    (readFilter == NotificationHistoryReadFilter.ALL || !entry.isRead) &&
        (eventType == null || entry.eventType == eventType)
}
