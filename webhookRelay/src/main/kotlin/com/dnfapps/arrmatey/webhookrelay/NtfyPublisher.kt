package com.dnfapps.arrmatey.webhookrelay

import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration

class NtfyPublisher(
    baseUrl: String,
    topic: String,
    token: String,
    private val client: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build(),
) : EventPublisher {
    private val endpoint: URI
    private val token = token.also { require(it.isNotBlank()) { "ntfy token is required" } }

    init {
        require(topic.matches(Regex("[A-Za-z0-9_-]{1,128}"))) { "ntfy topic is invalid" }
        val base = baseUrl.trimEnd('/')
        val uri = URI.create(base)
        val isLoopback = uri.host in setOf("localhost", "127.0.0.1", "::1")
        require(uri.scheme == "https" || (uri.scheme == "http" && isLoopback)) {
            "ntfy must use HTTPS except on loopback"
        }
        endpoint = URI.create("$base/${URLEncoder.encode(topic, StandardCharsets.UTF_8)}")
    }

    override fun publish(event: NormalizedWebhookEvent) {
        val label = event.type.name.replace('_', ' ').lowercase()
        val title = "${event.source.pathSegment.replaceFirstChar(Char::uppercase)} · $label"
        val message = event.mediaTitle ?: "Evento multimedia recibido"
        val click =
            "arrmatey://notification/${event.eventId}" +
                "?source=${event.source.pathSegment}&instanceId=${event.instanceId}&type=${event.type.name}"
        val request = HttpRequest.newBuilder(endpoint)
            .timeout(Duration.ofSeconds(20))
            .header("Authorization", "Bearer $token")
            .header("Content-Type", "text/plain; charset=utf-8")
            .header("Title", title.take(120))
            .header("Click", click)
            .header("X-Event-ID", event.eventId)
            .POST(HttpRequest.BodyPublishers.ofString(message.take(200), StandardCharsets.UTF_8))
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.discarding())
        if (response.statusCode() !in 200..299) throw IllegalStateException("ntfy delivery failed")
    }
}
