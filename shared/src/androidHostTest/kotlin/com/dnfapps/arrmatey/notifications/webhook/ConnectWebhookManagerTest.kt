package com.dnfapps.arrmatey.notifications.webhook

import com.dnfapps.arrmatey.arr.api.client.ConnectNotificationClient
import com.dnfapps.networking.NetworkResult
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ConnectWebhookManagerTest {
    @Test
    fun repeatedSetupFindsOwnedWebhookInsteadOfCreatingDuplicate() = runTest {
        val client = FakeConnectNotificationClient()
        val manager = ConnectWebhookManager(client)

        val firstResult = manager.setup(config(), consentGiven = true, ownership = null)
        val created = assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(firstResult).data
        val record = assertIs<ConnectWebhookSetupResult.Created>(created).record
        val ownership = ownership(record)

        val secondResult = manager.setup(config(), consentGiven = true, ownership = ownership)
        val existing = assertIs<ConnectWebhookSetupResult.AlreadyExists>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(secondResult).data,
        )

        assertTrue(existing.ownedByArrMatey)
        assertEquals(1, client.createCalls)
        assertEquals(1, client.notifications.size)
    }

    @Test
    fun explicitConsentIsRequiredBeforeAnyApiCall() = runTest {
        val client = FakeConnectNotificationClient()
        val result = ConnectWebhookManager(client).setup(config(), consentGiven = false, ownership = null)

        assertIs<NetworkResult.Error>(result)
        assertEquals(0, client.listCalls)
        assertEquals(0, client.createCalls)
    }

    @Test
    fun permissionFailureDuringReadDoesNotWriteOrDeleteExistingConnections() = runTest {
        val existing = webhookResource(id = 7, destinationUrl = "https://other.example/webhooks/radarr/main")
        val client = FakeConnectNotificationClient(notifications = mutableListOf(existing)).apply {
            listError = NetworkResult.Error(code = 403)
        }

        val result = ConnectWebhookManager(client).setup(config(), consentGiven = true, ownership = null)

        assertIs<NetworkResult.Error>(result)
        assertEquals(listOf(existing), client.notifications)
        assertEquals(0, client.createCalls)
        assertEquals(0, client.deleteCalls)
    }

    @Test
    fun partialCreateFailureDoesNotDeleteAndRetryDetectsTheCreatedEntry() = runTest {
        val client = FakeConnectNotificationClient().apply { createErrorAfterPersist = true }
        val manager = ConnectWebhookManager(client)

        assertIs<NetworkResult.Error>(manager.setup(config(), consentGiven = true, ownership = null))
        assertEquals(1, client.notifications.size)
        assertEquals(0, client.deleteCalls)

        val retry = manager.setup(config(), consentGiven = true, ownership = null)
        val existing = assertIs<ConnectWebhookSetupResult.AlreadyExists>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(retry).data,
        )

        assertFalse(existing.ownedByArrMatey)
        assertEquals(1, client.createCalls)
        assertEquals(1, client.notifications.size)
    }

    @Test
    fun existingThirdPartyWebhookIsLeftUntouched() = runTest {
        val existing = webhookResource(id = 12, destinationUrl = config().destinationUrl, name = "Home automation")
        val client = FakeConnectNotificationClient(notifications = mutableListOf(existing))

        val result = ConnectWebhookManager(client).setup(config(), consentGiven = true, ownership = null)
        val setup = assertIs<ConnectWebhookSetupResult.AlreadyExists>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(result).data,
        )

        assertFalse(setup.ownedByArrMatey)
        assertEquals(existing, client.notifications.single())
        assertEquals(0, client.createCalls)
        assertEquals(0, client.updateCalls)
    }

    @Test
    fun testConnectionUsesTestEndpointWithoutPersistingAWebhook() = runTest {
        val client = FakeConnectNotificationClient()
        val result = ConnectWebhookManager(client).test(config())

        assertIs<NetworkResult.Success<Unit>>(result)
        assertEquals(1, client.testCalls)
        assertEquals(0, client.createCalls)
        assertTrue(client.notifications.isEmpty())
    }

    @Test
    fun setupPreservesUnknownSchemaAndFieldProperties() = runTest {
        val created = assertIs<ConnectWebhookSetupResult.Created>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(
                ConnectWebhookManager(FakeConnectNotificationClient())
                    .setup(config(), consentGiven = true, ownership = null),
            ).data,
        ).record

        assertEquals("preserved", created.resource["schemaExtension"]?.jsonPrimitive?.content)
        val field = (created.resource["fields"] as JsonArray).first() as JsonObject
        assertEquals("preserved", field["fieldExtension"]?.jsonPrimitive?.content)
    }

    @Test
    fun sonarrConfigurationEnablesImportCompleteWhileRadarrDoesNotReceiveThatTrigger() = runTest {
        val client = FakeConnectNotificationClient()
        val manager = ConnectWebhookManager(client)

        val sonarrResult = manager.setup(config(instanceType = "sonarr"), consentGiven = true, ownership = null)
        val sonarrRecord = assertIs<ConnectWebhookSetupResult.Created>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(sonarrResult).data,
        ).record
        assertTrue(sonarrRecord.resource["onImportComplete"]?.jsonPrimitive?.content == "true")

        val radarrResult =
            manager.setup(config(instanceId = "movies", instanceType = "radarr"), consentGiven = true, ownership = null)
        val radarrRecord = assertIs<ConnectWebhookSetupResult.Created>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(radarrResult).data,
        ).record
        assertEquals(null, radarrRecord.resource["onImportComplete"])
    }

    @Test
    fun disablingAndReEnablingOwnedWebhookIsReversible() = runTest {
        val client = FakeConnectNotificationClient()
        val manager = ConnectWebhookManager(client)
        val created = assertIs<ConnectWebhookSetupResult.Created>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(
                manager.setup(config(), consentGiven = true, ownership = null),
            ).data,
        ).record
        var ownership = ownership(created)

        val disabled = assertIs<NetworkResult.Success<ConnectWebhookRecord>>(
            manager.setEnabled(ownership, SERVER_URL, enabled = false) { ownership = it },
        ).data
        val enabled = assertIs<NetworkResult.Success<ConnectWebhookRecord>>(
            manager.setEnabled(ownership, SERVER_URL, enabled = true) {},
        ).data

        assertFalse(disabled.isEnabled)
        assertTrue(enabled.isEnabled)
        assertEquals(
            setOf(
                "onGrab",
                "onDownload",
                "onUpgrade",
                "onHealthIssue",
                "onHealthRestored",
                "onManualInteractionRequired",
            ),
            ownership.restoreEventNames,
        )
        assertTrue(enabled.resource["onGrab"]?.jsonPrimitive?.content == "true")
        assertEquals(1, client.notifications.size)
        assertEquals(2, client.updateCalls)
    }

    @Test
    fun rollbackRequiresConfirmationAndMatchingOwnership() = runTest {
        val client = FakeConnectNotificationClient()
        val manager = ConnectWebhookManager(client)
        val record = assertIs<ConnectWebhookSetupResult.Created>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(
                manager.setup(config(), consentGiven = true, ownership = null),
            ).data,
        ).record
        val ownership = ownership(record)

        assertIs<NetworkResult.Error>(manager.rollback(ownership, SERVER_URL, confirmed = false))
        assertIs<NetworkResult.Error>(manager.rollback(ownership, "https://other-server.example", confirmed = true))
        assertEquals(0, client.deleteCalls)

        assertIs<NetworkResult.Success<Unit>>(manager.rollback(ownership, SERVER_URL, confirmed = true))
        assertEquals(1, client.deleteCalls)
        assertTrue(client.notifications.isEmpty())
    }

    @Test
    fun changedOwnedRecordIsNotModifiedOrDeleted() = runTest {
        val client = FakeConnectNotificationClient()
        val manager = ConnectWebhookManager(client)
        val created = assertIs<ConnectWebhookSetupResult.Created>(
            assertIs<NetworkResult.Success<ConnectWebhookSetupResult>>(
                manager.setup(config(), consentGiven = true, ownership = null),
            ).data,
        ).record
        val ownership = ownership(created)
        val changed = webhookResource(created.id!!, "https://different.example/webhooks/radarr/main")
        client.notifications[0] = changed

        assertIs<NetworkResult.Error>(manager.setEnabled(ownership, SERVER_URL, enabled = false) {})
        assertIs<NetworkResult.Error>(manager.rollback(ownership, SERVER_URL, confirmed = true))
        assertEquals(0, client.updateCalls)
        assertEquals(0, client.deleteCalls)
        assertEquals(changed, client.notifications.single())
    }

    private fun config(
        instanceId: String = "main",
        instanceType: String = "radarr",
    ) = ConnectWebhookConfig(
        instanceId = instanceId,
        instanceType = instanceType,
        serverBaseUrl = SERVER_URL,
        destinationUrl = "https://relay.example/webhooks/$instanceType/$instanceId",
        username = "relay-user",
        password = "relay-password",
    )

    private fun ownership(record: ConnectWebhookRecord) = ConnectWebhookOwnership(
        instanceId = 42,
        notificationId = assertNotNull(record.id),
        serverBaseUrl = SERVER_URL,
        destinationUrl = record.destinationUrl ?: error("Missing webhook destination"),
    )

    private class FakeConnectNotificationClient(
        val notifications: MutableList<JsonObject> = mutableListOf(),
    ) : ConnectNotificationClient {
        var listCalls = 0
        var createCalls = 0
        var updateCalls = 0
        var deleteCalls = 0
        var testCalls = 0
        var listError: NetworkResult.Error? = null
        var createErrorAfterPersist = false

        override suspend fun getConnectNotifications(): NetworkResult<List<JsonObject>> {
            listCalls++
            return listError ?: NetworkResult.Success(notifications.toList())
        }

        override suspend fun getConnectNotificationSchema(): NetworkResult<List<JsonObject>> =
            NetworkResult.Success(listOf(webhookSchema()))

        override suspend fun testConnectNotification(notification: JsonObject): NetworkResult<Unit> {
            testCalls++
            return NetworkResult.Success(Unit)
        }

        override suspend fun createConnectNotification(notification: JsonObject): NetworkResult<JsonObject> {
            createCalls++
            val created = JsonObject(notification + ("id" to JsonPrimitive(createCalls)))
            notifications += created
            return if (createErrorAfterPersist) NetworkResult.Error(code = 500) else NetworkResult.Success(created)
        }

        override suspend fun updateConnectNotification(id: Int, notification: JsonObject): NetworkResult<Unit> {
            updateCalls++
            val index = notifications.indexOfFirst { it["id"]?.jsonPrimitive?.content == id.toString() }
            if (index < 0) return NetworkResult.Error(code = 404)
            notifications[index] = notification
            return NetworkResult.Success(Unit)
        }

        override suspend fun deleteConnectNotification(id: Int): NetworkResult<Unit> {
            deleteCalls++
            notifications.removeAll { it["id"]?.jsonPrimitive?.content == id.toString() }
            return NetworkResult.Success(Unit)
        }
    }

    companion object {
        private const val SERVER_URL = "https://radarr.example"

        private fun webhookSchema() = JsonObject(
            mapOf(
                "id" to JsonPrimitive(0),
                "name" to JsonPrimitive("Webhook"),
                "implementation" to JsonPrimitive("Webhook"),
                "implementationName" to JsonPrimitive("Webhook"),
                "configContract" to JsonPrimitive("WebhookSettings"),
                "schemaExtension" to JsonPrimitive("preserved"),
                "onGrab" to JsonPrimitive(true),
                "onDownload" to JsonPrimitive(true),
                "onUpgrade" to JsonPrimitive(true),
                "onHealthIssue" to JsonPrimitive(true),
                "onHealthRestored" to JsonPrimitive(true),
                "onManualInteractionRequired" to JsonPrimitive(true),
                "supportsOnGrab" to JsonPrimitive(true),
                "supportsOnDownload" to JsonPrimitive(true),
                "supportsOnUpgrade" to JsonPrimitive(true),
                "supportsOnImportComplete" to JsonPrimitive(true),
                "supportsOnHealthIssue" to JsonPrimitive(true),
                "supportsOnHealthRestored" to JsonPrimitive(true),
                "supportsOnManualInteractionRequired" to JsonPrimitive(true),
                "fields" to JsonArray(
                    listOf(
                        JsonObject(field("url") + ("fieldExtension" to JsonPrimitive("preserved"))),
                        field("method", "POST"),
                        field("username"),
                        field("password"),
                        field("headers"),
                    ),
                ),
            ),
        )

        private fun webhookResource(
            id: Int,
            destinationUrl: String,
            name: String = ConnectWebhookManager.APP_NOTIFICATION_NAME,
        ) = JsonObject(
            webhookSchema() +
                mapOf(
                    "id" to JsonPrimitive(id),
                    "name" to JsonPrimitive(name),
                    "fields" to JsonArray(
                        listOf(
                            field("url", destinationUrl),
                            field("method", "POST"),
                            field("username", "relay-user"),
                            field("password", "relay-password"),
                        ),
                    ),
                ),
        )

        private fun field(name: String, value: String? = null) = JsonObject(
            mapOf(
                "name" to JsonPrimitive(name),
                "value" to (value?.let(::JsonPrimitive) ?: kotlinx.serialization.json.JsonNull),
            ),
        )
    }
}
