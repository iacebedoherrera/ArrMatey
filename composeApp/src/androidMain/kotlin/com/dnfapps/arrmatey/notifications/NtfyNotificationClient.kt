package com.dnfapps.arrmatey.notifications

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

internal class NtfyNotificationClient {
    fun poll(
        config: NtfyNotificationConfig,
        since: String,
    ): List<String> {
        val encodedSince = URLEncoder.encode(since, Charsets.UTF_8.name())
        val endpoint = "${config.baseUrl}/${config.topic}/json?poll=1&since=$encodedSince"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MILLIS
            readTimeout = READ_TIMEOUT_MILLIS
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/x-ndjson")
            setRequestProperty("Authorization", "Bearer ${config.accessToken}")
        }

        try {
            val statusCode = connection.responseCode
            if (statusCode !in 200..299) throw IOException("ntfy polling failed with HTTP $statusCode")
            if (connection.getHeaderField("X-Messages-Truncated") == "1") {
                throw IOException("ntfy replay exceeded the server cache response limit")
            }

            val body = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(BUFFER_SIZE)
                var totalBytes = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    totalBytes += count
                    if (totalBytes > MAX_RESPONSE_BYTES) throw IOException("ntfy response is too large")
                    body.write(buffer, 0, count)
                }
            }
            return body.toString(Charsets.UTF_8.name()).lineSequence().filter(String::isNotBlank).toList()
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val CONNECT_TIMEOUT_MILLIS = 10_000
        const val READ_TIMEOUT_MILLIS = 20_000
        const val BUFFER_SIZE = 8 * 1024
        const val MAX_RESPONSE_BYTES = 10 * 1024 * 1024
    }
}
