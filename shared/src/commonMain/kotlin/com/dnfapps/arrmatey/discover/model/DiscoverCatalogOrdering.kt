package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.compose.utils.SortOrder
import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult

object DiscoverCatalogOrdering {
    fun sort(
        items: List<DiscoverResult>,
        sortBy: DiscoverSortBy,
        sortOrder: SortOrder,
    ): List<DiscoverResult> {
        val comparator: Comparator<DiscoverResult> =
            when (sortBy) {
                DiscoverSortBy.POPULARITY -> compareBy<DiscoverResult> { it.popularity }
                DiscoverSortBy.RATING -> compareBy<DiscoverResult> { it.voteAverage }.thenBy { it.voteCount }
                DiscoverSortBy.RELEASE_DATE -> compareBy<DiscoverResult> { it.releaseDate ?: it.firstAirDate ?: "" }
                DiscoverSortBy.TITLE -> compareBy<DiscoverResult> { it.displayTitle.lowercase() }
            }
        val effectiveSortOrder = if (sortBy == DiscoverSortBy.RATING) SortOrder.Desc else sortOrder

        return items.sortedWith { left, right ->
            val primaryOrder = if (effectiveSortOrder == SortOrder.Desc) comparator.compare(right, left) else comparator.compare(left, right)
            if (primaryOrder == 0) left.id.compareTo(right.id) else primaryOrder
        }
    }
}
