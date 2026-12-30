package com.dnfapps.arrmatey.fcmprototype

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

internal class FcmPrototypeNotificationPublisher(
    private val context: Context,
) {
    fun publish(notice: GenericPrototypeNotice) {
        ensureChannel()
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(notice.title)
                .setContentText(notice.body)
                .setAutoCancel(true)
                .build()

        notificationManager().notify(NOTIFICATION_ID, notification)
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                "Prueba de FCM ArrMatey",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        notificationManager().createNotificationChannel(channel)
    }

    private fun notificationManager(): NotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private companion object {
        const val CHANNEL_ID = "am09_fcm_prototype"
        const val NOTIFICATION_ID = 9009
    }
}
