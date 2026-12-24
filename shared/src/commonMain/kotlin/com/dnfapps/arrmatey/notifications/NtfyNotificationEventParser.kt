package com.dnfapps.arrmatey.notifications

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

data class NtfyNotificationEvent(
    val ntfyMessageId: String,
    val source: String,
    val remoteInstanceId: String,
    val eventId: String,
    val type: NotificationEventType,
    val mediaTitle: String?,
    val mediaId: Long? = null,
    val fileId: Long? = null,
    val mediaYear: Int? = null,
    val downloadId: String? = null,
    val downloadClient: String? = null,
    val occurredAtEpochSeconds: Long? = null,
) {
    val eventKey: String
        get() = NotificationEventKey.create(source, remoteInstanceId, eventId)
}

object NtfyNotificationEventParser {
    private val clickPattern = Regex(
        "^arrmatey://notification/([a-f0-9]{64})\\?source=(radarr|sonarr)" +
            "&instanceId=([A-Za-z0-9._-]{1,64})&type=([A-Z_]{1,40})" +
            "(?:&mediaId=([0-9]{1,20}))?(?:&fileId=([0-9]{1,20}))?(?:&year=([0-9]{4}))?" +
            "(?:&downloadId=([A-Za-z0-9._-]{1,128}))?(?:&downloadClient=([A-Za-z0-9._-]{1,80}))?$",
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
        val mediaId = match.groupValues[5].toLongOrNull()
        val fileId = match.groupValues[6].toLongOrNull()
        val mediaYear = match.groupValues[7].toIntOrNull()?.takeIf { it in 1800..2200 }
        val downloadId = match.groupValues[8].takeIf(String::isNotEmpty)
        val downloadClient = match.groupValues[9].takeIf(String::isNotEmpty)

        NtfyNotificationEvent(
            ntfyMessageId = ntfyId,
            source = source,
            remoteInstanceId = instanceId,
            eventId = eventId,
            type = type,
            mediaTitle = mediaTitle,
            mediaId = mediaId,
            fileId = fileId,
            mediaYear = mediaYear,
            downloadId = downloadId,
            downloadClient = downloadClient,
            occurredAtEpochSeconds = message.long("time"),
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

    private fun kotlinx.serialization.json.JsonObject.long(key: String): Long? = this[key]?.jsonPrimitive?.longOrNull
}
