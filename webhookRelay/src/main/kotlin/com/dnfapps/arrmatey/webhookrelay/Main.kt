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
    val databasePath = Path.of(config.databasePath)
    databasePath.parent?.let(Files::createDirectories)
    val store = SqliteWebhookEventStore.open(config.databasePath)
    val fcmInstallationStore = config.fcmInstallation?.let { fcmConfig ->
        SqliteFcmInstallationStore.open(config.databasePath, fcmConfig.encryptionKey)
    }
    val publisher = when (config.notificationTransport) {
        RelayNotificationTransport.NTFY -> {
            val ntfyBaseUrl = environment["NTFY_BASE_URL"]?.takeIf(String::isNotBlank)
                ?: error("NTFY_BASE_URL is required when NOTIFICATION_TRANSPORT=ntfy")
            val ntfyTopic = environment["NTFY_TOPIC"]?.takeIf(String::isNotBlank)
                ?: error("NTFY_TOPIC is required when NOTIFICATION_TRANSPORT=ntfy")
            val ntfyToken = environment["NTFY_TOKEN"]?.takeIf(String::isNotBlank)
                ?: error("NTFY_TOKEN is required when NOTIFICATION_TRANSPORT=ntfy")
            NtfyPublisher(ntfyBaseUrl, ntfyTopic, ntfyToken)
        }

        RelayNotificationTransport.FCM -> {
            val fcmConfig = checkNotNull(config.fcmService)
            val installationStore = checkNotNull(fcmInstallationStore)
            val accessTokenProvider = GoogleServiceAccountAccessTokenProvider.fromServiceAccountFile(fcmConfig.credentialsFile)
            FcmEventPublisher(
                targetSource = FcmInstallationStoreTargetSource(installationStore),
                sender = FcmHttpV1Client(fcmConfig.projectId, accessTokenProvider),
            )
        }
    }
    val dispatcher = OutboxDispatcher(store, publisher)
    val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    workerScope.launch {
        var nextRetentionCheck = Instant.MIN
        while (isActive) {
            val now = Instant.now()
            if (!now.isBefore(nextRetentionCheck)) {
                try {
                    store.deleteAcceptedBefore(now.minus(Duration.ofDays(config.eventRetentionDays.toLong())))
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
