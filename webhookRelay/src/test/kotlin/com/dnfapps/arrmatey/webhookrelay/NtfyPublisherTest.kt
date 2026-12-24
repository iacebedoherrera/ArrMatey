package com.dnfapps.arrmatey.webhookrelay

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NtfyPublisherTest {
    @Test
    fun `publish exposes stable event identity in ntfy click metadata`() {
        val receivedClick = AtomicReference<String?>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/events") { exchange ->
            receivedClick.set(exchange.requestHeaders.getFirst("Click"))
            exchange.sendResponseHeaders(204, -1)
            exchange.close()
        }
        server.start()

        try {
            val eventId = "a".repeat(64)
            val publisher = NtfyPublisher(
                baseUrl = "http://127.0.0.1:${server.address.port}",
                topic = "events",
                token = "test-token",
            )

            publisher.publish(
                NormalizedWebhookEvent(
                    eventId = eventId,
                    correlationId = "correlation-id",
                    source = WebhookSource.RADARR,
                    instanceId = "main",
                    type = NormalizedEventType.GRABBED,
                    sourceEventType = "Grab",
                    sourceVersion = "7.0.0",
                    occurredAt = "2026-12-23T12:00:00Z",
                    mediaId = "123",
                    fileId = null,
                    mediaTitle = "Example movie",
                    quality = null,
                    downloadClient = "qBittorrent",
                    downloadId = "hash123",
                    mediaYear = 2024,
                ),
            )

            assertEquals(
                "arrmatey://notification/$eventId?source=radarr&instanceId=main&type=GRABBED" +
                    "&mediaId=123&year=2024&downloadId=hash123&downloadClient=qBittorrent",
                receivedClick.get(),
            )
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `publish keeps download client matching when the configured label has spaces`() {
        val receivedClick = AtomicReference<String?>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/events") { exchange ->
            receivedClick.set(exchange.requestHeaders.getFirst("Click"))
            exchange.sendResponseHeaders(204, -1)
            exchange.close()
        }
        server.start()

        try {
            NtfyPublisher(
                baseUrl = "http://127.0.0.1:${server.address.port}",
                topic = "events",
                token = "test-token",
            ).publish(
                NormalizedWebhookEvent(
                    eventId = "a".repeat(64),
                    correlationId = "correlation-id",
                    source = WebhookSource.RADARR,
                    instanceId = "main",
                    type = NormalizedEventType.DOWNLOAD_COMPLETED,
                    sourceEventType = "Download",
                    sourceVersion = "7.0.0",
                    occurredAt = "2026-12-23T12:00:00Z",
                    mediaId = "123",
                    fileId = null,
                    mediaTitle = "Example movie",
                    quality = null,
                    downloadClient = "Main qBittorrent",
                    downloadId = "hash123",
                ),
            )

            assertTrue(receivedClick.get().orEmpty().endsWith("downloadClient=MainqBittorrent"))
        } finally {
            server.stop(0)
        }
    }
}
