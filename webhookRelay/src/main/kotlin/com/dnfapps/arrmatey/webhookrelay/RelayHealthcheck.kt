package com.dnfapps.arrmatey.webhookrelay

import java.io.IOException
import java.net.Proxy
import java.net.ProxySelector
import java.net.SocketAddress
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import kotlin.system.exitProcess

object RelayHealthcheck {
    @JvmStatic
    fun main(args: Array<String>) {
        val port = System.getenv("WEBHOOK_PORT")?.toIntOrNull() ?: 8080
        val request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:$port/health/live"))
            .timeout(Duration.ofSeconds(2))
            .GET()
            .build()
        val healthy = try {
            HttpClient.newBuilder()
                .proxy(DirectProxySelector)
                .build()
                .send(request, HttpResponse.BodyHandlers.discarding())
                .statusCode() == 200
        } catch (_: Exception) {
            false
        }
        if (!healthy) exitProcess(1)
    }
}

private object DirectProxySelector : ProxySelector() {
    override fun select(uri: URI): List<Proxy> = listOf(Proxy.NO_PROXY)

    override fun connectFailed(uri: URI, socketAddress: SocketAddress, exception: IOException) = Unit
}
