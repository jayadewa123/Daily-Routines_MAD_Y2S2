package com.madlab.wellnessapp

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.*
import com.madlab.wellnessapp.utils.SharedPreferencesHelper
import java.util.concurrent.TimeUnit

class WaterReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            WaterReminderService.ACTION_DRINK_WATER -> {
                handleDrinkWater(context)
            }
            WaterReminderService.ACTION_SNOOZE -> {
                handleSnooze(context)
            }
        }
    }

    private fun handleDrinkWater(context: Context) {
        val sharedPrefs = SharedPreferencesHelper(context)
        val currentIntake = sharedPrefs.getWaterIntake()
        sharedPrefs.setWaterIntake(currentIntake + 1)

        // Cancel notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(WaterReminderService.NOTIFICATION_ID)

        // Schedule next reminder
        scheduleNextReminder(context)
    }

    private fun handleSnooze(context: Context) {
        // Cancel current notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(WaterReminderService.NOTIFICATION_ID)

        // Schedule reminder in 30 minutes
        val workRequest = OneTimeWorkRequestBuilder<WaterReminderWorker>()
            .setInitialDelay(30, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "water_reminder_snooze",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    private fun scheduleNextReminder(context: Context) {
        val sharedPrefs = SharedPreferencesHelper(context)
        val interval = sharedPrefs.getWaterReminderInterval()

        val workRequest = OneTimeWorkRequestBuilder<WaterReminderWorker>()
            .setInitialDelay(interval.toLong(), TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "water_reminder",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }
}
