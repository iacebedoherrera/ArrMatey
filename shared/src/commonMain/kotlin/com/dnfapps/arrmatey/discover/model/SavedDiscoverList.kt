package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.compose.utils.SortOrder
import kotlinx.serialization.Serializable

@Serializable
enum class SavedDiscoverSortBy {
    POPULARITY,
    RATING,
    RELEASE_DATE,
    TITLE,
}

@Serializable
data class DiscoverListScope(
    val instanceId: Long,
    val userId: Long,
    val source: DiscoverCategory,
)

@Serializable
data class SavedDiscoverFilter(
    val sortBy: SavedDiscoverSortBy = SavedDiscoverSortBy.POPULARITY,
    val sortOrder: SortOrder = SortOrder.Desc,
    val selectedGenreId: Int? = null,
    val selectedYear: Int? = null,
    val selectedLanguage: String? = null,
    val minimumVoteCount: Int? = null,
    val hideInLibrary: Boolean = false,
) {
    val isActive: Boolean
        get() = sortBy != SavedDiscoverSortBy.POPULARITY ||
            sortOrder != SortOrder.Desc ||
            selectedGenreId != null ||
            selectedYear != null ||
            selectedLanguage != null ||
            minimumVoteCount != null ||
            hideInLibrary
}

@Serializable
data class SavedDiscoverList(
    val id: String,
    val name: String,
    val scope: DiscoverListScope,
    val filter: SavedDiscoverFilter = SavedDiscoverFilter(),
    val position: Int = 0,
)

fun SavedDiscoverFilter.toDiscoverFilterState(): DiscoverFilterState = DiscoverFilterState(
    sortBy = DiscoverSortBy.valueOf(sortBy.name),
    sortOrder = sortOrder,
    selectedGenreId = selectedGenreId,
    selectedYear = selectedYear,
    selectedLanguage = selectedLanguage,
    minimumVoteCount = minimumVoteCount,
    hideInLibrary = hideInLibrary,
)

fun DiscoverFilterState.toSavedDiscoverFilter(): SavedDiscoverFilter = SavedDiscoverFilter(
    sortBy = SavedDiscoverSortBy.valueOf(sortBy.name),
    sortOrder = sortOrder,
    selectedGenreId = selectedGenreId,
    selectedYear = selectedYear,
    selectedLanguage = selectedLanguage,
    minimumVoteCount = minimumVoteCount,
    hideInLibrary = hideInLibrary,
)
