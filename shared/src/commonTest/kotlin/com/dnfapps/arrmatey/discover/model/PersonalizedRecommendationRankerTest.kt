package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.MediaInfo
import com.dnfapps.arrmatey.seerr.api.model.MediaRequest
import com.dnfapps.arrmatey.seerr.api.model.RequestMedia
import com.dnfapps.arrmatey.seerr.api.model.RequestStatus
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.seerr.api.model.SeerrMediaStatus
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PersonalizedRecommendationRankerTest {
    @Test
    fun imdbRatingsAreScopedToMediaTypeWhenTmdbIdsOverlap() {
        val movie = candidate(id = 1, genres = listOf(10)).media
        val tv = movie.copy(mediaType = RequestType.Tv)
        val ratings = mapOf((RequestType.Movie to 1L) to (91.0 to 250))

        val enriched = applyImdbRatingsToCandidates(listOf(movie, tv), ratings)

        assertEquals(91.0, enriched[0].imdbScore)
        assertEquals(250, enriched[0].imdbVoteCount)
        assertNull(enriched[1].imdbScore)
        assertNull(enriched[1].imdbVoteCount)
    }

    @Test
    fun syntheticProfilesWithDifferentHistoryGetDifferentRecommendations() {
        val now = 1_767_139_200L
        val candidates = listOf(
            candidate(id = 1, genres = listOf(10), imdb = 82.0, votes = 250),
            candidate(id = 2, genres = listOf(20), imdb = 81.0, votes = 250),
            candidate(id = 3, genres = listOf(30), imdb = 99.0, votes = 1),
        )
        val profileA = listOf(
            history(id = 101, genre = 10, daysAgo = 14, now = now),
            history(id = 102, genre = 10, daysAgo = 30, now = now),
        )
        val profileB = listOf(
            history(id = 201, genre = 20, daysAgo = 7, now = now),
            history(id = 202, genre = 20, daysAgo = 45, now = now),
        )

        val rankedA = PersonalizedRecommendationRanker.rank(candidates, profileA, now)
        val rankedB = PersonalizedRecommendationRanker.rank(candidates, profileB, now)

        assertEquals(1L, rankedA.first().media.id)
        assertEquals(2L, rankedB.first().media.id)
        assertTrue(rankedA.map { it.media.id } != rankedB.map { it.media.id })
        assertEquals(RecommendationReason.GENRE, rankedA.first().reason)
    }

    @Test
    fun excludesWatchedAvailableAndRequestedCandidatesBeforeRanking() {
        val now = 1_767_139_200L
        val candidates = listOf(
            candidate(id = 100, genres = listOf(10)),
            candidate(id = 101, genres = listOf(10), status = SeerrMediaStatus.Available.value),
            candidate(
                id = 102,
                genres = listOf(10),
                requests = listOf(
                    MediaRequest(
                        status = RequestStatus.Pending.value,
                        type = RequestType.Movie,
                        media = RequestMedia(tmdbId = 102, mediaType = RequestType.Movie),
                    ),
                ),
            ),
            candidate(id = 104, genres = listOf(10), status4k = SeerrMediaStatus.Available.value),
            candidate(id = 103, genres = listOf(10)),
        )
        val history = listOf(
            history(id = 100, genre = 10, daysAgo = 14, now = now),
            history(id = 200, genre = 10, daysAgo = 30, now = now),
        )

        val result = PersonalizedRecommendationRanker.rank(candidates, history, now)

        assertEquals(listOf(103L), result.map { it.media.id })
    }

    @Test
    fun fallsBackToGeneralCatalogWhenHistoryIsInsufficient() {
        val general = listOf(
            candidate(id = 1, genres = listOf(10)).media,
            candidate(id = 2, genres = listOf(20), status = SeerrMediaStatus.Available.value).media,
        )

        val result = PersonalizedRecommendationRanker.fallback(general)
        val personalized = PersonalizedRecommendationRanker.rank(
            candidates = general.map { RecommendationCandidate(it) },
            history = emptyList(),
            nowEpochSeconds = 1_767_139_200L,
        )

        assertEquals(listOf(1L), result.map { it.media.id })
        assertEquals(RecommendationReason.GENERAL, result.single().reason)
        assertTrue(personalized.isEmpty())
    }

    @Test
    fun fallbackCanExcludeKnownWatchedTitlesWithoutChangingGeneralOrder() {
        val now = 1_767_139_200L
        val catalog = listOf(
            candidate(id = 1, genres = listOf(10)).media,
            candidate(id = 2, genres = listOf(20)).media,
        )
        val history = listOf(history(id = 1, genre = 10, daysAgo = 3, now = now))

        val result = PersonalizedRecommendationRanker.fallback(catalog, history = history)

        assertEquals(listOf(2L), result.map { it.media.id })
        assertEquals(RecommendationReason.GENERAL, result.single().reason)
    }

    @Test
    fun diversityAvoidsMoreThanTwoConsecutivePrimaryGenresWhenAlternativesExist() {
        val now = 1_767_139_200L
        val candidates = listOf(
            candidate(1, listOf(10)),
            candidate(2, listOf(10)),
            candidate(3, listOf(10)),
            candidate(4, listOf(20)),
        )
        val history = listOf(
            history(id = 101, genre = 10, daysAgo = 14, now = now),
            history(id = 102, genre = 10, daysAgo = 30, now = now),
        )

        val result = PersonalizedRecommendationRanker.rank(candidates, history, now, limit = 4)

        assertTrue(result.take(3).map { it.media.genreIds.first() } != listOf(10, 10, 10))
    }

    @Test
    fun ranksBoundedSyntheticCatalogWithinLatencyBudget() {
        val now = 1_767_139_200L
        val candidates = (1L..500L).map { id ->
            candidate(id, genres = listOf((id % 12).toInt() + 1), imdb = (id % 100).toDouble(), votes = 150)
        }
        val history = (1L..200L).map { id ->
            history(id, genre = (id % 12).toInt() + 1, daysAgo = (id % 180).toInt(), now = now)
        }

        val elapsedMs = measureTimeMillis {
            assertEquals(20, PersonalizedRecommendationRanker.rank(candidates, history, now).size)
        }

        assertTrue(elapsedMs < 1_000L, "Local ranking took ${elapsedMs}ms for 500 candidates and 200 history events")
    }

    private fun candidate(
        id: Long,
        genres: List<Int>,
        imdb: Double? = null,
        votes: Int = 0,
        status: Int = 1,
        requests: List<MediaRequest> = emptyList(),
        status4k: Int? = null,
    ) = RecommendationCandidate(
        media = DiscoverResult(
            id = id,
            mediaType = RequestType.Movie,
            genreIds = genres,
            voteAverage = 7.5,
            voteCount = 500,
            mediaInfo = MediaInfo(status = status, status4k = status4k, requests = requests),
        ),
        imdbScore = imdb,
        imdbVoteCount = votes,
    )

    private fun history(id: Long, genre: Int, daysAgo: Int, now: Long) = RecommendationHistoryItem(
        mediaType = RequestType.Movie,
        tmdbId = id,
        genreIds = setOf(genre),
        viewedAtEpochSeconds = now - daysAgo * 86_400L,
    )
}
