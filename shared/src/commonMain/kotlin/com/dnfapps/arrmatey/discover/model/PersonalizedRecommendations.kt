package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.RequestType

data class RecommendationHistoryItem(
    val mediaType: RequestType,
    val tmdbId: Long,
    val genreIds: Set<Int>,
    val viewedAtEpochSeconds: Long,
    val personIds: Set<Long> = emptySet(),
)

data class RecommendationCandidate(
    val media: DiscoverResult,
    val imdbScore: Double? = null,
    val imdbVoteCount: Int? = null,
    val personIds: Set<Long> = emptySet(),
)

internal fun applyImdbRatingsToCandidates(
    candidates: List<DiscoverResult>,
    ratings: Map<Pair<RequestType, Long>, Pair<Double?, Int?>>,
): List<RecommendationCandidate> = candidates.map { media ->
    val rating = ratings[media.mediaType to media.id]
    RecommendationCandidate(
        media = media,
        imdbScore = rating?.first,
        imdbVoteCount = rating?.second,
    )
}

enum class RecommendationReason {
    GENRE,
    PEOPLE,
    RECENT,
    RATING,
    MATCH,
    GENERAL,
}

data class PersonalizedRecommendation(
    val media: DiscoverResult,
    val score: Double,
    val reason: RecommendationReason,
)

enum class RecommendationFallbackReason {
    CONSENT_REQUIRED,
    IDENTITY_UNVERIFIED,
    HISTORY_UNAVAILABLE,
    INSUFFICIENT_HISTORY,
    GENERAL_CATALOG,
}

data class PersonalizedRecommendationsState(
    val items: List<PersonalizedRecommendation> = emptyList(),
    val isLoading: Boolean = false,
    val isPersonalized: Boolean = false,
    val profileDisplayName: String? = null,
    val profileAccountId: Long? = null,
    val consentEnabled: Boolean = false,
    val canEnableConsent: Boolean = false,
    val fallbackReason: RecommendationFallbackReason = RecommendationFallbackReason.GENERAL_CATALOG,
)
