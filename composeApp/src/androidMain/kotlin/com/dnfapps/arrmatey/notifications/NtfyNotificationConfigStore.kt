package com.dnfapps.arrmatey.notifications

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.net.URI
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class NtfyNotificationConfig(
    val baseUrl: String,
    val topic: String,
    val accessToken: String,
    val initialSinceEpochSeconds: Long,
)

class NtfyNotificationConfigStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun load(): NtfyNotificationConfig? {
        val baseUrl = preferences.getString(KEY_BASE_URL, null) ?: return null
        val topic = preferences.getString(KEY_TOPIC, null) ?: return null
        val encryptedToken = preferences.getString(KEY_TOKEN, null) ?: return null
        val accessToken = decrypt(encryptedToken) ?: return null
        return NtfyNotificationConfig(
            baseUrl = baseUrl,
            topic = topic,
            accessToken = accessToken,
            initialSinceEpochSeconds = preferences.getLong(KEY_INITIAL_SINCE, 0),
        )
    }

    fun save(
        baseUrl: String,
        topic: String,
        accessToken: String,
    ) {
        val normalizedUrl = normalizeBaseUrl(baseUrl)
        require(topic.matches(TOPIC_PATTERN)) { "Invalid ntfy topic" }
        require(accessToken.isNotBlank()) { "An ntfy read token is required" }

        val changedConnection =
            preferences.getString(KEY_BASE_URL, null) != normalizedUrl ||
                preferences.getString(KEY_TOPIC, null) != topic
        val editor = preferences.edit()
            .putString(KEY_BASE_URL, normalizedUrl)
            .putString(KEY_TOPIC, topic)
            .putString(KEY_TOKEN, encrypt(accessToken.trim()))
        if (changedConnection) {
            editor
                .putLong(KEY_INITIAL_SINCE, System.currentTimeMillis() / 1000L)
                .remove(KEY_CURSOR)
                .remove(KEY_EVENT_LEDGER)
        }
        check(editor.commit()) { "Could not save ntfy settings" }
    }

    fun clear() {
        preferences.edit().clear().commit()
        runCatching {
            val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
            keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    fun cursor(): String? = preferences.getString(KEY_CURSOR, null)

    fun initialSinceEpochSeconds(): Long = preferences.getLong(KEY_INITIAL_SINCE, System.currentTimeMillis() / 1000L)

    fun saveCursor(messageId: String) {
        check(preferences.edit().putString(KEY_CURSOR, messageId).commit()) { "Could not save ntfy cursor" }
    }

    fun hasCompletedEvent(eventKey: String): Boolean = ledger()[eventKey]?.first == "completed"

    fun markEventPending(eventKey: String) {
        updateLedger(eventKey, "pending")
    }

    fun markEventCompleted(eventKey: String) {
        updateLedger(eventKey, "completed")
    }

    fun isEventPending(eventKey: String): Boolean = ledger()[eventKey]?.first == "pending"

    private fun updateLedger(
        eventKey: String,
        status: String,
    ) {
        val values = ledger().toMutableMap()
        values[eventKey] = status to (System.currentTimeMillis() / 1000L)
        val retained = values.entries
            .sortedByDescending { it.value.second }
            .take(MAX_LEDGER_ENTRIES)
            .associate { it.key to it.value }
        preferences.edit()
            .putStringSet(KEY_EVENT_LEDGER, retained.mapTo(mutableSetOf()) { (key, value) -> "$key|${value.first}|${value.second}" })
            .commit()
            .also { check(it) { "Could not save notification event state" } }
    }

    private fun ledger(): Map<String, Pair<String, Long>> {
        val cutoff = System.currentTimeMillis() / 1000L - EVENT_RETENTION_SECONDS
        val records = preferences.getStringSet(KEY_EVENT_LEDGER, emptySet()).orEmpty()
        val parsed = records.mapNotNull { record ->
            val lastSeparator = record.lastIndexOf('|')
            val statusSeparator = record.lastIndexOf('|', lastSeparator - 1)
            if (lastSeparator < 0 || statusSeparator < 0) return@mapNotNull null
            val timestamp = record.substring(lastSeparator + 1).toLongOrNull() ?: return@mapNotNull null
            if (timestamp < cutoff) return@mapNotNull null
            val key = record.substring(0, statusSeparator)
            val status = record.substring(statusSeparator + 1, lastSeparator)
            if (key.isBlank() || status !in setOf("pending", "completed")) return@mapNotNull null
            key to (status to timestamp)
        }
        return parsed.toMap()
    }

    private fun normalizeBaseUrl(value: String): String {
        val uri = URI.create(value.trim())
        val loopback = uri.host in LOOPBACK_HOSTS
        require(uri.scheme.equals("https", ignoreCase = true) || (uri.scheme.equals("http", ignoreCase = true) && loopback)) {
            "ntfy must use HTTPS except on loopback"
        }
        require(!uri.host.isNullOrBlank() && uri.userInfo == null && uri.query == null && uri.fragment == null) {
            "Invalid ntfy URL"
        }
        return uri.toASCIIString().trimEnd('/')
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val combined = cipher.iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String? = runCatching {
        val combined = Base64.decode(value, Base64.NO_WRAP)
        require(combined.size > GCM_IV_LENGTH)
        val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
        val encrypted = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_LENGTH, iv))
        String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }.getOrNull()

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE).run {
            init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build(),
            )
            generateKey()
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "private_ntfy_notifications"
        const val KEY_BASE_URL = "base_url"
        const val KEY_TOPIC = "topic"
        const val KEY_TOKEN = "encrypted_read_token"
        const val KEY_CURSOR = "last_ntfy_message_id"
        const val KEY_INITIAL_SINCE = "initial_since_epoch_seconds"
        const val KEY_EVENT_LEDGER = "event_ledger"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "ArrMateyNtfyReadToken"
        const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_LENGTH = 12
        const val GCM_TAG_LENGTH = 128
        const val EVENT_RETENTION_SECONDS = 3 * 24 * 60 * 60L
        const val MAX_LEDGER_ENTRIES = 10_000
        val TOPIC_PATTERN = Regex("[A-Za-z0-9_-]{1,128}")
        val LOOPBACK_HOSTS = setOf("localhost", "127.0.0.1", "::1")
    }
}
