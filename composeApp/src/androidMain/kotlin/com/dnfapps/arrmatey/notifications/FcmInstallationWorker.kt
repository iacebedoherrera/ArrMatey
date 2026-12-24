package com.dnfapps.arrmatey.notifications

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FcmInstallationWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val coordinator = FcmInstallationSyncCoordinator(
            configStore = FcmInstallationConfigStore(applicationContext),
            endpoint = FcmInstallationClient(),
            tokenProvider = ::currentToken,
        )
        when (coordinator.sync()) {
            FcmSyncOutcome.COMPLETE -> Result.success()
            FcmSyncOutcome.RETRY -> Result.retry()
            FcmSyncOutcome.FAILURE -> Result.failure()
        }
    }

    private suspend fun currentToken(): String = suspendCancellableCoroutine { continuation ->
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!continuation.isActive) return@addOnCompleteListener
            if (task.isSuccessful && !task.result.isNullOrBlank()) {
                continuation.resume(task.result)
            } else {
                continuation.resumeWithException(task.exception ?: IOException("Firebase did not provide an FCM token"))
            }
        }
    }
}

internal enum class FcmSyncOutcome {
    COMPLETE,
    RETRY,
    FAILURE,
}

internal class FcmInstallationSyncCoordinator(
    private val configStore: FcmInstallationConfigStore,
    private val endpoint: FcmInstallationEndpoint,
    private val tokenProvider: suspend () -> String,
) {
    suspend fun sync(): FcmSyncOutcome = try {
        syncConfiguredInstallation()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: FcmInstallationHttpException) {
        if (error.statusCode == 408 || error.statusCode == 429 || error.statusCode >= 500) {
            FcmSyncOutcome.RETRY
        } else {
            FcmSyncOutcome.FAILURE
        }
    } catch (_: IllegalArgumentException) {
        FcmSyncOutcome.FAILURE
    } catch (_: IllegalStateException) {
        FcmSyncOutcome.FAILURE
    } catch (_: Exception) {
        FcmSyncOutcome.RETRY
    }

    private suspend fun syncConfiguredInstallation(): FcmSyncOutcome {
        val config = configStore.load() ?: return FcmSyncOutcome.COMPLETE
        if (config.revocationPending) {
            val installationId = config.installationId ?: return FcmSyncOutcome.FAILURE
            val credential = config.managementCredential ?: return FcmSyncOutcome.FAILURE
            if (config.registrationPending) {
                val enrollmentKey = config.enrollmentKey ?: return FcmSyncOutcome.FAILURE
                endpoint.enroll(config.relayBaseUrl, enrollmentKey, installationId, credential, tokenProvider())
            }
            endpoint.revoke(config.relayBaseUrl, installationId, credential)
            configStore.completeRevocation()
            return FcmSyncOutcome.COMPLETE
        }

        val installationId = config.installationId
        val managementCredential = config.managementCredential
        if (config.registrationPending) {
            val enrollmentKey = config.enrollmentKey ?: return FcmSyncOutcome.FAILURE
            if (installationId == null || managementCredential == null) return FcmSyncOutcome.FAILURE
            endpoint.enroll(config.relayBaseUrl, enrollmentKey, installationId, managementCredential, tokenProvider())
            configStore.completeEnrollment()
            return FcmSyncOutcome.COMPLETE
        }

        if (installationId == null || managementCredential == null) return FcmSyncOutcome.FAILURE
        endpoint.rotate(config.relayBaseUrl, installationId, managementCredential, tokenProvider())
        return FcmSyncOutcome.COMPLETE
    }
}

object FcmInstallationWorkScheduler {
    fun schedule(context: Context) {
        val request = OneTimeWorkRequestBuilder<FcmInstallationWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, RETRY_BACKOFF_SECONDS, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private const val WORK_NAME = "fcm-installation-sync"
    private const val RETRY_BACKOFF_SECONDS = 60L
}
