package com.dnfapps.arrmatey.seerr.api.client

import com.dnfapps.arrmatey.database.EncryptedString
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
