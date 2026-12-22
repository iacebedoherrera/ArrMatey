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
            ),
        )

        assertEquals("/var/lib/arrmatey/events.sqlite", config.databasePath)
        assertEquals("0.0.0.0", config.bindHost)
        assertEquals(9090, config.port)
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
}
