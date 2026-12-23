package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.instances.model.Instance

fun Instance.isNotificationEnabledFor(type: NotificationEventType): Boolean = notificationsEnabled &&
    this.type.supportsNotifications &&
    type in enabledNotificationEvents
