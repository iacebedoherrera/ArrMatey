package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.compose.utils.SortOrder
import com.dnfapps.arrmatey.seerr.api.model.RequestType

data class DiscoverCatalogQuery(
    val genreId: Int? = null,
    val year: Int? = null,
    val sortBy: DiscoverSortBy = DiscoverSortBy.POPULARITY,
    val sortOrder: SortOrder = SortOrder.Desc,
    val minimumVoteCount: Int? = null,
) {
    fun toSeerrParameters(
        page: Int,
        mediaType: RequestType,
    ): Map<String, Any> {
        require(mediaType == RequestType.Movie || mediaType == RequestType.Tv) {
            "Discovery catalog queries require a movie or TV media type"
        }
        year?.let { require(it in 1..9999) { "Year must be between 1 and 9999" } }

        return buildMap {
            put("page", page)
            genreId?.let { put("genre", it) }
            year?.let {
                val releaseDateParameter = if (mediaType == RequestType.Movie) "primaryReleaseDate" else "firstAirDate"
                put("${releaseDateParameter}Gte", "$it-01-01")
                put("${releaseDateParameter}Lte", "$it-12-31")
            }
            val sortField =
                when (sortBy) {
                    DiscoverSortBy.POPULARITY -> "popularity"
                    DiscoverSortBy.RATING -> "vote_average"
                    DiscoverSortBy.RELEASE_DATE -> if (mediaType == RequestType.Movie) "primary_release_date" else "first_air_date"
                    DiscoverSortBy.TITLE -> null
                }
            val effectiveSortOrder = if (sortBy == DiscoverSortBy.RATING) SortOrder.Desc else sortOrder
            sortField?.let { put("sortBy", "$it.${effectiveSortOrder.name.lowercase()}") }

            if (sortBy == DiscoverSortBy.RATING) {
                put("voteCountGte", maxOf(DEFAULT_MINIMUM_VOTE_COUNT, minimumVoteCount ?: DEFAULT_MINIMUM_VOTE_COUNT))
            }
        }
    }

    companion object {
        const val DEFAULT_MINIMUM_VOTE_COUNT = 100
    }
}
