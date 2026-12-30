package com.dnfapps.arrmatey.tmdb.api.client

import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.tmdb.api.model.TmdbChangesResponse
import com.dnfapps.arrmatey.tmdb.api.model.TmdbFindResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.parameter

interface TmdbRatingsClient {
    suspend fun findByImdbId(
        imdbId: String,
        accessToken: String,
    ): TmdbFindResponse

    suspend fun getChanges(
        tmdbId: Long,
        mediaType: RequestType,
        accessToken: String,
        startDate: String,
        endDate: String,
    ): TmdbChangesResponse
}

class TmdbRatingsClientImpl(
    private val httpClient: HttpClient,
) : TmdbRatingsClient {
    override suspend fun findByImdbId(
        imdbId: String,
        accessToken: String,
    ): TmdbFindResponse =
        httpClient
            .get("https://api.themoviedb.org/3/find/$imdbId") {
                parameter("external_source", "imdb_id")
                bearerAuth(accessToken)
            }.body()

    override suspend fun getChanges(
        tmdbId: Long,
        mediaType: RequestType,
        accessToken: String,
        startDate: String,
        endDate: String,
    ): TmdbChangesResponse {
        val mediaPath = if (mediaType == RequestType.Movie) "movie" else "tv"
        return httpClient
            .get("https://api.themoviedb.org/3/$mediaPath/$tmdbId/changes") {
                parameter("start_date", startDate)
                parameter("end_date", endDate)
                bearerAuth(accessToken)
            }.body()
    }
}
