package com.dnfapps.arrmatey.webhookrelay

import com.sun.net.httpserver.HttpServer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FcmHttpV1ClientTest {
    @Test
    fun `authorized request contains versioned data only with Android ttl and priority`() = withServer { server ->
        val authorization = AtomicReference<String?>()
        val requestBody = AtomicReference<String?>()
        server.server.createContext(SEND_PATH) { exchange ->
            authorization.set(exchange.requestHeaders.getFirst("Authorization"))
            requestBody.set(exchange.requestBody.bufferedReader(StandardCharsets.UTF_8).readText())
            respond(exchange, 200, """{"name":"projects/arrmatey-test-123/messages/message-id"}""")
        }

        client(server.baseUrl).send("registration-token-secret", fixtureEvent())

        assertEquals("Bearer test-access-token", authorization.get())
        val request = Json.parseToJsonElement(requireNotNull(requestBody.get())).jsonObject
        val message = request.getValue("message").jsonObject
        assertEquals("registration-token-secret", message.getValue("token").jsonPrimitive.content)
        assertFalse("notification" in message)
        assertEquals(FCM_EVENT_SCHEMA, message.getValue("data").jsonObject.getValue("schema").jsonPrimitive.content)
        assertEquals("radarr", message.getValue("data").jsonObject.getValue("source").jsonPrimitive.content)
        assertEquals("instance-a", message.getValue("data").jsonObject.getValue("instanceId").jsonPrimitive.content)
        assertEquals("c".repeat(64), message.getValue("data").jsonObject.getValue("eventId").jsonPrimitive.content)
        val android = message.getValue("android").jsonObject
        assertEquals(FCM_ANDROID_PRIORITY, android.getValue("priority").jsonPrimitive.content)
        assertEquals(FCM_ANDROID_TTL, android.getValue("ttl").jsonPrimitive.content)
    }

    @Test
    fun `FCM unregistered response is classified as invalid token without leaking it`() = withServer { server ->
        server.server.createContext(SEND_PATH) { exchange ->
            respond(
                exchange,
                404,
                """
                    {"error":{"code":404,"status":"NOT_FOUND","details":[{"@type":"type.googleapis.com/google.firebase.fcm.v1.FcmError","errorCode":"UNREGISTERED"}]}}
                """.trimIndent(),
            )
        }
        val token = "registration-token-secret"

        val failure = assertFailsWith<FcmApiException> { client(server.baseUrl).send(token, fixtureEvent()) }

        assertTrue(failure.isInvalidToken)
        assertFalse(failure.isRetryable)
        assertFalse(failure.message.orEmpty().contains(token))
    }

    @Test
    fun `generic invalid argument does not invalidate installation`() = withServer { server ->
        server.server.createContext(SEND_PATH) { exchange ->
            respond(
                exchange,
                400,
                """
                    {"error":{"code":400,"status":"INVALID_ARGUMENT","details":[{"@type":"type.googleapis.com/google.rpc.BadRequest","fieldViolations":[{"field":"message.data","description":"Invalid value"}]}]}}
                """.trimIndent(),
            )
        }

        val failure = assertFailsWith<FcmApiException> {
            client(server.baseUrl).send("registration-token-secret", fixtureEvent())
        }

        assertFalse(failure.isInvalidToken)
        assertFalse(failure.isRetryable)
    }

    @Test
    fun `quota failure honours Retry-After with at least one minute`() = withServer { server ->
        server.server.createContext(SEND_PATH) { exchange ->
            exchange.responseHeaders.add("Retry-After", "120")
            respond(
                exchange,
                429,
                """
                    {"error":{"code":429,"status":"QUOTA_EXCEEDED","details":[{"@type":"type.googleapis.com/google.firebase.fcm.v1.FcmError","errorCode":"QUOTA_EXCEEDED"}]}}
                """.trimIndent(),
            )
        }

        val failure = assertFailsWith<FcmApiException> {
            client(server.baseUrl, Instant.parse("2026-12-24T11:00:00Z"))
                .send("registration-token-secret", fixtureEvent())
        }

        assertTrue(failure.isRetryable)
        assertEquals(Duration.ofSeconds(120), failure.retryAfter)
    }

    @Test
    fun `quota failure enforces minimum retry delay when header is absent`() = withServer { server ->
        server.server.createContext(SEND_PATH) { exchange ->
            respond(exchange, 429, """{"error":{"status":"QUOTA_EXCEEDED"}}""")
        }

        val failure = assertFailsWith<FcmApiException> {
            client(server.baseUrl).send("registration-token-secret", fixtureEvent())
        }

        assertEquals(Duration.ofMinutes(1), failure.retryAfter)
    }

    @Test
    fun `service config requires server side project and credential path`() {
        val config = FcmServiceConfig.fromEnvironment(
            mapOf(
                "FCM_PROJECT_ID" to "arrmatey-test-123",
                "GOOGLE_APPLICATION_CREDENTIALS" to "/run/secrets/fcm-service-account.json",
            ),
        )

        assertEquals("arrmatey-test-123", config.projectId)
        assertEquals(Path.of("/run/secrets/fcm-service-account.json"), config.credentialsFile)
        assertFailsWith<IllegalStateException> { FcmServiceConfig.fromEnvironment(emptyMap()) }
    }

    private fun client(baseUrl: String, now: Instant = Instant.parse("2026-12-24T11:00:00Z")) = FcmHttpV1Client(
        projectId = "arrmatey-test-123",
        accessTokenProvider = FcmAccessTokenProvider { "test-access-token" },
        baseUrl = baseUrl,
        now = { now },
    )

    private fun withServer(block: (LocalServer) -> Unit) {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.start()
        try {
            block(LocalServer(server, "http://127.0.0.1:${server.address.port}"))
        } finally {
            server.stop(0)
        }
    }

    private fun respond(exchange: com.sun.net.httpserver.HttpExchange, status: Int, body: String) {
        val bytes = body.toByteArray(StandardCharsets.UTF_8)
        exchange.sendResponseHeaders(status, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    private fun fixtureEvent() = NormalizedWebhookEvent(
        eventId = "c".repeat(64),
        correlationId = "correlation-private",
        source = WebhookSource.RADARR,
        instanceId = "instance-a",
        type = NormalizedEventType.IMPORTED,
        sourceEventType = "Download",
        sourceVersion = "7.0.0",
        occurredAt = "2026-12-24T11:00:00Z",
        mediaId = "987",
        fileId = null,
        mediaTitle = "Example movie",
        quality = "private quality",
        downloadClient = "private downloader",
    )

    private data class LocalServer(val server: HttpServer, val baseUrl: String)

    private companion object {
        const val SEND_PATH = "/v1/arrmatey-test-123/messages:send"
    }
}
