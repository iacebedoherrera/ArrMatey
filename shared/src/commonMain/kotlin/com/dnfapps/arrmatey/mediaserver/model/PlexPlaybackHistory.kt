package com.dnfapps.arrmatey.mediaserver.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class PlexAccountIdentity(
    val id: JsonElement? = null,
    val username: String? = null,
    val title: String? = null,
    @SerialName("friendly_name") val friendlyName: String? = null,
) {
    val accountId: Long?
        get() = id.toPositiveLong()

    val displayName: String?
        get() = friendlyName?.takeIf { it.isNotBlank() }
            ?: title?.takeIf { it.isNotBlank() }
            ?: username?.takeIf { it.isNotBlank() }
}

@Serializable
data class PlexPlaybackHistoryContainer(
    val size: Int? = null,
    val totalSize: Int? = null,
    @SerialName("Metadata") val metadata: List<PlexPlaybackHistoryItem> = emptyList(),
)

@Serializable
data class PlexPlaybackHistoryItem(
    @SerialName("accountID") private val accountIdValue: JsonElement? = null,
    @SerialName("viewedAt")
    private val viewedAtValue: JsonElement? = null,
    val ratingKey: String? = null,
    val type: String? = null,
    val guid: String? = null,
    val key: String? = null,
    val parentRatingKey: String? = null,
    val grandparentRatingKey: String? = null,
) {
    val accountId: Long?
        get() = accountIdValue.toPositiveLong()

    val viewedAt: Long?
        get() = viewedAtValue.toPositiveLong(allowZero = true)

    val metadataRatingKey: String?
        get() = grandparentRatingKey?.takeIf { type == "episode" }
            ?: ratingKey?.takeIf { it.isNotBlank() }
            ?: key?.substringBefore('?')?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
}

data class PlexPlaybackHistoryPage(
    val events: List<PlexPlaybackHistoryItem>,
    val totalSize: Int?,
)

private fun JsonElement?.toPositiveLong(allowZero: Boolean = false): Long? = try {
    this?.jsonPrimitive?.content?.toLongOrNull()?.takeIf { if (allowZero) it >= 0 else it > 0 }
} catch (_: IllegalArgumentException) {
    null
}
