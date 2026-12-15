package com.dnfapps.arrmatey.fcmprototype

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FcmPrototypeMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        // The trusted sender contract is data-only. For legacy notification messages in the
        // background, FCM routes the notification to the system tray without invoking this callback.
        // This guard only applies when the callback runs; it cannot intercept system-tray delivery.
        if (message.notification != null) return

        FcmSyntheticMessageProcessor { notice ->
            FcmPrototypeNotificationPublisher(this).publish(notice)
        }.receive(message.data)
    }
}
