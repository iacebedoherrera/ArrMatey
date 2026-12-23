package com.dnfapps.arrmatey.notifications

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class NtfyNotificationEvent(
    val ntfyMessageId: String,
    val source: String,
    val remoteInstanceId: String,
    val eventId: String,
    val type: NotificationEventType,
    val mediaTitle: String?,
)

object NtfyNotificationEventParser {
    private val clickPattern = Regex(
        "^arrmatey://notification/([a-f0-9]{64})\\?source=(radarr|sonarr)&instanceId=([A-Za-z0-9._-]{1,64})&type=([A-Z_]{1,40})$",
    )
    private val ntfyMessageIdPattern = Regex("[A-Za-z0-9_-]{1,128}")

    fun ntfyMessageId(line: String): String? = runCatching {
        val message = Json.parseToJsonElement(line).jsonObject
        if (message.string("event") != "message") return null
        message.string("id")?.takeIf(ntfyMessageIdPattern::matches)
    }.getOrNull()

    fun parse(line: String): NtfyNotificationEvent? = runCatching {
        val message = Json.parseToJsonElement(line).jsonObject
        if (message.string("event") != "message") return null

        val ntfyId = message.string("id")?.takeIf(ntfyMessageIdPattern::matches) ?: return null
        val click = message.string("click") ?: return null
        val match = clickPattern.matchEntire(click) ?: return null
        val eventId = match.groupValues[1]
        val source = match.groupValues[2]
        val instanceId = match.groupValues[3]
        val type = notificationTypeFor(match.groupValues[4]) ?: return null
        val mediaTitle = message.string("message")?.trim()?.take(200)?.takeIf(String::isNotEmpty)

        NtfyNotificationEvent(
            ntfyMessageId = ntfyId,
            source = source,
            remoteInstanceId = instanceId,
            eventId = eventId,
            type = type,
            mediaTitle = mediaTitle,
        )
    }.getOrNull()

    private fun notificationTypeFor(relayType: String): NotificationEventType? = when (relayType) {
        "GRABBED" -> NotificationEventType.Grab
        "DOWNLOAD_COMPLETED" -> NotificationEventType.DownloadCompleted
        "IMPORTED" -> NotificationEventType.Import
        "UPGRADED" -> NotificationEventType.Upgrade
        "HEALTH_ISSUE", "FAILURE", "MANUAL_INTERACTION_REQUIRED" -> NotificationEventType.Error
        else -> null
    }

    private fun kotlinx.serialization.json.JsonObject.string(key: String): String? = this[key]?.jsonPrimitive?.contentOrNull
}
