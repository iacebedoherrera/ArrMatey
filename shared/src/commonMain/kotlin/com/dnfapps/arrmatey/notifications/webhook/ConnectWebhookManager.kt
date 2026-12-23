package com.dnfapps.arrmatey.notifications.webhook

import com.dnfapps.arrmatey.arr.api.client.ConnectNotificationClient
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.instances.model.InstanceType
import com.dnfapps.networking.NetworkResult
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

data class ConnectWebhookConfig(
    val instanceId: String,
    val instanceType: String,
    val serverBaseUrl: String,
    val destinationUrl: String,
    val username: String,
    val password: String,
)

data class ConnectWebhookOwnership(
    val instanceId: Long,
    val notificationId: Int,
    val serverBaseUrl: String,
    val destinationUrl: String,
    val restoreEventNames: Set<String>? = null,
)

data class ConnectWebhookRecord(
    val id: Int?,
    val name: String,
    val destinationUrl: String?,
    val isEnabled: Boolean,
    val resource: JsonObject,
)

data class ConnectWebhookDetection(
    val records: List<ConnectWebhookRecord>,
    val ownedRecord: ConnectWebhookRecord?,
)

sealed interface ConnectWebhookSetupResult {
    data class Created(val record: ConnectWebhookRecord) : ConnectWebhookSetupResult

    data class AlreadyExists(
        val record: ConnectWebhookRecord,
        val ownedByArrMatey: Boolean,
    ) : ConnectWebhookSetupResult
}

/**
 * Coordinates the non-destructive Connect operations used by the setup screen.
 * Ownership is passed in from the local instance record and is never inferred from a name alone.
 */
class ConnectWebhookManager(
    private val client: ConnectNotificationClient,
) {
    suspend fun detect(
        destinationUrl: String,
        serverBaseUrl: String,
        ownership: ConnectWebhookOwnership?,
    ): NetworkResult<ConnectWebhookDetection> = client.getConnectNotifications().map { resources ->
        val records = resources.mapNotNull(::toRecord).filter { it.destinationUrl == destinationUrl }
        val owned = records.firstOrNull { ownership?.owns(it, serverBaseUrl) == true }
        ConnectWebhookDetection(records = records, ownedRecord = owned)
    }

    suspend fun test(config: ConnectWebhookConfig): NetworkResult<Unit> {
        return when (val schema = client.getConnectNotificationSchema()) {
            is NetworkResult.Error -> schema
            NetworkResult.Loading -> NetworkResult.Loading
            is NetworkResult.Success -> {
                val payload = buildPayload(schema.data, config)
                    ?: return NetworkResult.Error(message = "The Connect Webhook schema is missing required fields")
                client.testConnectNotification(payload)
            }
        }
    }

    suspend fun testExisting(record: ConnectWebhookRecord): NetworkResult<Unit> =
        client.testConnectNotification(record.resource)

    suspend fun setup(
        config: ConnectWebhookConfig,
        consentGiven: Boolean,
        ownership: ConnectWebhookOwnership?,
    ): NetworkResult<ConnectWebhookSetupResult> {
        if (!consentGiven) return NetworkResult.Error(message = "Explicit confirmation is required")

        val detection = when (val result = detect(config.destinationUrl, config.serverBaseUrl, ownership)) {
            is NetworkResult.Error -> return result
            NetworkResult.Loading -> return NetworkResult.Loading
            is NetworkResult.Success -> result.data
        }
        detection.ownedRecord?.let { existing ->
            return NetworkResult.Success(
                ConnectWebhookSetupResult.AlreadyExists(
                    record = existing,
                    ownedByArrMatey = true,
                ),
            )
        }
        detection.records.firstOrNull()?.let { existing ->
            return NetworkResult.Success(
                ConnectWebhookSetupResult.AlreadyExists(
                    record = existing,
                    ownedByArrMatey = false,
                ),
            )
        }

        val schema = when (val result = client.getConnectNotificationSchema()) {
            is NetworkResult.Error -> return result
            NetworkResult.Loading -> return NetworkResult.Loading
            is NetworkResult.Success -> result.data
        }
        val payload = buildPayload(schema, config)
            ?: return NetworkResult.Error(message = "The Connect Webhook schema is missing required fields")

        return when (val created = client.createConnectNotification(payload)) {
            is NetworkResult.Error -> created
            NetworkResult.Loading -> NetworkResult.Loading
            is NetworkResult.Success -> {
                val record = toRecord(created.data)
                    ?: return NetworkResult.Error(message = "Connect created a webhook without returning its identity")
                if (record.id == null) {
                    NetworkResult.Error(message = "Connect created a webhook without returning its identity")
                } else {
                    NetworkResult.Success(ConnectWebhookSetupResult.Created(record))
                }
            }
        }
    }

    suspend fun setEnabled(
        ownership: ConnectWebhookOwnership,
        currentServerBaseUrl: String,
        enabled: Boolean,
        saveOwnershipBeforeDisable: (ConnectWebhookOwnership) -> Unit,
    ): NetworkResult<ConnectWebhookRecord> {
        if (ownership.serverBaseUrl.trimEnd('/') != currentServerBaseUrl.trimEnd('/')) {
            return NetworkResult.Error(message = "The Connect webhook belongs to a different server")
        }

        val resources = when (val result = client.getConnectNotifications()) {
            is NetworkResult.Error -> return result
            NetworkResult.Loading -> return NetworkResult.Loading
            is NetworkResult.Success -> result.data
        }
        val current = resources.firstOrNull { it.integer("id") == ownership.notificationId }
            ?: return NetworkResult.Error(message = "The ArrMatey Connect webhook no longer exists")
        val record = toRecord(current)
            ?: return NetworkResult.Error(message = "The ArrMatey Connect webhook could not be verified")
        if (!ownership.owns(record, currentServerBaseUrl)) {
            return NetworkResult.Error(message = "The ArrMatey Connect webhook has changed and was left untouched")
        }

        val eventNames = supportedEventNames(current)
        if (eventNames.isEmpty()) {
            return NetworkResult.Error(message = "The ArrMatey Connect webhook has no verifiable event settings")
        }
        val restoreEventNames = if (enabled) {
            ownership.restoreEventNames ?: eventNames
        } else {
            eventNames.filterTo(mutableSetOf()) { current.boolean(it) == true }
        }
        if (!enabled && (restoreEventNames.isNotEmpty() || ownership.restoreEventNames == null)) {
            saveOwnershipBeforeDisable(ownership.copy(restoreEventNames = restoreEventNames))
        }
        val updated = JsonObject(
            current + eventNames.associateWith { eventName ->
                JsonPrimitive(enabled && eventName in restoreEventNames)
            },
        )
        return when (val result = client.updateConnectNotification(ownership.notificationId, updated)) {
            is NetworkResult.Error -> result
            NetworkResult.Loading -> NetworkResult.Loading
            is NetworkResult.Success -> {
                val updatedRecord = toRecord(updated)
                    ?: return NetworkResult.Error(message = "The updated Connect webhook could not be read")
                if (updatedRecord.isEnabled != enabled) {
                    return NetworkResult.Error(message = "Connect did not apply the requested webhook event state")
                }
                NetworkResult.Success(updatedRecord)
            }
        }
    }

    suspend fun rollback(
        ownership: ConnectWebhookOwnership,
        currentServerBaseUrl: String,
        confirmed: Boolean,
    ): NetworkResult<Unit> {
        if (!confirmed) return NetworkResult.Error(message = "Explicit rollback confirmation is required")
        if (ownership.serverBaseUrl.trimEnd('/') != currentServerBaseUrl.trimEnd('/')) {
            return NetworkResult.Error(message = "The Connect webhook belongs to a different server")
        }

        val resources = when (val result = client.getConnectNotifications()) {
            is NetworkResult.Error -> return result
            NetworkResult.Loading -> return NetworkResult.Loading
            is NetworkResult.Success -> result.data
        }
        val current = resources.firstOrNull { it.integer("id") == ownership.notificationId }
            ?: return NetworkResult.Error(message = "The ArrMatey Connect webhook no longer exists")
        val record = toRecord(current)
            ?: return NetworkResult.Error(message = "The ArrMatey Connect webhook could not be verified")
        if (!ownership.owns(record, currentServerBaseUrl)) {
            return NetworkResult.Error(message = "The ArrMatey Connect webhook has changed and was left untouched")
        }
        return client.deleteConnectNotification(ownership.notificationId)
    }

    private fun buildPayload(
        schemas: List<JsonObject>,
        config: ConnectWebhookConfig,
    ): JsonObject? {
        val template = schemas.firstOrNull { it.string("implementation") == WEBHOOK_IMPLEMENTATION } ?: return null
        val fields = template["fields"] as? JsonArray ?: return null
        var urlWasSet = false
        var usernameWasSet = false
        var passwordWasSet = false
        val configuredFields = fields.map { element ->
            val field = element as? JsonObject ?: return null
            val name = field.string("name")?.lowercase()
            val value = when (name) {
                "url" -> {
                    urlWasSet = true
                    JsonPrimitive(config.destinationUrl)
                }
                "username" -> {
                    usernameWasSet = true
                    JsonPrimitive(config.username)
                }
                "password" -> {
                    passwordWasSet = true
                    JsonPrimitive(config.password)
                }
                "method" -> JsonPrimitive("POST")
                else -> field["value"] ?: JsonNull
            }
            JsonObject(field + ("value" to value))
        }
        if (!urlWasSet || !usernameWasSet || !passwordWasSet) return null

        val payload = template.toMutableMap()
        payload["id"] = JsonPrimitive(0)
        payload["name"] = JsonPrimitive(APP_NOTIFICATION_NAME)
        payload["fields"] = JsonArray(configuredFields)
        listOf("onGrab", "onDownload", "onUpgrade").forEach { enableEventIfSupported(template, payload, it) }
        if (config.instanceType.equals("sonarr", ignoreCase = true)) {
            enableEventIfSupported(template, payload, "onImportComplete")
        }
        listOf("onHealthIssue", "onHealthRestored", "onManualInteractionRequired")
            .forEach { enableEventIfSupported(template, payload, it) }
        payload["includeHealthWarnings"] = JsonPrimitive(true)
        return JsonObject(payload)
    }

    private fun enableEventIfSupported(
        template: JsonObject,
        payload: MutableMap<String, kotlinx.serialization.json.JsonElement>,
        eventName: String,
    ) {
        val supportField = "supports${eventName.replaceFirstChar { it.uppercase() }}"
        val isSupported = template.boolean(supportField) ?: template.containsKey(eventName)
        if (isSupported) payload[eventName] = JsonPrimitive(true)
    }

    private fun toRecord(resource: JsonObject): ConnectWebhookRecord? {
        val name = resource.string("name") ?: return null
        return ConnectWebhookRecord(
            id = resource.integer("id"),
            name = name,
            destinationUrl = resource.destinationUrl(),
            isEnabled = supportedEventNames(resource).any { resource.boolean(it) == true },
            resource = resource,
        )
    }

    private fun supportedEventNames(resource: JsonObject): List<String> = EVENT_FIELDS.filter { eventName ->
        resource.containsKey(eventName) &&
            resource.boolean("supports${eventName.replaceFirstChar { it.uppercase() }}") != false
    }

    private fun JsonObject.destinationUrl(): String? =
        (this["fields"] as? JsonArray)
            ?.firstNotNullOfOrNull { field ->
                val fieldObject = field as? JsonObject ?: return@firstNotNullOfOrNull null
                if (fieldObject.string("name").equals("url", ignoreCase = true)) {
                    fieldObject["value"]?.jsonPrimitive?.contentOrNull
                } else {
                    null
                }
            }

    private fun JsonObject.string(key: String): String? = this[key]?.jsonPrimitive?.contentOrNull

    private fun JsonObject.integer(key: String): Int? = this[key]?.jsonPrimitive?.longOrNull?.toInt()

    private fun JsonObject.boolean(key: String): Boolean? =
        this[key]?.jsonPrimitive?.contentOrNull?.toBooleanStrictOrNull()

    companion object {
        const val APP_NOTIFICATION_NAME = "ArrMatey Webhook Relay"
        private const val WEBHOOK_IMPLEMENTATION = "Webhook"
        private val EVENT_FIELDS =
            listOf(
                "onGrab",
                "onDownload",
                "onUpgrade",
                "onImportComplete",
                "onRename",
                "onSeriesAdd",
                "onSeriesDelete",
                "onEpisodeFileDelete",
                "onEpisodeFileDeleteForUpgrade",
                "onMovieAdded",
                "onMovieDelete",
                "onMovieFileDelete",
                "onMovieFileDeleteForUpgrade",
                "onHealthIssue",
                "onHealthRestored",
                "onApplicationUpdate",
                "onManualInteractionRequired",
            )
    }
}

private fun ConnectWebhookOwnership.owns(
    record: ConnectWebhookRecord,
    currentServerBaseUrl: String,
): Boolean =
    notificationId == record.id &&
        serverBaseUrl.trimEnd('/') == currentServerBaseUrl.trimEnd('/') &&
        destinationUrl == record.destinationUrl &&
        record.name == ConnectWebhookManager.APP_NOTIFICATION_NAME

fun buildConnectWebhookDestination(
    instance: Instance,
    relayBaseUrl: String,
): String? {
    val source = when (instance.type) {
        InstanceType.Radarr -> "radarr"
        InstanceType.Sonarr -> "sonarr"
        else -> return null
    }
    val baseUrl = relayBaseUrl.trim().trimEnd('/')
    val authority = baseUrl.substringAfter("://", missingDelimiterValue = "").substringBefore('/')
    if ((!baseUrl.startsWith("https://", ignoreCase = true) && !baseUrl.startsWith("http://", ignoreCase = true)) ||
        baseUrl.any { it.isWhitespace() } ||
        baseUrl.contains('?') ||
        baseUrl.contains('#') ||
        authority.isBlank() ||
        authority.contains('@')
    ) {
        return null
    }
    val relayInstanceId = instance.notificationRelayId?.trim()?.takeIf(String::isNotEmpty) ?: instance.id.toString()
    if (!relayInstanceId.matches(Regex("[A-Za-z0-9_-]+"))) return null
    return "$baseUrl/webhooks/$source/$relayInstanceId"
}
