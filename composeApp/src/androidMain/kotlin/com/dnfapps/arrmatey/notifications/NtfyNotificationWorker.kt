package com.dnfapps.arrmatey.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dnfapps.arrmatey.MainActivity
import com.dnfapps.arrmatey.database.InstanceRepository
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.instances.model.InstanceType
import com.dnfapps.arrmatey.mediaserver.model.MediaServerType
import com.dnfapps.arrmatey.mediaserver.repository.MediaServerManager
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.shared.icon
import com.dnfapps.arrmatey.utils.MokoStrings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.context.GlobalContext

class NtfyNotificationWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        withContext(Dispatchers.IO) { syncNotifications() }
        Result.success()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        Result.retry()
    }

    private suspend fun syncNotifications() {
        val store = NtfyNotificationConfigStore(applicationContext)
        val config = store.load() ?: return

        val since = store.cursor() ?: config.initialSinceEpochSeconds.toString()
        val lines = NtfyNotificationClient().poll(config, since)
        val instanceRepository = GlobalContext.get().get<InstanceRepository>()
        val historyRepository = GlobalContext.get().get<NotificationHistoryRepository>()
        val mediaServerManager = GlobalContext.get().get<MediaServerManager>()
        val strings = GlobalContext.get().get<MokoStrings>()
        val publisher = AndroidNotificationEventPublisher(applicationContext, strings)

        lines.forEach { line ->
            val ntfyMessageId = NtfyNotificationEventParser.ntfyMessageId(line) ?: return@forEach
            val event = NtfyNotificationEventParser.parse(line)
            if (event != null &&
                !process(event, instanceRepository, historyRepository, mediaServerManager, store, publisher)
            ) {
                return
            }
            store.saveCursor(ntfyMessageId)
        }
    }

    private suspend fun process(
        event: NtfyNotificationEvent,
        instanceRepository: InstanceRepository,
        historyRepository: NotificationHistoryRepository,
        mediaServerManager: MediaServerManager,
        store: NtfyNotificationConfigStore,
        publisher: AndroidNotificationEventPublisher,
    ): Boolean {
        val eventKey = event.eventKey

        val instance = findInstance(event, instanceRepository) ?: return true
        if (!instance.isNotificationEnabledFor(event.type)) {
            store.markEventCompleted(eventKey)
            return true
        }

        val existingEntry = historyRepository.find(eventKey)
        val plexAvailable = existingEntry?.plexAvailable ?: verifyPlexAvailability(event, mediaServerManager)
        val entry = existingEntry?.copy(plexAvailable = plexAvailable) ?: NotificationHistoryEntry(
            eventKey = eventKey,
            source = event.source,
            remoteInstanceId = event.remoteInstanceId,
            localInstanceId = instance.id,
            eventId = event.eventId,
            mediaId = event.mediaId,
            fileId = event.fileId?.toString(),
            mediaTitle = event.mediaTitle,
            mediaYear = event.mediaYear,
            downloadId = event.downloadId,
            downloadClient = event.downloadClient,
            eventType = event.type.name,
            occurredAtEpochMillis = event.occurredAtEpochSeconds
                ?.takeIf { it in 0..253_402_300_799L }
                ?.times(1_000L)
                ?: System.currentTimeMillis(),
            receivedAtEpochMillis = System.currentTimeMillis(),
            plexAvailable = plexAvailable,
        )
        historyRepository.save(entry)

        if (store.hasCompletedEvent(eventKey)) return true
        if (!notificationsAllowed(applicationContext)) {
            store.markEventCompleted(eventKey)
            return true
        }

        val channelId = publisher.ensureChannel(instance, event.type)
        if (publisher.isChannelBlocked(channelId)) {
            store.markEventCompleted(eventKey)
            return true
        }

        store.markEventPending(eventKey)
        if (!publisher.publish(eventKey, instance, event, plexAvailable)) return false
        store.markEventCompleted(eventKey)
        return true
    }

    private suspend fun verifyPlexAvailability(
        event: NtfyNotificationEvent,
        mediaServerManager: MediaServerManager,
    ): Boolean? {
        if (event.type != NotificationEventType.Import) return null
        val mediaTitle = event.mediaTitle?.takeIf(String::isNotBlank) ?: return null
        val repository = mediaServerManager.getRepository(MediaServerType.Plex) ?: return null
        return try {
            withTimeoutOrNull(PLEX_CHECK_TIMEOUT_MILLIS) {
                PlexAvailabilityMatcher.verify(
                    repository = repository,
                    source = event.source,
                    mediaTitle = mediaTitle,
                    mediaYear = event.mediaYear,
                )
            } ?: return null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return null
        }
    }

    private suspend fun findInstance(
        event: NtfyNotificationEvent,
        instanceRepository: InstanceRepository,
    ): Instance? {
        val type = when (event.source) {
            "radarr" -> InstanceType.Radarr
            "sonarr" -> InstanceType.Sonarr
            else -> return null
        }
        val instances = instanceRepository.getInstancesByType(type)
        val exactMatches = instances.filter { instance ->
            val relayId = instance.notificationRelayId?.trim()?.takeIf(String::isNotEmpty) ?: instance.id.toString()
            relayId == event.remoteInstanceId
        }
        if (exactMatches.size == 1) return exactMatches.single()
        if (exactMatches.isNotEmpty()) return null

        return instances.singleOrNull { it.notificationRelayId.isNullOrBlank() }
    }

    private fun notificationsAllowed(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    private companion object {
        const val PLEX_CHECK_TIMEOUT_MILLIS = 10_000L
    }
}

private class AndroidNotificationEventPublisher(
    private val context: Context,
    strings: MokoStrings,
) {
    private val channelManager = NotificationEventChannelManager(context, strings)
    private val formatter = NotificationEventContentFormatter(strings)
    private val systemNotifications = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val compatNotifications = NotificationManagerCompat.from(context)

    fun ensureChannel(
        instance: Instance,
        eventType: NotificationEventType,
    ): String = channelManager.ensureChannelExists(instance.id, instance.label, eventType)

    fun isChannelBlocked(channelId: String): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        systemNotifications.getNotificationChannel(channelId)?.importance == NotificationManager.IMPORTANCE_NONE

    fun publish(
        eventKey: String,
        instance: Instance,
        event: NtfyNotificationEvent,
        plexAvailable: Boolean?,
    ): Boolean {
        if (!compatNotifications.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val channelId = ensureChannel(instance, event.type)
        val content = formatter.format(event.type, instance.label, event.mediaTitle, plexAvailable)
        val notificationTag = "arrmatey:event:$eventKey"
        val notificationIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("arrmatey://notification/${Uri.encode(eventKey)}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            eventKey.hashCode(),
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(MR.images.icon.drawableResId)
            .setContentTitle(content.title)
            .setContentText(content.message)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        return try {
            compatNotifications.notify(notificationTag, 0, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
