package com.dnfapps.arrmatey.notifications

import android.content.Context
import com.dnfapps.arrmatey.notifications.webhook.ConnectWebhookOwnership
import com.dnfapps.arrmatey.notifications.webhook.ConnectWebhookOwnershipStore

class AndroidConnectWebhookOwnershipStore(context: Context) : ConnectWebhookOwnershipStore {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun get(instanceId: Long): ConnectWebhookOwnership? {
        val key = instanceId.toString()
        val notificationId = preferences.getInt(key + NOTIFICATION_ID_SUFFIX, -1).takeIf { it >= 0 } ?: return null
        val serverBaseUrl = preferences.getString(key + SERVER_URL_SUFFIX, null) ?: return null
        val destinationUrl = preferences.getString(key + DESTINATION_URL_SUFFIX, null) ?: return null
        val restoreEventNames =
            preferences.getString(key + RESTORE_EVENT_NAMES_SUFFIX, null)
                ?.split(',')
                ?.filter(String::isNotBlank)
                ?.toSet()
        return ConnectWebhookOwnership(instanceId, notificationId, serverBaseUrl, destinationUrl, restoreEventNames)
    }

    override fun save(ownership: ConnectWebhookOwnership) {
        val key = ownership.instanceId.toString()
        val restoreEventNames = ownership.restoreEventNames
        check(
            preferences.edit()
                .putInt(key + NOTIFICATION_ID_SUFFIX, ownership.notificationId)
                .putString(key + SERVER_URL_SUFFIX, ownership.serverBaseUrl)
                .putString(key + DESTINATION_URL_SUFFIX, ownership.destinationUrl)
                .also { editor ->
                    if (restoreEventNames == null) {
                        editor.remove(key + RESTORE_EVENT_NAMES_SUFFIX)
                    } else {
                        editor.putString(
                            key + RESTORE_EVENT_NAMES_SUFFIX,
                            restoreEventNames.sorted().joinToString(","),
                        )
                    }
                }
                .commit(),
        ) { "Could not save Connect webhook ownership" }
    }

    override fun clear(instanceId: Long) {
        val key = instanceId.toString()
        check(
            preferences.edit()
                .remove(key + NOTIFICATION_ID_SUFFIX)
                .remove(key + SERVER_URL_SUFFIX)
                .remove(key + DESTINATION_URL_SUFFIX)
                .remove(key + RESTORE_EVENT_NAMES_SUFFIX)
                .commit(),
        ) { "Could not clear Connect webhook ownership" }
    }

    private companion object {
        const val PREFERENCES_NAME = "connect_webhook_ownership"
        const val NOTIFICATION_ID_SUFFIX = ".notification_id"
        const val SERVER_URL_SUFFIX = ".server_url"
        const val DESTINATION_URL_SUFFIX = ".destination_url"
        const val RESTORE_EVENT_NAMES_SUFFIX = ".restore_event_names"
    }
}
