package com.dnfapps.arrmatey.discover

import com.dnfapps.arrmatey.client.paging.PagedData
import com.dnfapps.arrmatey.compose.utils.SortOrder
import com.dnfapps.arrmatey.discover.model.DiscoverCategory
import com.dnfapps.arrmatey.discover.model.DiscoverFilterState
import com.dnfapps.arrmatey.discover.model.DiscoverListScope
import com.dnfapps.arrmatey.discover.model.DiscoverSortBy
import com.dnfapps.arrmatey.discover.model.SavedDiscoverFilter
import com.dnfapps.arrmatey.discover.model.SavedDiscoverList
import com.dnfapps.arrmatey.discover.model.SavedDiscoverListFiltering
import com.dnfapps.arrmatey.discover.model.SavedDiscoverSortBy
import com.dnfapps.arrmatey.discover.model.toDiscoverFilterState
import com.dnfapps.arrmatey.discover.model.toSavedDiscoverFilter
import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.MediaInfo
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SavedDiscoverListFilteringTest {
    private val actionMovie = DiscoverResult(
        id = 1,
        mediaType = RequestType.Movie,
        title = "Action",
        releaseDate = "2022-05-01",
        genreIds = listOf(28),
        originalLanguage = "en",
        voteAverage = 8.0,
        voteCount = 100,
        popularity = 12.0,
    )

    private val actionSeries = DiscoverResult(
        id = 2,
        mediaType = RequestType.Tv,
        name = "Action series",
        firstAirDate = "2022-06-01",
        genreIds = listOf(28),
        originalLanguage = "en",
        voteAverage = 9.0,
        voteCount = 99,
        popularity = 30.0,
    )

    private val availableMovie = DiscoverResult(
        id = 3,
        mediaType = RequestType.Movie,
        title = "Available",
        releaseDate = "2022-07-01",
        genreIds = listOf(28),
        originalLanguage = "en",
        voteAverage = 8.5,
        voteCount = 150,
        popularity = 25.0,
        mediaInfo = MediaInfo(status = 5),
    )

    private val comedyMovie = DiscoverResult(
        id = 4,
        mediaType = RequestType.Movie,
        title = "Comedy",
        releaseDate = "2021-01-01",
        genreIds = listOf(35),
        originalLanguage = "fr",
        voteAverage = 7.0,
        voteCount = 500,
        popularity = 50.0,
    )

    @Test
    fun serializesListIdentitySourceOrderAndFilters() {
        val list = SavedDiscoverList(
            id = "list-1",
            name = "Action 2022",
            scope = DiscoverListScope(instanceId = 12, userId = 34, source = DiscoverCategory.TRENDING),
            filter = SavedDiscoverFilter(
                sortBy = SavedDiscoverSortBy.RATING,
                sortOrder = SortOrder.Desc,
                selectedGenreId = 28,
                selectedYear = 2022,
                selectedLanguage = "en",
                minimumVoteCount = 100,
                hideInLibrary = true,
            ),
            position = 2,
        )

        assertEquals(list, Json.decodeFromString<SavedDiscoverList>(Json.encodeToString(list)))
    }

    @Test
    fun convertsSavedFiltersToAndFromDiscoverCategoryState() {
        val filterState = DiscoverFilterState(
            sortBy = DiscoverSortBy.RATING,
            sortOrder = SortOrder.Asc,
            selectedGenreId = 28,
            selectedYear = 2022,
            selectedLanguage = "en",
            minimumVoteCount = 100,
            hideInLibrary = true,
        )

        assertEquals(filterState, filterState.toSavedDiscoverFilter().toDiscoverFilterState())
    }

    @Test
    fun combinesFiltersAndUsesMovieOrSeriesReleaseYear() {
        val filter = SavedDiscoverFilter(
            selectedGenreId = 28,
            selectedYear = 2022,
            selectedLanguage = "EN",
            minimumVoteCount = 100,
            hideInLibrary = true,
        )

        assertEquals(
            listOf(actionMovie),
            SavedDiscoverListFiltering.apply(listOf(actionMovie, actionSeries, availableMovie, comedyMovie), filter),
        )
    }

    @Test
    fun appliesSortOrderToFilteredResults() {
        val results = SavedDiscoverListFiltering.apply(
            listOf(actionMovie, availableMovie),
            SavedDiscoverFilter(sortBy = SavedDiscoverSortBy.RATING, sortOrder = SortOrder.Desc),
        )

        assertEquals(listOf(availableMovie, actionMovie), results)
    }

    @Test
    fun preservesPaginationMetadataWhenFilteringPagedData() {
        val source = PagedData(
            items = listOf(actionMovie, actionSeries, comedyMovie),
            totalItemCount = 123,
            currentPage = 4,
            hasMore = true,
            isLoading = false,
            isLoadingMore = true,
            error = "next page failed",
        )

        val result = SavedDiscoverListFiltering.apply(
            source,
            SavedDiscoverFilter(selectedGenreId = 28),
        )

        assertEquals(listOf(actionSeries, actionMovie), result.items)
        assertEquals(123, result.totalItemCount)
        assertEquals(4, result.currentPage)
        assertTrue(result.hasMore)
        assertTrue(result.isLoadingMore)
        assertEquals("next page failed", result.error)
        assertFalse(result.isLoading)
    }
}
