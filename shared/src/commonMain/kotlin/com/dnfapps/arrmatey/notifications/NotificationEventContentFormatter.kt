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
        plexAvailable: Boolean? = null,
    ): NotificationEventContent {
        val safeMediaName = mediaName?.trim()?.takeIf(String::isNotEmpty)
        val message =
            if (safeMediaName == null) {
                strings.getString(
                    MR.strings.notification_event_generic_body,
                    listOf(instanceName, strings.getString(type.label)),
                )
            } else {
                val body = when {
                    type == NotificationEventType.Import && plexAvailable == true ->
                        MR.strings.notification_event_import_plex_available_body
                    type == NotificationEventType.Import && plexAvailable == false ->
                        MR.strings.notification_event_import_plex_unconfirmed_body
                    type == NotificationEventType.Import -> MR.strings.notification_event_import_plex_unverified_body
                    else -> type.body
                }
                strings.getString(body, listOf(instanceName, safeMediaName))
            }

        return NotificationEventContent(
            title = strings.getString(type.title),
            message = message,
        )
    }
}
