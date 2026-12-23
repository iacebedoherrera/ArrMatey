package com.dnfapps.arrmatey.notifications

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.dnfapps.arrmatey.database.migrations.migrations
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationHistoryMigrationTest {
    @Test
    fun migrationAddsHistoryTableAndKeepsExistingRows() {
        val connection = BundledSQLiteDriver().open(":memory:")
        try {
            connection.execSQL("CREATE TABLE instances (id INTEGER PRIMARY KEY NOT NULL, label TEXT NOT NULL)")
            connection.execSQL("INSERT INTO instances (id, label) VALUES (1, 'Radarr')")
            migrations.single { it.startVersion == 19 && it.endVersion == 20 }.migrate(connection)

            assertEquals(1L, connection.queryLong("SELECT COUNT(*) FROM instances WHERE id = 1 AND label = 'Radarr'"))
            val historyTableQuery = """
                SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'notification_history'
            """.trimIndent()
            val historyIndexQuery = """
                SELECT COUNT(*) FROM sqlite_master WHERE type = 'index'
                AND name = 'index_notification_history_receivedAtEpochMillis'
            """.trimIndent()
            assertEquals(
                1L,
                connection.queryLong(historyTableQuery),
            )
            assertEquals(
                1L,
                connection.queryLong(historyIndexQuery),
            )
        } finally {
            connection.close()
        }
    }
}

private fun SQLiteConnection.queryLong(sql: String): Long {
    val statement = prepare(sql)
    return try {
        check(statement.step())
        statement.getLong(0)
    } finally {
        statement.close()
    }
}
