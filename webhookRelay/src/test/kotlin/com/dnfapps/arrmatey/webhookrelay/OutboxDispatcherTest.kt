package com.dnfapps.arrmatey.webhookrelay

import java.time.Duration
import java.time.Instant
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class OutboxDispatcherTest {
    @Test
    fun `temporary failure retries after backoff and then marks delivered`() {
        val store = SqliteWebhookEventStore.inMemory()
        val event = fixtureEvent()
        var currentTime = Instant.parse("2026-12-21T13:00:00Z")
        val calls = AtomicInteger()
        val dispatcher = OutboxDispatcher(
            store = store,
            publisher = EventPublisher {
                if (calls.incrementAndGet() == 1) error("transient")
            },
            now = { currentTime },
            baseDelay = Duration.ofSeconds(1),
        )

        try {
            store.insertIfAbsent(event, currentTime)
            assertEquals(1, dispatcher.dispatchDue())
            val retry = assertNotNull(store.get(event.eventId))
            assertEquals(DeliveryState.PENDING, retry.deliveryState)
            assertEquals(1, retry.attemptCount)
            assertEquals("2026-12-21T13:00:01Z", retry.nextAttemptAt)

            currentTime = currentTime.plusSeconds(1)
            assertEquals(1, dispatcher.dispatchDue())
            assertEquals(2, calls.get())
            assertEquals(0, store.pending(currentTime.plusSeconds(30), 10).size)
            val delivered = assertNotNull(store.get(event.eventId))
            assertEquals(DeliveryState.DELIVERED, delivered.deliveryState)
            assertEquals(1, delivered.attemptCount)
        } finally {
            store.close()
        }
    }

    @Test
    fun `delivery reaches terminal state after maximum failed attempts`() {
        val store = SqliteWebhookEventStore.inMemory()
        val event = fixtureEvent()
        val currentTime = Instant.parse("2026-12-21T13:00:00Z")
        val dispatcher = OutboxDispatcher(
            store = store,
            publisher = EventPublisher { error("unavailable") },
            now = { currentTime },
            maxAttempts = 1,
        )

        try {
            store.insertIfAbsent(event, currentTime)
            dispatcher.dispatchDue()
            val failed = assertNotNull(store.get(event.eventId))
            assertEquals(1, failed.attemptCount)
            assertEquals(DeliveryState.FAILED_FINAL, failed.deliveryState)
            assertEquals(0, store.pending(currentTime.plusSeconds(60), 10).size)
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
