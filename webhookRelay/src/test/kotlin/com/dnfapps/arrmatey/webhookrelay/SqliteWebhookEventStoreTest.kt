package com.dnfapps.arrmatey.webhookrelay

import java.nio.file.Files
import java.sql.DriverManager
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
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

    @Test
    fun `retention deletes only transport accepted events older than cutoff`() {
        val store = SqliteWebhookEventStore.inMemory()
        val now = Instant.parse("2026-12-21T13:00:00Z")
        val cutoff = now.minusSeconds(30 * 24 * 60 * 60L)
        val expired = fixtureEvent("expired-download-id")
        val retained = fixtureEvent("retained-download-id")
        val pending = fixtureEvent("pending-download-id")
        val failed = fixtureEvent("failed-download-id")

        try {
            store.insertIfAbsent(expired, now.minusSeconds(31 * 24 * 60 * 60L))
            store.markAcceptedByTransport(expired.eventId, cutoff.minusSeconds(1))
            store.insertIfAbsent(retained, now.minusSeconds(31 * 24 * 60 * 60L))
            store.markAcceptedByTransport(retained.eventId, cutoff.plusSeconds(1))
            store.insertIfAbsent(pending, now.minusSeconds(31 * 24 * 60 * 60L))
            store.insertIfAbsent(failed, now.minusSeconds(31 * 24 * 60 * 60L))
            store.markFailed(failed.eventId, now, maxAttempts = 1)

            assertEquals(1, store.deleteAcceptedBefore(cutoff))
            assertNull(store.get(expired.eventId))
            assertEquals(DeliveryState.ACCEPTED_BY_TRANSPORT, store.get(retained.eventId)?.deliveryState)
            assertEquals(DeliveryState.PENDING, store.get(pending.eventId)?.deliveryState)
            assertEquals(DeliveryState.FAILED_FINAL, store.get(failed.eventId)?.deliveryState)
        } finally {
            store.close()
        }
    }

    @Test
    fun `legacy delivered rows migrate to transport accepted state`() {
        val databasePath = Files.createTempFile("webhook-event-store", ".sqlite")
        val event = fixtureEvent()
        val now = Instant.parse("2026-12-24T11:00:00Z")
        try {
            val firstStore = SqliteWebhookEventStore.open(databasePath.toString())
            try {
                firstStore.insertIfAbsent(event, now)
                firstStore.markAcceptedByTransport(event.eventId, now)
            } finally {
                firstStore.close()
            }

            DriverManager.getConnection("jdbc:sqlite:$databasePath").use { connection ->
                connection.prepareStatement(
                    "UPDATE webhook_event SET delivery_state = 'DELIVERED' WHERE event_id = ?",
                ).use { statement ->
                    statement.setString(1, event.eventId)
                    statement.executeUpdate()
                }
            }

            SqliteWebhookEventStore.open(databasePath.toString()).use { migratedStore ->
                assertEquals(DeliveryState.ACCEPTED_BY_TRANSPORT, migratedStore.get(event.eventId)?.deliveryState)
            }
        } finally {
            Files.deleteIfExists(databasePath)
            Files.deleteIfExists(databasePath.resolveSibling("${databasePath.fileName}-wal"))
            Files.deleteIfExists(databasePath.resolveSibling("${databasePath.fileName}-shm"))
        }
    }

    private fun fixtureEvent(downloadId: String = "secret-download-id"): NormalizedWebhookEvent = (
        WebhookPayloadNormalizer().normalize(
            WebhookSource.RADARR,
            "main",
            """{"eventType":"Grab","applicationVersion":"7.0.3.10918","date":"2026-12-21T13:00:00Z","downloadId":"$downloadId","movie":{"id":12,"title":"Arrival"}}""",
            null,
        ) as NormalizationResult.Event
        ).value
}
