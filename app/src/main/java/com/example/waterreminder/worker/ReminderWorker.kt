package com.example.waterreminder.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.waterreminder.MainActivity
import com.example.waterreminder.data.storage.PreferencesManager
import com.example.waterreminder.receiver.WaterActionReceiver
import kotlinx.coroutines.flow.first
import java.util.*

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val prefsManager = PreferencesManager(applicationContext)
        val currentUser = prefsManager.currentUser.first()
        if (currentUser.isEmpty()) return Result.success()

        val isEnabled = prefsManager.isReminderEnabled(currentUser).first()
        if (!isEnabled) return Result.success()

        val startHour = prefsManager.getReminderStart(currentUser).first()
        val endHour = prefsManager.getReminderEnd(currentUser).first()
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)

        if (currentHour in startHour until endHour) {
            showNotification()
        }

        return Result.success()
    }

    private fun showNotification() {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "water_reminder_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "饮水提醒",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "定时提醒您补充水分"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Open app intent
        val contentIntent = PendingIntent.getActivity(
            applicationContext, 0,
            Intent(applicationContext, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action intents
        val add150Intent = Intent(applicationContext, WaterActionReceiver::class.java).apply {
            putExtra("amount", 150)
        }
        val p150 = PendingIntent.getBroadcast(
            applicationContext, 150, add150Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val add250Intent = Intent(applicationContext, WaterActionReceiver::class.java).apply {
            putExtra("amount", 250)
        }
        val p250 = PendingIntent.getBroadcast(
            applicationContext, 250, add250Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_edit) // Replace with your app icon
            .setContentTitle("该喝水啦！")
            .setContentText("保持水分充足，身体更健康。")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .addAction(0, "+150ml", p150)
            .addAction(0, "+250ml", p250)
            .build()

        notificationManager.notify(1, notification)
    }
}
