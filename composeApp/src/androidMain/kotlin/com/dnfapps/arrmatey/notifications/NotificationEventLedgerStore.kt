package com.dnfapps.arrmatey.notifications

import android.content.Context
import java.security.KeyStore

class NotificationEventLedgerStore internal constructor(
    context: Context,
    private val removeLegacyCredential: () -> Boolean,
) {
    constructor(context: Context) : this(context, ::removeLegacyNtfyKeystoreKey)

    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    init {
        retireLegacyNtfyState(context.applicationContext)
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
        return records.mapNotNull(::parseRecord)
            .filter { it.timestamp >= cutoff }
            .associate { it.key to (it.status to it.timestamp) }
    }

    private fun retireLegacyNtfyState(context: Context) {
        if (preferences.getBoolean(KEY_LEGACY_NTFY_CLEANUP_COMPLETE, false)) return

        val legacyPreferences = context.getSharedPreferences(LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE)
        val currentRecords = preferences.getStringSet(KEY_EVENT_LEDGER, emptySet()).orEmpty()
        val legacyRecords = legacyPreferences.getStringSet(LEGACY_KEY_EVENT_LEDGER, emptySet()).orEmpty()
        if (legacyRecords.isNotEmpty()) {
            val cutoff = System.currentTimeMillis() / 1000L - EVENT_RETENTION_SECONDS
            val mergedRecords = (currentRecords + legacyRecords)
                .mapNotNull(::parseRecord)
                .filter { it.timestamp >= cutoff }
                .groupBy(EventLedgerRecord::key)
                .values
                .map { records ->
                    records.maxWithOrNull(
                        compareBy<EventLedgerRecord> { it.timestamp }
                            .thenBy { if (it.status == COMPLETED) 1 else 0 },
                    )!!
                }
                .sortedByDescending(EventLedgerRecord::timestamp)
                .take(MAX_LEDGER_ENTRIES)
                .mapTo(mutableSetOf(), EventLedgerRecord::encode)
            check(preferences.edit().putStringSet(KEY_EVENT_LEDGER, mergedRecords).commit()) {
                "Could not migrate notification event state"
            }
        }

        if (legacyPreferences.all.isNotEmpty()) {
            check(legacyPreferences.edit().clear().commit()) { "Could not clear legacy notification settings" }
        }
        if (!removeLegacyCredential()) {
            android.util.Log.w(LOG_TAG, "Could not remove the legacy notification credential key")
            return
        }
        check(preferences.edit().putBoolean(KEY_LEGACY_NTFY_CLEANUP_COMPLETE, true).commit()) {
            "Could not record notification credential cleanup"
        }
    }

    private fun parseRecord(record: String): EventLedgerRecord? {
        val lastSeparator = record.lastIndexOf('|')
        val statusSeparator = record.lastIndexOf('|', lastSeparator - 1)
        if (lastSeparator < 0 || statusSeparator < 0) return null
        val timestamp = record.substring(lastSeparator + 1).toLongOrNull() ?: return null
        val key = record.substring(0, statusSeparator)
        val status = record.substring(statusSeparator + 1, lastSeparator)
        if (!NotificationEventKey.isValid(key) || status !in setOf(PENDING, COMPLETED)) return null
        return EventLedgerRecord(key, status, timestamp)
    }

    private data class EventLedgerRecord(
        val key: String,
        val status: String,
        val timestamp: Long,
    ) {
        fun encode(): String = "$key|$status|$timestamp"
    }

    private companion object {
        const val LOG_TAG = "ArrMateyNotifications"
        const val PREFERENCES_NAME = "private_notification_event_ledger"
        const val KEY_EVENT_LEDGER = "event_ledger"
        const val LEGACY_PREFERENCES_NAME = "private_ntfy_notifications"
        const val LEGACY_KEY_EVENT_LEDGER = "event_ledger"
        const val KEY_LEGACY_NTFY_CLEANUP_COMPLETE = "legacy_ntfy_cleanup_complete"
        const val LEGACY_NTFY_KEY_ALIAS = "ArrMateyNtfyReadToken"
        const val EVENT_RETENTION_SECONDS = 3 * 24 * 60 * 60L
        const val MAX_LEDGER_ENTRIES = 10_000
        const val PENDING = "pending"
        const val COMPLETED = "completed"

        fun removeLegacyNtfyKeystoreKey(): Boolean = runCatching {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            keyStore.deleteEntry(LEGACY_NTFY_KEY_ALIAS)
        }.isSuccess
    }
}
