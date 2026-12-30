package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.client.paging.PagedData
import com.dnfapps.arrmatey.compose.utils.SortOrder
import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.RequestType

object SavedDiscoverListFiltering {
    fun apply(
        items: List<DiscoverResult>,
        filter: SavedDiscoverFilter,
    ): List<DiscoverResult> {
        val filtered = items.filter { item ->
            val matchesGenre = filter.selectedGenreId == null || filter.selectedGenreId in item.genreIds
            val matchesLanguage = filter.selectedLanguage == null ||
                item.originalLanguage.equals(filter.selectedLanguage, ignoreCase = true)
            val year = when (item.mediaType) {
                RequestType.Movie -> item.releaseDate?.take(4)?.toIntOrNull()
                RequestType.Tv -> item.firstAirDate?.take(4)?.toIntOrNull()
                RequestType.Person -> null
            }
            val matchesYear = filter.selectedYear == null || year == filter.selectedYear
            val matchesVotes = filter.minimumVoteCount == null || item.voteCount >= filter.minimumVoteCount
            val matchesAvailability = !filter.hideInLibrary || !item.isAvailableInLibrary

            matchesGenre && matchesLanguage && matchesYear && matchesVotes && matchesAvailability
        }

        val comparator: Comparator<DiscoverResult> = when (filter.sortBy) {
            SavedDiscoverSortBy.POPULARITY -> compareBy<DiscoverResult> { it.popularity }
            SavedDiscoverSortBy.RATING -> compareBy<DiscoverResult> { it.voteAverage }.thenBy { it.voteCount }
            SavedDiscoverSortBy.RELEASE_DATE -> compareBy<DiscoverResult> { it.releaseDate ?: it.firstAirDate ?: "" }
            SavedDiscoverSortBy.TITLE -> compareBy<DiscoverResult> { it.displayTitle.lowercase() }
        }

        return if (filter.sortOrder == SortOrder.Desc) filtered.sortedWith(comparator.reversed()) else filtered.sortedWith(comparator)
    }

    fun apply(
        pagedData: PagedData<DiscoverResult>,
        filter: SavedDiscoverFilter,
    ): PagedData<DiscoverResult> = pagedData.copy(items = apply(pagedData.items, filter))
}
