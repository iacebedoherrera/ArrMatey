package com.dnfapps.arrmatey.tmdb.model

import kotlin.time.Instant

data class TmdbRating(
    val tmdbId: Long,
    val score: Double?,
    val voteCount: Int?,
    val mediaDate: String?,
    val sourceUpdatedAt: String? = null,
    val fetchedAt: Instant,
)
