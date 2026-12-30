package com.dnfapps.arrmatey.webhookrelay

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class WebhookPayloadNormalizerTest {
    private val normalizer = WebhookPayloadNormalizer { Instant.parse("2026-12-21T13:00:00Z") }

    @Test
    fun `versioned fixtures normalize for both services`() {
        val fixtures = listOf(
            Fixture("radarr", "radarr-7.0.3.10918/grab.json", NormalizedEventType.GRABBED),
            Fixture("radarr", "radarr-7.0.3.10918/import.json", NormalizedEventType.IMPORTED),
            Fixture("radarr", "radarr-7.0.3.10918/upgrade.json", NormalizedEventType.UPGRADED),
            Fixture("radarr", "radarr-7.0.3.10918/health-issue.json", NormalizedEventType.HEALTH_ISSUE),
            Fixture("radarr", "radarr-7.0.3.10918/health-restored.json", NormalizedEventType.HEALTH_RECOVERED),
            Fixture("radarr", "radarr-7.0.3.10918/manual-interaction-required.json", NormalizedEventType.MANUAL_INTERACTION_REQUIRED),
            Fixture("radarr", "radarr-7.0.3.10918/download-failed.json", NormalizedEventType.FAILURE),
            Fixture("radarr", "radarr-7.0.3.10918/import-failed.json", NormalizedEventType.FAILURE),
            Fixture("radarr", "radarr-7.0.3.10918/application-update.json", NormalizedEventType.APPLICATION_UPDATED),
            Fixture("sonarr", "sonarr-4.0.20.3014/grab.json", NormalizedEventType.GRABBED),
            Fixture("sonarr", "sonarr-4.0.20.3014/import.json", NormalizedEventType.IMPORTED),
            Fixture("sonarr", "sonarr-4.0.20.3014/upgrade.json", NormalizedEventType.UPGRADED),
            Fixture("sonarr", "sonarr-4.0.20.3014/health-issue.json", NormalizedEventType.HEALTH_ISSUE),
            Fixture("sonarr", "sonarr-4.0.20.3014/health-restored.json", NormalizedEventType.HEALTH_RECOVERED),
            Fixture("sonarr", "sonarr-4.0.20.3014/manual-interaction-required.json", NormalizedEventType.MANUAL_INTERACTION_REQUIRED),
            Fixture("sonarr", "sonarr-4.0.20.3014/download-failed.json", NormalizedEventType.FAILURE),
            Fixture("sonarr", "sonarr-4.0.20.3014/import-failed.json", NormalizedEventType.FAILURE),
            Fixture("sonarr", "sonarr-4.0.20.3014/application-update.json", NormalizedEventType.APPLICATION_UPDATED),
        )

        fixtures.forEach { fixture ->
            val source = WebhookSource.fromPathSegment(fixture.source)!!
            val result = normalize(source, fixture.path)
            val event = assertIs<NormalizationResult.Event>(result).value
            assertEquals(fixture.expectedType, event.type, fixture.path)
            assertEquals(source, event.source, fixture.path)
            assertEquals("main", event.instanceId, fixture.path)
            assertTrue(event.eventId.matches(Regex("[0-9a-f]{64}")))
        }
    }

    @Test
    fun `test fixtures are acknowledged without creating multimedia events`() {
        assertEquals(NormalizationResult.Test, normalize(WebhookSource.RADARR, "radarr-7.0.3.10918/test.json"))
        assertEquals(NormalizationResult.Test, normalize(WebhookSource.SONARR, "sonarr-4.0.20.3014/test.json"))
    }

    @Test
    fun `download import upgrade completion and plex indexing stay separate`() {
        val imported = assertIs<NormalizationResult.Event>(normalize(WebhookSource.RADARR, "radarr-7.0.3.10918/import.json")).value
        val upgraded = assertIs<NormalizationResult.Event>(normalize(WebhookSource.RADARR, "radarr-7.0.3.10918/upgrade.json")).value

        assertEquals(NormalizedEventType.IMPORTED, imported.type)
        assertEquals(NormalizedEventType.UPGRADED, upgraded.type)
        assertNotEquals(NormalizedEventType.DOWNLOAD_COMPLETED, imported.type)
        assertNotEquals(NormalizedEventType.PLEX_INDEXED, imported.type)
        assertEquals(NormalizedEventType.DOWNLOAD_COMPLETED.name, NormalizedEventType.valueOf("DOWNLOAD_COMPLETED").name)
        assertEquals(NormalizedEventType.PLEX_INDEXED.name, NormalizedEventType.valueOf("PLEX_INDEXED").name)
    }

    @Test
    fun `grab and import correlate within one instance but not across instances`() {
        val grab = assertIs<NormalizationResult.Event>(normalize(WebhookSource.RADARR, "radarr-7.0.3.10918/grab.json")).value
        val imported = assertIs<NormalizationResult.Event>(normalize(WebhookSource.RADARR, "radarr-7.0.3.10918/import.json")).value
        val otherInstance = normalizer.normalize(
            WebhookSource.RADARR,
            "archive",
            fixture("radarr-7.0.3.10918/grab.json"),
            null,
        ) as NormalizationResult.Event

        assertEquals(grab.correlationId, imported.correlationId)
        assertNotEquals(grab.eventId, imported.eventId)
        assertNotEquals(grab.correlationId, otherInstance.value.correlationId)
    }

    @Test
    fun `canonical payload fallback deduplicates changed json field order`() {
        val first = """{"applicationVersion":"7.0.3.10918","eventType":"ApplicationUpdate","message":"updated"}"""
        val second = """{"message":"updated","eventType":"ApplicationUpdate","applicationVersion":"7.0.3.10918"}"""

        val firstEvent = assertIs<NormalizationResult.Event>(normalizer.normalize(WebhookSource.RADARR, "main", first, null)).value
        val secondEvent = assertIs<NormalizationResult.Event>(normalizer.normalize(WebhookSource.RADARR, "main", second, null)).value

        assertEquals(firstEvent.eventId, secondEvent.eventId)
    }

    @Test
    fun `unsupported version and invalid payload are rejected`() {
        val wrongVersion = """{"eventType":"Grab","applicationVersion":"8.0.0.1"}"""
        val malformedVersion = """{"eventType":"Grab","applicationVersion":"Radarr 7.0.0.1"}"""
        val noVersion = """{"eventType":"Grab"}"""
        val nonObject = "[]"

        kotlin.test.assertFailsWith<UnsupportedWebhookVersion> {
            normalizer.normalize(WebhookSource.RADARR, "main", wrongVersion, null)
        }
        kotlin.test.assertFailsWith<UnsupportedWebhookVersion> {
            normalizer.normalize(WebhookSource.RADARR, "main", malformedVersion, null)
        }
        kotlin.test.assertFailsWith<InvalidWebhookPayload> {
            normalizer.normalize(WebhookSource.RADARR, "main", noVersion, null)
        }
        kotlin.test.assertFailsWith<InvalidWebhookPayload> {
            normalizer.normalize(WebhookSource.RADARR, "main", nonObject, null)
        }
    }

    @Test
    fun `user agent version is a fallback and must match endpoint source`() {
        val payload = """{"eventType":"Grab"}"""

        val result = assertIs<NormalizationResult.Event>(
            normalizer.normalize(WebhookSource.SONARR, "tv", payload, "Sonarr/4.0.20.3014"),
        )
        assertEquals("4.0.20.3014", result.value.sourceVersion)
        kotlin.test.assertFailsWith<InvalidWebhookPayload> {
            normalizer.normalize(WebhookSource.SONARR, "tv", payload, "Radarr/7.0.3.10918")
        }
    }

    @Test
    fun `unknown event is ignored and not published`() {
        val payload = """{"eventType":"FutureEvent","applicationVersion":"7.0.3.10918"}"""

        assertEquals(NormalizationResult.Ignored, normalizer.normalize(WebhookSource.RADARR, "main", payload, null))
    }

    @Test
    fun `normalizes stable media and download identifiers for deep links`() {
        val payload = """
            {"eventType":"Grab","applicationVersion":"7.0.3.10918","movie":{"id":123,"title":"Dune","year":2024},
            "movieFile":{"id":456},"downloadId":"abc123","downloadClient":"qBittorrent"}
        """.trimIndent()

        val event = assertIs<NormalizationResult.Event>(
            normalizer.normalize(WebhookSource.RADARR, "main", payload, null),
        ).value

        assertEquals("123", event.mediaId)
        assertEquals("456", event.fileId)
        assertEquals(2024, event.mediaYear)
        assertEquals("abc123", event.downloadId)
        assertEquals("qBittorrent", event.downloadClient)
    }

    private fun normalize(source: WebhookSource, path: String): NormalizationResult = normalizer.normalize(source, "main", fixture(path), null)

    private fun fixture(path: String): String = javaClass.classLoader.getResourceAsStream("fixtures/$path")?.bufferedReader()?.use { it.readText() }
        ?: error("Fixture not found: $path")

    private data class Fixture(
        val source: String,
        val path: String,
        val expectedType: NormalizedEventType,
    )
}
