package com.example.campushub.data.worker
import kotlinx.coroutines.flow.first
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.runBlocking

class AnnouncementWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val tokenStore = TokenStore(applicationContext)
        return try {
            val since = runBlocking { tokenStore.lastCheck.first() }
            val res = runBlocking {
                RetrofitClient.api(tokenStore).getUnreadCount(since)
            }
            val count = res.body()?.data?.count ?: 0
            if (count > 0) {
                showNotification(count)
            }
            // حفظ وقت آخر فحص
            val now = System.currentTimeMillis().toString()
            runBlocking { tokenStore.saveLastCheck(now) }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun showNotification(count: Int) {
        val channelId = "announcements_channel"
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Announcements",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle("Campus Hub")
            .setContentText("You have $count new announcement(s)")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        nm.notify(1001, notification)
    }
}