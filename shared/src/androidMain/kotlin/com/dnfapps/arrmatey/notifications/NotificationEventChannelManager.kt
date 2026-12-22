package com.dnfapps.arrmatey.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.utils.MokoStrings
import java.util.Locale

class NotificationEventChannelManager(
    private val context: Context,
    private val strings: MokoStrings,
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun channelId(
        instanceId: Long,
        eventType: NotificationEventType,
    ): String = "arrmatey_event_${instanceId}_${eventType.name.lowercase(Locale.ROOT)}"

    fun ensureChannelExists(
        instanceId: Long,
        instanceName: String,
        eventType: NotificationEventType,
    ): String {
        val channelId = channelId(instanceId, eventType)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val eventName = strings.getString(eventType.label)
            val channel =
                NotificationChannel(
                    channelId,
                    strings.getString(MR.strings.notification_event_channel_title, listOf(instanceName, eventName)),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = strings.getString(MR.strings.notification_event_channel_description, listOf(instanceName, eventName))
                }
            notificationManager.createNotificationChannel(channel)
        }
        return channelId
    }
}
