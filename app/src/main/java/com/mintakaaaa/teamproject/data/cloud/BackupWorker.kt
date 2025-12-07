package com.mintakaaaa.teamproject.data.cloud

import android.Manifest
import android.R
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupWorker(private val appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {

        return@withContext try {
            val dbName = inputData.getString("dbName") ?: return@withContext Result.failure()
            val userId = inputData.getString("userId") ?: return@withContext Result.failure()

            val repo = BackupRepository(appContext)
            repo.uploadBackup(dbName = dbName, userId = userId, title = "Automatic Backup", description = "Automatic backup")

            showBackupNotification(appContext, "Backup completed", "Your database was backed up successfully.")
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            showBackupNotification(appContext, "Backup failed", "Your database was not backed up.")
            Result.failure()
        }
    }
}

fun showBackupNotification(applicationContext: Context, title: String, message: String) {
    val hasPermission = ContextCompat.checkSelfPermission(applicationContext,
        Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    if (!hasPermission) return

    val notif = NotificationCompat.Builder(applicationContext, "backup_channel")
        .setContentTitle(title)
        .setContentText(message)
        .setSmallIcon(R.drawable.stat_sys_upload_done)
        .setAutoCancel(true)
        .build()

    val manager = NotificationManagerCompat.from(applicationContext)
    manager.notify(System.currentTimeMillis().toInt(), notif)
}
