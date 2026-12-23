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
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.shared.icon
import com.dnfapps.arrmatey.utils.MokoStrings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
        if (!notificationsAllowed(applicationContext)) return

        val since = store.cursor() ?: config.initialSinceEpochSeconds.toString()
        val lines = NtfyNotificationClient().poll(config, since)
        val instanceRepository = GlobalContext.get().get<InstanceRepository>()
        val strings = GlobalContext.get().get<MokoStrings>()
        val publisher = AndroidNotificationEventPublisher(applicationContext, strings)

        lines.forEach { line ->
            val ntfyMessageId = NtfyNotificationEventParser.ntfyMessageId(line) ?: return@forEach
            val event = NtfyNotificationEventParser.parse(line)
            if (event != null && !process(event, instanceRepository, store, publisher)) return
            store.saveCursor(ntfyMessageId)
        }
    }

    private suspend fun process(
        event: NtfyNotificationEvent,
        instanceRepository: InstanceRepository,
        store: NtfyNotificationConfigStore,
        publisher: AndroidNotificationEventPublisher,
    ): Boolean {
        val eventKey = "${event.source}:${event.remoteInstanceId}:${event.eventId}"
        if (store.hasCompletedEvent(eventKey)) return true

        val instance = findInstance(event, instanceRepository) ?: return true
        if (!instance.isNotificationEnabledFor(event.type)) {
            store.markEventCompleted(eventKey)
            return true
        }
        if (!notificationsAllowed(applicationContext)) return false

        val channelId = publisher.ensureChannel(instance, event.type)
        if (publisher.isChannelBlocked(channelId)) return false

        store.markEventPending(eventKey)
        if (!publisher.publish(eventKey, instance, event)) return false
        store.markEventCompleted(eventKey)
        return true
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
    ): Boolean {
        if (!compatNotifications.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val channelId = ensureChannel(instance, event.type)
        val content = formatter.format(event.type, instance.label, event.mediaTitle)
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
