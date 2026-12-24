package com.dnfapps.arrmatey.notifications

import android.content.Context

class NotificationEventLedgerStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    init {
        if (!preferences.contains(KEY_EVENT_LEDGER)) {
            val legacyLedger = context.applicationContext
                .getSharedPreferences(LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE)
                .getStringSet(LEGACY_KEY_EVENT_LEDGER, null)
            if (!legacyLedger.isNullOrEmpty()) {
                check(preferences.edit().putStringSet(KEY_EVENT_LEDGER, legacyLedger.toSet()).commit()) {
                    "Could not migrate notification event state"
                }
            }
        }
    }

    @Synchronized
    fun hasCompletedEvent(eventKey: String): Boolean = ledger()[eventKey]?.first == COMPLETED

    @Synchronized
    fun markEventPending(eventKey: String) = updateLedger(eventKey, PENDING)

    @Synchronized
    fun markEventCompleted(eventKey: String) = updateLedger(eventKey, COMPLETED)

    @Synchronized
    fun isEventPending(eventKey: String): Boolean = ledger()[eventKey]?.first == PENDING

    private fun updateLedger(
        eventKey: String,
        status: String,
    ) {
        require(NotificationEventKey.isValid(eventKey)) { "Invalid notification event key" }
        val values = ledger().toMutableMap()
        values[eventKey] = status to (System.currentTimeMillis() / 1000L)
        val retained = values.entries
            .sortedByDescending { it.value.second }
            .take(MAX_LEDGER_ENTRIES)
            .associate { it.key to it.value }
        preferences.edit()
            .putStringSet(KEY_EVENT_LEDGER, retained.mapTo(mutableSetOf()) { (key, value) -> "$key|${value.first}|${value.second}" })
            .commit()
            .also { check(it) { "Could not save notification event state" } }
    }

    private fun ledger(): Map<String, Pair<String, Long>> {
        val cutoff = System.currentTimeMillis() / 1000L - EVENT_RETENTION_SECONDS
        val records = preferences.getStringSet(KEY_EVENT_LEDGER, emptySet()).orEmpty()
        return records.mapNotNull { record ->
            val lastSeparator = record.lastIndexOf('|')
            val statusSeparator = record.lastIndexOf('|', lastSeparator - 1)
            if (lastSeparator < 0 || statusSeparator < 0) return@mapNotNull null
            val timestamp = record.substring(lastSeparator + 1).toLongOrNull() ?: return@mapNotNull null
            if (timestamp < cutoff) return@mapNotNull null
            val key = record.substring(0, statusSeparator)
            val status = record.substring(statusSeparator + 1, lastSeparator)
            if (!NotificationEventKey.isValid(key) || status !in setOf(PENDING, COMPLETED)) return@mapNotNull null
            key to (status to timestamp)
        }.toMap()
    }

    private companion object {
        const val PREFERENCES_NAME = "private_notification_event_ledger"
        const val KEY_EVENT_LEDGER = "event_ledger"
        const val LEGACY_PREFERENCES_NAME = "private_ntfy_notifications"
        const val LEGACY_KEY_EVENT_LEDGER = "event_ledger"
        const val EVENT_RETENTION_SECONDS = 3 * 24 * 60 * 60L
        const val MAX_LEDGER_ENTRIES = 10_000
        const val PENDING = "pending"
        const val COMPLETED = "completed"
    }
}
