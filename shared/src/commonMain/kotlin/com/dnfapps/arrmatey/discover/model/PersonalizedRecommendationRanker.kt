package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.RequestStatus
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.seerr.api.model.SeerrMediaStatus
import kotlin.math.log10
import kotlin.math.pow

object PersonalizedRecommendationRanker {
    const val MIN_HISTORY_ITEMS = 2
    const val DEFAULT_LIMIT = 20
    private const val RECENCY_HALF_LIFE_DAYS = 90.0
    private const val DIVERSITY_PENALTY = 20.0

    private data class Scorecard(
        val candidate: RecommendationCandidate,
        val genreAffinity: Double,
        val personAffinity: Double,
        val recencyAffinity: Double,
        val qualityAffinity: Double,
        val score: Double,
    )

    fun rank(
        candidates: List<RecommendationCandidate>,
        history: List<RecommendationHistoryItem>,
        nowEpochSeconds: Long,
        limit: Int = DEFAULT_LIMIT,
    ): List<PersonalizedRecommendation> {
        if (limit <= 0) return emptyList()
        val validHistory = history
            .filter { it.tmdbId > 0 && it.mediaType != RequestType.Person && it.viewedAtEpochSeconds >= 0 }
            .distinctBy { it.mediaType to it.tmdbId }
        if (validHistory.size < MIN_HISTORY_ITEMS || validHistory.none { it.genreIds.isNotEmpty() || it.personIds.isNotEmpty() }) {
            return emptyList()
        }

        val eligibleCandidates = candidates
            .filter {
                it.media.id > 0 &&
                    it.media.mediaType != RequestType.Person &&
                    !isAvailable(it.media) &&
                    !hasActiveRequest(it.media)
            }
            .distinctBy { it.media.mediaType to it.media.id }
        val watchedIds = validHistory.mapTo(mutableSetOf()) { it.mediaType to it.tmdbId }
        val unseenCandidates = eligibleCandidates.filterNot { (it.media.mediaType to it.media.id) in watchedIds }
        val genreCounts = validHistory.flatMap { it.genreIds }.groupingBy { it }.eachCount()
        val maxGenreCount = genreCounts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val personCounts = validHistory.flatMap { it.personIds }.groupingBy { it }.eachCount()
        val maxPersonCount = personCounts.values.maxOrNull()?.coerceAtLeast(1) ?: 1

        val scorecards = unseenCandidates.map { candidate ->
            val candidateGenres = candidate.media.genreIds.toSet()
            val candidatePeople = candidate.personIds.filter { it > 0 }.toSet()
            val genreAffinity = if (candidateGenres.isEmpty()) {
                0.5
            } else {
                candidateGenres.map { genreCounts[it]?.div(maxGenreCount.toDouble()) ?: 0.0 }.average()
            }
            val profilePeople = personCounts.keys
            val personAffinity = if (candidatePeople.isEmpty() || profilePeople.isEmpty()) {
                0.5
            } else {
                candidatePeople.map { personCounts[it]?.div(maxPersonCount.toDouble()) ?: 0.0 }.average()
            }
            val recencyAffinity = recencyAffinity(candidateGenres, candidatePeople, validHistory, nowEpochSeconds)
            val qualityAffinity = qualityAffinity(candidate)
            Scorecard(
                candidate = candidate,
                genreAffinity = genreAffinity,
                personAffinity = personAffinity,
                recencyAffinity = recencyAffinity,
                qualityAffinity = qualityAffinity,
                score = 100.0 * (
                    0.40 * genreAffinity +
                        0.25 * personAffinity +
                        0.20 * recencyAffinity +
                        0.15 * qualityAffinity
                    ),
            )
        }
        return diversify(scorecards, limit)
    }

    fun fallback(
        candidates: List<DiscoverResult>,
        limit: Int = DEFAULT_LIMIT,
        history: List<RecommendationHistoryItem> = emptyList(),
    ): List<PersonalizedRecommendation> {
        if (limit <= 0) return emptyList()
        val watchedIds = history.mapTo(mutableSetOf()) { it.mediaType to it.tmdbId }
        return candidates
            .filter {
                it.id > 0 &&
                    it.mediaType != RequestType.Person &&
                    !isAvailable(it) &&
                    !hasActiveRequest(it) &&
                    (it.mediaType to it.id) !in watchedIds
            }
            .distinctBy { it.mediaType to it.id }
            .take(limit)
            .map { PersonalizedRecommendation(it, score = 0.0, reason = RecommendationReason.GENERAL) }
    }

    private fun qualityAffinity(candidate: RecommendationCandidate): Double {
        val imdbScore = candidate.imdbScore?.takeIf { it.isFinite() && it in 0.0..100.0 }
        if (imdbScore != null) {
            return confidenceAdjusted(imdbScore / 100.0, candidate.imdbVoteCount ?: 0)
        }
        val tmdbScore = candidate.media.voteAverage.takeIf { it.isFinite() && it in 0.0..10.0 }
        if (tmdbScore != null && candidate.media.voteCount > 0) {
            return confidenceAdjusted(tmdbScore / 10.0, candidate.media.voteCount)
        }
        return 0.5
    }

    private fun confidenceAdjusted(score: Double, voteCount: Int): Double {
        val confidence = (log10(voteCount.coerceAtLeast(0) + 1.0) / 2.0).coerceIn(0.0, 1.0)
        return 0.5 + (score.coerceIn(0.0, 1.0) - 0.5) * confidence
    }

    private fun recencyAffinity(
        candidateGenres: Set<Int>,
        candidatePeople: Set<Long>,
        history: List<RecommendationHistoryItem>,
        nowEpochSeconds: Long,
    ): Double {
        var weightedOverlap = 0.0
        var totalWeight = 0.0
        history.forEach { event ->
            val ageDays = ((nowEpochSeconds - event.viewedAtEpochSeconds).coerceAtLeast(0L) / 86_400.0)
            val weight = 0.5.pow(ageDays / RECENCY_HALF_LIFE_DAYS)
            val overlaps = buildList {
                if (candidateGenres.isNotEmpty() && event.genreIds.isNotEmpty()) {
                    add(jaccard(candidateGenres, event.genreIds))
                }
                if (candidatePeople.isNotEmpty() && event.personIds.isNotEmpty()) {
                    add(jaccard(candidatePeople, event.personIds))
                }
            }
            val eventAffinity = overlaps.averageOrNeutral()
            weightedOverlap += eventAffinity * weight
            totalWeight += weight
        }
        return if (totalWeight == 0.0) 0.5 else weightedOverlap / totalWeight
    }

    private fun diversify(
        scorecards: List<Scorecard>,
        limit: Int,
    ): List<PersonalizedRecommendation> {
        val remaining = scorecards.toMutableList()
        val selected = mutableListOf<Scorecard>()
        while (remaining.isNotEmpty() && selected.size < limit) {
            val lastTwoPrimaryGenres = selected.takeLast(2).map { it.candidate.media.genreIds.firstOrNull() }
            val mustChangePrimaryGenre = lastTwoPrimaryGenres.size == 2 &&
                lastTwoPrimaryGenres.first() != null &&
                lastTwoPrimaryGenres.first() == lastTwoPrimaryGenres.last()
            val alternatives = if (mustChangePrimaryGenre) {
                remaining.filter { it.candidate.media.genreIds.firstOrNull() != lastTwoPrimaryGenres.last() }
            } else {
                emptyList()
            }
            val choices = alternatives.ifEmpty { remaining }
            val best = choices.minWithOrNull(
                compareByDescending<Scorecard> { card ->
                    val maxSimilarity = selected.maxOfOrNull { selectedCard ->
                        jaccard(card.candidate.media.genreIds.toSet(), selectedCard.candidate.media.genreIds.toSet())
                    } ?: 0.0
                    card.score - DIVERSITY_PENALTY * maxSimilarity
                }.thenBy { it.candidate.media.mediaType.name }
                    .thenBy { it.candidate.media.id },
            ) ?: break
            selected += best
            remaining.remove(best)
        }

        return selected.map { card ->
            val reason = when {
                card.personAffinity > 0.5 -> RecommendationReason.PEOPLE
                card.genreAffinity >= 0.5 -> RecommendationReason.GENRE
                card.recencyAffinity >= 0.5 -> RecommendationReason.RECENT
                card.qualityAffinity >= 0.7 -> RecommendationReason.RATING
                else -> RecommendationReason.MATCH
            }
            PersonalizedRecommendation(card.candidate.media, card.score, reason)
        }
    }

    private fun hasActiveRequest(item: DiscoverResult): Boolean {
        val mediaInfo = item.mediaInfo ?: return false
        val activeRequest = mediaInfo.requests.any { request ->
            request.status == RequestStatus.Pending.value || request.status == RequestStatus.Approved.value
        }
        return activeRequest ||
            mediaInfo.status == SeerrMediaStatus.Processing.value ||
            mediaInfo.status4k == SeerrMediaStatus.Processing.value
    }

    private fun isAvailable(item: DiscoverResult): Boolean = item.isAvailableInLibrary ||
            item.mediaInfo?.status4k == SeerrMediaStatus.PartiallyAvailable.value ||
            item.mediaInfo?.status4k == SeerrMediaStatus.Available.value

    private fun <T> jaccard(first: Set<T>, second: Set<T>): Double {
        if (first.isEmpty() || second.isEmpty()) return 0.0
        val union = first + second
        return first.intersect(second).size.toDouble() / union.size
    }

    private fun List<Double>.averageOrNeutral(): Double = if (isEmpty()) 0.5 else average()
}
