package com.dnfapps.arrmatey.notifications

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FcmNotificationEventMessageHandlerTest {
    @Test
    fun `queues a valid event through the common notification route`() {
        val eventId = "a".repeat(64)
        val data = eventData(eventId)
        val enqueued = mutableListOf<Pair<Map<String, String>, String>>()
        val handler = FcmNotificationEventMessageHandler { eventData, eventKey ->
            enqueued += eventData to eventKey
        }

        handler.handle(data)

        assertEquals(listOf(data to "radarr:main:$eventId"), enqueued)
    }

    @Test
    fun `does not queue an invalid event`() {
        val enqueued = mutableListOf<Pair<Map<String, String>, String>>()
        val handler = FcmNotificationEventMessageHandler { eventData, eventKey ->
            enqueued += eventData to eventKey
        }

        handler.handle(eventData(eventId = "invalid"))

        assertTrue(enqueued.isEmpty())
    }

    private fun eventData(eventId: String): Map<String, String> = mapOf(
        "schema" to "arrmatey.event.v1",
        "source" to "radarr",
        "instanceId" to "main",
        "eventId" to eventId,
        "type" to "IMPORTED",
    )
}
