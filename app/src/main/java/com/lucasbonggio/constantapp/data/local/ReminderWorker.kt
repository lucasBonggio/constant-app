package com.lucasbonggio.constantapp.data.local

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.lucasbonggio.constantapp.R
import com.lucasbonggio.constantapp.ui.main.MainActivity

class ReminderWorker(
    context: Context,
    params: WorkerParameters
): Worker(context, params){
    override fun doWork(): Result {
        showNotification()
        return Result.success()
    }

    private fun showNotification(){
        val channelId = "habit_reminder_channel"
        val notifactionId = 1001

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val channel = NotificationChannel(
                channelId,
                "Habit reminder",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily notifications to remind you of habits"
                enableVibration(true)
            }
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply{
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("¡Time to complete your habits!")
            .setContentText("Don't forget to complete your daily routines.")
            .setPriority(NotificationManager.IMPORTANCE_DEFAULT)
            .setAutoCancel(true)
            .build()

        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notifactionId, notification)

    }
}