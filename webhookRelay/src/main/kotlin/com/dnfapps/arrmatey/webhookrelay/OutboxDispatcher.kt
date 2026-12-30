package com.dnfapps.arrmatey.webhookrelay

import java.time.Duration
import java.time.Instant

fun interface EventPublisher {
    fun publish(event: NormalizedWebhookEvent)
}

class RetryableDeliveryException(
    message: String,
    val retryAfter: Duration? = null,
) : RuntimeException(message)

class PermanentDeliveryException(message: String) : RuntimeException(message)

class OutboxDispatcher(
    private val store: WebhookEventStore,
    private val publisher: EventPublisher,
    private val now: () -> Instant = Instant::now,
    private val baseDelay: Duration = Duration.ofSeconds(1),
    private val maxDelay: Duration = Duration.ofMinutes(15),
    private val maxAttempts: Int = 10,
) {
    fun dispatchDue(limit: Int = 50): Int {
        val currentTime = now()
        val events = store.pending(currentTime, limit)
        events.forEach { stored ->
            try {
                publisher.publish(stored.event)
                store.markAcceptedByTransport(stored.event.eventId, now())
            } catch (_: PermanentDeliveryException) {
                store.markFailedPermanently(stored.event.eventId)
            } catch (failure: RetryableDeliveryException) {
                val nextAttempt = stored.attemptCount + 1
                val multiplier = 1L shl (nextAttempt - 1).coerceIn(0, 20)
                val backoff = baseDelay.multipliedBy(multiplier).coerceAtMost(maxDelay)
                val delay = maxOf(backoff, failure.retryAfter ?: Duration.ZERO)
                store.markFailed(stored.event.eventId, currentTime.plus(delay), maxAttempts)
            } catch (_: Exception) {
                val nextAttempt = stored.attemptCount + 1
                val multiplier = 1L shl (nextAttempt - 1).coerceIn(0, 20)
                val delay = baseDelay.multipliedBy(multiplier).coerceAtMost(maxDelay)
                store.markFailed(stored.event.eventId, currentTime.plus(delay), maxAttempts)
            }
        }
        return events.size
    }
}
