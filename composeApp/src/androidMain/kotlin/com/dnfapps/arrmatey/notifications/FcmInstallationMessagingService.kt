package com.dnfapps.arrmatey.notifications

import com.google.firebase.messaging.FirebaseMessagingService

class FcmInstallationMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        FcmInstallationWorkScheduler.schedule(this)
    }
}
