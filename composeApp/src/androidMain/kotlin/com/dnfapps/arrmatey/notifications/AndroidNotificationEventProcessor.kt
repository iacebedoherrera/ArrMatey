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
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.context.GlobalContext

internal class AndroidNotificationEventProcessor(context: Context) {
    private val applicationContext = context.applicationContext
    private val instanceRepository = GlobalContext.get().get<InstanceRepository>()
    private val historyRepository = GlobalContext.get().get<NotificationHistoryRepository>()
    private val mediaServerManager = GlobalContext.get().get<MediaServerManager>()
    private val publisher = AndroidNotificationEventPublisher(
        applicationContext,
        GlobalContext.get().get<MokoStrings>(),
    )
    private val ledger = NotificationEventLedgerStore(applicationContext)

    suspend fun process(event: NotificationEvent): Boolean {
        val eventKey = event.eventKey
        val instance = findInstance(event) ?: return true
        if (!instance.isNotificationEnabledFor(event.type)) {
            ledger.markEventCompleted(eventKey)
            return true
        }

        val existingEntry = historyRepository.find(eventKey)
        val plexAvailable = existingEntry?.plexAvailable ?: verifyPlexAvailability(event)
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

        if (ledger.hasCompletedEvent(eventKey)) return true
        if (!notificationsAllowed()) {
            ledger.markEventCompleted(eventKey)
            return true
        }

        val channelId = publisher.ensureChannel(instance, event.type)
        if (publisher.isChannelBlocked(channelId)) {
            ledger.markEventCompleted(eventKey)
            return true
        }

        ledger.markEventPending(eventKey)
        if (!publisher.publish(eventKey, instance, event, plexAvailable)) return false
        ledger.markEventCompleted(eventKey)
        return true
    }

    private suspend fun verifyPlexAvailability(event: NotificationEvent): Boolean? {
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

    private suspend fun findInstance(event: NotificationEvent): Instance? {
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

    private fun notificationsAllowed(): Boolean {
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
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
        event: NotificationEvent,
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
