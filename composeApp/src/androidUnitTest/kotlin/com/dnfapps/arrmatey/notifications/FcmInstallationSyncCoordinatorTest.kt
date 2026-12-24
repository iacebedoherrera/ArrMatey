package com.dnfapps.arrmatey.notifications

import android.content.Context
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.IOException
import java.util.Base64
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
@Config(application = FcmInstallationTestApplication::class, sdk = [35])
class FcmInstallationSyncCoordinatorTest {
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
    fun `temporary enrollment failure retries with the same protected installation identity`() = runTest {
        store.saveEnrollment("https://relay.example.test", enrollmentKey)
        val firstConfig = assertNotNull(store.load())
        val installationId = requireNotNull(firstConfig.installationId)
        val managementCredential = requireNotNull(firstConfig.managementCredential)
        var enrollmentAttempts = 0
        val submittedIdentities = mutableListOf<Pair<String, String>>()
        val endpoint = object : FcmInstallationEndpoint {
            override fun enroll(
                relayBaseUrl: String,
                enrollmentKey: String,
                installationId: String,
                managementCredential: String,
                token: String,
            ) {
                enrollmentAttempts++
                submittedIdentities += installationId to managementCredential
                if (enrollmentAttempts == 1) throw IOException("offline")
            }

            override fun rotate(relayBaseUrl: String, installationId: String, managementCredential: String, token: String) = Unit

            override fun revoke(relayBaseUrl: String, installationId: String, managementCredential: String) = Unit
        }
        val coordinator = FcmInstallationSyncCoordinator(store, endpoint) { "current-fcm-token-sentinel" }

        assertEquals(FcmSyncOutcome.RETRY, coordinator.sync())
        assertEquals(FcmSyncOutcome.COMPLETE, coordinator.sync())
        assertEquals(2, enrollmentAttempts)
        assertEquals(listOf(installationId to managementCredential, installationId to managementCredential), submittedIdentities)
        assertEquals(false, store.load()?.registrationPending)
        assertNull(store.load()?.enrollmentKey)
        val rawValues = context.getSharedPreferences("private_fcm_installations", Context.MODE_PRIVATE).all.values
        assertFalse(rawValues.filterIsInstance<String>().any { it.contains("current-fcm-token-sentinel") })
    }

    @Test
    fun `active installation rotates using its individual credential`() = runTest {
        store.saveEnrollment("https://relay.example.test", enrollmentKey)
        val config = assertNotNull(store.load())
        val installationId = requireNotNull(config.installationId)
        val managementCredential = requireNotNull(config.managementCredential)
        store.completeEnrollment()
        var rotation: Triple<String, String, String>? = null
        val endpoint = object : FcmInstallationEndpoint {
            override fun enroll(
                relayBaseUrl: String,
                enrollmentKey: String,
                installationId: String,
                managementCredential: String,
                token: String,
            ) = error("An active installation must not use the owner enrollment key")

            override fun rotate(
                relayBaseUrl: String,
                installationId: String,
                managementCredential: String,
                token: String,
            ) {
                rotation = Triple(installationId, managementCredential, token)
            }

            override fun revoke(relayBaseUrl: String, installationId: String, managementCredential: String) = Unit
        }
        val coordinator = FcmInstallationSyncCoordinator(store, endpoint) { "current-fcm-token-sentinel" }

        assertEquals(FcmSyncOutcome.COMPLETE, coordinator.sync())
        assertEquals(Triple(installationId, managementCredential, "current-fcm-token-sentinel"), rotation)
        assertNull(store.load()?.enrollmentKey)
        val rawValues = context.getSharedPreferences("private_fcm_installations", Context.MODE_PRIVATE).all.values
        assertFalse(rawValues.filterIsInstance<String>().any { it.contains("current-fcm-token-sentinel") })
    }

    @Test
    fun `pending revocation completes enrollment idempotently before removing the destination`() = runTest {
        store.saveEnrollment("https://relay.example.test", enrollmentKey)
        store.requestRevocation()
        var enrollmentAttempts = 0
        var revocationAttempts = 0
        val endpoint = object : FcmInstallationEndpoint {
            override fun enroll(
                relayBaseUrl: String,
                enrollmentKey: String,
                installationId: String,
                managementCredential: String,
                token: String,
            ) {
                enrollmentAttempts++
                if (enrollmentAttempts == 1) throw IOException("offline")
            }

            override fun rotate(relayBaseUrl: String, installationId: String, managementCredential: String, token: String) = Unit

            override fun revoke(relayBaseUrl: String, installationId: String, managementCredential: String) {
                revocationAttempts++
            }
        }
        val coordinator = FcmInstallationSyncCoordinator(store, endpoint) { "current-fcm-token-sentinel" }

        assertEquals(FcmSyncOutcome.RETRY, coordinator.sync())
        assertEquals(FcmSyncOutcome.COMPLETE, coordinator.sync())
        assertEquals(2, enrollmentAttempts)
        assertEquals(1, revocationAttempts)
        assertNull(store.load())
    }

    @Test
    fun `failed revocation keeps credentials so the worker can retry`() = runTest {
        store.saveEnrollment("https://relay.example.test", enrollmentKey)
        store.completeEnrollment()
        store.requestRevocation()
        var revocationAttempts = 0
        val endpoint = object : FcmInstallationEndpoint {
            override fun enroll(
                relayBaseUrl: String,
                enrollmentKey: String,
                installationId: String,
                managementCredential: String,
                token: String,
            ) = error("An active installation must not be enrolled again")

            override fun rotate(relayBaseUrl: String, installationId: String, managementCredential: String, token: String) = Unit

            override fun revoke(relayBaseUrl: String, installationId: String, managementCredential: String) {
                revocationAttempts++
                if (revocationAttempts == 1) throw IOException("offline")
            }
        }
        val coordinator = FcmInstallationSyncCoordinator(store, endpoint) { "current-fcm-token-sentinel" }

        assertEquals(FcmSyncOutcome.RETRY, coordinator.sync())
        assertEquals(true, store.load()?.revocationPending)
        assertEquals(FcmSyncOutcome.COMPLETE, coordinator.sync())
        assertEquals(2, revocationAttempts)
        assertNull(store.load())
    }
}
