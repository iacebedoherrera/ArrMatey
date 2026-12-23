package com.dnfapps.arrmatey.permissions

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

@Composable
fun rememberNotificationPermissionHandler(
    onGranted: () -> Unit = {},
    onDenied: () -> Unit = {},
    onSettingsReturned: (Boolean) -> Unit = {},
): NotificationPermissionHandler {
    val context = LocalContext.current
    val currentOnGranted = rememberUpdatedState(onGranted)
    val currentOnDenied = rememberUpdatedState(onDenied)
    val currentOnSettingsReturned = rememberUpdatedState(onSettingsReturned)

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { isGranted ->
            if (isGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                currentOnGranted.value()
            } else {
                currentOnDenied.value()
            }
        }

    val settingsLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
        ) {
            val isGranted =
                notificationsAllowed(context)
            currentOnSettingsReturned.value(isGranted)
        }

    return remember(context, permissionLauncher) {
        object : NotificationPermissionHandler {
            override fun requestPermission() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val checkPermission =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS,
                        )
                    if (checkPermission == PackageManager.PERMISSION_GRANTED) {
                        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                            currentOnGranted.value()
                        } else {
                            currentOnDenied.value()
                        }
                    } else {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                } else if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                    currentOnGranted.value()
                } else {
                    currentOnDenied.value()
                }
            }

            override fun isGranted(): Boolean = notificationsAllowed(context)

            override fun openNotificationSettings() {
                val intent =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(
                            Settings.EXTRA_APP_PACKAGE,
                            context.packageName,
                        )
                    } else {
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = android.net.Uri.parse("package:${context.packageName}")
                        }
                    }
                settingsLauncher.launch(intent)
            }
        }
    }
}

private fun notificationsAllowed(context: android.content.Context): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled() &&
    (
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        )

interface NotificationPermissionHandler {
    fun requestPermission()

    fun isGranted(): Boolean

    fun openNotificationSettings()
}
