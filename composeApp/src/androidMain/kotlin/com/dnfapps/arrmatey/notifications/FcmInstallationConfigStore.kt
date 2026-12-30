package com.dnfapps.arrmatey.notifications

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.security.KeyStore
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class FcmInstallationConfig(
    val relayBaseUrl: String,
    val enrollmentKey: String?,
    val installationId: String?,
    val managementCredential: String?,
    val registrationPending: Boolean,
    val revocationPending: Boolean,
) {
    override fun toString(): String = "FcmInstallationConfig(relayBaseUrl=$relayBaseUrl, enrollmentKey=[redacted], installationId=$installationId, " +
        "managementCredential=[redacted], registrationPending=$registrationPending, revocationPending=$revocationPending)"
}

internal interface FcmInstallationCredentialKeyStore {
    fun getOrCreateKey(): SecretKey

    fun deleteKey()
}

private class AndroidFcmInstallationCredentialKeyStore : FcmInstallationCredentialKeyStore {
    override fun getOrCreateKey(): SecretKey {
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

    override fun deleteKey() {
        KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }.deleteEntry(KEY_ALIAS)
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "ArrMateyFcmInstallationCredentials"
    }
}

class FcmInstallationConfigStore internal constructor(
    context: Context,
    private val credentialKeyStore: FcmInstallationCredentialKeyStore,
) {
    constructor(context: Context) : this(context, AndroidFcmInstallationCredentialKeyStore())

    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun load(): FcmInstallationConfig? {
        val relayBaseUrl = preferences.getString(KEY_BASE_URL, null) ?: return null
        return FcmInstallationConfig(
            relayBaseUrl = relayBaseUrl,
            enrollmentKey = preferences.getString(KEY_ENROLLMENT_KEY, null)?.let(::decrypt),
            installationId = preferences.getString(KEY_INSTALLATION_ID, null),
            managementCredential = preferences.getString(KEY_MANAGEMENT_CREDENTIAL, null)?.let(::decrypt),
            registrationPending = preferences.getBoolean(KEY_REGISTRATION_PENDING, false),
            revocationPending = preferences.getBoolean(KEY_REVOCATION_PENDING, false),
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observe(): Flow<FcmInstallationConfig?> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(load()) }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(load())
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    fun saveEnrollment(
        relayBaseUrl: String,
        enrollmentKey: String,
    ) {
        val normalizedUrl = normalizeFcmRelayBaseUrl(relayBaseUrl)
        require(isValidEnrollmentKey(enrollmentKey)) { "Invalid FCM enrollment key" }
        val current = load()
        if (current?.registrationPending == true) {
            require(current.relayBaseUrl == normalizedUrl && current.enrollmentKey == enrollmentKey) {
                "Finish or disconnect the pending FCM registration first"
            }
            return
        }
        require(current?.installationId == null && current?.revocationPending != true) {
            "Disconnect this FCM installation before changing its relay"
        }
        val installationId = UUID.randomUUID().toString()
        val managementCredential = createManagementCredential()
        check(
            preferences.edit()
                .putString(KEY_BASE_URL, normalizedUrl)
                .putString(KEY_ENROLLMENT_KEY, encrypt(enrollmentKey))
                .putString(KEY_INSTALLATION_ID, installationId)
                .putString(KEY_MANAGEMENT_CREDENTIAL, encrypt(managementCredential))
                .putBoolean(KEY_REGISTRATION_PENDING, true)
                .putBoolean(KEY_REVOCATION_PENDING, false)
                .commit(),
        ) { "Could not save FCM installation settings" }
    }

    fun completeEnrollment() {
        check(preferences.getBoolean(KEY_REGISTRATION_PENDING, false)) { "FCM registration is not pending" }
        check(
            preferences.edit()
                .remove(KEY_ENROLLMENT_KEY)
                .putBoolean(KEY_REGISTRATION_PENDING, false)
                .commit(),
        ) { "Could not complete FCM installation registration" }
    }

    fun requestRevocation(): Boolean {
        val config = load()
        if (config?.installationId == null) {
            clear()
            return false
        }
        check(config.managementCredential != null) { "FCM installation credential is unavailable" }
        val installationId = preferences.getString(KEY_INSTALLATION_ID, null) ?: run {
            clear()
            return false
        }
        check(installationId.matches(INSTALLATION_ID_PATTERN)) { "Invalid FCM installation id" }
        check(!preferences.getString(KEY_MANAGEMENT_CREDENTIAL, null).isNullOrBlank()) {
            "FCM installation credential is unavailable"
        }
        val editor = preferences.edit().putBoolean(KEY_REVOCATION_PENDING, true)
        if (!config.registrationPending) editor.remove(KEY_ENROLLMENT_KEY)
        check(editor.commit()) { "Could not save FCM revocation state" }
        return true
    }

    fun completeRevocation() {
        clear()
    }

    fun clear() {
        check(preferences.edit().clear().commit()) { "Could not clear FCM installation settings" }
        runCatching { credentialKeyStore.deleteKey() }
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, credentialKeyStore.getOrCreateKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String? = runCatching {
        val combined = Base64.decode(value, Base64.NO_WRAP)
        require(combined.size > GCM_NONCE_BYTES)
        val nonce = combined.copyOfRange(0, GCM_NONCE_BYTES)
        val encrypted = combined.copyOfRange(GCM_NONCE_BYTES, combined.size)
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, credentialKeyStore.getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, nonce))
        String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }.getOrNull()

    private fun isValidEnrollmentKey(value: String): Boolean {
        if (!value.matches(ENROLLMENT_KEY_PATTERN)) return false
        return runCatching { Base64.decode(value, Base64.URL_SAFE or Base64.NO_WRAP).size == 32 }.getOrDefault(false)
    }

    private companion object {
        const val PREFERENCES_NAME = "private_fcm_installations"
        const val KEY_BASE_URL = "relay_base_url"
        const val KEY_ENROLLMENT_KEY = "encrypted_enrollment_key"
        const val KEY_INSTALLATION_ID = "installation_id"
        const val KEY_MANAGEMENT_CREDENTIAL = "encrypted_management_credential"
        const val KEY_REGISTRATION_PENDING = "registration_pending"
        const val KEY_REVOCATION_PENDING = "revocation_pending"
        const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_NONCE_BYTES = 12
        const val GCM_TAG_BITS = 128
        val ENROLLMENT_KEY_PATTERN = Regex("[A-Za-z0-9_-]{43}")
        val INSTALLATION_ID_PATTERN = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
    }
}

private fun createManagementCredential(): String = Base64.encodeToString(
    ByteArray(32).also(secureRandom::nextBytes),
    Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING,
)

private val secureRandom = SecureRandom()
