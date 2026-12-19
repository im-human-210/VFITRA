package com.asharabbas.vfitra.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.asharabbas.vfitra.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Restores reminder scheduling after a reboot or an app update. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Notifications.createChannels(context)
                val settings = SettingsStore(context).settingsOnce()
                ReminderScheduler.ensureScheduled(context, settings.reminders)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
