package com.asharabbas.vfitra.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.asharabbas.vfitra.data.ReminderSettings
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    const val WORK_NAME = "vfitra_reminder_check"

    fun anyEnabled(r: ReminderSettings): Boolean =
        r.workoutEnabled || r.mealEnabled || r.waterEnabled || r.restDayEnabled || r.weeklyEnabled

    /** A single 15-minute periodic worker checks which reminder is due. It is cancelled when all are off. */
    fun sync(context: Context, reminders: ReminderSettings) {
        val wm = WorkManager.getInstance(context)
        if (!anyEnabled(reminders)) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(15, TimeUnit.MINUTES)
            .setInitialDelay(10, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun ensureScheduled(context: Context, reminders: ReminderSettings) {
        if (!anyEnabled(reminders)) return
        val wm = WorkManager.getInstance(context)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(15, TimeUnit.MINUTES)
            .setInitialDelay(10, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
