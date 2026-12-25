package com.dnfapps.arrmatey.webhookrelay

import java.time.Instant

interface WebhookEventStore : AutoCloseable {
    fun insertIfAbsent(event: NormalizedWebhookEvent, now: Instant): Boolean

    fun pending(now: Instant, limit: Int): List<StoredWebhookEvent>

    fun markAcceptedByTransport(eventId: String, acceptedAt: Instant)

    fun markFailed(eventId: String, nextAttemptAt: Instant, maxAttempts: Int)

    fun markFailedPermanently(eventId: String)

    fun get(eventId: String): StoredWebhookEvent?

    fun deleteAcceptedBefore(cutoff: Instant): Int
}
