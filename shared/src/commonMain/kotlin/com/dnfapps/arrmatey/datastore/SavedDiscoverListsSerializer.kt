package com.dnfapps.arrmatey.datastore

import com.dnfapps.arrmatey.discover.model.SavedDiscoverList
import kotlinx.serialization.json.Json

internal object SavedDiscoverListsSerializer {
    private val encodeJson = Json { encodeDefaults = true }
    private val decodeJson = Json { ignoreUnknownKeys = true }

    fun serialize(lists: List<SavedDiscoverList>): String = encodeJson.encodeToString(lists)

    fun deserialize(jsonString: String?): List<SavedDiscoverList> {
        if (jsonString.isNullOrBlank()) return emptyList()
        return try {
            decodeJson.decodeFromString<List<SavedDiscoverList>>(jsonString)
                .filter {
                    it.id.isNotBlank() &&
                        it.name.isNotBlank() &&
                        it.scope.instanceId > 0 &&
                        it.scope.userId > 0 &&
                        it.position >= 0
                }
                .distinctBy { it.id }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
