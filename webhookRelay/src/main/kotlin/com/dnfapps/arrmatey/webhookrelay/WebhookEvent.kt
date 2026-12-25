package com.dnfapps.arrmatey.webhookrelay

import java.util.Base64
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

enum class WebhookSource(val pathSegment: String, val supportedMajor: Int) {
    RADARR("radarr", 7),
    SONARR("sonarr", 4),
    ;

    companion object {
        fun fromPathSegment(value: String): WebhookSource? = entries.firstOrNull { it.pathSegment == value }
    }
}

enum class RelayNotificationTransport {
    NTFY,
    FCM,
}

enum class NormalizedEventType {
    GRABBED,
    DOWNLOAD_COMPLETED,
    IMPORTED,
    UPGRADED,
    PLEX_INDEXED,
    HEALTH_ISSUE,
    HEALTH_RECOVERED,
    FAILURE,
    MANUAL_INTERACTION_REQUIRED,
    APPLICATION_UPDATED,
}

data class WebhookInstance(
    val source: WebhookSource,
    val id: String,
    val username: String,
    val password: String,
)

data class RelayConfig(
    val instances: Map<Pair<WebhookSource, String>, WebhookInstance>,
    val databasePath: String,
    val bindHost: String,
    val port: Int,
    val eventRetentionDays: Int,
    val fcmInstallation: FcmInstallationConfig? = null,
    val fcmService: FcmServiceConfig? = null,
    val notificationTransport: RelayNotificationTransport = RelayNotificationTransport.NTFY,
) {
    companion object {
        fun fromEnvironment(environment: Map<String, String> = System.getenv()): RelayConfig {
            val instanceKeys = environment["WEBHOOK_INSTANCES"]
                ?.split(',')
                ?.map(String::trim)
                ?.filter(String::isNotEmpty)
                .orEmpty()
            require(instanceKeys.isNotEmpty()) { "WEBHOOK_INSTANCES must contain at least one source:instance pair" }

            val instances = instanceKeys.associate { configuredKey ->
                val parts = configuredKey.split(':', limit = 2)
                require(parts.size == 2) { "Each webhook instance must use source:instance format" }
                val source = WebhookSource.fromPathSegment(parts[0].lowercase())
                    ?: error("Webhook source must be radarr or sonarr")
                val instanceId = parts[1]
                require(instanceId.matches(Regex("[A-Za-z0-9._-]{1,64}"))) { "Webhook instance id is invalid" }
                val envPrefix = "WEBHOOK_${source.pathSegment}_$instanceId".uppercase().replace(Regex("[^A-Z0-9]"), "_")
                val username = environment["${envPrefix}_USERNAME"]
                    ?.takeIf(String::isNotBlank)
                    ?: error("Webhook username is missing for configured instance")
                val password = environment["${envPrefix}_PASSWORD"]
                    ?.takeIf(String::isNotBlank)
                    ?: error("Webhook password is missing for configured instance")

                (source to instanceId) to WebhookInstance(source, instanceId, username, password)
            }

            val portValue = environment["WEBHOOK_PORT"]?.takeIf(String::isNotBlank)
            val port = portValue?.toIntOrNull() ?: if (portValue == null) 8080 else error("WEBHOOK_PORT must be an integer")
            require(port in 1..65535) { "WEBHOOK_PORT must be between 1 and 65535" }

            val retentionValue = environment["WEBHOOK_EVENT_RETENTION_DAYS"]?.takeIf(String::isNotBlank)
            val eventRetentionDays = retentionValue?.toIntOrNull()
                ?: if (retentionValue == null) 30 else error("WEBHOOK_EVENT_RETENTION_DAYS must be an integer")
            require(eventRetentionDays in 1..3650) { "WEBHOOK_EVENT_RETENTION_DAYS must be between 1 and 3650" }

            val enrollmentKey = environment[FCM_ENROLLMENT_KEY_ENV]?.takeIf(String::isNotBlank)
            val encryptionKeyValue = environment[FCM_ENCRYPTION_KEY_ENV]?.takeIf(String::isNotBlank)
            require((enrollmentKey == null) == (encryptionKeyValue == null)) {
                "$FCM_ENROLLMENT_KEY_ENV and $FCM_ENCRYPTION_KEY_ENV must be configured together"
            }
            val fcmInstallation = if (enrollmentKey == null || encryptionKeyValue == null) {
                null
            } else {
                FcmInstallationConfig.fromEnvironmentValues(enrollmentKey, encryptionKeyValue)
            }

            val fcmProjectId = environment["FCM_PROJECT_ID"]?.takeIf(String::isNotBlank)
            val credentialsPath = environment["GOOGLE_APPLICATION_CREDENTIALS"]?.takeIf(String::isNotBlank)
            require((fcmProjectId == null) == (credentialsPath == null)) {
                "FCM_PROJECT_ID and GOOGLE_APPLICATION_CREDENTIALS must be configured together"
            }
            val fcmService = if (fcmProjectId == null || credentialsPath == null) {
                null
            } else {
                FcmServiceConfig(fcmProjectId, java.nio.file.Path.of(credentialsPath))
            }

            val notificationTransport = when (environment["NOTIFICATION_TRANSPORT"]?.trim()?.lowercase() ?: "ntfy") {
                "ntfy" -> RelayNotificationTransport.NTFY
                "fcm" -> RelayNotificationTransport.FCM
                else -> error("NOTIFICATION_TRANSPORT must be ntfy or fcm")
            }
            if (notificationTransport == RelayNotificationTransport.FCM) {
                require(fcmService != null) { "FCM_PROJECT_ID and GOOGLE_APPLICATION_CREDENTIALS are required for FCM delivery" }
                require(fcmInstallation != null) {
                    "$FCM_ENROLLMENT_KEY_ENV and $FCM_ENCRYPTION_KEY_ENV are required for FCM delivery"
                }
            }

            return RelayConfig(
                instances = instances,
                databasePath = environment["WEBHOOK_DATABASE_PATH"]?.takeIf(String::isNotBlank)
                    ?: "data/webhook-events.sqlite",
                bindHost = environment["WEBHOOK_BIND_HOST"]?.takeIf(String::isNotBlank) ?: "127.0.0.1",
                port = port,
                eventRetentionDays = eventRetentionDays,
                fcmInstallation = fcmInstallation,
                fcmService = fcmService,
                notificationTransport = notificationTransport,
            )
        }

        private const val FCM_ENROLLMENT_KEY_ENV = "FCM_INSTALLATION_ENROLLMENT_KEY"
        private const val FCM_ENCRYPTION_KEY_ENV = "FCM_TOKEN_ENCRYPTION_KEY"
    }
}

class FcmInstallationConfig private constructor(
    private val enrollmentKeyBytes: ByteArray,
    val encryptionKey: SecretKey,
) {
    fun authorizesEnrollment(value: String): Boolean {
        val supplied = decodeUrlKey(value) ?: return false
        return java.security.MessageDigest.isEqual(enrollmentKeyBytes, supplied)
    }

    override fun toString(): String = "FcmInstallationConfig(enrollmentKey=[redacted], encryptionKey=[redacted])"

    companion object {
        fun fromEnvironmentValues(
            enrollmentKeyValue: String,
            encryptionKeyValue: String,
        ): FcmInstallationConfig {
            val enrollmentKey = decodeUrlKey(enrollmentKeyValue)
                ?: error("FCM_INSTALLATION_ENROLLMENT_KEY must be a 32-byte base64url value")
            val encryptionKey = runCatching { Base64.getDecoder().decode(encryptionKeyValue) }.getOrNull()
                ?: error("FCM_TOKEN_ENCRYPTION_KEY must be a 32-byte base64 value")
            require(encryptionKey.size == 32) { "FCM_TOKEN_ENCRYPTION_KEY must be a 32-byte base64 value" }
            return FcmInstallationConfig(
                enrollmentKeyBytes = enrollmentKey,
                encryptionKey = SecretKeySpec(encryptionKey, "AES"),
            )
        }

        private fun decodeUrlKey(value: String): ByteArray? {
            if (!value.matches(Regex("[A-Za-z0-9_-]{43}"))) return null
            return runCatching { Base64.getUrlDecoder().decode(value) }
                .getOrNull()
                ?.takeIf { it.size == 32 }
        }
    }
}

data class NormalizedWebhookEvent(
    val eventId: String,
    val correlationId: String,
    val source: WebhookSource,
    val instanceId: String,
    val type: NormalizedEventType,
    val sourceEventType: String,
    val sourceVersion: String,
    val occurredAt: String,
    val mediaId: String?,
    val fileId: String?,
    val mediaTitle: String?,
    val quality: String?,
    val downloadClient: String?,
    val downloadId: String? = null,
    val mediaYear: Int? = null,
)

data class StoredWebhookEvent(
    val event: NormalizedWebhookEvent,
    val deliveryState: DeliveryState,
    val attemptCount: Int,
    val nextAttemptAt: String,
)

enum class DeliveryState {
    PENDING,
    ACCEPTED_BY_TRANSPORT,
    FAILED_FINAL,
}

sealed interface NormalizationResult {
    data class Event(val value: NormalizedWebhookEvent) : NormalizationResult

    data object Test : NormalizationResult

    data object Ignored : NormalizationResult
}

class InvalidWebhookPayload(message: String) : IllegalArgumentException(message)

class UnsupportedWebhookVersion(message: String) : IllegalArgumentException(message)
