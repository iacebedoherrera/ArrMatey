package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.RequestType

object DiscoverCatalogFiltering {
    fun apply(
        items: List<DiscoverResult>,
        filter: DiscoverFilterState,
    ): List<DiscoverResult> = items.filter { item ->
        val matchesGenre = filter.selectedGenreId == null || item.genreIds.contains(filter.selectedGenreId)
        val matchesLanguage = filter.selectedLanguage == null || item.originalLanguage.equals(filter.selectedLanguage, ignoreCase = true)
        val releaseYear =
            when (item.mediaType) {
                RequestType.Movie -> item.releaseDate?.take(4)?.toIntOrNull()
                RequestType.Tv -> item.firstAirDate?.take(4)?.toIntOrNull()
                RequestType.Person -> null
            }
        val matchesYear = filter.selectedYear == null || releaseYear == filter.selectedYear
        val requiredVoteCount =
            if (filter.sortBy == DiscoverSortBy.RATING) {
                maxOf(DiscoverCatalogQuery.DEFAULT_MINIMUM_VOTE_COUNT, filter.minimumVoteCount ?: DiscoverCatalogQuery.DEFAULT_MINIMUM_VOTE_COUNT)
            } else {
                null
            }
        val matchesVoteCount = requiredVoteCount == null || item.voteCount >= requiredVoteCount

        matchesGenre && matchesLanguage && matchesYear && matchesVoteCount
    }
}
