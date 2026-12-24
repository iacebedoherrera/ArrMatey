package com.dnfapps.arrmatey.webhookrelay

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receiveChannel
import io.ktor.server.response.respondText
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.utils.io.readBuffer
import kotlinx.io.readByteArray
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.time.Instant

const val MAX_WEBHOOK_BODY_BYTES = 256 * 1024

fun Application.webhookRelayModule(
    config: RelayConfig,
    store: WebhookEventStore,
    normalizer: WebhookPayloadNormalizer = WebhookPayloadNormalizer(),
    now: () -> Instant = Instant::now,
    fcmInstallationStore: FcmInstallationStore? = null,
) {
    routing {
        get("/health/live") {
            call.respondText("ok")
        }

        route("/fcm/installations") {
            post {
                val fcmConfig = config.fcmInstallation
                    ?: return@post call.respondText("service unavailable", status = HttpStatusCode.ServiceUnavailable)
                val installationStore = fcmInstallationStore
                    ?: return@post call.respondText("service unavailable", status = HttpStatusCode.ServiceUnavailable)
                val credential = parseBearerCredential(call.request.headers[HttpHeaders.Authorization])
                if (credential == null || !fcmConfig.authorizesEnrollment(credential)) {
                    return@post call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                }
                val registration = call.readFcmEnrollmentRequest() ?: return@post
                val result = try {
                    installationStore.enroll(
                        registration.installationId,
                        registration.managementCredential,
                        registration.token,
                        now(),
                    )
                } catch (_: Exception) {
                    return@post call.respondText("temporarily unavailable", status = HttpStatusCode.ServiceUnavailable)
                }
                when (result) {
                    FcmEnrollmentResult.CREATED -> call.respondText("", status = HttpStatusCode.Created)
                    FcmEnrollmentResult.UPDATED -> call.respondText("", status = HttpStatusCode.NoContent)
                    FcmEnrollmentResult.UNAUTHORIZED, FcmEnrollmentResult.REVOKED -> {
                        call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                    }
                }
            }

            put("/{installationId}") {
                if (config.fcmInstallation == null || fcmInstallationStore == null) {
                    return@put call.respondText("service unavailable", status = HttpStatusCode.ServiceUnavailable)
                }
                val installationId = call.parameters["installationId"]
                    ?.takeIf { runCatching { requireValidFcmInstallationId(it) }.isSuccess }
                    ?: return@put call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                val credential = parseBearerCredential(call.request.headers[HttpHeaders.Authorization])
                    ?: return@put call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                val token = call.readFcmRegistrationToken() ?: return@put
                val rotated = try {
                    fcmInstallationStore.rotate(installationId, credential, token, now())
                } catch (_: Exception) {
                    return@put call.respondText("temporarily unavailable", status = HttpStatusCode.ServiceUnavailable)
                }
                if (!rotated) return@put call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                call.respondText("", status = HttpStatusCode.NoContent)
            }

            delete("/{installationId}") {
                if (config.fcmInstallation == null || fcmInstallationStore == null) {
                    return@delete call.respondText("service unavailable", status = HttpStatusCode.ServiceUnavailable)
                }
                val installationId = call.parameters["installationId"]
                    ?.takeIf { runCatching { requireValidFcmInstallationId(it) }.isSuccess }
                    ?: return@delete call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                val credential = parseBearerCredential(call.request.headers[HttpHeaders.Authorization])
                    ?: return@delete call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                val revocation = try {
                    fcmInstallationStore.revoke(installationId, credential, now())
                } catch (_: Exception) {
                    return@delete call.respondText("temporarily unavailable", status = HttpStatusCode.ServiceUnavailable)
                }
                if (revocation != FcmRevocationResult.REVOKED) {
                    return@delete call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                }
                call.respondText("", status = HttpStatusCode.NoContent)
            }
        }

        route("/webhooks/{source}/{instanceId}") {
            get("/events/{eventId}") {
                val source = WebhookSource.fromPathSegment(call.parameters["source"].orEmpty())
                    ?: return@get call.respondText("not found", status = HttpStatusCode.NotFound)
                val instanceId = call.parameters["instanceId"].orEmpty()
                val instance = config.instances[source to instanceId]
                    ?: return@get call.respondText("not found", status = HttpStatusCode.NotFound)
                if (!WebhookAuthenticator.matches(call.request.headers[HttpHeaders.Authorization], instance)) {
                    return@get call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                }
                val eventId = call.parameters["eventId"].orEmpty()
                if (!eventId.matches(Regex("[0-9a-f]{64}"))) {
                    return@get call.respondText("not found", status = HttpStatusCode.NotFound)
                }
                val stored = try {
                    store.get(eventId)
                } catch (_: Exception) {
                    return@get call.respondText("temporarily unavailable", status = HttpStatusCode.ServiceUnavailable)
                }?.takeIf { it.event.source == source && it.event.instanceId == instanceId }
                    ?: return@get call.respondText("not found", status = HttpStatusCode.NotFound)
                call.respondText(
                    """{"eventId":"${stored.event.eventId}","status":"${stored.deliveryState.name.lowercase()}","attemptCount":${stored.attemptCount}}""",
                    contentType = ContentType.Application.Json,
                )
            }

            post {
                val source = WebhookSource.fromPathSegment(call.parameters["source"].orEmpty())
                    ?: return@post call.respondText("not found", status = HttpStatusCode.NotFound)
                val instanceId = call.parameters["instanceId"].orEmpty()
                val instance = config.instances[source to instanceId]
                    ?: return@post call.respondText("not found", status = HttpStatusCode.NotFound)
                if (!WebhookAuthenticator.matches(call.request.headers[HttpHeaders.Authorization], instance)) {
                    return@post call.respondText("unauthorized", status = HttpStatusCode.Unauthorized)
                }

                val contentType = call.request.headers[HttpHeaders.ContentType]
                    ?.substringBefore(';')
                    ?.trim()
                if (!contentType.equals(ContentType.Application.Json.toString(), ignoreCase = true)) {
                    return@post call.respondText("unsupported content type", status = HttpStatusCode.UnsupportedMediaType)
                }
                val contentLength = call.request.headers[HttpHeaders.ContentLength]?.toLongOrNull()
                if (contentLength != null && contentLength > MAX_WEBHOOK_BODY_BYTES) {
                    return@post call.respondText("payload too large", status = HttpStatusCode.PayloadTooLarge)
                }

                val requestBody = try {
                    call.receiveChannel().readBuffer(MAX_WEBHOOK_BODY_BYTES.toLong() + 1).readByteArray()
                } catch (_: Exception) {
                    return@post call.respondText("invalid payload", status = HttpStatusCode.BadRequest)
                }
                if (requestBody.size > MAX_WEBHOOK_BODY_BYTES) {
                    return@post call.respondText("payload too large", status = HttpStatusCode.PayloadTooLarge)
                }

                val result = try {
                    normalizer.normalize(
                        source = source,
                        instanceId = instanceId,
                        payload = requestBody.toString(Charsets.UTF_8),
                        userAgent = call.request.headers[HttpHeaders.UserAgent],
                    )
                } catch (_: InvalidWebhookPayload) {
                    return@post call.respondText("invalid payload", status = HttpStatusCode.BadRequest)
                } catch (_: UnsupportedWebhookVersion) {
                    return@post call.respondText("unsupported source version", status = HttpStatusCode.UnprocessableEntity)
                }

                when (result) {
                    NormalizationResult.Test -> call.respondText("ok", status = HttpStatusCode.OK)
                    NormalizationResult.Ignored -> call.respondText("ignored", status = HttpStatusCode.Accepted)
                    is NormalizationResult.Event -> {
                        val inserted = try {
                            store.insertIfAbsent(result.value, now())
                        } catch (_: Exception) {
                            return@post call.respondText("temporarily unavailable", status = HttpStatusCode.ServiceUnavailable)
                        }
                        if (inserted) {
                            call.respondText(
                                """{"status":"accepted","eventId":"${result.value.eventId}"}""",
                                contentType = ContentType.Application.Json,
                                status = HttpStatusCode.Accepted,
                            )
                        } else {
                            call.respondText(
                                """{"status":"duplicate","eventId":"${result.value.eventId}"}""",
                                contentType = ContentType.Application.Json,
                                status = HttpStatusCode.OK,
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun ApplicationCall.readFcmRegistrationToken(): String? {
    val requestJson = readFcmRequestJson() ?: return null
    val token = requestJson.takeIf { it.keys == setOf("token") }
        ?.stringValue("token")
    if (token == null || runCatching { requireValidFcmToken(token) }.isFailure) {
        respondText("invalid payload", status = HttpStatusCode.BadRequest)
        return null
    }
    return token
}

private suspend fun ApplicationCall.readFcmEnrollmentRequest(): FcmEnrollmentRequest? {
    val requestJson = readFcmRequestJson() ?: return null
    if (requestJson.keys != setOf("installationId", "managementCredential", "token")) {
        respondText("invalid payload", status = HttpStatusCode.BadRequest)
        return null
    }
    val installationId = requestJson.stringValue("installationId")
    val managementCredential = requestJson.stringValue("managementCredential")
    val token = requestJson.stringValue("token")
    if (installationId == null ||
        managementCredential == null ||
        token == null ||
        runCatching { requireValidFcmInstallationId(installationId) }.isFailure ||
        runCatching { requireValidFcmManagementCredential(managementCredential) }.isFailure ||
        runCatching { requireValidFcmToken(token) }.isFailure
    ) {
        respondText("invalid payload", status = HttpStatusCode.BadRequest)
        return null
    }
    return FcmEnrollmentRequest(installationId, managementCredential, token)
}

private suspend fun ApplicationCall.readFcmRequestJson(): JsonObject? {
    val contentType = request.headers[HttpHeaders.ContentType]
        ?.substringBefore(';')
        ?.trim()
    if (!contentType.equals(ContentType.Application.Json.toString(), ignoreCase = true)) {
        respondText("unsupported content type", status = HttpStatusCode.UnsupportedMediaType)
        return null
    }
    val contentLength = request.headers[HttpHeaders.ContentLength]?.toLongOrNull()
    if (contentLength != null && contentLength > MAX_FCM_REGISTRATION_BODY_BYTES) {
        respondText("payload too large", status = HttpStatusCode.PayloadTooLarge)
        return null
    }
    val requestBody = try {
        receiveChannel().readBuffer(MAX_FCM_REGISTRATION_BODY_BYTES.toLong() + 1).readByteArray()
    } catch (_: Exception) {
        respondText("invalid payload", status = HttpStatusCode.BadRequest)
        return null
    }
    if (requestBody.size > MAX_FCM_REGISTRATION_BODY_BYTES) {
        respondText("payload too large", status = HttpStatusCode.PayloadTooLarge)
        return null
    }
    val requestJson = runCatching { Json.parseToJsonElement(requestBody.toString(Charsets.UTF_8)) as? JsonObject }
        .getOrNull()
    if (requestJson == null) {
        respondText("invalid payload", status = HttpStatusCode.BadRequest)
        return null
    }
    return requestJson
}

private fun JsonObject.stringValue(key: String): String? = get(key)
    ?.takeIf { it.jsonPrimitive.isString }
    ?.jsonPrimitive
    ?.contentOrNull

private data class FcmEnrollmentRequest(
    val installationId: String,
    val managementCredential: String,
    val token: String,
) {
    override fun toString(): String = "FcmEnrollmentRequest(installationId=$installationId, managementCredential=[redacted], token=[redacted])"
}

const val MAX_FCM_REGISTRATION_BODY_BYTES = 8 * 1024
