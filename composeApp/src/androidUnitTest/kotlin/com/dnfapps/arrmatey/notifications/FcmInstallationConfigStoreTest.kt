package com.dnfapps.arrmatey.notifications

import android.app.Application
import android.content.Context
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(application = FcmInstallationTestApplication::class, sdk = [35])
class FcmInstallationConfigStoreTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private lateinit var store: FcmInstallationConfigStore
    private val enrollmentKey = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32) { it.toByte() })

    @Before
    fun setUp() {
        store = FcmInstallationConfigStore(context, TestFcmInstallationCredentialKeyStore())
        store.clear()
    }

    @After
    fun tearDown() {
        store.clear()
    }

    @Test
    fun `enrollment identity and credentials are protected before the first network request`() {
        store.saveEnrollment("https://relay.example.test", enrollmentKey)
        val firstEnrollment = assertNotNull(store.load())
        val installationId = assertNotNull(firstEnrollment.installationId)
        val managementCredential = assertNotNull(firstEnrollment.managementCredential)
        assertTrue(firstEnrollment.registrationPending)
        assertEquals(enrollmentKey, firstEnrollment.enrollmentKey)

        store.saveEnrollment("https://relay.example.test", enrollmentKey)
        val repeatedEnrollment = assertNotNull(store.load())
        assertEquals(installationId, repeatedEnrollment.installationId)
        assertEquals(managementCredential, repeatedEnrollment.managementCredential)
        assertFalse(repeatedEnrollment.toString().contains(enrollmentKey))
        assertFalse(repeatedEnrollment.toString().contains(managementCredential))

        val rawPreferences = context.getSharedPreferences("private_fcm_installations", Context.MODE_PRIVATE)
        assertFalse(rawPreferences.all.values.filterIsInstance<String>().any { it.contains(enrollmentKey) })
        assertFalse(rawPreferences.all.values.filterIsInstance<String>().any { it.contains(managementCredential) })

        store.completeEnrollment()
        val active = assertNotNull(store.load())
        assertFalse(active.registrationPending)
        assertNull(active.enrollmentKey)
        assertEquals(installationId, active.installationId)
        assertEquals(managementCredential, active.managementCredential)
    }

    @Test
    fun `revocation keeps credentials until confirmed then clears them`() {
        store.saveEnrollment("https://relay.example.test", enrollmentKey)
        store.completeEnrollment()

        assertTrue(store.requestRevocation())
        val pending = assertNotNull(store.load())
        assertTrue(pending.revocationPending)
        assertFalse(pending.registrationPending)
        assertNotNull(pending.managementCredential)

        store.completeRevocation()
        assertNull(store.load())
    }

    @Test
    fun `pending enrollment can be revoked without losing the owner key`() {
        store.saveEnrollment("https://relay.example.test", enrollmentKey)
        assertTrue(store.requestRevocation())

        val pending = assertNotNull(store.load())
        assertTrue(pending.registrationPending)
        assertTrue(pending.revocationPending)
        assertEquals(enrollmentKey, pending.enrollmentKey)
        assertNotNull(pending.installationId)
        assertNotNull(pending.managementCredential)
    }

    @Test
    fun `relay URL and active installation changes are validated`() {
        assertFails { store.saveEnrollment("http://relay.example.test", enrollmentKey) }
        assertFails { store.saveEnrollment("https://relay.example.test?token=bad", enrollmentKey) }
        assertFails { store.saveEnrollment("https://relay.example.test", "invalid") }

        store.saveEnrollment("http://localhost:8080", enrollmentKey)
        store.completeEnrollment()
        assertFails { store.saveEnrollment("https://another-relay.example.test", enrollmentKey) }
    }
}

class FcmInstallationTestApplication : Application()

internal class TestFcmInstallationCredentialKeyStore : FcmInstallationCredentialKeyStore {
    private var key: SecretKey? = null

    override fun getOrCreateKey(): SecretKey = key ?: SecretKeySpec(
        ByteArray(32).also(SecureRandom()::nextBytes),
        "AES",
    ).also { key = it }

    override fun deleteKey() {
        key = null
    }
}
