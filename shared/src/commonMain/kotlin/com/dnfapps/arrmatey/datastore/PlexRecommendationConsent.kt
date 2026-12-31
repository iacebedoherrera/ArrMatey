package com.dnfapps.arrmatey.datastore

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class PlexRecommendationConsent(
    val integrationId: Long,
    val accountId: Long,
)

internal object PlexRecommendationConsentSerializer {
    private val encodeJson = Json { encodeDefaults = true }
    private val decodeJson = Json { ignoreUnknownKeys = true }

    fun serialize(consents: Set<PlexRecommendationConsent>): String =
        encodeJson.encodeToString(
            consents.sortedWith(
                compareBy<PlexRecommendationConsent> { it.integrationId }.thenBy { it.accountId },
            ),
        )

    fun deserialize(jsonString: String?): Set<PlexRecommendationConsent> {
        if (jsonString.isNullOrBlank()) return emptySet()
        return runCatching { decodeJson.decodeFromString<List<PlexRecommendationConsent>>(jsonString).toSet() }
            .getOrDefault(emptySet())
            .filterTo(mutableSetOf()) { it.integrationId > 0 && it.accountId > 0 }
    }
}
