package com.dnfapps.arrmatey.notifications

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NtfyNotificationEventParserTest {
    @Test
    fun `parses a relay event and keeps stable remote identity`() {
        val eventId = "a".repeat(64)
        val click = "arrmatey://notification/$eventId?source=radarr&instanceId=main&type=GRABBED"

        val event = NtfyNotificationEventParser.parse(
            """{"id":"ntfy-id","event":"message","message":"Example movie","click":"$click"}""",
        )

        assertEquals("ntfy-id", event?.transportMessageId)
        assertEquals("radarr", event?.source)
        assertEquals("main", event?.remoteInstanceId)
        assertEquals(eventId, event?.eventId)
        assertEquals(NotificationEventType.Grab, event?.type)
        assertEquals("Example movie", event?.mediaTitle)
    }

    @Test
    fun `parses optional stable media and download identifiers`() {
        val eventId = "c".repeat(64)
        val click = "arrmatey://notification/$eventId?source=radarr&instanceId=main&type=IMPORTED" +
            "&mediaId=42&fileId=84&year=2024&downloadId=abc123&downloadClient=qBittorrent"
        val event = NtfyNotificationEventParser.parse(
            """{"id":"ntfy-id","event":"message","time":1790000000,"message":"Dune","click":"$click"}""",
        )

        assertEquals(42L, event?.mediaId)
        assertEquals(84L, event?.fileId)
        assertEquals(2024, event?.mediaYear)
        assertEquals("abc123", event?.downloadId)
        assertEquals("qBittorrent", event?.downloadClient)
        assertEquals(1_790_000_000L, event?.occurredAtEpochSeconds)
    }

    @Test
    fun `maps imports upgrades and errors to notification categories`() {
        assertEquals(NotificationEventType.Import, parseType("IMPORTED"))
        assertEquals(NotificationEventType.Upgrade, parseType("UPGRADED"))
        assertEquals(NotificationEventType.Error, parseType("HEALTH_ISSUE"))
        assertEquals(NotificationEventType.Error, parseType("FAILURE"))
    }

    @Test
    fun `ignores unknown events and invalid metadata`() {
        assertNull(parseType("HEALTH_RECOVERED"))
        assertNull(
            NtfyNotificationEventParser.parse(
                """{"id":"ntfy-id","event":"message","message":"Example","click":"https://example.test/event"}""",
            ),
        )
    }

    private fun parseType(type: String): NotificationEventType? {
        val eventId = "b".repeat(64)
        val click = "arrmatey://notification/$eventId?source=sonarr&instanceId=main&type=$type"
        return NtfyNotificationEventParser.parse(
            """{"id":"ntfy-id","event":"message","click":"$click"}""",
        )?.type
    }
}
