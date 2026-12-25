package com.dnfapps.arrmatey.notifications

object FcmNotificationEventParser {
    private val requiredKeys = setOf("schema", "source", "instanceId", "eventId", "type")
    private val allowedKeys = requiredKeys + "title"
    private val eventIdPattern = Regex("[a-f0-9]{64}")
    private val instanceIdPattern = Regex("[A-Za-z0-9._-]{1,64}")

    fun parse(data: Map<String, String>): NotificationEvent? {
        if (data.keys != requiredKeys && data.keys != allowedKeys) return null
        if (data["schema"] != "arrmatey.event.v1") return null
        val source = data["source"]?.takeIf { it == "radarr" || it == "sonarr" } ?: return null
        val instanceId = data["instanceId"]?.takeIf(instanceIdPattern::matches) ?: return null
        val eventId = data["eventId"]?.takeIf(eventIdPattern::matches) ?: return null
        val type = notificationTypeFor(data["type"] ?: return null) ?: return null
        val title = data["title"]?.let { rawTitle ->
            if (rawTitle.length > MAX_TITLE_CHARS || rawTitle.any(Char::isISOControl)) return null
            rawTitle.trim().takeIf(String::isNotEmpty)
        }

        return NotificationEvent(
            transportMessageId = null,
            source = source,
            remoteInstanceId = instanceId,
            eventId = eventId,
            type = type,
            mediaTitle = title,
        )
    }

    private fun notificationTypeFor(type: String): NotificationEventType? = when (type) {
        "GRABBED" -> NotificationEventType.Grab
        "DOWNLOAD_COMPLETED" -> NotificationEventType.DownloadCompleted
        "IMPORTED" -> NotificationEventType.Import
        "UPGRADED" -> NotificationEventType.Upgrade
        "HEALTH_ISSUE", "HEALTH_RECOVERED", "FAILURE", "MANUAL_INTERACTION_REQUIRED" -> NotificationEventType.Error
        else -> null
    }

    private const val MAX_TITLE_CHARS = 200
}
