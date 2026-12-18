package com.dnfapps.arrmatey.fcmprototype

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.messaging.FirebaseMessaging

class PrototypeActivity : Activity() {
    private lateinit var tokenView: TextView
    private lateinit var statusView: TextView
    private lateinit var copyButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
        setContentView(createContent())
        requestNotificationPermissionIfNeeded()
        loadToken()
    }

    private fun createContent(): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            addView(
                TextView(this@PrototypeActivity).apply {
                    text = "Isolated FCM prototype · com.dnfapps.arrmatey.fcmprototype"
                    textSize = 18f
                },
                matchWidthWrapHeight(),
            )
            addView(
                TextView(this@PrototypeActivity).apply {
                    text = "Registration token (visible only on this screen):"
                    setPadding(0, 24, 0, 8)
                },
                matchWidthWrapHeight(),
            )
            tokenView =
                TextView(this@PrototypeActivity).apply {
                    text = "Retrieving token…"
                    setTextIsSelectable(true)
                }
            addView(tokenView, matchWidthWrapHeight())
            statusView =
                TextView(this@PrototypeActivity).apply {
                    setPadding(0, 12, 0, 0)
                }
            addView(statusView, matchWidthWrapHeight())
            copyButton =
                Button(this@PrototypeActivity).apply {
                    text = "Copy token"
                    isEnabled = false
                    setOnClickListener { copyToken() }
                }
            addView(copyButton, matchWidthWrapHeight())
        }

    private fun loadToken() {
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (token.isBlank()) {
                        statusView.text = "Firebase returned no token. Check the local configuration."
                        return@addOnSuccessListener
                    }
                    tokenView.text = token
                    statusView.text = "Token available. It is not logged."
                    copyButton.isEnabled = true
                }
                .addOnFailureListener {
                    tokenView.text = "Token unavailable"
                    statusView.text = "Could not retrieve the token. Check google-services.json and the local Firebase setup."
                }
        } catch (_: IllegalStateException) {
            tokenView.text = "Token unavailable"
            statusView.text = "Firebase is not configured. Add a local google-services.json to the module."
        }
    }

    private fun copyToken() {
        val token = tokenView.text.toString()
        if (token.isBlank() || token == "Token unavailable") return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("FCM test token", token))
        Toast.makeText(this, "Token copied to the local clipboard", Toast.LENGTH_SHORT).show()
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

    private fun matchWidthWrapHeight() =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )

    private companion object {
        const val CHANNEL_ID = "am09_fcm_prototype"
        const val REQUEST_NOTIFICATIONS = 9009
    }
}
