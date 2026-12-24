package com.dnfapps.arrmatey.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NtfyNotificationWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        withContext(Dispatchers.IO) { syncNotifications() }
        Result.success()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        Result.retry()
    }

    private suspend fun syncNotifications() {
        val store = NtfyNotificationConfigStore(applicationContext)
        val config = store.load() ?: return
        val since = store.cursor() ?: config.initialSinceEpochSeconds.toString()
        val lines = NtfyNotificationClient().poll(config, since)
        val processor = AndroidNotificationEventProcessor(applicationContext)

        lines.forEach { line ->
            val ntfyMessageId = NtfyNotificationEventParser.ntfyMessageId(line) ?: return@forEach
            val event = NtfyNotificationEventParser.parse(line)
            if (event != null && !processor.process(event)) return
            store.saveCursor(ntfyMessageId)
        }
    }
}
