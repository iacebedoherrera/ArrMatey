package com.dnfapps.arrmatey.seerr.api.model

import com.dnfapps.arrmatey.discover.model.SearchResult
import kotlin.test.Test
import kotlin.test.assertEquals

class DiscoverResultLocalizationTest {
    @Test
    fun displayTitleUsesLocalizedTitleAndOriginalAsFallback() {
        val localizedMovie =
            DiscoverResult(id = 7, mediaType = RequestType.Movie, title = "Película", originalTitle = "Movie")
        val untranslatedMovie =
            DiscoverResult(id = 7, mediaType = RequestType.Movie, title = "", originalTitle = "Movie")
        val untranslatedSeries = DiscoverResult(id = 8, mediaType = RequestType.Tv, name = "", originalName = "Series")

        assertEquals("Película", localizedMovie.displayTitle)
        assertEquals("Movie", untranslatedMovie.displayTitle)
        assertEquals("Series", untranslatedSeries.displayTitle)
    }

    @Test
    fun searchIdentityKeepsMovieAndSeriesTypesDistinct() {
        val movie =
            SearchResult.SeerrMediaResult(DiscoverResult(id = 7, mediaType = RequestType.Movie, title = "Película"))
        val series = SearchResult.SeerrMediaResult(DiscoverResult(id = 7, mediaType = RequestType.Tv, name = "Serie"))

        kotlin.test.assertNotEquals(movie.id, series.id)
    }
}
