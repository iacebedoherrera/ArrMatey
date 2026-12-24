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
    fun `completed events stay deduplicated after clearing ntfy configuration`() {
        val ledger = NotificationEventLedgerStore(context)
        ledger.markEventPending(eventKey)
        assertTrue(ledger.isEventPending(eventKey))
        assertFalse(ledger.hasCompletedEvent(eventKey))

        ledger.markEventCompleted(eventKey)
        NtfyNotificationConfigStore(context).clear()

        assertTrue(NotificationEventLedgerStore(context).hasCompletedEvent(eventKey))
        assertFalse(NotificationEventLedgerStore(context).isEventPending(eventKey))
    }

    @Test
    fun `migrates completed dedupe state from ntfy preferences`() {
        val record = "$eventKey|completed|${System.currentTimeMillis() / 1000L}"
        context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("event_ledger", setOf(record))
            .commit()

        assertTrue(NotificationEventLedgerStore(context).hasCompletedEvent(eventKey))
    }

    private companion object {
        const val LEDGER_PREFERENCES = "private_notification_event_ledger"
        const val NTFY_PREFERENCES = "private_ntfy_notifications"
    }
}
