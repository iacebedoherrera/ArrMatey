package com.dnfapps.arrmatey.notifications

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class FcmNotificationEventWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        withContext(Dispatchers.IO) {
            val eventData = inputData.keyValueMap.mapNotNull { (key, value) ->
                (value as? String)?.let { key to it }
            }.toMap()
            val event = FcmNotificationEventParser.parse(eventData) ?: return@withContext Result.failure()
            if (AndroidNotificationEventProcessor(applicationContext).process(event)) {
                Result.success()
            } else {
                Result.retry()
            }
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        Result.retry()
    }
}

object FcmNotificationEventWorkScheduler {
    fun schedule(
        context: Context,
        data: Map<String, String>,
        eventKey: String,
    ) {
        val input = Data.Builder().apply { data.forEach { (key, value) -> putString(key, value) } }.build()
        val request = OneTimeWorkRequestBuilder<FcmNotificationEventWorker>()
            .setInputData(input)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, RETRY_BACKOFF_SECONDS, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "$WORK_NAME:$eventKey",
            ExistingWorkPolicy.KEEP,
            request,
        )
    }

    private const val WORK_NAME = "fcm-notification-event"
    private const val RETRY_BACKOFF_SECONDS = 30L
}
