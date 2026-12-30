package com.dnfapps.arrmatey.notifications

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationHistoryDao {
    @Query("SELECT * FROM notification_history ORDER BY receivedAtEpochMillis DESC, eventKey DESC LIMIT :limit")
    fun observeLatest(limit: Int): Flow<List<NotificationHistoryEntry>>

    @Query("SELECT * FROM notification_history WHERE eventKey = :eventKey LIMIT 1")
    suspend fun findByEventKey(eventKey: String): NotificationHistoryEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: NotificationHistoryEntry)

    @Query(
        "DELETE FROM notification_history " +
            "WHERE eventKey NOT IN (SELECT eventKey FROM notification_history " +
            "ORDER BY receivedAtEpochMillis DESC, eventKey DESC LIMIT :limit)",
    )
    suspend fun removeOlderThanLimit(limit: Int)

    @Transaction
    suspend fun upsertAndTrim(
        entry: NotificationHistoryEntry,
        limit: Int,
    ) {
        upsert(entry)
        removeOlderThanLimit(limit)
    }

    @Query("UPDATE notification_history SET isRead = :isRead WHERE eventKey = :eventKey")
    suspend fun setRead(
        eventKey: String,
        isRead: Boolean,
    )

    @Query("UPDATE notification_history SET isRead = CASE WHEN isRead = 0 THEN 1 ELSE 0 END WHERE eventKey = :eventKey")
    suspend fun toggleRead(eventKey: String)
}
