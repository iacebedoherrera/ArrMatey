package com.dnfapps.arrmatey.fcmprototype

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FcmPrototypeMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        if (message.notification != null) return

        FcmSyntheticMessageProcessor { notice ->
            FcmPrototypeNotificationPublisher(this).publish(notice)
        }.receive(message.data)
    }
}
