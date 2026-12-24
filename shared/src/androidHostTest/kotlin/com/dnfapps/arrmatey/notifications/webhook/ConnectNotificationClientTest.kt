package com.dnfapps.arrmatey.notifications.webhook

import com.dnfapps.arrmatey.arr.api.client.ConnectNotificationClient
import com.dnfapps.arrmatey.arr.api.client.RadarrClient
import com.dnfapps.arrmatey.arr.api.client.SonarrClient
import com.dnfapps.arrmatey.database.EncryptedString
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.instances.model.InstanceType
import com.dnfapps.networking.NetworkResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ConnectNotificationClientTest {
    @Test
    fun notificationEndpointsAreSharedByRadarrAndSonarrClients() = runTest {
        listOf(InstanceType.Radarr, InstanceType.Sonarr).forEach { instanceType ->
            val requests = mutableListOf<Pair<HttpMethod, String>>()
            val httpClient =
                HttpClient(
                    MockEngine { request ->
                        requests += request.method to request.url.encodedPath
                        val responseBody =
                            when (request.method to request.url.encodedPath) {
                                HttpMethod.Get to "/api/v3/notification" -> "[]"
                                HttpMethod.Get to "/api/v3/notification/schema" -> "[]"
                                HttpMethod.Post to "/api/v3/notification/test" -> ""
                                HttpMethod.Post to "/api/v3/notification" -> "{}"
                                HttpMethod.Put to "/api/v3/notification/42" -> "42"
                                HttpMethod.Delete to "/api/v3/notification/42" -> ""
                                else -> error("Unexpected request: ${request.method} ${request.url.encodedPath}")
                            }
                        respond(
                            responseBody,
                            HttpStatusCode.OK,
                            headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                        )
                    },
                ) {
                    install(ContentNegotiation) {
                        json(Json { ignoreUnknownKeys = true })
                    }
                }

            try {
                val instance =
                    Instance(
                        id = 42,
                        type = instanceType,
                        label = "Test ${instanceType.name}",
                        url = "http://localhost:8989",
                        apiKey = EncryptedString("api-key"),
                    )
                val client: ConnectNotificationClient =
                    when (instanceType) {
                        InstanceType.Radarr -> RadarrClient(instance, httpClient)
                        InstanceType.Sonarr -> SonarrClient(instance, httpClient)
                        else -> error("Unsupported test instance")
                    }
                val notification = JsonObject(emptyMap())

                assertIs<NetworkResult.Success<List<JsonObject>>>(client.getConnectNotifications())
                assertIs<NetworkResult.Success<List<JsonObject>>>(client.getConnectNotificationSchema())
                assertIs<NetworkResult.Success<Unit>>(client.testConnectNotification(notification))
                assertIs<NetworkResult.Success<JsonObject>>(client.createConnectNotification(notification))
                assertIs<NetworkResult.Success<Unit>>(client.updateConnectNotification(42, notification))
                assertIs<NetworkResult.Success<Unit>>(client.deleteConnectNotification(42))

                assertEquals(
                    listOf(
                        HttpMethod.Get to "/api/v3/notification",
                        HttpMethod.Get to "/api/v3/notification/schema",
                        HttpMethod.Post to "/api/v3/notification/test",
                        HttpMethod.Post to "/api/v3/notification",
                        HttpMethod.Put to "/api/v3/notification/42",
                        HttpMethod.Delete to "/api/v3/notification/42",
                    ),
                    requests,
                )
            } finally {
                httpClient.close()
            }
        }
    }
}
