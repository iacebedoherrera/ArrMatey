package com.dnfapps.arrmatey.notifications

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import com.dnfapps.arrmatey.database.migrations.migrations
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NotificationHistoryMigrationTest {
    @Test
    fun migrationCreatesHistoryTableAndIndexWithoutChangingExistingTables() {
        val sqlStatements = mutableListOf<String>()
        val statement = mockk<SQLiteStatement>(relaxed = true)
        val connection = mockk<SQLiteConnection>()
        every { statement.step() } returns true
        every { connection.prepare(capture(sqlStatements)) } returns statement

        migrations.single { it.startVersion == 19 && it.endVersion == 20 }.migrate(connection)

        assertEquals(2, sqlStatements.size)
        assertTrue(sqlStatements[0].startsWith("CREATE TABLE IF NOT EXISTS notification_history"))
        assertTrue(sqlStatements[1].startsWith("CREATE INDEX IF NOT EXISTS index_notification_history_receivedAtEpochMillis"))
    }
}
