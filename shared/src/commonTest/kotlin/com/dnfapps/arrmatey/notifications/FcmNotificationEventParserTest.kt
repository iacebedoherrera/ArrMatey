package com.dnfapps.arrmatey.notifications

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FcmNotificationEventParserTest {
    @Test
    fun `parses the versioned minimal payload and builds the shared dedupe key`() {
        val eventId = "a".repeat(64)
        val event = FcmNotificationEventParser.parse(
            mapOf(
                "schema" to "arrmatey.event.v1",
                "source" to "radarr",
                "instanceId" to "main",
                "eventId" to eventId,
                "type" to "IMPORTED",
                "title" to "Arrival",
            ),
        )

        assertEquals("radarr:main:$eventId", event?.eventKey)
        assertEquals(NotificationEventType.Import, event?.type)
        assertEquals("Arrival", event?.mediaTitle)
        assertEquals(null, event?.transportMessageId)
    }

    @Test
    fun `maps all ArrMatey event categories supported by the relay`() {
        val types = mapOf(
            "GRABBED" to NotificationEventType.Grab,
            "DOWNLOAD_COMPLETED" to NotificationEventType.DownloadCompleted,
            "IMPORTED" to NotificationEventType.Import,
            "UPGRADED" to NotificationEventType.Upgrade,
            "HEALTH_ISSUE" to NotificationEventType.Error,
            "HEALTH_RECOVERED" to NotificationEventType.Error,
            "FAILURE" to NotificationEventType.Error,
            "MANUAL_INTERACTION_REQUIRED" to NotificationEventType.Error,
        )
        types.forEach { (wireType, notificationType) ->
            assertEquals(notificationType, FcmNotificationEventParser.parse(eventData(type = wireType))?.type)
        }
    }

    @Test
    fun `rejects invalid versions identities types and fields`() {
        assertNull(FcmNotificationEventParser.parse(eventData().toMutableMap().apply { put("schema", "arrmatey.event.v2") }))
        assertNull(FcmNotificationEventParser.parse(eventData().toMutableMap().apply { put("eventId", "invalid") }))
        assertNull(FcmNotificationEventParser.parse(eventData().toMutableMap().apply { put("instanceId", "../main") }))
        assertNull(FcmNotificationEventParser.parse(eventData().toMutableMap().apply { put("type", "APPLICATION_UPDATED") }))
        assertNull(FcmNotificationEventParser.parse(eventData().toMutableMap().apply { put("downloadId", "must-not-be-sent") }))
        assertNull(FcmNotificationEventParser.parse(eventData().toMutableMap().apply { put("title", "unsafe\nvalue") }))
    }

    private fun eventData(type: String = "GRABBED"): Map<String, String> = mapOf(
        "schema" to "arrmatey.event.v1",
        "source" to "sonarr",
        "instanceId" to "series-1",
        "eventId" to "b".repeat(64),
        "type" to type,
    )
}
