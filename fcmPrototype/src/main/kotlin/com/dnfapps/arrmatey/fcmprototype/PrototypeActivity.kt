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
                    text = "Prototipo FCM aislado · com.dnfapps.arrmatey.fcmprototype"
                    textSize = 18f
                },
                matchWidthWrapHeight(),
            )
            addView(
                TextView(this@PrototypeActivity).apply {
                    text = "Token de registro (solo visible en esta pantalla):"
                    setPadding(0, 24, 0, 8)
                },
                matchWidthWrapHeight(),
            )
            tokenView =
                TextView(this@PrototypeActivity).apply {
                    text = "Obteniendo token…"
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
                    text = "Copiar token"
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
                        statusView.text = "Firebase no devolvió un token. Revisa la configuración local."
                        return@addOnSuccessListener
                    }
                    tokenView.text = token
                    statusView.text = "Token disponible. No se registra en logs."
                    copyButton.isEnabled = true
                }
                .addOnFailureListener {
                    tokenView.text = "Token no disponible"
                    statusView.text = "No se pudo obtener el token. Revisa google-services.json y Firebase local."
                }
        } catch (_: IllegalStateException) {
            tokenView.text = "Token no disponible"
            statusView.text = "Firebase no está configurado. Añade google-services.json local al módulo."
        }
    }

    private fun copyToken() {
        val token = tokenView.text.toString()
        if (token.isBlank() || token == "Token no disponible") return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("FCM test token", token))
        Toast.makeText(this, "Token copiado al portapapeles local", Toast.LENGTH_SHORT).show()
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
