package com.dnfapps.arrmatey.webhookrelay

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import java.time.Instant
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FcmInstallationHttpTest {
    private val now = Instant.parse("2026-12-24T08:00:00Z")
    private val enrollmentKey = "A".repeat(43)
    private val fcmConfig = FcmInstallationConfig.fromEnvironmentValues(
        enrollmentKey,
        Base64.getEncoder().encodeToString(ByteArray(32) { it.toByte() }),
    )
    private val firstId = "12345678-1234-1234-1234-123456789abc"
    private val secondId = "22345678-1234-1234-1234-123456789abc"
    private val firstCredential = credential(1)
    private val secondCredential = credential(2)

    @Test
    fun `only an authorized owner can create an installation`() = testApplication {
        val eventStore = SqliteWebhookEventStore.inMemory()
        val installationStore = SqliteFcmInstallationStore.inMemory(fcmConfig.encryptionKey)
        application {
            webhookRelayModule(
                config().copy(fcmInstallation = fcmConfig),
                eventStore,
                now = { now },
                fcmInstallationStore = installationStore,
            )
        }
        try {
            val missing = client.postEnrollment("initial-fcm-token-sentinel", firstId, firstCredential, null)
            val wrong = client.postEnrollment("initial-fcm-token-sentinel", firstId, firstCredential, "Bearer ${"B".repeat(43)}")
            val invalidId = client.postEnrollment(
                "initial-fcm-token-sentinel",
                "not-an-installation-id",
                firstCredential,
                "Bearer $enrollmentKey",
            )

            assertEquals(HttpStatusCode.Unauthorized, missing.status)
            assertEquals(HttpStatusCode.Unauthorized, wrong.status)
            assertFalse(wrong.bodyAsText().contains("initial-fcm-token-sentinel"))
            assertEquals(HttpStatusCode.BadRequest, invalidId.status)
            assertTrue(installationStore.activeTokens().isEmpty())
        } finally {
            installationStore.close()
            eventStore.close()
        }
    }

    @Test
    fun `enrollment retries are idempotent and device credentials stay isolated`() = testApplication {
        val eventStore = SqliteWebhookEventStore.inMemory()
        val installationStore = SqliteFcmInstallationStore.inMemory(fcmConfig.encryptionKey)
        application {
            webhookRelayModule(
                config().copy(fcmInstallation = fcmConfig),
                eventStore,
                now = { now },
                fcmInstallationStore = installationStore,
            )
        }
        try {
            val first = client.postEnrollment("first-installation-token", firstId, firstCredential, "Bearer $enrollmentKey")
            val firstRetry = client.postEnrollment("first-installation-token-retry", firstId, firstCredential, "Bearer $enrollmentKey")
            val takeover = client.postEnrollment("unauthorized-enrollment-token", firstId, secondCredential, "Bearer $enrollmentKey")
            val second = client.postEnrollment("second-installation-token", secondId, secondCredential, "Bearer $enrollmentKey")
            assertEquals(HttpStatusCode.Created, first.status)
            assertEquals(HttpStatusCode.NoContent, firstRetry.status)
            assertEquals(HttpStatusCode.Unauthorized, takeover.status)
            assertEquals(HttpStatusCode.Created, second.status)
            assertFalse(first.bodyAsText().contains(firstCredential))
            assertFalse(first.bodyAsText().contains("first-installation-token"))
            assertEquals(listOf("first-installation-token-retry", "second-installation-token"), installationStore.activeTokens().sorted())

            val otherDevice = client.put("/fcm/installations/$firstId") {
                header(HttpHeaders.Authorization, "Bearer $secondCredential")
                contentType(ContentType.Application.Json)
                setBody("""{"token":"unauthorized-rotation-token"}""")
            }
            assertEquals(HttpStatusCode.Unauthorized, otherDevice.status)
            assertFalse(installationStore.activeTokens().contains("unauthorized-rotation-token"))

            val rotated = client.put("/fcm/installations/$firstId") {
                header(HttpHeaders.Authorization, "Bearer $firstCredential")
                contentType(ContentType.Application.Json)
                setBody("""{"token":"rotated-installation-token"}""")
            }
            assertEquals(HttpStatusCode.NoContent, rotated.status)
            assertFalse(installationStore.activeTokens().contains("first-installation-token-retry"))
            assertTrue(installationStore.activeTokens().containsAll(listOf("rotated-installation-token", "second-installation-token")))

            val unauthorizedRevoke = client.delete("/fcm/installations/$firstId") {
                header(HttpHeaders.Authorization, "Bearer $secondCredential")
            }
            assertEquals(HttpStatusCode.Unauthorized, unauthorizedRevoke.status)
            assertTrue(installationStore.activeTokens().contains("rotated-installation-token"))

            val revoked = client.delete("/fcm/installations/$firstId") {
                header(HttpHeaders.Authorization, "Bearer $firstCredential")
            }
            assertEquals(HttpStatusCode.NoContent, revoked.status)
            assertEquals(listOf("second-installation-token"), installationStore.activeTokens())
        } finally {
            installationStore.close()
            eventStore.close()
        }
    }

    @Test
    fun `invalid body oversized body and disabled FCM configuration are rejected`() = testApplication {
        val eventStore = SqliteWebhookEventStore.inMemory()
        val installationStore = SqliteFcmInstallationStore.inMemory(fcmConfig.encryptionKey)
        application {
            webhookRelayModule(
                config().copy(fcmInstallation = fcmConfig),
                eventStore,
                fcmInstallationStore = installationStore,
            )
        }
        try {
            val invalidBody = client.post("/fcm/installations") {
                header(HttpHeaders.Authorization, "Bearer $enrollmentKey")
                contentType(ContentType.Application.Json)
                setBody("not-json")
            }
            val wrongContentType = client.post("/fcm/installations") {
                header(HttpHeaders.Authorization, "Bearer $enrollmentKey")
                contentType(ContentType.Text.Plain)
                setBody("initial-fcm-token-sentinel")
            }
            val oversized = client.post("/fcm/installations") {
                header(HttpHeaders.Authorization, "Bearer $enrollmentKey")
                contentType(ContentType.Application.Json)
                setBody(" ".repeat(MAX_FCM_REGISTRATION_BODY_BYTES + 1))
            }
            assertEquals(HttpStatusCode.BadRequest, invalidBody.status)
            assertEquals(HttpStatusCode.UnsupportedMediaType, wrongContentType.status)
            assertEquals(HttpStatusCode.PayloadTooLarge, oversized.status)
        } finally {
            installationStore.close()
            eventStore.close()
        }
    }

    @Test
    fun `FCM endpoints are disabled when security configuration is absent`() = testApplication {
        val eventStore = SqliteWebhookEventStore.inMemory()
        application { webhookRelayModule(config(), eventStore) }
        try {
            val disabled = client.post("/fcm/installations") {
                header(HttpHeaders.Authorization, "Bearer $enrollmentKey")
                contentType(ContentType.Application.Json)
                setBody(enrollmentBody(firstId, firstCredential, "initial-fcm-token-sentinel"))
            }
            assertEquals(HttpStatusCode.ServiceUnavailable, disabled.status)
        } finally {
            eventStore.close()
        }
    }

    @Test
    fun `there is no public token lookup route`() = testApplication {
        val eventStore = SqliteWebhookEventStore.inMemory()
        val installationStore = SqliteFcmInstallationStore.inMemory(fcmConfig.encryptionKey)
        application {
            webhookRelayModule(
                config().copy(fcmInstallation = fcmConfig),
                eventStore,
                fcmInstallationStore = installationStore,
            )
        }
        try {
            client.postEnrollment("private-installation-token", firstId, firstCredential, "Bearer $enrollmentKey")
            val lookup = client.get("/fcm/installations/$firstId")
            assertTrue(lookup.status == HttpStatusCode.MethodNotAllowed || lookup.status == HttpStatusCode.NotFound)
            assertFalse(lookup.bodyAsText().contains("private-installation-token"))
        } finally {
            installationStore.close()
            eventStore.close()
        }
    }

    private suspend fun HttpClient.postEnrollment(
        token: String,
        installationId: String,
        managementCredential: String,
        authorization: String?,
    ) = post("/fcm/installations") {
        authorization?.let { header(HttpHeaders.Authorization, it) }
        contentType(ContentType.Application.Json)
        setBody(enrollmentBody(installationId, managementCredential, token))
    }

    private fun enrollmentBody(installationId: String, managementCredential: String, token: String): String = """{"installationId":"$installationId","managementCredential":"$managementCredential","token":"$token"}"""

    private fun credential(value: Int): String = Base64.getUrlEncoder().withoutPadding()
        .encodeToString(ByteArray(32) { (it + value).toByte() })

    private fun config(): RelayConfig = RelayConfig(
        instances = emptyMap(),
        databasePath = ":memory:",
        bindHost = "127.0.0.1",
        port = 0,
        eventRetentionDays = 30,
    )
}
