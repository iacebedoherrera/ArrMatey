package com.dnfapps.arrmatey.webhookrelay

import java.nio.file.Files
import java.time.Instant
import java.util.Base64
import javax.crypto.spec.SecretKeySpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class SqliteFcmInstallationStoreTest {
    private val now = Instant.parse("2026-12-24T08:00:00Z")
    private val encryptionKey = SecretKeySpec(ByteArray(32) { it.toByte() }, "AES")
    private val firstId = "12345678-1234-1234-1234-123456789abc"
    private val secondId = "22345678-1234-1234-1234-123456789abc"
    private val firstCredential = credential(1)
    private val secondCredential = credential(2)

    @Test
    fun `retrying enrollment with the same id and credential replaces the token`() {
        val store = SqliteFcmInstallationStore.inMemory(encryptionKey)
        try {
            assertEquals(FcmEnrollmentResult.CREATED, store.enroll(firstId, firstCredential, "initial-fcm-token-sentinel", now))
            assertEquals(FcmEnrollmentResult.UPDATED, store.enroll(firstId, firstCredential, "rotated-fcm-token-sentinel", now.plusSeconds(5)))
            assertEquals(listOf("rotated-fcm-token-sentinel"), store.activeTokens())
            assertFalse(store.activeTokens().contains("initial-fcm-token-sentinel"))
            assertEquals(FcmEnrollmentResult.UNAUTHORIZED, store.enroll(firstId, secondCredential, "unauthorized-token", now))
            assertEquals(listOf("rotated-fcm-token-sentinel"), store.activeTokens())
        } finally {
            store.close()
        }
    }

    @Test
    fun `multiple installations remain isolated through rotation and revocation`() {
        val store = SqliteFcmInstallationStore.inMemory(encryptionKey)
        try {
            assertEquals(FcmEnrollmentResult.CREATED, store.enroll(firstId, firstCredential, "first-installation-token", now))
            assertEquals(FcmEnrollmentResult.CREATED, store.enroll(secondId, secondCredential, "second-installation-token", now))
            assertEquals(false, store.rotate(firstId, secondCredential, "unauthorized-rotation-token", now))
            assertEquals(true, store.rotate(firstId, firstCredential, "first-rotated-token", now.plusSeconds(5)))
            assertEquals(FcmRevocationResult.UNAUTHORIZED, store.revoke(firstId, secondCredential, now.plusSeconds(10)))
            assertEquals(FcmRevocationResult.REVOKED, store.revoke(firstId, firstCredential, now.plusSeconds(10)))
            assertEquals(FcmRevocationResult.REVOKED, store.revoke(firstId, firstCredential, now.plusSeconds(15)))
            assertEquals(FcmEnrollmentResult.REVOKED, store.enroll(firstId, firstCredential, "after-revoke-token", now.plusSeconds(20)))
            assertEquals(listOf("second-installation-token"), store.activeTokens())
        } finally {
            store.close()
        }
    }

    @Test
    fun `FCM invalidation clears only the token that received an unregistered response`() {
        val store = SqliteFcmInstallationStore.inMemory(encryptionKey)
        try {
            store.enroll(firstId, firstCredential, "initial-installation-token", now)
            val staleTarget = store.activeInstallations().single()
            store.rotate(firstId, firstCredential, "replacement-installation-token", now.plusSeconds(5))

            assertFalse(store.invalidateToken(firstId, staleTarget.tokenForSend(), now.plusSeconds(10)))
            assertEquals("replacement-installation-token", store.activeInstallations().single().tokenForSend())
            assertEquals(true, store.invalidateToken(firstId, "replacement-installation-token", now.plusSeconds(15)))
            assertEquals(emptyList(), store.activeInstallations())

            assertEquals(true, store.rotate(firstId, firstCredential, "refreshed-installation-token", now.plusSeconds(20)))
            assertEquals("refreshed-installation-token", store.activeInstallations().single().tokenForSend())
        } finally {
            store.close()
        }
    }

    @Test
    fun `persisted tokens are encrypted and can be reopened with the external key`() {
        val databasePath = Files.createTempFile("arrmatey-fcm-installations", ".sqlite")
        val token = "sensitive-fcm-token-sentinel-1234567890"
        try {
            val store = SqliteFcmInstallationStore.open(databasePath.toString(), encryptionKey)
            store.enroll(firstId, firstCredential, token, now)
            store.close()

            val databaseText = String(Files.readAllBytes(databasePath), Charsets.ISO_8859_1)
            assertFalse(databaseText.contains(token))
            assertFalse(databaseText.contains(firstCredential))

            val reopened = SqliteFcmInstallationStore.open(databasePath.toString(), encryptionKey)
            try {
                assertEquals(listOf(token), reopened.activeTokens())
            } finally {
                reopened.close()
            }
        } finally {
            Files.deleteIfExists(databasePath)
            Files.deleteIfExists(databasePath.resolveSibling(databasePath.fileName.toString() + "-wal"))
            Files.deleteIfExists(databasePath.resolveSibling(databasePath.fileName.toString() + "-shm"))
        }
    }

    private fun credential(value: Int): String = Base64.getUrlEncoder().withoutPadding()
        .encodeToString(ByteArray(32) { (it + value).toByte() })
}
