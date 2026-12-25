package com.dnfapps.arrmatey.webhookrelay

import java.security.MessageDigest
import java.security.SecureRandom
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

enum class FcmEnrollmentResult {
    CREATED,
    UPDATED,
    UNAUTHORIZED,
    REVOKED,
}

enum class FcmRevocationResult {
    REVOKED,
    NOT_FOUND,
    UNAUTHORIZED,
}

class StoredFcmInstallation(
    val installationId: String,
    private val registrationToken: String,
) {
    internal fun tokenForSend(): String = registrationToken

    override fun toString(): String = "StoredFcmInstallation(installationId=$installationId)"
}

interface FcmInstallationStore : AutoCloseable {
    fun enroll(
        installationId: String,
        managementCredential: String,
        token: String,
        now: Instant,
    ): FcmEnrollmentResult

    fun rotate(
        installationId: String,
        managementCredential: String,
        token: String,
        now: Instant,
    ): Boolean

    fun revoke(
        installationId: String,
        managementCredential: String,
        now: Instant,
    ): FcmRevocationResult

    fun activeInstallations(): List<StoredFcmInstallation>

    fun invalidateToken(
        installationId: String,
        expectedToken: String,
        now: Instant,
    ): Boolean

    fun activeTokens(): List<String> = activeInstallations().map(StoredFcmInstallation::tokenForSend)
}

class SqliteFcmInstallationStore private constructor(
    private val connection: Connection,
    encryptionKey: SecretKey,
) : FcmInstallationStore {
    private val tokenCipher = FcmTokenCipher(encryptionKey)

    constructor(databaseUrl: String, encryptionKey: SecretKey) : this(
        DriverManager.getConnection(databaseUrl),
        encryptionKey,
    ) {
        initializeSchema()
    }

    init {
        connection.createStatement().use { statement ->
            statement.execute("PRAGMA busy_timeout = 5000")
            statement.execute("PRAGMA journal_mode = WAL")
        }
    }

    @Synchronized
    override fun enroll(
        installationId: String,
        managementCredential: String,
        token: String,
        now: Instant,
    ): FcmEnrollmentResult {
        requireValidFcmInstallationId(installationId)
        requireValidFcmManagementCredential(managementCredential)
        requireValidFcmToken(token)
        val encryptedToken = tokenCipher.encrypt(token)
        val existing = credentialRecord(installationId)
        if (existing != null) {
            if (!matches(existing.hash, managementCredential)) return FcmEnrollmentResult.UNAUTHORIZED
            if (existing.revoked) return FcmEnrollmentResult.REVOKED
            connection.prepareStatement(
                "UPDATE fcm_installation SET encrypted_token = ?, updated_at = ? WHERE installation_id = ? AND revoked_at IS NULL",
            ).use { statement ->
                statement.setBytes(1, encryptedToken)
                statement.setString(2, now.toString())
                statement.setString(3, installationId)
                return if (statement.executeUpdate() == 1) FcmEnrollmentResult.UPDATED else FcmEnrollmentResult.REVOKED
            }
        }
        connection.prepareStatement(
            """
                INSERT INTO fcm_installation (
                    installation_id, management_credential_hash, encrypted_token, created_at, updated_at, revoked_at
                ) VALUES (?, ?, ?, ?, ?, NULL)
            """.trimIndent(),
        ).use { statement ->
            statement.setString(1, installationId)
            statement.setBytes(2, digest(managementCredential))
            statement.setBytes(3, encryptedToken)
            statement.setString(4, now.toString())
            statement.setString(5, now.toString())
            statement.executeUpdate()
        }
        return FcmEnrollmentResult.CREATED
    }

    @Synchronized
    override fun rotate(
        installationId: String,
        managementCredential: String,
        token: String,
        now: Instant,
    ): Boolean {
        requireValidFcmToken(token)
        val existing = credentialRecord(installationId) ?: return false
        if (!matches(existing.hash, managementCredential) || existing.revoked) return false
        return connection.prepareStatement(
            """
                UPDATE fcm_installation
                SET encrypted_token = ?, updated_at = ?
                WHERE installation_id = ? AND revoked_at IS NULL
            """.trimIndent(),
        ).use { statement ->
            statement.setBytes(1, tokenCipher.encrypt(token))
            statement.setString(2, now.toString())
            statement.setString(3, installationId)
            statement.executeUpdate() == 1
        }
    }

    @Synchronized
    override fun revoke(
        installationId: String,
        managementCredential: String,
        now: Instant,
    ): FcmRevocationResult {
        val existing = credentialRecord(installationId) ?: return FcmRevocationResult.NOT_FOUND
        if (!matches(existing.hash, managementCredential)) return FcmRevocationResult.UNAUTHORIZED
        if (existing.revoked) return FcmRevocationResult.REVOKED
        val updated = connection.prepareStatement(
            """
                UPDATE fcm_installation
                SET encrypted_token = NULL, revoked_at = COALESCE(revoked_at, ?)
                WHERE installation_id = ?
            """.trimIndent(),
        ).use { statement ->
            statement.setString(1, now.toString())
            statement.setString(2, installationId)
            statement.executeUpdate() == 1
        }
        return if (updated) FcmRevocationResult.REVOKED else FcmRevocationResult.NOT_FOUND
    }

    @Synchronized
    override fun activeInstallations(): List<StoredFcmInstallation> = connection.createStatement().use { statement ->
        statement.executeQuery(
            "SELECT installation_id, encrypted_token FROM fcm_installation WHERE encrypted_token IS NOT NULL AND revoked_at IS NULL",
        ).use { results ->
            buildList {
                while (results.next()) {
                    add(
                        StoredFcmInstallation(
                            installationId = results.getString("installation_id"),
                            registrationToken = tokenCipher.decrypt(results.getBytes("encrypted_token")),
                        ),
                    )
                }
            }
        }
    }

    @Synchronized
    override fun invalidateToken(
        installationId: String,
        expectedToken: String,
        now: Instant,
    ): Boolean {
        requireValidFcmInstallationId(installationId)
        requireValidFcmToken(expectedToken)
        val encryptedToken = connection.prepareStatement(
            "SELECT encrypted_token FROM fcm_installation WHERE installation_id = ? AND revoked_at IS NULL",
        ).use { statement ->
            statement.setString(1, installationId)
            statement.executeQuery().use { results ->
                if (results.next()) results.getBytes("encrypted_token") else null
            }
        } ?: return false
        val currentToken = tokenCipher.decrypt(encryptedToken)
        if (!MessageDigest.isEqual(currentToken.toByteArray(Charsets.UTF_8), expectedToken.toByteArray(Charsets.UTF_8))) {
            return false
        }
        return connection.prepareStatement(
            "UPDATE fcm_installation SET encrypted_token = NULL, updated_at = ? WHERE installation_id = ? AND revoked_at IS NULL AND encrypted_token = ?",
        ).use { statement ->
            statement.setString(1, now.toString())
            statement.setString(2, installationId)
            statement.setBytes(3, encryptedToken)
            statement.executeUpdate() == 1
        }
    }

    @Synchronized
    override fun close() {
        connection.close()
    }

    private fun credentialRecord(installationId: String): CredentialRecord? = connection.prepareStatement(
        "SELECT management_credential_hash, revoked_at FROM fcm_installation WHERE installation_id = ?",
    ).use { statement ->
        statement.setString(1, installationId)
        statement.executeQuery().use { results ->
            if (results.next()) CredentialRecord(results.getBytes("management_credential_hash"), results.getString("revoked_at") != null) else null
        }
    }

    private data class CredentialRecord(val hash: ByteArray, val revoked: Boolean)

    private fun initializeSchema() {
        connection.createStatement().use { statement ->
            statement.execute(
                """
                    CREATE TABLE IF NOT EXISTS fcm_installation (
                        installation_id TEXT PRIMARY KEY NOT NULL,
                        management_credential_hash BLOB NOT NULL,
                        encrypted_token BLOB,
                        created_at TEXT NOT NULL,
                        updated_at TEXT NOT NULL,
                        revoked_at TEXT
                    )
                """.trimIndent(),
            )
            statement.execute(
                "CREATE INDEX IF NOT EXISTS fcm_installation_active ON fcm_installation(revoked_at)",
            )
        }
    }

    companion object {
        fun open(
            databasePath: String,
            encryptionKey: SecretKey,
        ): SqliteFcmInstallationStore = SqliteFcmInstallationStore("jdbc:sqlite:$databasePath", encryptionKey)

        fun inMemory(encryptionKey: SecretKey): SqliteFcmInstallationStore = SqliteFcmInstallationStore("jdbc:sqlite::memory:", encryptionKey)
    }
}

internal fun requireValidFcmToken(token: String) {
    require(token.isNotBlank() && token.length <= MAX_FCM_TOKEN_CHARS && token.none { it.isWhitespace() || Character.isISOControl(it) })
}

internal fun requireValidFcmInstallationId(installationId: String) {
    require(installationId.matches(INSTALLATION_ID_PATTERN))
}

internal fun requireValidFcmManagementCredential(managementCredential: String) {
    require(managementCredential.matches(MANAGEMENT_CREDENTIAL_PATTERN))
}

internal fun parseBearerCredential(header: String?): String? {
    val value = header?.trim()?.split(Regex("\\s+"), limit = 2) ?: return null
    if (value.size != 2 || !value[0].equals("Bearer", ignoreCase = true)) return null
    return value[1].takeIf(String::isNotBlank)
}

private class FcmTokenCipher(private val encryptionKey: SecretKey) {
    fun encrypt(token: String): ByteArray {
        val nonce = ByteArray(GCM_NONCE_BYTES).also(secureRandom::nextBytes)
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, encryptionKey, GCMParameterSpec(GCM_TAG_BITS, nonce))
        val encrypted = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        return nonce + encrypted
    }

    fun decrypt(encryptedToken: ByteArray): String {
        require(encryptedToken.size > GCM_NONCE_BYTES)
        val nonce = encryptedToken.copyOfRange(0, GCM_NONCE_BYTES)
        val encrypted = encryptedToken.copyOfRange(GCM_NONCE_BYTES, encryptedToken.size)
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, encryptionKey, GCMParameterSpec(GCM_TAG_BITS, nonce))
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    companion object {
        private const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_NONCE_BYTES = 12
        private const val GCM_TAG_BITS = 128
        private val secureRandom = SecureRandom()
    }
}

private fun digest(value: String): ByteArray = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.US_ASCII))

private fun matches(expectedHash: ByteArray, supplied: String): Boolean {
    if (!supplied.matches(MANAGEMENT_CREDENTIAL_PATTERN)) return false
    return MessageDigest.isEqual(expectedHash, digest(supplied))
}

private const val MAX_FCM_TOKEN_CHARS = 4096
private val INSTALLATION_ID_PATTERN = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
private val MANAGEMENT_CREDENTIAL_PATTERN = Regex("[A-Za-z0-9_-]{43}")
