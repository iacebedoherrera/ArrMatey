package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.utils.MokoStrings

data class NotificationEventContent(
    val title: String,
    val message: String,
)

class NotificationEventContentFormatter(
    private val strings: MokoStrings,
) {
    fun format(
        type: NotificationEventType,
        instanceName: String,
        mediaName: String?,
    ): NotificationEventContent {
        val safeMediaName = mediaName?.trim()?.takeIf(String::isNotEmpty)
        val message =
            if (safeMediaName == null) {
                strings.getString(
                    MR.strings.notification_event_generic_body,
                    listOf(instanceName, strings.getString(type.label)),
                )
            } else {
                strings.getString(type.body, listOf(instanceName, safeMediaName))
            }

        return NotificationEventContent(
            title = strings.getString(type.title),
            message = message,
        )
    }
}
