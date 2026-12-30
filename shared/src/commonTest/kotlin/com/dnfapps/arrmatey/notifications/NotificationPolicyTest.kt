package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.database.EncryptedString
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.instances.model.InstanceType
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationPolicyTest {
    @Test
    fun notificationPolicyRequiresMasterAndEnabledEventCategory() {
        val instance =
            Instance(
                type = InstanceType.Sonarr,
                label = "Series",
                url = "http://localhost:8989",
                apiKey = EncryptedString(""),
                notificationsEnabled = true,
                enabledNotificationEvents = listOf(NotificationEventType.Grab, NotificationEventType.Error),
            )

        assertTrue(instance.isNotificationEnabledFor(NotificationEventType.Grab))
        assertTrue(instance.isNotificationEnabledFor(NotificationEventType.Error))
        assertFalse(instance.isNotificationEnabledFor(NotificationEventType.Import))
    }

    @Test
    fun notificationPolicyIsIsolatedPerInstance() {
        val enabledInstance =
            Instance(
                id = 1,
                type = InstanceType.Sonarr,
                label = "Series",
                url = "http://localhost:8989",
                apiKey = EncryptedString(""),
                notificationsEnabled = true,
                enabledNotificationEvents = listOf(NotificationEventType.Import),
            )
        val disabledInstance =
            Instance(
                id = 2,
                type = InstanceType.Sonarr,
                label = "Series secondary",
                url = "http://localhost:8990",
                apiKey = EncryptedString(""),
                notificationsEnabled = true,
                enabledNotificationEvents = listOf(NotificationEventType.Grab),
            )

        assertTrue(enabledInstance.isNotificationEnabledFor(NotificationEventType.Import))
        assertFalse(disabledInstance.isNotificationEnabledFor(NotificationEventType.Import))
    }

    @Test
    fun notificationPolicyRespectsTheMasterSwitch() {
        val instance =
            Instance(
                type = InstanceType.Sonarr,
                label = "Series",
                url = "http://localhost:8989",
                apiKey = EncryptedString(""),
                notificationsEnabled = false,
            )

        assertFalse(instance.isNotificationEnabledFor(NotificationEventType.Grab))
    }
}
