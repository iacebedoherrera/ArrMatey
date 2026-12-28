package com.dnfapps.arrmatey.webhookrelay

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class RelayConfigTest {
    @Test
    fun `environment variables configure independent webhook instances`() {
        val config = RelayConfig.fromEnvironment(
            mapOf(
                "WEBHOOK_INSTANCES" to "radarr:main,sonarr:archive-1",
                "WEBHOOK_RADARR_MAIN_USERNAME" to "radarr-user",
                "WEBHOOK_RADARR_MAIN_PASSWORD" to "radarr-password",
                "WEBHOOK_SONARR_ARCHIVE_1_USERNAME" to "sonarr-user",
                "WEBHOOK_SONARR_ARCHIVE_1_PASSWORD" to "sonarr-password",
                "WEBHOOK_DATABASE_PATH" to "/var/lib/arrmatey/events.sqlite",
                "WEBHOOK_BIND_HOST" to "0.0.0.0",
                "WEBHOOK_PORT" to "9090",
                "WEBHOOK_EVENT_RETENTION_DAYS" to "45",
            ) + fcmEnvironment(),
        )

        assertEquals("/var/lib/arrmatey/events.sqlite", config.databasePath)
        assertEquals("0.0.0.0", config.bindHost)
        assertEquals(9090, config.port)
        assertEquals(45, config.eventRetentionDays)
        assertEquals("radarr-password", config.instances[WebhookSource.RADARR to "main"]?.password)
        assertEquals("sonarr-password", config.instances[WebhookSource.SONARR to "archive-1"]?.password)
    }

    @Test
    fun `invalid port configuration fails instead of silently using the default`() {
        val environment = mapOf(
            "WEBHOOK_INSTANCES" to "radarr:main",
            "WEBHOOK_RADARR_MAIN_USERNAME" to "radarr-user",
            "WEBHOOK_RADARR_MAIN_PASSWORD" to "radarr-password",
            "WEBHOOK_PORT" to "70000",
        ) + fcmEnvironment()

        assertFails { RelayConfig.fromEnvironment(environment) }
        assertFails { RelayConfig.fromEnvironment(environment + ("WEBHOOK_PORT" to "not-a-port")) }
    }

    @Test
    fun `event retention defaults to thirty days and rejects invalid values`() {
        val environment = mapOf(
            "WEBHOOK_INSTANCES" to "radarr:main",
            "WEBHOOK_RADARR_MAIN_USERNAME" to "radarr-user",
            "WEBHOOK_RADARR_MAIN_PASSWORD" to "radarr-password",
        ) + fcmEnvironment()

        assertEquals(30, RelayConfig.fromEnvironment(environment).eventRetentionDays)
        assertFails { RelayConfig.fromEnvironment(environment + ("WEBHOOK_EVENT_RETENTION_DAYS" to "0")) }
        assertFails { RelayConfig.fromEnvironment(environment + ("WEBHOOK_EVENT_RETENTION_DAYS" to "not-a-number")) }
    }

    @Test
    fun `FCM delivery configuration is required and validates installation keys`() {
        val webhook = webhookEnvironment()
        assertFails { RelayConfig.fromEnvironment(webhook) }

        val configured = RelayConfig.fromEnvironment(webhook + fcmEnvironment())
        assertEquals(true, configured.fcmInstallation?.authorizesEnrollment("A".repeat(43)))
        assertEquals(false, configured.fcmInstallation?.authorizesEnrollment("B".repeat(43)))
        assertEquals("FcmInstallationConfig(enrollmentKey=[redacted], encryptionKey=[redacted])", configured.fcmInstallation.toString())
        assertFails {
            RelayConfig.fromEnvironment(
                webhook + fcmEnvironment() + ("FCM_INSTALLATION_ENROLLMENT_KEY" to "invalid"),
            )
        }
        assertFails {
            RelayConfig.fromEnvironment(
                webhook + fcmEnvironment() + ("FCM_TOKEN_ENCRYPTION_KEY" to "invalid"),
            )
        }
    }

    @Test
    fun `FCM service credentials must be configured as a pair and path must be absolute`() {
        val environment = webhookEnvironment()
        assertFails {
            RelayConfig.fromEnvironment(environment + fcmEnvironment() - "GOOGLE_APPLICATION_CREDENTIALS")
        }
        assertFails {
            RelayConfig.fromEnvironment(
                environment + fcmEnvironment() + ("GOOGLE_APPLICATION_CREDENTIALS" to "firebase.json"),
            )
        }
        val configured = RelayConfig.fromEnvironment(environment + fcmEnvironment())
        assertEquals("arrmatey-test-12345", configured.fcmService?.projectId)
        assertEquals(java.nio.file.Path.of("/run/secrets/firebase.json"), configured.fcmService?.credentialsFile)
    }

    private fun webhookEnvironment(): Map<String, String> = mapOf(
        "WEBHOOK_INSTANCES" to "radarr:main",
        "WEBHOOK_RADARR_MAIN_USERNAME" to "radarr-user",
        "WEBHOOK_RADARR_MAIN_PASSWORD" to "radarr-password",
    )

    private fun fcmEnvironment(): Map<String, String> = mapOf(
        "FCM_PROJECT_ID" to "arrmatey-test-12345",
        "GOOGLE_APPLICATION_CREDENTIALS" to "/run/secrets/firebase.json",
        "FCM_INSTALLATION_ENROLLMENT_KEY" to "A".repeat(43),
        "FCM_TOKEN_ENCRYPTION_KEY" to java.util.Base64.getEncoder().encodeToString(ByteArray(32)),
    )
    }
}
