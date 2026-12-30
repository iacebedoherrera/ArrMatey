package com.dnfapps.arrmatey.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FcmInstallationMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        FcmInstallationWorkScheduler.schedule(this)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        FcmNotificationEventMessageHandler { data, eventKey ->
            FcmNotificationEventWorkScheduler.schedule(this, data, eventKey)
        }.handle(message.data)
    }
}
