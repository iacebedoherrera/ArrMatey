package com.dnfapps.arrmatey.model

import com.dnfapps.arrmatey.arr.api.model.Audiobook
import com.dnfapps.arrmatey.arr.api.model.MockMedia
import com.dnfapps.arrmatey.instances.model.InstanceType
import com.dnfapps.arrmatey.seerr.api.model.Genre
import com.dnfapps.arrmatey.seerr.api.model.MovieDetails
import com.dnfapps.arrmatey.seerr.api.model.Season
import com.dnfapps.arrmatey.seerr.api.model.TvDetails
import com.dnfapps.arrmatey.tmdb.model.TmdbRating
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class UnifiedMediaDetailsUiStateTest {
    @Test
    fun directTmdbRatingIsLabeledWithVotesAndFetchDateWithoutShowingImdbRating() {
        val state =
            UnifiedMediaDetailsUiState.Success(
                seerrMedia = MovieDetails(id = 550, voteAverage = 7.5, voteCount = 100),
                tmdbRating =
                    TmdbRating(
                        tmdbId = 550,
                        score = 8.433,
                        voteCount = 31_000,
                        mediaDate = "1999-10-15",
                        sourceUpdatedAt = "2026-12-29",
                        fetchedAt = Instant.parse("2026-12-30T12:00:00Z"),
                    ),
            )

        val tmdb = state.ratings.single()

        assertEquals("TMDB", tmdb.source)
        assertEquals("8.4/10", tmdb.score)
        assertEquals(31_000, tmdb.voteCount)
        assertEquals("2026-12-30", tmdb.fetchedAt)
        assertEquals("2026-12-29", tmdb.sourceUpdatedAt)
        assertNotNull(tmdb.url)
        assertTrue(tmdb.url!!.contains("themoviedb.org/movie/550"))
    }

    @Test
    fun seerrTmdbFallbackShowsVotesAndDoesNotInventFetchDate() {
        val state =
            UnifiedMediaDetailsUiState.Success(
                seerrMedia = MovieDetails(id = 550, voteAverage = 7.5, voteCount = 100),
            )

        val tmdb = state.ratings.single()

        assertEquals("TMDB", tmdb.source)
        assertEquals("7.5/10", tmdb.score)
        assertEquals(100, tmdb.voteCount)
        assertEquals(null, tmdb.fetchedAt)
    }

    @Test
    fun testHasArrId() {
        val successState =
            UnifiedMediaDetailsUiState.Success(
                arrMedia = MockMedia.Default,
            )
        assertTrue(successState.hasArrId)

        val noMediaState =
            UnifiedMediaDetailsUiState.Success(
                arrMedia = null,
            )
        assertFalse(noMediaState.hasArrId)
    }

    @Test
    fun testDisplayTitle() {
        val state =
            UnifiedMediaDetailsUiState.Success(
                arrMedia = MockMedia.Sonarr,
            )
        assertEquals("A Totally Awesome Series", state.displayTitle)
    }

    @Test
    fun testLocalizedSeerrFieldsTakePrecedenceAndEmptyFieldsFallBack() {
        val localizedState =
            UnifiedMediaDetailsUiState.Success(
                arrMedia = MockMedia.Sonarr,
                seerrMedia = TvDetails(
                    name = "Serie en español",
                    originalName = "Original Series",
                    overview = "Sinopsis en español",
                    genres = listOf(Genre(id = 18, name = "Drama")),
                ),
            )
        assertEquals("Serie en español", localizedState.displayTitle)
        assertEquals("Sinopsis en español", localizedState.overview)
        assertEquals(listOf("Drama"), localizedState.genres)

        val missingTranslationState =
            UnifiedMediaDetailsUiState.Success(
                arrMedia = MockMedia.Sonarr,
                seerrMedia = TvDetails(
                    name = "",
                    originalName = "Original Series",
                    overview = "",
                    genres = emptyList(),
                ),
            )
        assertEquals("Original Series", missingTranslationState.displayTitle)
        assertEquals(MockMedia.Sonarr.overview, missingTranslationState.overview)
        assertEquals(MockMedia.Sonarr.genres, missingTranslationState.genres)
    }

    @Test
    fun testSeasonCountExcludesSpecials() {
        val seasons =
            listOf(
                SeasonWrapper(seasonNumber = 0),
                SeasonWrapper(seasonNumber = 1),
                SeasonWrapper(seasonNumber = 2),
                SeasonWrapper(seasonNumber = 3),
            )
        val state =
            UnifiedMediaDetailsUiState.Success(
                seasons = seasons,
            )
        assertEquals(3, state.seasonCount)
    }

    @Test
    fun testSeasonWrapperCustomTitleAndYear() {
        val seerrSeason =
            Season(
                id = 123,
                seasonNumber = 1,
                name = "Indigo League",
                airDate = LocalDate(1997, 4, 1),
                episodeCount = 82,
            )
        val seasonWrapper =
            SeasonWrapper(
                seasonNumber = 1,
                seerrSeason = seerrSeason,
                episodes = emptyList(),
            )

        assertEquals("Indigo League", seasonWrapper.customTitle)
        assertEquals("1997", seasonWrapper.year)
        assertEquals("Indigo League • 1997", seasonWrapper.infoString)
    }

    @Test
    fun testCanDeleteFileForAudiobook() {
        val audiobookWithFile = Audiobook(fileCount = 1)
        val stateWithFile = UnifiedMediaDetailsUiState.Success(arrMedia = audiobookWithFile)
        assertTrue(stateWithFile.canDeleteFile(InstanceType.Listenarr))

        val audiobookWithoutFile = Audiobook(fileCount = 0, filePath = null)
        val stateWithoutFile = UnifiedMediaDetailsUiState.Success(arrMedia = audiobookWithoutFile)
        assertFalse(stateWithoutFile.canDeleteFile(InstanceType.Listenarr))
    }

    @Test
    fun testGetAvailableTabsAndDefaultTab() {
        val stateWithSeasons =
            UnifiedMediaDetailsUiState.Success(
                seasons = listOf(SeasonWrapper(seasonNumber = 1)),
            )
        assertEquals(UnifiedMediaDetailsTab.SeasonsFiles, stateWithSeasons.defaultTab)
        assertEquals(
            listOf(UnifiedMediaDetailsTab.SeasonsFiles, UnifiedMediaDetailsTab.Overview),
            stateWithSeasons.getAvailableTabs(isTracearrConfigured = false),
        )

        val stateEmpty = UnifiedMediaDetailsUiState.Success()
        assertEquals(UnifiedMediaDetailsTab.Overview, stateEmpty.defaultTab)
        assertEquals(
            listOf(UnifiedMediaDetailsTab.Overview),
            stateEmpty.getAvailableTabs(isTracearrConfigured = false),
        )

        val stateWithArrId =
            UnifiedMediaDetailsUiState.Success(
                arrMedia = MockMedia.Default,
                seasons = listOf(SeasonWrapper(seasonNumber = 1)),
            )
        assertEquals(
            listOf(
                UnifiedMediaDetailsTab.SeasonsFiles,
                UnifiedMediaDetailsTab.Overview,
                UnifiedMediaDetailsTab.Activity,
            ),
            stateWithArrId.getAvailableTabs(isTracearrConfigured = false),
        )
    }
}
