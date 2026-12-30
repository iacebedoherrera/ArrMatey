package com.dnfapps.arrmatey.discover

import com.dnfapps.arrmatey.compose.utils.SortOrder
import com.dnfapps.arrmatey.discover.model.DiscoverCatalogOrdering
import com.dnfapps.arrmatey.discover.model.DiscoverCatalogPagination
import com.dnfapps.arrmatey.discover.model.DiscoverCatalogQuery
import com.dnfapps.arrmatey.discover.model.DiscoverSortBy
import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DiscoverCatalogQueryTest {
    @Test
    fun movieQueryUsesInclusivePrimaryReleaseDateBoundsAndRatingThreshold() {
        val parameters =
            DiscoverCatalogQuery(
                genreId = 28,
                year = 2026,
                sortBy = DiscoverSortBy.RATING,
                sortOrder = SortOrder.Asc,
            ).toSeerrParameters(page = 2, mediaType = RequestType.Movie)

        assertEquals(2, parameters["page"])
        assertEquals(28, parameters["genre"])
        assertEquals("2026-01-01", parameters["primaryReleaseDateGte"])
        assertEquals("2026-12-31", parameters["primaryReleaseDateLte"])
        assertEquals("vote_average.desc", parameters["sortBy"])
        assertEquals(100, parameters["voteCountGte"])
    }

    @Test
    fun tvQueryUsesFirstAirDateBoundsAndRequestedVoteThreshold() {
        val parameters =
            DiscoverCatalogQuery(
                year = 2026,
                sortBy = DiscoverSortBy.RATING,
                minimumVoteCount = 250,
            ).toSeerrParameters(page = 1, mediaType = RequestType.Tv)

        assertEquals("2026-01-01", parameters["firstAirDateGte"])
        assertEquals("2026-12-31", parameters["firstAirDateLte"])
        assertEquals(250, parameters["voteCountGte"])
    }

    @Test
    fun catalogQueryDoesNotUseOriginalLanguageAsPresentationLocale() {
        val parameters =
            DiscoverCatalogQuery().toSeerrParameters(
                page = 1,
                mediaType = RequestType.Movie,
            )

        assertFalse("language" in parameters)
    }

    @Test
    fun invalidYearAndPersonQueriesAreRejected() {
        assertFailsWith<IllegalArgumentException> {
            DiscoverCatalogQuery(year = 10_000).toSeerrParameters(page = 1, mediaType = RequestType.Movie)
        }
        assertFailsWith<IllegalArgumentException> {
            DiscoverCatalogQuery().toSeerrParameters(page = 1, mediaType = RequestType.Person)
        }
    }

    @Test
    fun paginationDoesNotGoBeyondTheTmdbLimit() {
        assertTrue(DiscoverCatalogPagination.hasNextPage(currentPage = 499, totalPages = 700))
        assertFalse(DiscoverCatalogPagination.hasNextPage(currentPage = 500, totalPages = 700))
        assertFalse(DiscoverCatalogPagination.isValidPage(501))
    }

    @Test
    fun ratingOrderingUsesVotesThenAscendingTmdbIdAsTieBreakers() {
        val items =
            listOf(
                result(id = 9, rating = 8.0, votes = 100),
                result(id = 7, rating = 8.0, votes = 1_000),
                result(id = 6, rating = 8.0, votes = 1_000),
                result(id = 2, rating = 9.0, votes = 100),
            )

        val sorted = DiscoverCatalogOrdering.sort(items, DiscoverSortBy.RATING, SortOrder.Asc)

        assertEquals(listOf(2L, 6L, 7L, 9L), sorted.map { it.id })
    }

    private fun result(
        id: Long,
        rating: Double,
        votes: Int,
    ) =
        DiscoverResult(
            id = id,
            mediaType = RequestType.Movie,
            voteAverage = rating,
            voteCount = votes,
        )
}
