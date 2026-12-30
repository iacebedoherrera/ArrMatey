package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.downloadclient.model.DownloadClient
import com.dnfapps.arrmatey.instances.model.InstanceType

sealed interface NotificationNavigationTarget {
    data class Media(
        val type: InstanceType,
        val mediaId: Long,
        val instanceId: Long,
    ) : NotificationNavigationTarget

    data class Download(
        val clientId: Long,
        val itemId: String,
    ) : NotificationNavigationTarget

    data object History : NotificationNavigationTarget
}

object NotificationNavigationResolver {
    fun resolve(
        entry: NotificationHistoryEntry,
        downloadClients: List<DownloadClient>,
    ): NotificationNavigationTarget {
        if (entry.eventType in setOf(NotificationEventType.Grab.name, NotificationEventType.DownloadCompleted.name)) {
            val downloadId = entry.downloadId?.takeIf(String::isNotBlank)
            val downloadClient = entry.downloadClient?.let(::normalizeClientName)
            if (downloadId != null && downloadClient != null) {
                val matches = downloadClients.filter { client ->
                    normalizeClientName(client.label) == downloadClient ||
                        normalizeClientName(client.type.name) == downloadClient
                }
                if (matches.size == 1) {
                    return NotificationNavigationTarget.Download(matches.single().id, downloadId)
                }
            }
        }

        val instanceType = when (entry.source) {
            "radarr" -> InstanceType.Radarr
            "sonarr" -> InstanceType.Sonarr
            else -> return NotificationNavigationTarget.History
        }
        val mediaId = entry.mediaId?.takeIf { it > 0 } ?: return NotificationNavigationTarget.History
        val instanceId = entry.localInstanceId?.takeIf { it > 0 } ?: return NotificationNavigationTarget.History
        return NotificationNavigationTarget.Media(instanceType, mediaId, instanceId)
    }

    private fun normalizeClientName(value: String): String = value
        .filter(Char::isLetterOrDigit)
        .lowercase()
}
