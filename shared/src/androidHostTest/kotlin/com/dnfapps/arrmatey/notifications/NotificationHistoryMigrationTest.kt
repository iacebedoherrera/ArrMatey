package com.dnfapps.arrmatey.notifications

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import com.dnfapps.arrmatey.database.migrations.migrations
import io.mockk.every
import io.mockk.mockk
import java.sql.Connection as JdbcConnection
import java.sql.DriverManager
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationHistoryMigrationTest {
    @Test
    fun migrationPreservesVersion19DataAndMatchesVersion20Schema() {
        DriverManager.getConnection("jdbc:sqlite::memory:").use { database ->
            val version19 = readSchema(19)
            createDatabase(database, version19)
            database.execute("PRAGMA user_version = 19")
            database.execute(
                "INSERT INTO instances (type, label, url, apiKey, noApiKeyRequired, enabled, slowInstance, selected, " +
                    "notificationsEnabled, enabledNotificationEvents, headers, localNetworkEnabled, localNetworkSsids, " +
                    "seerrAuthType, sessionToken, tlsTrustMode) " +
                    "VALUES ('RADARR', 'Local Radarr', 'https://radarr.local', '', 0, 1, 0, 0, 1, '[]', '{}', 0, '', 'NONE', '', 'SYSTEM')",
            )

            val connection = mockk<SQLiteConnection>()
            every { connection.prepare(any()) } answers {
                val sql = firstArg<String>()
                val statement = mockk<SQLiteStatement>(relaxed = true)
                every { statement.step() } answers {
                    database.execute(sql)
                    false
                }
                statement
            }
            migrations.single { it.startVersion == 19 && it.endVersion == 20 }.migrate(connection)

            val version20 = readSchema(20)
            applySetupQueries(database, version20)
            database.execute("PRAGMA user_version = 20")

            assertEquals(20, database.queryInt("PRAGMA user_version"))
            assertEquals("Local Radarr", database.queryString("SELECT label FROM instances WHERE url = 'https://radarr.local'"))
            assertEquals(
                version20.identityHash(),
                database.queryString("SELECT identity_hash FROM room_master_table WHERE id = 42"),
            )
            assertEquals(
                version20.notificationHistoryColumns(),
                database.queryStrings("PRAGMA table_info(notification_history)", "name"),
            )
        }
    }

    private fun readSchema(version: Int): JsonObject {
        val path = "/com.dnfapps.arrmatey.database.ArrMateyDatabase/$version.json"
        val contents = javaClass.getResourceAsStream(path)?.bufferedReader()?.use { it.readText() }
            ?: error("Missing Room schema resource: $path")
        return Json.parseToJsonElement(contents).jsonObject.getValue("database").jsonObject
    }

    private fun createDatabase(
        database: JdbcConnection,
        schema: JsonObject,
    ) {
        schema.getValue("entities").jsonArray.forEach { entityElement ->
            val entity = entityElement.jsonObject
            val tableName = entity.getValue("tableName").jsonPrimitive.content
            val createSql = entity.getValue("createSql").jsonPrimitive.content
            database.execute(createSql.replace("\${TABLE_NAME}", tableName))
            entity["indices"]?.jsonArray?.forEach { indexElement ->
                val indexSql = indexElement.jsonObject.getValue("createSql").jsonPrimitive.content
                database.execute(indexSql.replace("\${TABLE_NAME}", tableName))
            }
        }
        applySetupQueries(database, schema)
    }

    private fun applySetupQueries(
        database: JdbcConnection,
        schema: JsonObject,
    ) {
        schema.getValue("setupQueries").jsonArray.forEach { query ->
            database.execute(query.jsonPrimitive.content)
        }
    }

    private fun JsonObject.identityHash(): String = getValue("identityHash").jsonPrimitive.content

    private fun JsonObject.notificationHistoryColumns(): List<String> =
        getValue("entities").jsonArray
            .single { it.jsonObject.getValue("tableName").jsonPrimitive.content == "notification_history" }
            .jsonObject
            .getValue("fields")
            .jsonArray
            .map { it.jsonObject.getValue("columnName").jsonPrimitive.content }

    private fun JdbcConnection.execute(sql: String) {
        createStatement().use { it.execute(sql) }
    }

    private fun JdbcConnection.queryInt(sql: String): Int =
        createStatement().use { statement ->
            statement.executeQuery(sql).use { resultSet ->
                resultSet.next()
                resultSet.getInt(1)
            }
        }

    private fun JdbcConnection.queryString(sql: String): String =
        createStatement().use { statement ->
            statement.executeQuery(sql).use { resultSet ->
                resultSet.next()
                resultSet.getString(1)
            }
        }

    private fun JdbcConnection.queryStrings(
        sql: String,
        column: String,
    ): List<String> =
        createStatement().use { statement ->
            statement.executeQuery(sql).use { resultSet ->
                buildList {
                    while (resultSet.next()) add(resultSet.getString(column))
                }
            }
        }
}
