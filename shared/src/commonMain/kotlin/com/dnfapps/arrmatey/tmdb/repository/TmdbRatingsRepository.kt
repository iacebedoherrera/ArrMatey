package com.dnfapps.arrmatey.tmdb.repository

import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.tmdb.api.client.TmdbRatingsClient
import com.dnfapps.arrmatey.tmdb.api.model.TmdbChangesResponse
import com.dnfapps.arrmatey.tmdb.model.TmdbRating
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private val TMDB_RATING_CACHE_TTL = 24.hours
private val TMDB_MISSING_CACHE_TTL = 15.minutes
private val IMDB_ID_PATTERN = Regex("^tt\\d+$")
private val DATE_PATTERN = Regex("^\\d{4}-\\d{2}-\\d{2}$")
private val RATING_CHANGE_KEYS = setOf("vote_average", "vote_count")

private data class TmdbRatingCacheKey(
    val mediaType: RequestType,
    val imdbId: String,
)

private data class CachedTmdbRating(
    val value: TmdbRating?,
    val cachedAt: Instant,
    val ttl: kotlin.time.Duration,
) {
    fun isFreshAt(now: Instant): Boolean = now >= cachedAt && now - cachedAt < ttl
}

class TmdbRatingsRepository(
    private val client: TmdbRatingsClient,
    private val now: () -> Instant = { Clock.System.now() },
) {
    private val mutex = Mutex()
    private val cache = mutableMapOf<TmdbRatingCacheKey, CachedTmdbRating>()
    private var activeAccessToken: String? = null

    suspend fun clearCache() {
        mutex.withLock {
            cache.clear()
            activeAccessToken = null
        }
    }

    suspend fun findRating(
        imdbId: String?,
        mediaType: RequestType,
        accessToken: String?,
        forceRefresh: Boolean = false,
    ): TmdbRating? {
        val normalizedId = imdbId?.trim()?.takeIf(IMDB_ID_PATTERN::matches) ?: return null
        if (mediaType != RequestType.Movie && mediaType != RequestType.Tv) return null
        val normalizedToken = accessToken?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val key = TmdbRatingCacheKey(mediaType, normalizedId)

        return mutex.withLock {
            val currentTime = now()
            if (activeAccessToken != null && activeAccessToken != normalizedToken) {
                cache.clear()
            }
            activeAccessToken = normalizedToken
            if (!forceRefresh) {
                cache[key]?.takeIf { it.isFreshAt(currentTime) }?.let { return@withLock it.value }
            }

            var requestSucceeded = false
            val result =
                try {
                    val response = client.findByImdbId(normalizedId, normalizedToken)
                    requestSucceeded = true
                    val matches =
                        when (mediaType) {
                            RequestType.Movie -> response.movieResults
                            RequestType.Tv -> response.tvResults
                            RequestType.Person -> emptyList()
                        }.filter { it.id != null && it.id > 0 }

                    if (matches.size != 1) {
                        null
                    } else {
                        val candidate = matches.single()
                        val score = candidate.voteAverage?.takeIf { it.isFinite() && it > 0.0 && it <= 10.0 }
                        val votes = candidate.voteCount?.takeIf { it > 0 }
                        if (score == null && votes == null) {
                            null
                        } else {
                            val tmdbId = requireNotNull(candidate.id)
                            val sourceUpdatedAt =
                                try {
                                    val startDate = (currentTime - 14.days).toString().substringBefore('T')
                                    val endDate = currentTime.toString().substringBefore('T')
                                    client
                                        .getChanges(tmdbId, mediaType, normalizedToken, startDate, endDate)
                                        .latestRatingChangeDate()
                                } catch (cause: Throwable) {
                                    if (cause is CancellationException) throw cause
                                    null
                                }
                            TmdbRating(
                                tmdbId = tmdbId,
                                score = score,
                                voteCount = votes,
                                mediaDate =
                                    when (mediaType) {
                                        RequestType.Movie -> candidate.releaseDate
                                        RequestType.Tv -> candidate.firstAirDate
                                        RequestType.Person -> null
                                    }?.takeIf { it.isNotBlank() },
                                sourceUpdatedAt = sourceUpdatedAt,
                                fetchedAt = currentTime,
                            )
                        }
                    }
                } catch (cause: Throwable) {
                    if (cause is CancellationException) throw cause
                    null
                }

            if (requestSucceeded) {
                cache[key] =
                    CachedTmdbRating(
                        value = result,
                        cachedAt = currentTime,
                        ttl = if (result == null) TMDB_MISSING_CACHE_TTL else TMDB_RATING_CACHE_TTL,
                    )
            }
            cache.entries.removeAll { !it.value.isFreshAt(currentTime) }
            result
        }
    }
}

private fun TmdbChangesResponse.latestRatingChangeDate(): String? =
    changes
        .asSequence()
        .filter { it.key in RATING_CHANGE_KEYS }
        .flatMap { it.items.asSequence() }
        .mapNotNull { it.time?.take(10)?.takeIf(DATE_PATTERN::matches) }
        .maxOrNull()
