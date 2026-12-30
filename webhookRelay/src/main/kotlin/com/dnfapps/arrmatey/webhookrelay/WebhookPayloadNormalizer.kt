package com.dnfapps.arrmatey.webhookrelay

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant

class WebhookPayloadNormalizer(
    private val now: () -> Instant = Instant::now,
) {
    fun normalize(
        source: WebhookSource,
        instanceId: String,
        payload: String,
        userAgent: String?,
    ): NormalizationResult {
        val root = try {
            Json.parseToJsonElement(payload).jsonObject
        } catch (_: Exception) {
            throw InvalidWebhookPayload("Request body must be a JSON object")
        }
        val rawType = root.string("eventType")
            ?.takeIf { it.isNotBlank() && it.length <= 64 }
            ?: throw InvalidWebhookPayload("eventType is required")
        val sourceVersion = resolveVersion(source, root.string("applicationVersion"), userAgent)
        val eventDate = root.string("date")
        val occurredAt = eventDate?.let {
            try {
                Instant.parse(it).toString()
            } catch (_: Exception) {
                throw InvalidWebhookPayload("date must be an ISO-8601 instant")
            }
        } ?: now().toString()
        val isUpgradeValue = root["isUpgrade"]
        val isUpgrade = try {
            isUpgradeValue?.jsonPrimitive?.booleanOrNull
        } catch (_: IllegalArgumentException) {
            null
        }
        if (isUpgradeValue != null && isUpgrade == null) {
            throw InvalidWebhookPayload("isUpgrade must be a boolean")
        }

        if (rawType.equals("Test", ignoreCase = true)) return NormalizationResult.Test

        val type = normalizeType(rawType, isUpgrade) ?: return NormalizationResult.Ignored
        val mediaObject = root["movie"]?.asObject() ?: root["series"]?.asObject()
        val mediaId = mediaObject?.identifier("id")
        val fileObject = root["movieFile"]?.asObject()
            ?: root["episodeFile"]?.asObject()
            ?: root["episodeFiles"]?.asArray()?.firstOrNull()?.asObject()
        val fileId = fileObject?.identifier("id")
        val downloadId = root.string("downloadId")
        val mediaYear = mediaObject?.string("year")?.toIntOrNull()?.takeIf { it in 1800..2200 }
        val identityFields = listOf(
            source.pathSegment,
            instanceId,
            rawType,
            eventDate.orEmpty(),
            downloadId.orEmpty(),
            mediaId.orEmpty(),
            fileId.orEmpty(),
            isUpgrade?.toString().orEmpty(),
        )
        val hasStableIdentity = eventDate != null || downloadId != null || mediaId != null || fileId != null
        val fallbackPayloadHash = if (hasStableIdentity) "" else sha256(canonicalize(root))
        val eventId = sha256((identityFields + fallbackPayloadHash).joinToString("\u001f"))
        val correlationValue = downloadId?.let { "download:$it" }
            ?: mediaId?.let { "media:$it" }
            ?: "event:$eventId"
        val correlationId = sha256("${source.pathSegment}:$instanceId:$correlationValue")
        val mediaTitle = mediaObject?.string("title")?.trim()?.takeIf(String::isNotEmpty)?.take(200)
        val quality = fileObject?.get("quality")?.asObject()
            ?.get("quality")?.asObject()
            ?.string("name")
            ?.trim()
            ?.takeIf(String::isNotEmpty)
            ?.take(80)

        return NormalizationResult.Event(
            NormalizedWebhookEvent(
                eventId = eventId,
                correlationId = correlationId,
                source = source,
                instanceId = instanceId,
                type = type,
                sourceEventType = rawType,
                sourceVersion = sourceVersion,
                occurredAt = occurredAt,
                mediaId = mediaId,
                fileId = fileId,
                mediaTitle = mediaTitle,
                quality = quality,
                downloadClient = root.string("downloadClient")?.trim()?.take(100),
                downloadId = downloadId?.trim()?.takeIf { it.matches(DOWNLOAD_ID_PATTERN) },
                mediaYear = mediaYear,
            ),
        )
    }

    private fun normalizeType(rawType: String, isUpgrade: Boolean?): NormalizedEventType? = when (rawType.lowercase()) {
        "grab" -> NormalizedEventType.GRABBED
        "download", "import", "importcomplete", "downloadfolderimported" ->
            if (isUpgrade == true) NormalizedEventType.UPGRADED else NormalizedEventType.IMPORTED
        "upgrade" -> NormalizedEventType.UPGRADED
        "healthissue", "health" -> NormalizedEventType.HEALTH_ISSUE
        "healthrestored" -> NormalizedEventType.HEALTH_RECOVERED
        "manualinteractionrequired" -> NormalizedEventType.MANUAL_INTERACTION_REQUIRED
        "downloadfailed", "downloadfailure", "importfailed", "importfailure", "failure" -> NormalizedEventType.FAILURE
        "applicationupdate" -> NormalizedEventType.APPLICATION_UPDATED
        else -> null
    }

    private fun resolveVersion(source: WebhookSource, payloadVersion: String?, userAgent: String?): String {
        val agent = userAgent?.let { USER_AGENT_PATTERN.find(it) }
        if (agent != null && !agent.groupValues[1].equals(source.pathSegment, ignoreCase = true)) {
            throw InvalidWebhookPayload("User-Agent source does not match the endpoint")
        }
        val version = payloadVersion?.takeIf(String::isNotBlank) ?: agent?.groupValues?.get(2)
            ?: throw InvalidWebhookPayload("Source version is required")
        val major = VERSION_PATTERN.matchEntire(version)?.groupValues?.get(1)?.toIntOrNull()
            ?: throw UnsupportedWebhookVersion("Source version is not recognizable")
        if (major != source.supportedMajor) {
            throw UnsupportedWebhookVersion("Source major version is not supported")
        }
        return version.take(40)
    }

    private fun JsonObject.string(key: String): String? = this[key]?.let { value ->
        try {
            value.jsonPrimitive.contentOrNull
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun JsonObject.identifier(key: String): String? = string(key)
        ?.takeIf { it.length <= 20 && it.all(Char::isDigit) }

    private fun JsonElement.asObject(): JsonObject? = try {
        jsonObject
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun JsonElement.asArray(): JsonArray? = try {
        jsonArray
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun canonicalize(value: JsonElement): String = when (value) {
        is JsonObject -> value.entries.sortedBy { it.key }
            .joinToString(prefix = "{", postfix = "}") { (key, child) ->
                "${JsonPrimitive(key)}:${canonicalize(child)}"
            }
        is JsonArray -> value.joinToString(prefix = "[", postfix = "]") { canonicalize(it) }
        else -> value.toString()
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(StandardCharsets.UTF_8))
        .joinToString(separator = "") { byte -> "%02x".format(byte) }

    private companion object {
        val VERSION_PATTERN = Regex("(\\d+)(?:\\.\\d+){2,3}")
        val USER_AGENT_PATTERN = Regex("(radarr|sonarr)/([0-9]+(?:\\.[0-9]+){2,3})", RegexOption.IGNORE_CASE)
        val DOWNLOAD_ID_PATTERN = Regex("[A-Za-z0-9._-]{1,128}")
    }
}
