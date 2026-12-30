package com.dnfapps.arrmatey.notifications

import android.content.Context
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(application = FcmInstallationTestApplication::class, sdk = [35])
class NotificationEventLedgerStoreTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val eventKey = "radarr:main:${"a".repeat(64)}"

    @Before
    fun setUp() {
        context.getSharedPreferences(LEDGER_PREFERENCES, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        context.getSharedPreferences(LEDGER_PREFERENCES, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun `completed events stay deduplicated in the active ledger`() {
        val ledger = NotificationEventLedgerStore(context) { true }
        ledger.markEventPending(eventKey)
        assertTrue(ledger.isEventPending(eventKey))
        assertFalse(ledger.hasCompletedEvent(eventKey))

        ledger.markEventCompleted(eventKey)
        assertTrue(NotificationEventLedgerStore(context) { true }.hasCompletedEvent(eventKey))
        assertFalse(NotificationEventLedgerStore(context) { true }.isEventPending(eventKey))
    }

    @Test
    fun `migrates completed dedupe state before clearing legacy ntfy preferences`() {
        val record = "$eventKey|completed|${System.currentTimeMillis() / 1000L}"
        context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("event_ledger", setOf(record))
            .putString("encrypted_read_token", "legacy-token-sentinel")
            .putString("last_ntfy_message_id", "legacy-cursor")
            .commit()

        assertTrue(NotificationEventLedgerStore(context) { true }.hasCompletedEvent(eventKey))
        assertTrue(context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE).all.isEmpty())
    }

    @Test
    fun `merges legacy and current events without losing either dedupe record`() {
        val timestamp = System.currentTimeMillis() / 1000L
        val otherEventKey = "sonarr:main:${"b".repeat(64)}"
        context.getSharedPreferences(LEDGER_PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("event_ledger", setOf("$eventKey|completed|$timestamp"))
            .commit()
        context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("event_ledger", setOf("$otherEventKey|completed|$timestamp"))
            .putString("encrypted_read_token", "legacy-token-sentinel")
            .commit()

        val ledger = NotificationEventLedgerStore(context) { true }

        assertTrue(ledger.hasCompletedEvent(eventKey))
        assertTrue(ledger.hasCompletedEvent(otherEventKey))
        assertTrue(context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE).all.isEmpty())
    }

    @Test
    fun `retries legacy keystore cleanup until it succeeds`() {
        NotificationEventLedgerStore(context) { false }
        assertFalse(
            context.getSharedPreferences(LEDGER_PREFERENCES, Context.MODE_PRIVATE)
                .getBoolean("legacy_ntfy_cleanup_complete", false),
        )

        NotificationEventLedgerStore(context) { true }
        assertTrue(
            context.getSharedPreferences(LEDGER_PREFERENCES, Context.MODE_PRIVATE)
                .getBoolean("legacy_ntfy_cleanup_complete", false),
        )
    }

    private companion object {
        const val LEDGER_PREFERENCES = "private_notification_event_ledger"
        const val NTFY_PREFERENCES = "private_ntfy_notifications"
    }
}
