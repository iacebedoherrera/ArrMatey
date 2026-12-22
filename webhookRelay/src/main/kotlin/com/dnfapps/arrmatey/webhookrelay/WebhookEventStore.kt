package com.dnfapps.arrmatey.webhookrelay

import java.time.Instant

interface WebhookEventStore : AutoCloseable {
    fun insertIfAbsent(event: NormalizedWebhookEvent, now: Instant): Boolean

    fun pending(now: Instant, limit: Int): List<StoredWebhookEvent>

    fun markDelivered(eventId: String, deliveredAt: Instant)

    fun markFailed(eventId: String, nextAttemptAt: Instant, maxAttempts: Int)

    fun get(eventId: String): StoredWebhookEvent?

    fun deleteDeliveredBefore(cutoff: Instant): Int
}
