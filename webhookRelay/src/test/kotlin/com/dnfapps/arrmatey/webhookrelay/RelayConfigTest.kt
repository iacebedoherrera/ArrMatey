package com.dnfapps.arrmatey.webhookrelay

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull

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
            ),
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
        )

        assertFails { RelayConfig.fromEnvironment(environment) }
        assertFails { RelayConfig.fromEnvironment(environment + ("WEBHOOK_PORT" to "not-a-port")) }
    }

    @Test
    fun `event retention defaults to thirty days and rejects invalid values`() {
        val environment = mapOf(
            "WEBHOOK_INSTANCES" to "radarr:main",
            "WEBHOOK_RADARR_MAIN_USERNAME" to "radarr-user",
            "WEBHOOK_RADARR_MAIN_PASSWORD" to "radarr-password",
        )

        assertEquals(30, RelayConfig.fromEnvironment(environment).eventRetentionDays)
        assertEquals(RelayNotificationTransport.NTFY, RelayConfig.fromEnvironment(environment).notificationTransport)
        assertFails { RelayConfig.fromEnvironment(environment + ("WEBHOOK_EVENT_RETENTION_DAYS" to "0")) }
        assertFails { RelayConfig.fromEnvironment(environment + ("WEBHOOK_EVENT_RETENTION_DAYS" to "not-a-number")) }
    }

    @Test
    fun `FCM installation security is optional and requires both valid keys`() {
        val environment = mapOf(
            "WEBHOOK_INSTANCES" to "radarr:main",
            "WEBHOOK_RADARR_MAIN_USERNAME" to "radarr-user",
            "WEBHOOK_RADARR_MAIN_PASSWORD" to "radarr-password",
        )

        assertNull(RelayConfig.fromEnvironment(environment).fcmInstallation)
        assertFails {
            RelayConfig.fromEnvironment(environment + ("FCM_INSTALLATION_ENROLLMENT_KEY" to "A".repeat(43)))
        }
        assertFails {
            RelayConfig.fromEnvironment(
                environment + mapOf(
                    "FCM_INSTALLATION_ENROLLMENT_KEY" to "A".repeat(43),
                    "FCM_TOKEN_ENCRYPTION_KEY" to "invalid",
                ),
            )
        }

        val configured = RelayConfig.fromEnvironment(
            environment + mapOf(
                "FCM_INSTALLATION_ENROLLMENT_KEY" to "A".repeat(43),
                "FCM_TOKEN_ENCRYPTION_KEY" to java.util.Base64.getEncoder().encodeToString(ByteArray(32)),
            ),
        )
        assertEquals(true, configured.fcmInstallation?.authorizesEnrollment("A".repeat(43)))
        assertEquals(false, configured.fcmInstallation?.authorizesEnrollment("B".repeat(43)))
        assertEquals("FcmInstallationConfig(enrollmentKey=[redacted], encryptionKey=[redacted])", configured.fcmInstallation.toString())
    }

    @Test
    fun `FCM transport requires installation keys and service account configuration`() {
        val environment = mapOf(
            "WEBHOOK_INSTANCES" to "radarr:main",
            "WEBHOOK_RADARR_MAIN_USERNAME" to "radarr-user",
            "WEBHOOK_RADARR_MAIN_PASSWORD" to "radarr-password",
            "NOTIFICATION_TRANSPORT" to "fcm",
        )
        assertFails { RelayConfig.fromEnvironment(environment) }
        assertFails {
            RelayConfig.fromEnvironment(
                environment + mapOf(
                    "FCM_PROJECT_ID" to "arrmatey-test-12345",
                    "GOOGLE_APPLICATION_CREDENTIALS" to "/run/secrets/firebase.json",
                ),
            )
        }

        val configured = RelayConfig.fromEnvironment(
            environment + mapOf(
                "FCM_PROJECT_ID" to "arrmatey-test-12345",
                "GOOGLE_APPLICATION_CREDENTIALS" to "/run/secrets/firebase.json",
                "FCM_INSTALLATION_ENROLLMENT_KEY" to "A".repeat(43),
                "FCM_TOKEN_ENCRYPTION_KEY" to java.util.Base64.getEncoder().encodeToString(ByteArray(32)),
            ),
        )
        assertEquals(RelayNotificationTransport.FCM, configured.notificationTransport)
        assertEquals("arrmatey-test-12345", configured.fcmService?.projectId)
        assertEquals(java.nio.file.Path.of("/run/secrets/firebase.json"), configured.fcmService?.credentialsFile)
    }

    @Test
    fun `FCM service credentials must be configured as a pair and path must be absolute`() {
        val environment = mapOf(
            "WEBHOOK_INSTANCES" to "radarr:main",
            "WEBHOOK_RADARR_MAIN_USERNAME" to "radarr-user",
            "WEBHOOK_RADARR_MAIN_PASSWORD" to "radarr-password",
        )
        assertFails {
            RelayConfig.fromEnvironment(environment + ("FCM_PROJECT_ID" to "arrmatey-test-12345"))
        }
        assertFails {
            RelayConfig.fromEnvironment(
                environment + mapOf(
                    "FCM_PROJECT_ID" to "arrmatey-test-12345",
                    "GOOGLE_APPLICATION_CREDENTIALS" to "firebase.json",
                ),
            )
        }
        assertFails { RelayConfig.fromEnvironment(environment + ("NOTIFICATION_TRANSPORT" to "unknown")) }
    }
}
