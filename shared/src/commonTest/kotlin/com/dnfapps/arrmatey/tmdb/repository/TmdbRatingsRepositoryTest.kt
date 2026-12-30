package com.dnfapps.arrmatey.tmdb.repository

import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.tmdb.api.client.TmdbRatingsClient
import com.dnfapps.arrmatey.tmdb.api.model.TmdbChangesResponse
import com.dnfapps.arrmatey.tmdb.api.model.TmdbFieldChange
import com.dnfapps.arrmatey.tmdb.api.model.TmdbFieldChangeItem
import com.dnfapps.arrmatey.tmdb.api.model.TmdbFindResponse
import com.dnfapps.arrmatey.tmdb.api.model.TmdbFindResult
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class TmdbRatingsRepositoryTest {
    @Test
    fun knownMovieImdbIdSelectsMovieAndReturnsTmdbMetrics() = runTest {
        val client =
            FakeTmdbRatingsClient(
                response =
                    TmdbFindResponse(
                        movieResults =
                            listOf(
                                TmdbFindResult(
                                    id = 550,
                                    voteAverage = 8.433,
                                    voteCount = 31_000,
                                    releaseDate = "1999-10-15",
                                ),
                            ),
                        tvResults = listOf(TmdbFindResult(id = 1234, voteAverage = 2.0, voteCount = 1)),
                    ),
                changesResponse =
                    TmdbChangesResponse(
                        changes =
                            listOf(
                                TmdbFieldChange("vote_average", listOf(TmdbFieldChangeItem("2026-12-28 09:00:00 UTC"))),
                                TmdbFieldChange("overview", listOf(TmdbFieldChangeItem("2026-12-30 10:00:00 UTC"))),
                                TmdbFieldChange("vote_count", listOf(TmdbFieldChangeItem("2026-12-29 12:00:00 UTC"))),
                            ),
                    ),
            )
        val fetchedAt = Instant.parse("2026-12-30T12:00:00Z")
        val repository = TmdbRatingsRepository(client) { fetchedAt }

        val result = repository.findRating("tt0137523", RequestType.Movie, "personal-token")

        assertNotNull(result)
        assertEquals(550L, result.tmdbId)
        assertEquals(8.433, result.score)
        assertEquals(31_000, result.voteCount)
        assertEquals("1999-10-15", result.mediaDate)
        assertEquals("2026-12-29", result.sourceUpdatedAt)
        assertEquals(fetchedAt, result.fetchedAt)
        assertEquals(listOf("tt0137523" to "personal-token"), client.requests)
        assertEquals(listOf(550L to ("2026-12-16" to "2026-12-30")), client.changeRequests)
    }

    @Test
    fun knownTvImdbIdSelectsTvResult() = runTest {
        val client =
            FakeTmdbRatingsClient(
                response =
                    TmdbFindResponse(
                        movieResults = listOf(TmdbFindResult(id = 100, voteAverage = 5.0, voteCount = 2)),
                        tvResults =
                            listOf(
                                TmdbFindResult(
                                    id = 1396,
                                    voteAverage = 8.9,
                                    voteCount = 12_000,
                                    firstAirDate = "2008-01-20",
                                ),
                            ),
                    ),
            )
        val repository = TmdbRatingsRepository(client) { Instant.parse("2026-12-30T12:00:00Z") }

        val result = repository.findRating("tt0903747", RequestType.Tv, "personal-token")

        assertNotNull(result)
        assertEquals(1396L, result.tmdbId)
        assertEquals(8.9, result.score)
        assertEquals(12_000, result.voteCount)
        assertEquals("2008-01-20", result.mediaDate)
    }

    @Test
    fun ambiguousResultsOfExpectedTypeAreOmitted() = runTest {
        val client =
            FakeTmdbRatingsClient(
                response =
                    TmdbFindResponse(
                        movieResults =
                            listOf(
                                TmdbFindResult(id = 550, voteAverage = 8.4, voteCount = 30_000),
                                TmdbFindResult(id = 551, voteAverage = 7.0, voteCount = 100),
                            ),
                        tvResults = listOf(TmdbFindResult(id = 1396, voteAverage = 8.9, voteCount = 12_000)),
                    ),
            )
        val repository = TmdbRatingsRepository(client)

        assertNull(repository.findRating("tt0137523", RequestType.Movie, "personal-token"))
        assertEquals(1, client.requests.size)
    }

    @Test
    fun invalidIdMissingMatchAndMissingTokenDoNotCallTmdb() = runTest {
        val client = FakeTmdbRatingsClient(response = TmdbFindResponse())
        val repository = TmdbRatingsRepository(client)

        assertNull(repository.findRating("550", RequestType.Movie, "personal-token"))
        assertNull(repository.findRating("tt0000000", RequestType.Movie, " "))
        assertNull(repository.findRating("tt0000000", RequestType.Movie, "personal-token"))
        assertEquals(0, client.requests.size)
    }

    @Test
    fun repeatLookupUsesCacheUntilTwentyFourHoursThenSynchronizesAgain() = runTest {
        val client =
            FakeTmdbRatingsClient(
                response =
                    TmdbFindResponse(
                        movieResults =
                            listOf(TmdbFindResult(id = 550, voteAverage = 8.4, voteCount = 30_000)),
                    ),
            )
        var currentTime = Instant.parse("2026-12-30T12:00:00Z")
        val repository = TmdbRatingsRepository(client) { currentTime }

        repository.findRating("tt0137523", RequestType.Movie, "personal-token")
        currentTime += 23.hours
        repository.findRating("tt0137523", RequestType.Movie, "personal-token")
        assertEquals(1, client.requests.size)

        client.response =
            TmdbFindResponse(
                movieResults =
                    listOf(TmdbFindResult(id = 550, voteAverage = 8.6, voteCount = 31_000)),
            )
        currentTime += 2.hours
        val refreshed = repository.findRating("tt0137523", RequestType.Movie, "personal-token")
        assertEquals(2, client.requests.size)
        assertEquals(8.6, refreshed?.score)
    }

    @Test
    fun changingAccessTokenInvalidatesCachedResult() = runTest {
        val client =
            FakeTmdbRatingsClient(
                response =
                    TmdbFindResponse(
                        movieResults =
                            listOf(TmdbFindResult(id = 550, voteAverage = 8.4, voteCount = 30_000)),
                    ),
            )
        val repository = TmdbRatingsRepository(client)

        repository.findRating("tt0137523", RequestType.Movie, "first-token")
        client.response =
            TmdbFindResponse(
                movieResults =
                    listOf(TmdbFindResult(id = 550, voteAverage = 8.6, voteCount = 31_000)),
            )
        val refreshed = repository.findRating("tt0137523", RequestType.Movie, "second-token")

        assertEquals(2, client.requests.size)
        assertEquals(8.6, refreshed?.score)
    }

    @Test
    fun missingRatingFieldChangeDateFallsBackToFetchDate() = runTest {
        val client =
            FakeTmdbRatingsClient(
                response =
                    TmdbFindResponse(
                        movieResults =
                            listOf(TmdbFindResult(id = 550, voteAverage = 8.4, voteCount = 30_000)),
                    ),
                changesResponse =
                    TmdbChangesResponse(
                        changes =
                            listOf(
                                TmdbFieldChange(
                                    "overview",
                                    listOf(TmdbFieldChangeItem("2026-12-29 12:00:00 UTC")),
                                ),
                            ),
                    ),
            )
        val repository = TmdbRatingsRepository(client) { Instant.parse("2026-12-30T12:00:00Z") }

        val result = repository.findRating("tt0137523", RequestType.Movie, "personal-token")

        assertNotNull(result)
        assertNull(result.sourceUpdatedAt)
        assertEquals(1, client.changeRequests.size)
    }

    @Test
    fun changeHistoryFailureDoesNotDiscardRatingMetrics() = runTest {
        val client =
            FakeTmdbRatingsClient(
                response =
                    TmdbFindResponse(
                        movieResults =
                            listOf(TmdbFindResult(id = 550, voteAverage = 8.4, voteCount = 30_000)),
                    ),
                shouldFailChanges = true,
            )
        val repository = TmdbRatingsRepository(client)

        val result = repository.findRating("tt0137523", RequestType.Movie, "personal-token")

        assertNotNull(result)
        assertEquals(8.4, result.score)
        assertNull(result.sourceUpdatedAt)
    }

    @Test
    fun failedRequestCanBeRetriedWithoutWaitingForNegativeCache() = runTest {
        val client =
            FakeTmdbRatingsClient(
                response =
                    TmdbFindResponse(
                        movieResults =
                            listOf(TmdbFindResult(id = 550, voteAverage = 8.4, voteCount = 30_000)),
                    ),
                shouldFail = true,
            )
        val repository = TmdbRatingsRepository(client)

        assertNull(repository.findRating("tt0137523", RequestType.Movie, "personal-token"))
        client.shouldFail = false
        assertNotNull(repository.findRating("tt0137523", RequestType.Movie, "personal-token"))
        assertEquals(2, client.requests.size)
    }

    private class FakeTmdbRatingsClient(
        var response: TmdbFindResponse,
        var changesResponse: TmdbChangesResponse = TmdbChangesResponse(),
        var shouldFail: Boolean = false,
        var shouldFailChanges: Boolean = false,
    ) : TmdbRatingsClient {
        val requests = mutableListOf<Pair<String, String>>()
        val changeRequests = mutableListOf<Pair<Long, Pair<String, String>>>()

        override suspend fun findByImdbId(
            imdbId: String,
            accessToken: String,
        ): TmdbFindResponse {
            requests += imdbId to accessToken
            if (shouldFail) throw IllegalStateException("TMDB request failed")
            return response
        }

        override suspend fun getChanges(
            tmdbId: Long,
            mediaType: RequestType,
            accessToken: String,
            startDate: String,
            endDate: String,
        ): TmdbChangesResponse {
            changeRequests += tmdbId to (startDate to endDate)
            if (shouldFailChanges) throw IllegalStateException("TMDB changes request failed")
            return changesResponse
        }
    }
}
