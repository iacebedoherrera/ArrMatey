package com.dnfapps.arrmatey.tmdb.usecase

import com.dnfapps.arrmatey.datastore.PreferencesStore
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.tmdb.model.TmdbRating
import com.dnfapps.arrmatey.tmdb.repository.TmdbRatingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transformLatest

class GetTmdbRatingUseCase(
    private val preferencesStore: PreferencesStore,
    private val repository: TmdbRatingsRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(
        imdbId: String,
        mediaType: RequestType,
    ): Flow<TmdbRating?> =
        preferencesStore.tmdbApiReadAccessToken
            .distinctUntilChanged()
            .transformLatest { accessToken ->
                if (accessToken.isNullOrBlank()) {
                    repository.clearCache()
                    emit(null)
                } else {
                    emit(null)
                    emit(repository.findRating(imdbId, mediaType, accessToken))
                }
            }.catch { emit(null) }
}
