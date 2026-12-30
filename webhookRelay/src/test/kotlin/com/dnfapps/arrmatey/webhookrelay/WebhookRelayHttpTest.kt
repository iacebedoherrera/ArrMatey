package com.dnfapps.arrmatey.webhookrelay

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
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

class WebhookRelayHttpTest {
    private val testTime = Instant.parse("2026-12-21T13:00:00Z")

    @Test
    fun `valid request is persisted and duplicate retry is acknowledged`() = testApplication {
        val store = SqliteWebhookEventStore.inMemory()
        application { webhookRelayModule(config(), store, now = { testTime }) }
        try {
            val first = client.post("/webhooks/radarr/main") {
                authenticated()
                contentType(ContentType.Application.Json)
                header(HttpHeaders.UserAgent, "Radarr/7.0.3.10918")
                setBody(fixture("radarr-7.0.3.10918/grab.json"))
            }
            val duplicate = client.post("/webhooks/radarr/main") {
                authenticated()
                contentType(ContentType.Application.Json)
                header(HttpHeaders.UserAgent, "Radarr/7.0.3.10918")
                setBody(fixture("radarr-7.0.3.10918/grab.json"))
            }

            assertEquals(HttpStatusCode.Accepted, first.status)
            assertEquals(HttpStatusCode.OK, duplicate.status)
            assertEquals(1, store.pending(testTime, 10).size)
            assertTrue(duplicate.bodyAsText().contains("\"status\":\"duplicate\""))
            val eventId = Regex("\"eventId\":\"([0-9a-f]{64})\"")
                .find(first.bodyAsText())
                ?.groupValues
                ?.get(1)
                ?: error("Accepted response did not contain an event id")
            val status = client.get("/webhooks/radarr/main/events/$eventId") { authenticated() }
            assertEquals(HttpStatusCode.OK, status.status)
            assertTrue(status.bodyAsText().contains("\"status\":\"pending\""))
            assertEquals(HttpStatusCode.Unauthorized, client.get("/webhooks/radarr/main/events/$eventId").status)
        } finally {
            store.close()
        }
    }

    @Test
    fun `missing and incorrect authentication do not persist or reveal values`() = testApplication {
        val store = SqliteWebhookEventStore.inMemory()
        application { webhookRelayModule(config(), store, now = { testTime }) }
        try {
            val missing = client.post("/webhooks/radarr/main") {
                contentType(ContentType.Application.Json)
                setBody(fixture("radarr-7.0.3.10918/grab.json"))
            }
            val incorrect = client.post("/webhooks/radarr/main") {
                header(HttpHeaders.Authorization, basic("wrong", "sensitive-password-sentinel"))
                contentType(ContentType.Application.Json)
                setBody(fixture("radarr-7.0.3.10918/grab.json"))
            }

            assertEquals(HttpStatusCode.Unauthorized, missing.status)
            assertEquals(HttpStatusCode.Unauthorized, incorrect.status)
            assertEquals("unauthorized", incorrect.bodyAsText())
            assertFalse(incorrect.bodyAsText().contains("sensitive-password-sentinel"))
            assertTrue(store.pending(testTime, 10).isEmpty())
        } finally {
            store.close()
        }
    }

    @Test
    fun `invalid json missing version and unsupported version are rejected`() = testApplication {
        val store = SqliteWebhookEventStore.inMemory()
        application { webhookRelayModule(config(), store, now = { testTime }) }
        try {
            val invalidJson = client.postPayload("not-json")
            val missingVersion = client.postPayload("""{"eventType":"Grab"}""")
            val unsupportedVersion = client.postPayload("""{"eventType":"Grab","applicationVersion":"8.0.0.1"}""")

            assertEquals(HttpStatusCode.BadRequest, invalidJson.status)
            assertEquals(HttpStatusCode.BadRequest, missingVersion.status)
            assertEquals(HttpStatusCode.UnprocessableEntity, unsupportedVersion.status)
            assertTrue(store.pending(testTime, 10).isEmpty())
        } finally {
            store.close()
        }
    }

    @Test
    fun `non json and oversized request are rejected`() = testApplication {
        val store = SqliteWebhookEventStore.inMemory()
        application { webhookRelayModule(config(), store, now = { testTime }) }
        try {
            val wrongMethod = client.get("/webhooks/radarr/main") { authenticated() }
            val wrongContentType = client.post("/webhooks/radarr/main") {
                authenticated()
                contentType(ContentType.Text.Plain)
                setBody("not json")
            }
            val oversized = client.post("/webhooks/radarr/main") {
                authenticated()
                contentType(ContentType.Application.Json)
                setBody(" ".repeat(MAX_WEBHOOK_BODY_BYTES + 1))
            }

            assertTrue(wrongMethod.status == HttpStatusCode.MethodNotAllowed || wrongMethod.status == HttpStatusCode.NotFound)
            assertEquals(HttpStatusCode.UnsupportedMediaType, wrongContentType.status)
            assertEquals(HttpStatusCode.PayloadTooLarge, oversized.status)
            assertTrue(store.pending(testTime, 10).isEmpty())
        } finally {
            store.close()
        }
    }

    @Test
    fun `same payload at different configured instances has isolated correlation`() = testApplication {
        val store = SqliteWebhookEventStore.inMemory()
        application { webhookRelayModule(config(), store, now = { testTime }) }
        try {
            listOf("main", "archive").forEach { instance ->
                client.post("/webhooks/radarr/$instance") {
                    if (instance == "main") {
                        authenticated()
                    } else {
                        authenticated("radarr-archive", "archive-password")
                    }
                    contentType(ContentType.Application.Json)
                    header(HttpHeaders.UserAgent, "Radarr/7.0.3.10918")
                    setBody(fixture("radarr-7.0.3.10918/grab.json"))
                }
            }

            val events = store.pending(testTime, 10).map { it.event }
            assertEquals(2, events.size)
            assertFalse(events[0].eventId == events[1].eventId)
            assertFalse(events[0].correlationId == events[1].correlationId)
        } finally {
            store.close()
        }
    }

    @Test
    fun `sensitive fields and local paths are absent from stored event and response`() = testApplication {
        val store = SqliteWebhookEventStore.inMemory()
        application { webhookRelayModule(config(), store, now = { testTime }) }
        val body = """{"eventType":"Download","applicationVersion":"7.0.3.10918","date":"2026-12-21T13:00:00Z","apiKey":"private-api-key-sentinel","message":"failed at /private/path-sentinel","movie":{"id":42,"title":"Arrival"},"movieFile":{"id":7,"path":"/private/path-sentinel"}}"""
        try {
            val response = client.post("/webhooks/radarr/main") {
                authenticated()
                contentType(ContentType.Application.Json)
                setBody(body)
            }
            val record = store.pending(testTime, 10).single().event.toString()

            assertEquals(HttpStatusCode.Accepted, response.status)
            assertFalse(response.bodyAsText().contains("private-api-key-sentinel"))
            assertFalse(response.bodyAsText().contains("/private/path-sentinel"))
            assertFalse(record.contains("private-api-key-sentinel"))
            assertFalse(record.contains("/private/path-sentinel"))
        } finally {
            store.close()
        }
    }

    private suspend fun io.ktor.client.HttpClient.postPayload(payload: String) = post("/webhooks/radarr/main") {
        authenticated()
        contentType(ContentType.Application.Json)
        setBody(payload)
    }

    private fun io.ktor.client.request.HttpRequestBuilder.authenticated(
        username: String = "radarr-user",
        password: String = "radarr-password",
    ) {
        header(HttpHeaders.Authorization, basic(username, password))
    }

    private fun basic(username: String, password: String): String = "Basic " + Base64.getEncoder().encodeToString("$username:$password".toByteArray())

    private fun config(): RelayConfig = RelayConfig(
        instances = listOf(
            WebhookInstance(WebhookSource.RADARR, "main", "radarr-user", "radarr-password"),
            WebhookInstance(WebhookSource.RADARR, "archive", "radarr-archive", "archive-password"),
            WebhookInstance(WebhookSource.SONARR, "main", "sonarr-user", "sonarr-password"),
        ).associateBy { it.source to it.id },
        databasePath = ":memory:",
        bindHost = "127.0.0.1",
        port = 0,
        eventRetentionDays = 30,
    )

    private fun fixture(path: String): String = javaClass.classLoader.getResourceAsStream("fixtures/$path")?.bufferedReader()?.use { it.readText() }
        ?: error("Fixture not found: $path")
}
