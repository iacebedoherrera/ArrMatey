package com.dnfapps.arrmatey.notifications

data class NotificationEvent(
    val transportMessageId: String?,
    val source: String,
    val remoteInstanceId: String,
    val eventId: String,
    val type: NotificationEventType,
    val mediaTitle: String?,
    val mediaId: Long? = null,
    val fileId: Long? = null,
    val mediaYear: Int? = null,
    val downloadId: String? = null,
    val downloadClient: String? = null,
    val occurredAtEpochSeconds: Long? = null,
) {
    val eventKey: String
        get() = NotificationEventKey.create(source, remoteInstanceId, eventId)
}
