package com.dnfapps.arrmatey.notifications

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NtfyNotificationEventParserTest {
    @Test
    fun `parses a relay event and keeps stable remote identity`() {
        val eventId = "a".repeat(64)

        val event = NtfyNotificationEventParser.parse(
            """{"id":"ntfy-id","event":"message","message":"Example movie","click":"arrmatey://notification/$eventId?source=radarr&instanceId=main&type=GRABBED"}""",
        )

        assertEquals("ntfy-id", event?.ntfyMessageId)
        assertEquals("radarr", event?.source)
        assertEquals("main", event?.remoteInstanceId)
        assertEquals(eventId, event?.eventId)
        assertEquals(NotificationEventType.Grab, event?.type)
        assertEquals("Example movie", event?.mediaTitle)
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
        return NtfyNotificationEventParser.parse(
            """{"id":"ntfy-id","event":"message","click":"arrmatey://notification/$eventId?source=sonarr&instanceId=main&type=$type"}""",
        )?.type
    }
}
