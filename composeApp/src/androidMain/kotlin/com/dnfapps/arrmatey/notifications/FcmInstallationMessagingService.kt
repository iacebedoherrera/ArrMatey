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
        val event = FcmNotificationEventParser.parse(message.data) ?: return
        FcmNotificationEventWorkScheduler.schedule(this, message.data, event.eventKey)
    }
}
