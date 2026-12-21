package com.dnfapps.arrmatey.webhookrelay

import java.nio.file.Files
import java.sql.DriverManager
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SqliteWebhookEventStoreTest {
    @Test
    fun `duplicate event is inserted once and payload is not stored`() {
        val store = SqliteWebhookEventStore.inMemory()
        val event = fixtureEvent()
        val now = Instant.parse("2026-12-21T13:00:00Z")

        try {
            assertTrue(store.insertIfAbsent(event, now))
            assertFalse(store.insertIfAbsent(event, now))
            assertEquals(1, store.pending(now, 10).size)
            assertFalse(store.get(event.eventId).toString().contains("secret-download-id"))
        } finally {
            store.close()
        }
    }

    @Test
    fun `pending event survives closing and reopening sqlite`() {
        val databaseFile = Files.createTempFile("arrmatey-webhooks-", ".sqlite")
        val event = fixtureEvent()
        val now = Instant.parse("2026-12-21T13:00:00Z")

        try {
            SqliteWebhookEventStore.open(databaseFile.toString()).use { store ->
                assertTrue(store.insertIfAbsent(event, now))
            }
            SqliteWebhookEventStore.open(databaseFile.toString()).use { store ->
                assertEquals(event.eventId, store.pending(now, 10).single().event.eventId)
            }
            DriverManager.getConnection("jdbc:sqlite:$databaseFile").use { connection ->
                connection.createStatement().use { statement ->
                    statement.executeQuery("PRAGMA table_info(webhook_event)").use { results ->
                        val columns = buildSet {
                            while (results.next()) add(results.getString("name"))
                        }
                        assertFalse("payload" in columns)
                        assertFalse("raw_payload" in columns)
                    }
                }
            }
        } finally {
            Files.deleteIfExists(databaseFile)
            Files.deleteIfExists(databaseFile.resolveSibling("${databaseFile.fileName}-wal"))
            Files.deleteIfExists(databaseFile.resolveSibling("${databaseFile.fileName}-shm"))
        }
    }

    @Test
    fun `failed deliveries increment attempts without retaining exception text`() {
        val store = SqliteWebhookEventStore.inMemory()
        val event = fixtureEvent()
        val now = Instant.parse("2026-12-21T13:00:00Z")

        try {
            store.insertIfAbsent(event, now)
            store.markFailed(event.eventId, now.plusSeconds(5), maxAttempts = 3)
            val stored = assertNotNull(store.get(event.eventId))
            assertEquals(DeliveryState.PENDING, stored.deliveryState)
            assertEquals(1, stored.attemptCount)
            assertEquals("2026-12-21T13:00:05Z", stored.nextAttemptAt)
        } finally {
            store.close()
        }
    }

    private fun fixtureEvent(): NormalizedWebhookEvent = (
        WebhookPayloadNormalizer().normalize(
            WebhookSource.RADARR,
            "main",
            """{"eventType":"Grab","applicationVersion":"7.0.3.10918","date":"2026-12-21T13:00:00Z","downloadId":"secret-download-id","movie":{"id":12,"title":"Arrival"}}""",
            null,
        ) as NormalizationResult.Event
        ).value
}
