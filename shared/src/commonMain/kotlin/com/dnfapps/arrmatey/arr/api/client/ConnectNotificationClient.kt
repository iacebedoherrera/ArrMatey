package com.dnfapps.arrmatey.arr.api.client

import com.dnfapps.networking.NetworkResult
import kotlinx.serialization.json.JsonObject

/** API endpoints used to manage Connect notifications in Radarr and Sonarr. */
interface ConnectNotificationClient {
    suspend fun getConnectNotifications(): NetworkResult<List<JsonObject>>

    suspend fun getConnectNotificationSchema(): NetworkResult<List<JsonObject>>

    suspend fun testConnectNotification(notification: JsonObject): NetworkResult<Unit>

    suspend fun createConnectNotification(notification: JsonObject): NetworkResult<JsonObject>

    suspend fun updateConnectNotification(id: Int, notification: JsonObject): NetworkResult<Unit>

    suspend fun deleteConnectNotification(id: Int): NetworkResult<Unit>
}
