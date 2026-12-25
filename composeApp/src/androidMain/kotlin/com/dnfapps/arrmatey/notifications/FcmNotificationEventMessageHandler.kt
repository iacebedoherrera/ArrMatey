package com.dnfapps.arrmatey.notifications

internal class FcmNotificationEventMessageHandler(
    private val enqueue: (data: Map<String, String>, eventKey: String) -> Unit,
) {
    fun handle(data: Map<String, String>) {
        val event = FcmNotificationEventParser.parse(data) ?: return
        enqueue(data, event.eventKey)
    }
}
