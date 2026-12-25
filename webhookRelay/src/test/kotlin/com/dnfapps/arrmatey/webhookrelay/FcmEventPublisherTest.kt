package com.dnfapps.arrmatey.webhookrelay

import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.concurrent.atomic.AtomicInteger
import javax.crypto.spec.SecretKeySpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FcmEventPublisherTest {
    @Test
    fun `mapper emits only versioned notification fields`() {
        val data = FcmEventDataMapper.map(fixtureEvent(mediaTitle = "  Film\n title\u0000  "))

        assertEquals(
            setOf("schema", "source", "instanceId", "eventId", "type", "title"),
            data.keys,
        )
        assertEquals(FCM_EVENT_SCHEMA, data["schema"])
        assertEquals("radarr", data["source"])
        assertEquals("main", data["instanceId"])
        assertEquals("b".repeat(64), data["eventId"])
        assertEquals("GRABBED", data["type"])
        assertEquals("Film title", data["title"])
        assertFalse(data.values.any { it.contains("secret-download-id") })
    }

    @Test
    fun `mapper supports normalized types and omits missing title`() {
        val mappedTypes = listOf(
            NormalizedEventType.GRABBED,
            NormalizedEventType.IMPORTED,
            NormalizedEventType.UPGRADED,
            NormalizedEventType.HEALTH_ISSUE,
            NormalizedEventType.HEALTH_RECOVERED,
            NormalizedEventType.FAILURE,
            NormalizedEventType.MANUAL_INTERACTION_REQUIRED,
            NormalizedEventType.APPLICATION_UPDATED,
        ).map { type -> FcmEventDataMapper.map(fixtureEvent(type = type, mediaTitle = null)) }

        assertEquals(
            listOf(
                "GRABBED",
                "IMPORTED",
                "UPGRADED",
                "HEALTH_ISSUE",
                "HEALTH_RECOVERED",
                "FAILURE",
                "MANUAL_INTERACTION_REQUIRED",
                "APPLICATION_UPDATED",
            ),
            mappedTypes.map { it.getValue("type") },
        )
        assertTrue(mappedTypes.all { "title" !in it })
        assertTrue(mappedTypes.all { it.keys == setOf("schema", "source", "instanceId", "eventId", "type") })
    }

    @Test
    fun `repeated publisher call keeps stable event identity`() {
        val source = RecordingTargetSource(listOf(FcmInstallationTarget("install-1", "private-token")))
        val sentIds = mutableListOf<String>()
        val publisher = FcmEventPublisher(
            source,
            FcmMessageSender { _, event ->
                sentIds += FcmEventDataMapper.map(event).getValue("eventId")
            },
        )

        publisher.publish(fixtureEvent())
        publisher.publish(fixtureEvent())

        assertEquals(listOf("b".repeat(64), "b".repeat(64)), sentIds)
    }

    @Test
    fun `unregistered token is invalidated by installation id without exposing token`() {
        val invalidToken = "private-fcm-registration-token"
        val source = RecordingTargetSource(
            listOf(
                FcmInstallationTarget("install-invalid", invalidToken),
                FcmInstallationTarget("install-valid", "another-private-token"),
            ),
        )
        val sent = AtomicInteger()
        val reportedInstallationIds = mutableListOf<String>()
        val publisher = FcmEventPublisher(
            source,
            FcmMessageSender { token, _ ->
                if (token == invalidToken) {
                    throw FcmApiException(404, "NOT_FOUND", "UNREGISTERED", true, false, null)
                }
                sent.incrementAndGet()
            },
            reportInvalidation = { installationId -> reportedInstallationIds += installationId },
        )

        publisher.publish(fixtureEvent())

        assertEquals(listOf("install-invalid"), source.invalidatedInstallationIds)
        assertEquals(listOf("install-invalid"), reportedInstallationIds)
        assertEquals(1, sent.get())
        assertFalse(reportedInstallationIds.joinToString().contains(invalidToken))
        assertFalse(source.toString().contains(invalidToken))
        assertFalse(source.targets.first().toString().contains(invalidToken))
    }

    @Test
    fun `transient FCM failure is surfaced with retry after`() {
        val source = RecordingTargetSource(listOf(FcmInstallationTarget("install-1", "private-token")))
        val publisher = FcmEventPublisher(
            source,
            FcmMessageSender { _, _ ->
                throw FcmApiException(429, "QUOTA_EXCEEDED", "QUOTA_EXCEEDED", false, true, Duration.ofMinutes(2))
            },
        )

        val failure = assertFailsWith<RetryableDeliveryException> { publisher.publish(fixtureEvent()) }

        assertEquals(Duration.ofMinutes(2), failure.retryAfter)
        assertFalse(failure.message.orEmpty().contains("private-token"))
    }

    @Test
    fun `invalidating a token failure retries the event`() {
        val source = object : FcmInstallationTargetSource {
            override fun activeTargets() = listOf(FcmInstallationTarget("install-invalid", "private-token"))

            override fun invalidate(target: FcmInstallationTarget): Boolean = throw IllegalStateException("private-token")
        }
        val publisher = FcmEventPublisher(
            source,
            FcmMessageSender { _, _ ->
                throw FcmApiException(404, "NOT_FOUND", "UNREGISTERED", true, false, null)
            },
        )

        val failure = assertFailsWith<RetryableDeliveryException> { publisher.publish(fixtureEvent()) }

        assertFalse(failure.message.orEmpty().contains("private-token"))
    }

    @Test
    fun `installation store adapter removes invalid token and accepts a later rotation`() {
        val store = SqliteFcmInstallationStore.inMemory(SecretKeySpec(ByteArray(32), "AES"))
        val installationId = "12345678-1234-1234-1234-123456789abc"
        val credential = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32) { it.toByte() })
        val now = Instant.parse("2026-12-24T11:00:00Z")
        try {
            store.enroll(installationId, credential, "unregistered-token", now)
            val sentTokens = mutableListOf<String>()
            val publisher = FcmEventPublisher(
                targetSource = FcmInstallationStoreTargetSource(store) { now },
                sender = FcmMessageSender { token, _ ->
                    sentTokens += token
                    if (token == "unregistered-token") {
                        throw FcmApiException(404, "NOT_FOUND", "UNREGISTERED", true, false, null)
                    }
                },
            )

            assertFailsWith<PermanentDeliveryException> { publisher.publish(fixtureEvent()) }
            assertEquals(listOf("unregistered-token"), sentTokens)
            assertTrue(store.activeInstallations().isEmpty())

            store.rotate(installationId, credential, "refreshed-token", now.plusSeconds(5))
            publisher.publish(fixtureEvent())
            assertEquals(listOf("unregistered-token", "refreshed-token"), sentTokens)
        } finally {
            store.close()
        }
    }

    private fun fixtureEvent(
        type: NormalizedEventType = NormalizedEventType.GRABBED,
        mediaTitle: String? = "Example movie",
    ) = NormalizedWebhookEvent(
        eventId = "b".repeat(64),
        correlationId = "private-correlation",
        source = WebhookSource.RADARR,
        instanceId = "main",
        type = type,
        sourceEventType = "Grab",
        sourceVersion = "7.0.0",
        occurredAt = "2026-12-24T11:00:00Z",
        mediaId = "123",
        fileId = "456",
        mediaTitle = mediaTitle,
        quality = "private-quality",
        downloadClient = "private-client",
    )

    private class RecordingTargetSource(
        val targets: List<FcmInstallationTarget>,
    ) : FcmInstallationTargetSource {
        val invalidatedInstallationIds = mutableListOf<String>()

        override fun activeTargets(): List<FcmInstallationTarget> = targets

        override fun invalidate(target: FcmInstallationTarget): Boolean {
            invalidatedInstallationIds += target.installationId
            return true
        }

        override fun toString(): String = "RecordingTargetSource(installations=${targets.size})"
    }
}
