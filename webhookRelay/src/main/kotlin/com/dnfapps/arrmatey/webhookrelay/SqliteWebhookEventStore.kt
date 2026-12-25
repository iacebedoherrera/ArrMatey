package com.dnfapps.arrmatey.webhookrelay

import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant

class SqliteWebhookEventStore private constructor(
    private val connection: Connection,
) : WebhookEventStore {
    constructor(databaseUrl: String) : this(DriverManager.getConnection(databaseUrl)) {
        initializeSchema()
    }

    init {
        connection.createStatement().use { statement ->
            statement.execute("PRAGMA busy_timeout = 5000")
            statement.execute("PRAGMA journal_mode = WAL")
        }
    }

    @Synchronized
    override fun insertIfAbsent(event: NormalizedWebhookEvent, now: Instant): Boolean {
        val sql = """
            INSERT INTO webhook_event (
                event_id, correlation_id, source, instance_id, event_type, source_event_type,
                source_version, occurred_at, media_id, file_id, media_title, quality,
                download_id, media_year, download_client, delivery_state, attempt_count, next_attempt_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', 0, ?)
            ON CONFLICT(event_id) DO NOTHING
        """.trimIndent()
        return connection.prepareStatement(sql).use { statement ->
            statement.setString(1, event.eventId)
            statement.setString(2, event.correlationId)
            statement.setString(3, event.source.pathSegment)
            statement.setString(4, event.instanceId)
            statement.setString(5, event.type.name)
            statement.setString(6, event.sourceEventType)
            statement.setString(7, event.sourceVersion)
            statement.setString(8, event.occurredAt)
            statement.setString(9, event.mediaId)
            statement.setString(10, event.fileId)
            statement.setString(11, event.mediaTitle)
            statement.setString(12, event.quality)
            statement.setString(13, event.downloadId)
            if (event.mediaYear == null) {
                statement.setNull(14, java.sql.Types.INTEGER)
            } else {
                statement.setInt(14, event.mediaYear)
            }
            statement.setString(15, event.downloadClient)
            statement.setString(16, now.toString())
            statement.executeUpdate() == 1
        }
    }

    @Synchronized
    override fun pending(now: Instant, limit: Int): List<StoredWebhookEvent> {
        require(limit > 0)
        val sql = """
            SELECT * FROM webhook_event
            WHERE delivery_state = 'PENDING' AND next_attempt_at <= ?
            ORDER BY next_attempt_at ASC, occurred_at ASC
            LIMIT ?
        """.trimIndent()
        return connection.prepareStatement(sql).use { statement ->
            statement.setString(1, now.toString())
            statement.setInt(2, limit)
            statement.executeQuery().use { results ->
                buildList {
                    while (results.next()) add(results.toStoredEvent())
                }
            }
        }
    }

    @Synchronized
    override fun markAcceptedByTransport(eventId: String, acceptedAt: Instant) {
        connection.prepareStatement(
            "UPDATE webhook_event SET delivery_state = 'ACCEPTED_BY_TRANSPORT', delivered_at = ? WHERE event_id = ?",
        ).use { statement ->
            statement.setString(1, acceptedAt.toString())
            statement.setString(2, eventId)
            statement.executeUpdate()
        }
    }

    @Synchronized
    override fun markFailedPermanently(eventId: String) {
        connection.prepareStatement(
            "UPDATE webhook_event SET delivery_state = 'FAILED_FINAL', attempt_count = attempt_count + 1 WHERE event_id = ? AND delivery_state = 'PENDING'",
        ).use { statement ->
            statement.setString(1, eventId)
            statement.executeUpdate()
        }
    }

    @Synchronized
    override fun markFailed(eventId: String, nextAttemptAt: Instant, maxAttempts: Int) {
        require(maxAttempts > 0)
        connection.prepareStatement(
            """
                UPDATE webhook_event
                SET attempt_count = attempt_count + 1,
                    next_attempt_at = ?,
                    delivery_state = CASE WHEN attempt_count + 1 >= ? THEN 'FAILED_FINAL' ELSE 'PENDING' END
                WHERE event_id = ? AND delivery_state = 'PENDING'
            """.trimIndent(),
        ).use { statement ->
            statement.setString(1, nextAttemptAt.toString())
            statement.setInt(2, maxAttempts)
            statement.setString(3, eventId)
            statement.executeUpdate()
        }
    }

    @Synchronized
    override fun get(eventId: String): StoredWebhookEvent? = connection.prepareStatement(
        "SELECT * FROM webhook_event WHERE event_id = ?",
    ).use { statement ->
        statement.setString(1, eventId)
        statement.executeQuery().use { results ->
            if (results.next()) results.toStoredEvent() else null
        }
    }

    @Synchronized
    override fun deleteAcceptedBefore(cutoff: Instant): Int = connection.prepareStatement(
        "DELETE FROM webhook_event WHERE delivery_state = 'ACCEPTED_BY_TRANSPORT' AND julianday(delivered_at) < julianday(?)",
    ).use { statement ->
        statement.setString(1, cutoff.toString())
        statement.executeUpdate()
    }

    @Synchronized
    override fun close() {
        connection.close()
    }

    private fun initializeSchema() {
        connection.createStatement().use { statement ->
            statement.execute(
                """
                    CREATE TABLE IF NOT EXISTS webhook_event (
                        event_id TEXT PRIMARY KEY NOT NULL,
                        correlation_id TEXT NOT NULL,
                        source TEXT NOT NULL,
                        instance_id TEXT NOT NULL,
                        event_type TEXT NOT NULL,
                        source_event_type TEXT NOT NULL,
                        source_version TEXT NOT NULL,
                        occurred_at TEXT NOT NULL,
                        media_id TEXT,
                        file_id TEXT,
                        media_title TEXT,
                        quality TEXT,
                        download_client TEXT,
                        delivery_state TEXT NOT NULL,
                        attempt_count INTEGER NOT NULL DEFAULT 0,
                        next_attempt_at TEXT NOT NULL,
                        delivered_at TEXT
                    )
                """.trimIndent(),
            )
            statement.execute(
                "CREATE INDEX IF NOT EXISTS webhook_event_pending ON webhook_event(delivery_state, next_attempt_at)",
            )
            statement.execute(
                "UPDATE webhook_event SET delivery_state = 'ACCEPTED_BY_TRANSPORT' WHERE delivery_state = 'DELIVERED'",
            )
        }
        ensureColumn("download_id", "TEXT")
        ensureColumn("media_year", "INTEGER")
    }

    private fun ensureColumn(
        columnName: String,
        columnType: String,
    ) {
        val exists = connection.createStatement().use { statement ->
            statement.executeQuery("PRAGMA table_info(webhook_event)").use { results ->
                var found = false
                while (results.next()) {
                    if (results.getString("name") == columnName) found = true
                }
                found
            }
        }
        if (!exists) {
            connection.createStatement().use { statement ->
                statement.execute("ALTER TABLE webhook_event ADD COLUMN $columnName $columnType")
            }
        }
    }

    private fun java.sql.ResultSet.toStoredEvent(): StoredWebhookEvent {
        val source = WebhookSource.entries.first { it.pathSegment == getString("source") }
        val event = NormalizedWebhookEvent(
            eventId = getString("event_id"),
            correlationId = getString("correlation_id"),
            source = source,
            instanceId = getString("instance_id"),
            type = NormalizedEventType.valueOf(getString("event_type")),
            sourceEventType = getString("source_event_type"),
            sourceVersion = getString("source_version"),
            occurredAt = getString("occurred_at"),
            mediaId = getString("media_id"),
            fileId = getString("file_id"),
            mediaTitle = getString("media_title"),
            quality = getString("quality"),
            downloadClient = getString("download_client"),
            downloadId = getString("download_id"),
            mediaYear = getInt("media_year").takeUnless { wasNull() },
        )
        return StoredWebhookEvent(
            event = event,
            deliveryState = DeliveryState.valueOf(getString("delivery_state")),
            attemptCount = getInt("attempt_count"),
            nextAttemptAt = getString("next_attempt_at"),
        )
    }

    companion object {
        fun open(databasePath: String): SqliteWebhookEventStore = SqliteWebhookEventStore("jdbc:sqlite:$databasePath")

        fun inMemory(): SqliteWebhookEventStore = SqliteWebhookEventStore("jdbc:sqlite::memory:")
    }
}
