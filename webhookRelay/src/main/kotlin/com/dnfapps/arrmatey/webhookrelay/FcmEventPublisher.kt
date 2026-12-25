package com.dnfapps.arrmatey.webhookrelay

import com.google.auth.oauth2.GoogleCredentials
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

const val FCM_EVENT_SCHEMA = "arrmatey.event.v1"
const val FCM_ANDROID_TTL = "86400s"
const val FCM_ANDROID_PRIORITY = "normal"
const val FIREBASE_MESSAGING_SCOPE = "https://www.googleapis.com/auth/firebase.messaging"

data class FcmServiceConfig(
    val projectId: String,
    val credentialsFile: Path,
) {
    init {
        require(projectId.matches(Regex("[a-z][a-z0-9-]{4,28}[a-z0-9]"))) { "FCM project id is invalid" }
        require(credentialsFile.isAbsolute) { "FCM service account file path must be absolute" }
    }

    companion object {
        fun fromEnvironment(environment: Map<String, String> = System.getenv()): FcmServiceConfig {
            val projectId = environment["FCM_PROJECT_ID"]?.takeIf(String::isNotBlank)
                ?: error("FCM_PROJECT_ID is required when FCM is enabled")
            val credentialsPath = environment["GOOGLE_APPLICATION_CREDENTIALS"]?.takeIf(String::isNotBlank)
                ?: error("GOOGLE_APPLICATION_CREDENTIALS is required when FCM is enabled")
            return FcmServiceConfig(projectId, Path.of(credentialsPath))
        }
    }
}

fun interface FcmAccessTokenProvider {
    fun accessToken(): String
}

class GoogleServiceAccountAccessTokenProvider private constructor(
    private val credentials: GoogleCredentials,
) : FcmAccessTokenProvider {
    @Synchronized
    override fun accessToken(): String = try {
        credentials.refreshIfExpired()
        credentials.accessToken?.tokenValue?.takeIf(String::isNotBlank)
            ?: throw PermanentDeliveryException("FCM service account returned no access token")
    } catch (failure: PermanentDeliveryException) {
        throw failure
    } catch (_: IOException) {
        throw RetryableDeliveryException("FCM OAuth token refresh failed")
    }

    companion object {
        fun fromServiceAccountFile(path: Path): GoogleServiceAccountAccessTokenProvider {
            require(path.isAbsolute) { "FCM service account file path must be absolute" }
            val credentials = try {
                Files.newInputStream(path).use { input ->
                    GoogleCredentials.fromStream(input).createScoped(listOf(FIREBASE_MESSAGING_SCOPE))
                }
            } catch (_: Exception) {
                throw PermanentDeliveryException("FCM service account configuration is invalid")
            }
            return GoogleServiceAccountAccessTokenProvider(credentials)
        }
    }
}

class FcmInstallationTarget(
    val installationId: String,
    private val registrationToken: String,
) {
    init {
        require(installationId.matches(Regex("[A-Za-z0-9._-]{1,128}"))) { "FCM installation id is invalid" }
        require(registrationToken.isNotBlank()) { "FCM registration token is required" }
    }

    internal fun tokenForSend(): String = registrationToken

    override fun toString(): String = "FcmInstallationTarget(installationId=$installationId)"
}

interface FcmInstallationTargetSource {
    fun activeTargets(): List<FcmInstallationTarget>

    fun invalidate(target: FcmInstallationTarget): Boolean
}

class FcmInstallationStoreTargetSource(
    private val store: FcmInstallationStore,
    private val now: () -> Instant = Instant::now,
) : FcmInstallationTargetSource {
    override fun activeTargets(): List<FcmInstallationTarget> = store.activeInstallations().map { installation ->
        FcmInstallationTarget(installation.installationId, installation.tokenForSend())
    }

    override fun invalidate(target: FcmInstallationTarget): Boolean = store.invalidateToken(target.installationId, target.tokenForSend(), now())
}

fun interface FcmMessageSender {
    fun send(registrationToken: String, event: NormalizedWebhookEvent)
}

object FcmEventDataMapper {
    fun map(event: NormalizedWebhookEvent): Map<String, String> = buildMap {
        put("schema", FCM_EVENT_SCHEMA)
        put("source", event.source.pathSegment)
        put("instanceId", event.instanceId)
        put("eventId", event.eventId)
        put("type", event.type.name)
        event.mediaTitle
            ?.filterNot { it.isISOControl() }
            ?.trim()
            ?.takeIf(String::isNotEmpty)
            ?.take(200)
            ?.let { put("title", it) }
    }
}

class FcmApiException(
    val httpStatus: Int,
    val apiStatus: String?,
    val fcmErrorCode: String?,
    val isInvalidToken: Boolean,
    val isRetryable: Boolean,
    val retryAfter: Duration?,
) : RuntimeException("FCM request failed (HTTP $httpStatus, ${fcmErrorCode ?: apiStatus ?: "unknown"})")

class FcmHttpV1Client(
    private val projectId: String,
    private val accessTokenProvider: FcmAccessTokenProvider,
    private val httpClient: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build(),
    private val baseUrl: String = "https://fcm.googleapis.com",
    private val now: () -> Instant = Instant::now,
) : FcmMessageSender {
    private val endpoint: URI

    init {
        require(projectId.matches(Regex("[a-z][a-z0-9-]{4,28}[a-z0-9]"))) { "FCM project id is invalid" }
        val base = URI.create(baseUrl.trimEnd('/'))
        val isLoopback = base.host in setOf("localhost", "127.0.0.1", "::1")
        require(base.scheme == "https" || (base.scheme == "http" && isLoopback)) {
            "FCM HTTP v1 requires HTTPS except on loopback"
        }
        endpoint = URI.create("${base.toASCIIString()}/v1/$projectId/messages:send")
    }

    override fun send(registrationToken: String, event: NormalizedWebhookEvent) {
        require(registrationToken.isNotBlank()) { "FCM registration token is required" }
        val accessToken = try {
            accessTokenProvider.accessToken().takeIf(String::isNotBlank)
                ?: throw PermanentDeliveryException("FCM access token is empty")
        } catch (failure: PermanentDeliveryException) {
            throw failure
        } catch (failure: RetryableDeliveryException) {
            throw failure
        } catch (_: Exception) {
            throw PermanentDeliveryException("FCM service account authorization failed")
        }
        val body = requestBody(registrationToken, event)
        val request = HttpRequest.newBuilder(endpoint)
            .timeout(Duration.ofSeconds(20))
            .header("Authorization", "Bearer $accessToken")
            .header("Content-Type", "application/json; charset=utf-8")
            .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
            .build()

        val response = try {
            httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            throw RetryableDeliveryException("FCM request was interrupted")
        } catch (_: IOException) {
            throw RetryableDeliveryException("FCM network request failed")
        }
        if (response.statusCode() !in 200..299) {
            throw parseApiException(
                httpStatus = response.statusCode(),
                responseBody = response.body(),
                retryAfterHeader = response.headers().firstValue("Retry-After").orElse(null),
            )
        }
    }

    private fun requestBody(registrationToken: String, event: NormalizedWebhookEvent): String = buildJsonObject {
        put(
            "message",
            buildJsonObject {
                put("token", JsonPrimitive(registrationToken))
                put("data", JsonObject(FcmEventDataMapper.map(event).mapValues { JsonPrimitive(it.value) }))
                put(
                    "android",
                    buildJsonObject {
                        put("priority", JsonPrimitive(FCM_ANDROID_PRIORITY))
                        put("ttl", JsonPrimitive(FCM_ANDROID_TTL))
                    },
                )
            },
        )
    }.toString()

    private fun parseApiException(httpStatus: Int, responseBody: String, retryAfterHeader: String?): FcmApiException {
        val error = try {
            Json.parseToJsonElement(responseBody).jsonObject["error"]?.jsonObject
        } catch (_: Exception) {
            null
        }
        val apiStatus = error?.string("status")
        val details = try {
            error?.get("details")?.jsonArray
        } catch (_: Exception) {
            null
        }
        val fcmDetail = details
            ?.mapNotNull { element ->
                try {
                    element.jsonObject.takeIf {
                        it.string("@type") == "type.googleapis.com/google.firebase.fcm.v1.FcmError"
                    }
                } catch (_: Exception) {
                    null
                }
            }
            ?.firstOrNull()
        val fcmErrorCode = fcmDetail?.string("errorCode")
        val isInvalidToken = apiStatus == "UNREGISTERED" ||
            fcmErrorCode == "UNREGISTERED" ||
            (fcmDetail != null && fcmErrorCode == "INVALID_ARGUMENT")
        val isRetryable = httpStatus == 408 ||
            httpStatus == 429 ||
            httpStatus in 500..599 ||
            apiStatus in setOf("QUOTA_EXCEEDED", "UNAVAILABLE", "INTERNAL")
        val parsedRetryAfter = parseRetryAfter(retryAfterHeader)
        val retryAfter = when {
            httpStatus == 429 || apiStatus == "QUOTA_EXCEEDED" ->
                maxOf(parsedRetryAfter ?: Duration.ZERO, Duration.ofMinutes(1))
            else -> parsedRetryAfter
        }
        return FcmApiException(httpStatus, apiStatus, fcmErrorCode, isInvalidToken, isRetryable, retryAfter)
    }

    private fun parseRetryAfter(header: String?): Duration? {
        if (header.isNullOrBlank()) return null
        header.toLongOrNull()?.let { seconds ->
            if (seconds >= 0) return Duration.ofSeconds(seconds)
        }
        return try {
            val retryAt = ZonedDateTime.parse(header, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
            Duration.between(now(), retryAt).coerceAtLeast(Duration.ZERO)
        } catch (_: Exception) {
            null
        }
    }

    private fun JsonObject.string(key: String): String? = try {
        get(key)?.jsonPrimitive?.contentOrNull
    } catch (_: Exception) {
        null
    }
}

class FcmEventPublisher(
    private val targetSource: FcmInstallationTargetSource,
    private val sender: FcmMessageSender,
    private val reportInvalidation: (String) -> Unit = { installationId ->
        System.err.println("FCM registration invalidated for installation $installationId")
    },
) : EventPublisher {
    override fun publish(event: NormalizedWebhookEvent) {
        val targets = try {
            targetSource.activeTargets()
        } catch (_: Exception) {
            throw RetryableDeliveryException("Could not load active FCM installations")
        }
        if (targets.isEmpty()) throw PermanentDeliveryException("No active FCM installations")

        var acceptedCount = 0
        var permanentFailure = false
        var temporaryFailure = false
        var retryAfter: Duration? = null
        for (target in targets) {
            try {
                sender.send(target.tokenForSend(), event)
                acceptedCount += 1
            } catch (failure: FcmApiException) {
                when {
                    failure.isInvalidToken -> {
                        val invalidated = try {
                            targetSource.invalidate(target)
                        } catch (_: Exception) {
                            temporaryFailure = true
                            retryAfter = maxDuration(retryAfter, failure.retryAfter)
                            continue
                        }
                        if (invalidated) {
                            try {
                                reportInvalidation(target.installationId)
                            } catch (_: Exception) {
                                // Reporting must not undo a successful invalidation.
                            }
                        }
                    }

                    failure.isRetryable -> {
                        temporaryFailure = true
                        retryAfter = maxDuration(retryAfter, failure.retryAfter)
                    }
                    else -> permanentFailure = true
                }
            } catch (failure: RetryableDeliveryException) {
                temporaryFailure = true
                retryAfter = maxDuration(retryAfter, failure.retryAfter)
            } catch (_: PermanentDeliveryException) {
                permanentFailure = true
            } catch (_: Exception) {
                temporaryFailure = true
                retryAfter = maxDuration(retryAfter, null)
            }
        }

        if (temporaryFailure) {
            throw RetryableDeliveryException("One or more FCM sends failed temporarily", retryAfter)
        }
        if (permanentFailure || acceptedCount == 0) {
            throw PermanentDeliveryException("One or more FCM sends were rejected permanently")
        }
    }

    private fun maxDuration(current: Duration?, candidate: Duration?): Duration? = when {
        current == null -> candidate
        candidate == null -> current
        candidate > current -> candidate
        else -> current
    }
}
