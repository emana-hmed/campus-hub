package com.example.campushub.data.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<AnnouncementWorker>(
            15, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "announcements_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}