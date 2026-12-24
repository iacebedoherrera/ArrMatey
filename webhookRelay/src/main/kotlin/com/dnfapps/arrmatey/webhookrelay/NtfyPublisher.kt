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
        val clickParameters = buildList {
            add("source=${event.source.pathSegment}")
            add("instanceId=${event.instanceId}")
            add("type=${event.type.name}")
            event.mediaId?.let { add("mediaId=$it") }
            event.fileId?.let { add("fileId=$it") }
            event.mediaYear?.let { add("year=$it") }
            event.downloadId?.let { add("downloadId=$it") }
            event.downloadClient
                ?.trim()
                ?.filter { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it in "._-" }
                ?.take(80)
                ?.takeIf(String::isNotEmpty)
                ?.let { add("downloadClient=$it") }
        }.joinToString("&")
        val click = "arrmatey://notification/${event.eventId}?$clickParameters"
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
