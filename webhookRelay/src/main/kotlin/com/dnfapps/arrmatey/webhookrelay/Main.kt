package com.dnfapps.arrmatey.webhookrelay

import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.nio.file.Files
import java.nio.file.Path

fun main() {
    val environment = System.getenv()
    val config = RelayConfig.fromEnvironment(environment)
    val ntfyBaseUrl = environment["NTFY_BASE_URL"]?.takeIf(String::isNotBlank)
        ?: error("NTFY_BASE_URL is required")
    val ntfyTopic = environment["NTFY_TOPIC"]?.takeIf(String::isNotBlank)
        ?: error("NTFY_TOPIC is required")
    val ntfyToken = environment["NTFY_TOKEN"]?.takeIf(String::isNotBlank)
        ?: error("NTFY_TOKEN is required")
    val databasePath = Path.of(config.databasePath)
    databasePath.parent?.let(Files::createDirectories)
    val store = SqliteWebhookEventStore.open(config.databasePath)
    val dispatcher = OutboxDispatcher(store, NtfyPublisher(ntfyBaseUrl, ntfyTopic, ntfyToken))
    val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    workerScope.launch {
        while (isActive) {
            dispatcher.dispatchDue()
            delay(1_000)
        }
    }

    try {
        embeddedServer(Netty, host = config.bindHost, port = config.port) {
            webhookRelayModule(config, store)
        }.start(wait = true)
    } finally {
        workerScope.cancel()
        store.close()
    }
}
