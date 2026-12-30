package com.dnfapps.arrmatey.seerr.api.client

import com.dnfapps.arrmatey.database.EncryptedString
import com.dnfapps.arrmatey.discover.model.DiscoverCatalogQuery
import com.dnfapps.arrmatey.discover.model.DiscoverSortBy
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.instances.model.InstanceType
import com.dnfapps.arrmatey.instances.model.SeerrAuthType
import com.dnfapps.arrmatey.model.AppLanguage
import com.dnfapps.arrmatey.model.AppLanguageLocalization
import com.dnfapps.networking.NetworkResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SeerrClientLocalizationTest {
    private val instance =
        Instance(
            id = 1,
            label = "Test Seerr",
            url = "http://localhost:5055",
            apiKey = EncryptedString("test-api-key"),
            type = InstanceType.Seerr,
            seerrAuthType = SeerrAuthType.ApiKey,
            enabled = true,
        )

    @Test
    fun localizedMetadataRequestsUseTheRequestedLanguage() = runTest {
        withAppLanguage(AppLanguage.SpanishEs) {
            val requests = mutableListOf<Pair<String, String?>>()
            val mockEngine = MockEngine { request ->
                requests += request.url.encodedPath to request.url.parameters["language"]
                val responseBody =
                    when (request.url.encodedPath) {
                        "/api/v1/genres/movie", "/api/v1/genres/tv" -> "[]"
                        "/api/v1/movie/101" -> """{"id":101,"title":"Título"}"""
                        "/api/v1/tv/202/season/1" ->
                            """
                            {"id":303,"seasonNumber":1,"name":"Temporada 1","episodes":[]}
                            """.trimIndent()
                        "/api/v1/tv/202" -> """{"id":202,"name":"Serie"}"""
                        else -> """{"page":1,"totalPages":1,"totalResults":0,"results":[]}"""
                    }
                respond(
                    content = responseBody,
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type", "application/json"),
                )
            }
            val client =
                SeerrClientImpl(
                    instance,
                    HttpClient(mockEngine) {
                        install(ContentNegotiation) {
                            json(Json { ignoreUnknownKeys = true })
                        }
                    },
                )

            assertTrue(client.getTrending() is NetworkResult.Success)
            assertTrue(client.getDiscoverMovies() is NetworkResult.Success)
            assertTrue(client.getUpcomingMovies() is NetworkResult.Success)
            assertTrue(client.getDiscoverTv() is NetworkResult.Success)
            assertTrue(client.getUpcomingTv() is NetworkResult.Success)
            assertTrue(client.search("arr matey") is NetworkResult.Success)
            assertTrue(client.getMovieGenres() is NetworkResult.Success)
            assertTrue(client.getTvGenres() is NetworkResult.Success)
            assertTrue(client.getMovieDetails(101) is NetworkResult.Success)
            assertTrue(client.getMovieRecommendations(101) is NetworkResult.Success)
            assertTrue(client.getMovieSimilar(101) is NetworkResult.Success)
            assertTrue(client.getTvDetails(202) is NetworkResult.Success)
            assertTrue(client.getTvRecommendations(202) is NetworkResult.Success)
            assertTrue(client.getTvSimilar(202) is NetworkResult.Success)
            assertTrue(client.getSeasonDetails(202, 1) is NetworkResult.Success)

            assertEquals("es-ES", requests.first { it.first == "/api/v1/discover/trending" }.second)
            assertEquals(null, requests.first { it.first == "/api/v1/discover/movies" }.second)
            assertEquals("es-ES", requests.first { it.first == "/api/v1/discover/movies/upcoming" }.second)
            assertEquals(null, requests.first { it.first == "/api/v1/discover/tv" }.second)
            assertEquals("es-ES", requests.first { it.first == "/api/v1/discover/tv/upcoming" }.second)
            assertEquals("es-ES", requests.first { it.first == "/api/v1/search" }.second)
            assertEquals("es-ES", requests.first { it.first == "/api/v1/genres/movie" }.second)

            AppLanguageLocalization.apply(AppLanguage.English)
            assertTrue(client.getMovieDetails(101) is NetworkResult.Success)
            assertTrue(client.getMovieDetails(101, language = "en-GB") is NetworkResult.Success)

            assertEquals("en-US", requests[requests.lastIndex - 1].second)
            assertEquals("en-GB", requests.last().second)
        }
    }

    @Test
    fun discoverCatalogFiltersAreSentToSeerrWithoutPresentationLanguage() = runTest {
        val requests = mutableListOf<Map<String, String?>>()
        val mockEngine = MockEngine { request ->
            requests +=
                mapOf(
                    "path" to request.url.encodedPath,
                    "page" to request.url.parameters["page"],
                    "genre" to request.url.parameters["genre"],
                    "movieDateFrom" to request.url.parameters["primaryReleaseDateGte"],
                    "movieDateTo" to request.url.parameters["primaryReleaseDateLte"],
                    "tvDateFrom" to request.url.parameters["firstAirDateGte"],
                    "tvDateTo" to request.url.parameters["firstAirDateLte"],
                    "sortBy" to request.url.parameters["sortBy"],
                    "voteCountGte" to request.url.parameters["voteCountGte"],
                    "language" to request.url.parameters["language"],
                )
            respond(
                content = """{"page":1,"totalPages":1,"totalResults":0,"results":[]}""",
                status = HttpStatusCode.OK,
                headers = headersOf("Content-Type", "application/json"),
            )
        }
        val client =
            SeerrClientImpl(
                instance,
                HttpClient(mockEngine) {
                    install(ContentNegotiation) {
                        json(Json { ignoreUnknownKeys = true })
                    }
                },
            )
        val query = DiscoverCatalogQuery(genreId = 28, year = 2026, sortBy = DiscoverSortBy.RATING)

        assertTrue(client.getDiscoverMovies(page = 2, query = query) is NetworkResult.Success)
        assertTrue(client.getDiscoverTv(page = 3, query = query) is NetworkResult.Success)

        assertEquals(
            mapOf(
                "path" to "/api/v1/discover/movies",
                "page" to "2",
                "genre" to "28",
                "movieDateFrom" to "2026-01-01",
                "movieDateTo" to "2026-12-31",
                "tvDateFrom" to null,
                "tvDateTo" to null,
                "sortBy" to "vote_average.desc",
                "voteCountGte" to "100",
                "language" to null,
            ),
            requests[0],
        )
        assertEquals(
            mapOf(
                "path" to "/api/v1/discover/tv",
                "page" to "3",
                "genre" to "28",
                "movieDateFrom" to null,
                "movieDateTo" to null,
                "tvDateFrom" to "2026-01-01",
                "tvDateTo" to "2026-12-31",
                "sortBy" to "vote_average.desc",
                "voteCountGte" to "100",
                "language" to null,
            ),
            requests[1],
        )
    }

    @Test
    fun invalidDiscoverPageIsRejectedBeforeAnHttpRequest() = runTest {
        var requestSent = false
        val client =
            SeerrClientImpl(
                instance,
                HttpClient(
                    MockEngine {
                        requestSent = true
                        respond(
                            content = """{"page":1,"totalPages":1,"totalResults":0,"results":[]}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf("Content-Type", "application/json"),
                        )
                    },
                ) {
                    install(ContentNegotiation) {
                        json(Json { ignoreUnknownKeys = true })
                    }
                },
            )

        val result = client.getDiscoverMovies(page = 501)

        assertTrue(result is NetworkResult.Error)
        assertFalse(requestSent)
    }

    private suspend fun withAppLanguage(
        language: AppLanguage,
        block: suspend () -> Unit,
    ) {
        val originalLanguage = AppLanguageLocalization.currentLanguage
        try {
            AppLanguageLocalization.apply(language)
            block()
        } finally {
            AppLanguageLocalization.apply(originalLanguage)
        }
    }
}
