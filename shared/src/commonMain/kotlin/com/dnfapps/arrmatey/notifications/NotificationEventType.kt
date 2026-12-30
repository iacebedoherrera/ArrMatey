package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.shared.*
import dev.icerock.moko.resources.StringResource
import kotlinx.serialization.Serializable

@Serializable
enum class NotificationEventType(
    val label: StringResource,
    val title: StringResource,
    val body: StringResource,
) {
    Grab(
        label = MR.strings.notification_event_grab,
        title = MR.strings.notification_event_grab_title,
        body = MR.strings.notification_event_grab_body,
    ),
    DownloadCompleted(
        label = MR.strings.notification_event_download_completed,
        title = MR.strings.notification_event_download_completed_title,
        body = MR.strings.notification_event_download_completed_body,
    ),
    Import(
        label = MR.strings.notification_event_import,
        title = MR.strings.notification_event_import_title,
        body = MR.strings.notification_event_import_body,
    ),
    Upgrade(
        label = MR.strings.notification_event_upgrade,
        title = MR.strings.notification_event_upgrade_title,
        body = MR.strings.notification_event_upgrade_body,
    ),
    Error(
        label = MR.strings.notification_event_error,
        title = MR.strings.notification_event_error_title,
        body = MR.strings.notification_event_error_body,
    ),
    ;

    companion object {
        val defaultEnabled: List<NotificationEventType> = entries
    }
}
