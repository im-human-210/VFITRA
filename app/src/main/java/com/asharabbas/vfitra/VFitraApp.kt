package com.asharabbas.vfitra

import android.app.Application
import com.asharabbas.vfitra.data.SettingsStore
import com.asharabbas.vfitra.notifications.Notifications
import com.asharabbas.vfitra.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class VFitraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifications.createChannels(this)
        // WorkManager restores itself after reboot; this also covers app updates and first launch.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                val reminders = SettingsStore(this@VFitraApp).settingsOnce().reminders
                ReminderScheduler.ensureScheduled(this@VFitraApp, reminders)
            }
        }
    }
}
