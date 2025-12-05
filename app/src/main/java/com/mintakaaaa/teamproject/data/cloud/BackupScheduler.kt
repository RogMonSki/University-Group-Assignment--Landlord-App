package com.mintakaaaa.teamproject.data.cloud

import android.content.Context
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

object BackupScheduler {

    fun scheduleBackup(
        context: Context,
        dbName: String,
        userId: String,
        hour: Int = 2,
        minute: Int = 0,
        frequency: String = "Daily"
    ) {
        cancelBackup(context) //prevent duplicate

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        val repeatInterval: Long
        val intervalUnit: TimeUnit

        when (frequency) {
            "Daily" -> { // go to tomorrow if already passed
                if (target.before(now)) target.add(Calendar.DAY_OF_MONTH, 1)
                repeatInterval = 1
                intervalUnit = TimeUnit.DAYS
            }
            "Weekly" -> { // go to next week if already passed
                if (target.before(now)) target.add(Calendar.WEEK_OF_YEAR, 1)
                repeatInterval = 7
                intervalUnit = TimeUnit.DAYS
            }
            "Monthly" -> { // go to next month if already passed
                if (target.before(now)) target.add(Calendar.MONTH, 1)
                repeatInterval = 30
                intervalUnit = TimeUnit.DAYS
            }
            else -> return
        }

        val initialDelay = target.timeInMillis - now.timeInMillis

        val input = workDataOf("dbName" to dbName, "userId" to userId)

        val request = PeriodicWorkRequestBuilder<BackupWorker>(repeatInterval, intervalUnit)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setInputData(input)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresCharging(false)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "auto_backup",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelBackup(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("auto_backup")
    }
}
