package com.dnfapps.arrmatey.webhookrelay

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.Test
import kotlin.test.assertEquals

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
                    downloadClient = null,
                ),
            )

            assertEquals(
                "arrmatey://notification/$eventId?source=radarr&instanceId=main&type=GRABBED",
                receivedClick.get(),
            )
        } finally {
            server.stop(0)
        }
    }
}
