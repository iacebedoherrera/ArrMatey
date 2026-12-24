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
import java.time.Duration
import java.time.Instant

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
    val fcmInstallationStore = config.fcmInstallation?.let { fcmConfig ->
        SqliteFcmInstallationStore.open(config.databasePath, fcmConfig.encryptionKey)
    }
    val dispatcher = OutboxDispatcher(store, NtfyPublisher(ntfyBaseUrl, ntfyTopic, ntfyToken))
    val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    workerScope.launch {
        var nextRetentionCheck = Instant.MIN
        while (isActive) {
            val now = Instant.now()
            if (!now.isBefore(nextRetentionCheck)) {
                try {
                    store.deleteDeliveredBefore(now.minus(Duration.ofDays(config.eventRetentionDays.toLong())))
                } catch (_: Exception) {
                    System.err.println("Webhook event retention cleanup failed")
                }
                nextRetentionCheck = now.plus(Duration.ofHours(1))
            }
            dispatcher.dispatchDue()
            delay(1_000)
        }
    }

    try {
        embeddedServer(Netty, host = config.bindHost, port = config.port) {
            webhookRelayModule(config, store, fcmInstallationStore = fcmInstallationStore)
        }.start(wait = true)
    } finally {
        workerScope.cancel()
        fcmInstallationStore?.close()
        store.close()
    }
}
