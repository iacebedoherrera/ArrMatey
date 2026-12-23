package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.mediaserver.model.MediaType
import com.dnfapps.arrmatey.mediaserver.model.UnifiedMediaItem
import com.dnfapps.arrmatey.mediaserver.repository.MediaServerRepository
import com.dnfapps.networking.NetworkResult

object PlexAvailabilityMatcher {
    const val SEARCH_LIMIT = 100

    suspend fun verify(
        repository: MediaServerRepository,
        source: String,
        mediaTitle: String,
        mediaYear: Int?,
    ): Boolean? = verifySearchResult(
        source = source,
        mediaTitle = mediaTitle,
        mediaYear = mediaYear,
        result = repository.search(mediaTitle, SEARCH_LIMIT),
    )

    internal fun verifySearchResult(
        source: String,
        mediaTitle: String?,
        mediaYear: Int?,
        result: NetworkResult<List<UnifiedMediaItem>>,
    ): Boolean? {
        val expectedType = when (source) {
            "radarr" -> MediaType.MOVIE
            "sonarr" -> MediaType.SHOW
            else -> return null
        }
        val title = mediaTitle?.trim()?.takeIf(String::isNotEmpty) ?: return null
        val items = (result as? NetworkResult.Success)?.data ?: return null
        if (items.size >= SEARCH_LIMIT) return null

        val matches = items.filter { item ->
            item.type == expectedType &&
                item.title.trim().equals(title, ignoreCase = true) &&
                (mediaYear == null || item.year == mediaYear)
        }
        return when (matches.size) {
            0 -> false
            1 -> true
            else -> null
        }
    }
}
