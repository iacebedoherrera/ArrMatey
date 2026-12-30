package com.dnfapps.arrmatey.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(application = FcmInstallationTestApplication::class, sdk = [35])
class FcmNotificationAfterNtfyMigrationTest {
    private val context: Context = RuntimeEnvironment.getApplication()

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
    fun `fcm events are queued after migrating legacy state and notification permission remains declared`() {
        val previousEventKey = "radarr:main:${"a".repeat(64)}"
        val timestamp = System.currentTimeMillis() / 1000L
        context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("event_ledger", setOf("$previousEventKey|completed|$timestamp"))
            .putString("encrypted_read_token", "legacy-token-sentinel")
            .commit()

        val ledger = NotificationEventLedgerStore(context) { true }
        val eventId = "b".repeat(64)
        val data = mapOf(
            "schema" to "arrmatey.event.v1",
            "source" to "sonarr",
            "instanceId" to "main",
            "eventId" to eventId,
            "type" to "IMPORTED",
        )
        val enqueued = mutableListOf<Pair<Map<String, String>, String>>()

        FcmNotificationEventMessageHandler { eventData, eventKey ->
            enqueued += eventData to eventKey
        }.handle(data)

        assertTrue(ledger.hasCompletedEvent(previousEventKey))
        assertEquals(listOf(data to "sonarr:main:$eventId"), enqueued)
        assertTrue(context.getSharedPreferences(NTFY_PREFERENCES, Context.MODE_PRIVATE).all.isEmpty())
        val requestedPermissions = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions
            .orEmpty()
        assertTrue(Manifest.permission.POST_NOTIFICATIONS in requestedPermissions)
    }

    private companion object {
        const val LEDGER_PREFERENCES = "private_notification_event_ledger"
        const val NTFY_PREFERENCES = "private_ntfy_notifications"
    }
}
