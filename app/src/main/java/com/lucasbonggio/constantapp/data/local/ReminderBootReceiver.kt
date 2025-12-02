package com.lucasbonggio.constantapp.data.local

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lucasbonggio.constantapp.util.Utils

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Utils.scheduleDailyReminder(context)
        }
    }
}