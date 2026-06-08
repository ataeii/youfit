package com.hadi.youfit

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

class WorkoutReminderReceiver : BroadcastReceiver() {

    private val messages = listOf(
        "فراموش نکن! امروز هم تمرینت رو انجام بده 💪",
        "سلام قهرمان! وقت تمرینه 🏋️",
        "یک قدم امروز، یک قدم به سمت هدفت 💪",
        "بدنت منتظرته! بریم تمرین کنیم 🔥",
        "امروز هم قوی باش! برنامه‌ات آماده‌ست 💪",
        "انگیزه رو با خودت بیار، بقیه‌اش با یوفیته 🏃",
        "یادت باشه، تمرین امروز نتیجه فرداست 🌟"
    )

    override fun onReceive(context: Context, intent: Intent) {
        showNotification(context)
        val session = SessionManager(context)
        NotificationHelper.scheduleDailyReminder(context, session.getNotificationHour(), session.getNotificationMinute())
    }

    private fun showNotification(context: Context) {
        val openIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = messages.random()

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("یوفیت")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NotificationHelper.NOTIFICATION_ID, notification)
    }
}
