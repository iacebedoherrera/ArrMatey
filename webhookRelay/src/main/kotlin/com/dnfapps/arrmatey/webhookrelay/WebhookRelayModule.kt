package com.dnfapps.arrmatey.webhookrelay

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.request.receiveChannel
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.utils.io.readBuffer
import kotlinx.io.readByteArray
import java.time.Instant

const val MAX_WEBHOOK_BODY_BYTES = 256 * 1024

fun Application.webhookRelayModule(
    config: RelayConfig,
    store: WebhookEventStore,
    normalizer: WebhookPayloadNormalizer = WebhookPayloadNormalizer(),
    now: () -> Instant = Instant::now,
) {
    routing {
        get("/health/live") {
            call.respondText("ok")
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
