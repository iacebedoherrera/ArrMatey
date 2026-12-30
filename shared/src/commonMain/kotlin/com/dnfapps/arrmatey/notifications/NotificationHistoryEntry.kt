package com.dnfapps.arrmatey.notifications

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notification_history",
    indices = [Index(value = ["receivedAtEpochMillis"])],
)
data class NotificationHistoryEntry(
    @PrimaryKey val eventKey: String,
    val source: String,
    val remoteInstanceId: String,
    val localInstanceId: Long? = null,
    val eventId: String,
    val mediaId: Long? = null,
    val fileId: String? = null,
    val mediaTitle: String? = null,
    val mediaYear: Int? = null,
    val downloadId: String? = null,
    val downloadClient: String? = null,
    val eventType: String,
    val occurredAtEpochMillis: Long,
    val receivedAtEpochMillis: Long,
    val plexAvailable: Boolean? = null,
    val isRead: Boolean = false,
)
