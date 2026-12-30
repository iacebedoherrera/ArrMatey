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
    val installationConfig = checkNotNull(config.fcmInstallation)
    val fcmConfig = checkNotNull(config.fcmService)
    val fcmInstallationStore = SqliteFcmInstallationStore.open(config.databasePath, installationConfig.encryptionKey)
    val accessTokenProvider = GoogleServiceAccountAccessTokenProvider.fromServiceAccountFile(fcmConfig.credentialsFile)
    val publisher = FcmEventPublisher(
        targetSource = FcmInstallationStoreTargetSource(fcmInstallationStore),
        sender = FcmHttpV1Client(fcmConfig.projectId, accessTokenProvider),
    )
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
