package com.asharabbas.vfitra.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.asharabbas.vfitra.MainActivity
import com.asharabbas.vfitra.R

object Notifications {
    const val CH_WORKOUT = "vfitra_workout"
    const val CH_MEALS = "vfitra_meals"
    const val CH_WATER = "vfitra_water"
    const val CH_PROGRESS = "vfitra_progress"

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val channels = listOf(
            NotificationChannel(CH_WORKOUT, "Workout reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Daily workout and rest-day reminders"
            },
            NotificationChannel(CH_MEALS, "Meal reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Breakfast, lunch, snack and dinner reminders"
            },
            NotificationChannel(CH_WATER, "Water reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Hydration nudges during your chosen hours"
            },
            NotificationChannel(CH_PROGRESS, "Progress reminders", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Weekly progress check-in"
            },
        )
        nm.createNotificationChannels(channels)
    }

    fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun show(context: Context, id: Int, channel: String, title: String, body: String) {
        if (!canPost(context)) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
    }
}
