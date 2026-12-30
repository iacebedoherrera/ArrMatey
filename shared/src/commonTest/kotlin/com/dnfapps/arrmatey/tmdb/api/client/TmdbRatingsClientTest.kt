package com.dnfapps.arrmatey.tmdb.api.client

import com.dnfapps.arrmatey.seerr.api.model.RequestType
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class TmdbRatingsClientTest {
    @Test
    fun usesImdbFindAndTypeSpecificChangesEndpointsWithBearerToken() = runTest {
        val requests = mutableListOf<Triple<String, String?, String?>>()
        val mockEngine =
            MockEngine { request ->
                requests +=
                    Triple(
                        request.url.encodedPath,
                        request.url.parameters["external_source"]
                            ?: "${request.url.parameters["start_date"]}:${request.url.parameters["end_date"]}",
                        request.headers[HttpHeaders.Authorization],
                    )
                val responseBody =
                    if (request.url.encodedPath == "/3/find/tt0137523") {
                        """{"movie_results":[{"id":550,"vote_average":8.4,"vote_count":30000}],"person_results":[]}"""
                    } else {
                        """{"changes":[{"key":"vote_count","items":[{"time":"2026-12-29 12:00:00 UTC","action":"updated"}]}]}"""
                    }
                respond(
                    content = responseBody,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        val httpClient =
            HttpClient(mockEngine) {
                install(ContentNegotiation) {
                    json(Json { ignoreUnknownKeys = true })
                }
            }
        val tmdbClient = TmdbRatingsClientImpl(httpClient)

        val findResponse = tmdbClient.findByImdbId("tt0137523", "personal-token")
        val changeResponse =
            tmdbClient.getChanges(
                550,
                RequestType.Movie,
                "personal-token",
                "2026-12-16",
                "2026-12-30",
            )
        tmdbClient.getChanges(
            1396,
            RequestType.Tv,
            "personal-token",
            "2026-12-16",
            "2026-12-30",
        )
        httpClient.close()

        assertEquals(550L, findResponse.movieResults.single().id)
        assertEquals("vote_count", changeResponse.changes.single().key)
        val expectedRequests: List<Triple<String, String?, String?>> =
            listOf(
                Triple("/3/find/tt0137523", "imdb_id", "Bearer personal-token"),
                Triple("/3/movie/550/changes", "2026-12-16:2026-12-30", "Bearer personal-token"),
                Triple("/3/tv/1396/changes", "2026-12-16:2026-12-30", "Bearer personal-token"),
            )
        assertEquals(expectedRequests, requests)
    }
}
