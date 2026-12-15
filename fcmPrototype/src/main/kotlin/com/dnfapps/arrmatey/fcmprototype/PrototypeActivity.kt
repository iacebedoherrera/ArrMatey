package com.dnfapps.arrmatey.fcmprototype

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView

class PrototypeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            TextView(this).apply {
                text = "Prototipo FCM aislado. Requiere la configuración local de Firebase de prueba."
                textSize = 18f
                setPadding(32, 32, 32, 32)
            },
        )
        createNotificationChannel()
        requestNotificationPermissionIfNeeded()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                "Prueba de FCM ArrMatey",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
        }
    }

    private companion object {
        const val CHANNEL_ID = "am09_fcm_prototype"
        const val REQUEST_NOTIFICATIONS = 9009
    }
}
