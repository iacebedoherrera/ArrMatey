package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.downloadclient.model.DownloadClient
import com.dnfapps.arrmatey.downloadclient.model.DownloadClientType
import com.dnfapps.arrmatey.instances.model.InstanceType
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationNavigationResolverTest {
    @Test
    fun routesMovieAndSeriesEventsToTheMatchedLocalInstance() {
        val movie = entry(source = "radarr", mediaId = 42, localInstanceId = 7)
        val series = entry(source = "sonarr", mediaId = 84, localInstanceId = 9)

        assertEquals(
            NotificationNavigationTarget.Media(InstanceType.Radarr, 42, 7),
            NotificationNavigationResolver.resolve(movie, emptyList()),
        )
        assertEquals(
            NotificationNavigationTarget.Media(InstanceType.Sonarr, 84, 9),
            NotificationNavigationResolver.resolve(series, emptyList()),
        )
    }

    @Test
    fun routesDownloadOnlyWhenClientAndDownloadMatchUniquely() {
        val clients = listOf(client(3, "Main qBittorrent"), client(4, "Other"))
        val download = entry(
            eventType = NotificationEventType.Grab.name,
            downloadId = "hash-123",
            downloadClient = "Main qBittorrent",
        )

        assertEquals(
            NotificationNavigationTarget.Download(3, "hash-123"),
            NotificationNavigationResolver.resolve(download, clients),
        )
    }

    @Test
    fun ambiguousDownloadClientFallsBackToMediaOrHistory() {
        val clients = listOf(client(3, "qBittorrent"), client(4, "qbittorrent"))
        val withMedia = entry(
            eventType = NotificationEventType.DownloadCompleted.name,
            downloadId = "hash-123",
            downloadClient = "qBittorrent",
            mediaId = 42,
            localInstanceId = 7,
        )
        val withoutMedia = withMedia.copy(source = "other", mediaId = null, localInstanceId = null)

        assertEquals(
            NotificationNavigationTarget.Media(InstanceType.Radarr, 42, 7),
            NotificationNavigationResolver.resolve(withMedia, clients),
        )
        assertEquals(
            NotificationNavigationTarget.History,
            NotificationNavigationResolver.resolve(withoutMedia, clients),
        )
    }

    private fun entry(
        source: String = "radarr",
        eventType: String = NotificationEventType.Import.name,
        mediaId: Long? = null,
        localInstanceId: Long? = null,
        downloadId: String? = null,
        downloadClient: String? = null,
    ) = NotificationHistoryEntry(
        eventKey = "radarr:main:${"a".repeat(64)}",
        source = source,
        remoteInstanceId = "main",
        localInstanceId = localInstanceId,
        eventId = "a".repeat(64),
        mediaId = mediaId,
        downloadId = downloadId,
        downloadClient = downloadClient,
        eventType = eventType,
        occurredAtEpochMillis = 1,
        receivedAtEpochMillis = 1,
    )

    private fun client(
        id: Long,
        label: String,
    ) = DownloadClient(
        id = id,
        type = DownloadClientType.QBittorrent,
        label = label,
        url = "http://$id.example",
    )
}
