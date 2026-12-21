package com.dnfapps.arrmatey.instances.repository

import com.dnfapps.arrmatey.database.EncryptedString
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.instances.model.InstanceType
import com.dnfapps.arrmatey.instances.model.SeerrAuthType
import com.dnfapps.arrmatey.model.AppLanguage
import com.dnfapps.arrmatey.model.AppLanguageLocalization
import com.dnfapps.arrmatey.seerr.api.model.RequestMediaDetails
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.seerr.api.model.Season
import com.dnfapps.networking.NetworkResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.AcceptAllCookiesStorage
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

class SeerrInstanceRepositoryTest {
    private val fakeInstance =
        Instance(
            id = 1,
            label = "Test Seerr",
            url = "http://localhost:5055",
            apiKey = EncryptedString("test-api-key"),
            type = InstanceType.Seerr,
            seerrAuthType = SeerrAuthType.ApiKey,
            enabled = true,
        )

    private fun httpClient(mockEngine: MockEngine) = HttpClient(mockEngine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                },
            )
        }
        install(HttpCookies) {
            storage = AcceptAllCookiesStorage()
        }
    }

    @Test
    fun testGetLoggedInUser() = runTest {
        val mockEngine = MockEngine { _ ->
            respond(
                content = """{"id": 1, "displayName": "Admin", "email": "admin@test.com", "permissions": 0, "userType": 1}""",
                status = HttpStatusCode.OK,
                headers = headersOf("Content-Type", "application/json"),
            )
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))

        repository.getLoggedInUser()

        assertNotNull(repository.loggedInUser.value)
        assertEquals(1, repository.loggedInUser.value?.id)
        assertEquals("Admin", repository.loggedInUser.value?.displayName)
    }

    @Test
    fun testLoginLocal() = runTest {
        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/local" -> respond(
                    content = """{"id": 42, "displayName": "Local User", "email": "user@test.com", "permissions": 32, "userType": 1}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        "Content-Type" to listOf("application/json"),
                        "Set-Cookie" to listOf("connect.sid=s%3Alocal-session-cookie; Path=/; HttpOnly"),
                    ),
                )
                "/api/v1/auth/me" -> respond(
                    content = """{"id": 42, "displayName": "Local User", "email": "user@test.com", "permissions": 32, "userType": 1}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type" to listOf("application/json")),
                )
                else -> error("Unexpected url: ${request.url.encodedPath}")
            }
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))

        val result = repository.loginLocal("user@test.com", "secret")
        assertTrue(result is NetworkResult.Success)
        assertEquals(42, result.data.user.id)
        assertEquals("Local User", result.data.user.displayName)
        assertEquals("s%3Alocal-session-cookie", result.data.sessionToken)
        assertEquals(42, repository.loggedInUser.value?.id)
    }

    @Test
    fun testLoginPlex() = runTest {
        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/plex" -> respond(
                    content = """{"id": 99, "displayName": "Plex User", "plexUsername": "plex_master", "permissions": 32, "userType": 2}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        "Content-Type" to listOf("application/json"),
                        "Set-Cookie" to listOf("connect.sid=s%3Aplex-session-cookie; Path=/; HttpOnly"),
                    ),
                )
                "/api/v1/auth/me" -> respond(
                    content = """{"id": 99, "displayName": "Plex User", "plexUsername": "plex_master", "permissions": 32, "userType": 2}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type" to listOf("application/json")),
                )
                else -> error("Unexpected url: ${request.url.encodedPath}")
            }
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))

        val result = repository.loginPlex("valid-plex-token")
        assertTrue(result is NetworkResult.Success)
        assertEquals(99, result.data.user.id)
        assertEquals("Plex User", result.data.user.displayName)
        assertEquals("s%3Aplex-session-cookie", result.data.sessionToken)
        assertEquals(99, repository.loggedInUser.value?.id)
    }

    @Test
    fun testLoginJellyfin() = runTest {
        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/jellyfin" -> respond(
                    content = """{"id": 105, "displayName": "Jellyfin User", "jellyfinUsername": "jf_fan", "permissions": 32, "userType": 3}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        "Content-Type" to listOf("application/json"),
                        "Set-Cookie" to listOf("connect.sid=s%3Ajf-session-cookie; Path=/; HttpOnly"),
                    ),
                )
                "/api/v1/auth/me" -> respond(
                    content = """{"id": 105, "displayName": "Jellyfin User", "jellyfinUsername": "jf_fan", "permissions": 32, "userType": 3}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type" to listOf("application/json")),
                )
                else -> error("Unexpected url: ${request.url.encodedPath}")
            }
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))

        val result = repository.loginJellyfin("jf_fan", "jf_pass")
        assertTrue(result is NetworkResult.Success)
        assertEquals(105, result.data.user.id)
        assertEquals("Jellyfin User", result.data.user.displayName)
        assertEquals("s%3Ajf-session-cookie", result.data.sessionToken)
        assertEquals(105, repository.loggedInUser.value?.id)
    }

    @Test
    fun testJellyfinQuickConnectFlow() = runTest {
        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/jellyfin/quickconnect/initiate" -> {
                    respond(
                        content = """{"code": "123456", "secret": "sec-abc-123"}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json"),
                    )
                }
                "/api/v1/auth/jellyfin/quickconnect/check" -> {
                    assertEquals("sec-abc-123", request.url.parameters["secret"])
                    respond(
                        content = """{"authenticated": true}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json"),
                    )
                }
                "/api/v1/auth/jellyfin/quickconnect/authenticate" -> {
                    respond(
                        content = """{"id": 200, "displayName": "QC User", "permissions": 32, "userType": 3}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(
                            "Content-Type" to listOf("application/json"),
                            "Set-Cookie" to listOf("connect.sid=s%3Aqc-session-cookie; Path=/; HttpOnly"),
                        ),
                    )
                }
                "/api/v1/auth/me" -> {
                    respond(
                        content = """{"id": 200, "displayName": "QC User", "permissions": 32, "userType": 3}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type" to listOf("application/json")),
                    )
                }
                else -> error("Unexpected url: ${request.url.encodedPath}")
            }
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))

        val initiate = repository.initiateJellyfinQuickConnect()
        assertTrue(initiate is NetworkResult.Success)
        assertEquals("123456", initiate.data.code)
        assertEquals("sec-abc-123", initiate.data.secret)

        val check = repository.checkJellyfinQuickConnect("sec-abc-123")
        assertTrue(check is NetworkResult.Success)
        assertTrue(check.data.authenticated)

        val auth = repository.authenticateJellyfinQuickConnect("sec-abc-123")
        assertTrue(auth is NetworkResult.Success)
        assertEquals(200, auth.data.user.id)
        assertEquals("s%3Aqc-session-cookie", auth.data.sessionToken)
        assertEquals(200, repository.loggedInUser.value?.id)
    }

    @Test
    fun testLogout() = runTest {
        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/me" -> {
                    respond(
                        content = """{"id": 1, "displayName": "Admin", "permissions": 0, "userType": 1}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json"),
                    )
                }
                "/api/v1/auth/logout" -> {
                    respond(
                        content = "{}",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json"),
                    )
                }
                else -> error("Unexpected url: ${request.url.encodedPath}")
            }
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))

        repository.getLoggedInUser()
        assertNotNull(repository.loggedInUser.value)

        val logoutResult = repository.logout()
        assertTrue(logoutResult is NetworkResult.Success)
        assertNull(repository.loggedInUser.value)
    }

    @Test
    fun testRefreshCountsRestrictsUserWithoutViewAllOrIssues() = runTest {
        var requestedByParam: String? = null
        var issueApiCalled = false
        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/me" -> respond(
                    content = """{"id": 2, "displayName": "testlocal", "permissions": 32, "userType": 2}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type", "application/json"),
                )
                "/api/v1/request" -> {
                    requestedByParam = request.url.parameters["requestedBy"]
                    respond(
                        content = """{"pageInfo": {"page": 1, "pages": 1, "pageSize": 50, "results": 1}, "results": [{"id": 100, "status": 1, "type": "movie", "media": {"id": 10, "status": 2, "tmdbId": 123}, "requestedBy": {"id": 2, "displayName": "testlocal"}}]}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json"),
                    )
                }
                "/api/v1/issue", "/api/v1/issue/count" -> {
                    issueApiCalled = true
                    respond(
                        content = """{"open": 5}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json"),
                    )
                }
                else -> error("Unexpected url: ${request.url.encodedPath}")
            }
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))

        repository.refreshCounts()

        assertEquals("2", requestedByParam)
        kotlin.test.assertFalse(issueApiCalled)
        assertEquals(0, repository.openIssuesCount.value)
        assertTrue(repository.openIssues.value.isEmpty())
        assertEquals(1, repository.pendingRequestsCount.value)
        assertEquals(1, repository.requests.value.size)
    }

    @Test
    fun mediaDetailsCacheIsScopedByTypeAndLanguage() = runTest {
        val mockEngine = MockEngine { request ->
            val language = request.url.parameters["language"]
            val responseBody =
                when (request.url.encodedPath) {
                    "/api/v1/movie/55" -> """{"id":55,"title":"${if (language == "es-ES") "Película" else "Movie"}"}"""
                    "/api/v1/tv/55" -> """{"id":55,"name":"${if (language == "es-ES") "Serie" else "Show"}"}"""
                    else -> error("Unexpected url: ${request.url.encodedPath}")
                }
            respond(
                content = responseBody,
                status = HttpStatusCode.OK,
                headers = headersOf("Content-Type", "application/json"),
            )
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))
        repository.refreshMediaDetails(55, RequestType.Movie, "es-ES")

        val otherLanguage = repository.observeMediaDetails(55, RequestType.Movie, "en-GB").take(2).toList()
        assertEquals(
            "Movie",
            assertIs<NetworkResult.Success<RequestMediaDetails>>(otherLanguage.last()).data.displayTitle,
        )

        val otherType = repository.observeMediaDetails(55, RequestType.Tv, "es-ES").take(2).toList()
        assertEquals("Serie", assertIs<NetworkResult.Success<RequestMediaDetails>>(otherType.last()).data.displayTitle)
    }

    @Test
    fun mediaDetailsUseTheCurrentInterfaceLanguageSetting() = runTest {
        val originalLanguage = AppLanguageLocalization.currentLanguage
        val requestedLanguages = mutableListOf<String>()
        val mockEngine = MockEngine { request ->
            val language = request.url.parameters["language"] ?: error("language parameter missing")
            requestedLanguages += language
            val title = if (language == "es-ES") "Película" else "Movie"
            respond(
                content = """{"id":91,"title":"$title"}""",
                status = HttpStatusCode.OK,
                headers = headersOf("Content-Type", "application/json"),
            )
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))

        try {
            AppLanguageLocalization.apply(AppLanguage.SpanishEs)
            val spanish = repository.observeMediaDetails(91, RequestType.Movie).take(2).toList()
            assertEquals(
                "Película",
                assertIs<NetworkResult.Success<RequestMediaDetails>>(spanish.last()).data.displayTitle,
            )

            AppLanguageLocalization.apply(AppLanguage.English)
            val english = repository.observeMediaDetails(91, RequestType.Movie).take(2).toList()
            assertEquals(
                "Movie",
                assertIs<NetworkResult.Success<RequestMediaDetails>>(english.last()).data.displayTitle,
            )

            assertEquals(listOf("es-ES", "en-US"), requestedLanguages)
        } finally {
            AppLanguageLocalization.apply(originalLanguage)
        }
    }

    @Test
    fun seasonCacheUsesLocaleSeasonAndTwentyFourHourExpiry() = runTest {
        var currentTime = Clock.System.now()
        var networkCalls = 0
        val mockEngine = MockEngine { request ->
            networkCalls++
            val language = request.url.parameters["language"]
            val seasonNumber = request.url.encodedPath.substringAfterLast('/').toInt()
            respond(
                content =
                """
                    {"id":${100 + seasonNumber},"name":"$language-$seasonNumber",
                    "seasonNumber":$seasonNumber,"episodes":[]}
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf("Content-Type", "application/json"),
            )
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine)) { currentTime }

        val first = assertIs<NetworkResult.Success<Season>>(repository.getSeasonDetails(70, 1, "es-ES"))
        val cached = assertIs<NetworkResult.Success<Season>>(repository.getSeasonDetails(70, 1, "es-ES"))
        assertEquals("es-ES-1", first.data.name)
        assertEquals(first.data, cached.data)
        assertEquals(1, networkCalls)

        repository.getSeasonDetails(70, 1, "en-GB")
        repository.getSeasonDetails(70, 2, "es-ES")
        assertEquals(3, networkCalls)

        currentTime += 25.hours
        repository.getSeasonDetails(70, 1, "es-ES")
        assertEquals(4, networkCalls)
    }

    @Test
    fun freshDetailsRemainAvailableWhenSeerrIsOffline() = runTest {
        var offline = false
        val mockEngine = MockEngine { request ->
            if (offline) {
                respond(
                    content = """{"message":"offline"}""",
                    status = HttpStatusCode.ServiceUnavailable,
                    headers = headersOf("Content-Type", "application/json"),
                )
            } else {
                respond(
                    content = """{"id":90,"title":"Título español","overview":"Sinopsis guardada"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf("Content-Type", "application/json"),
                )
            }
        }
        val repository = SeerrInstanceRepository(fakeInstance, httpClient(mockEngine))
        repository.refreshMediaDetails(90, RequestType.Movie, "es-ES")
        offline = true

        val emissions = repository.observeMediaDetails(90, RequestType.Movie, "es-ES").take(3).toList()
        val cachedResults = emissions.filterIsInstance<NetworkResult.Success<RequestMediaDetails>>()
        assertTrue(cachedResults.isNotEmpty())
        assertTrue(cachedResults.all { it.data.overview == "Sinopsis guardada" })
        assertTrue(emissions.none { it is NetworkResult.Error })
    }
}
