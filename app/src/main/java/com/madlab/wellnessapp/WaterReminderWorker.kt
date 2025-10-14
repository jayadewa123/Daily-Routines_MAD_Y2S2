package com.madlab.wellnessapp

import android.content.Context
import android.content.Intent
import androidx.work.Worker
import androidx.work.WorkerParameters

class WaterReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val intent = Intent(applicationContext, WaterReminderService::class.java).apply {
            action = WaterReminderService.ACTION_DRINK_WATER
        }
        applicationContext.startService(intent)
        return Result.success()
    }
}
