package com.mintakaaaa.teamproject.data.cloud

import android.content.Context
import android.util.Log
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

            repo.uploadBackup(dbName = dbName, userId = userId,
                title = "Automatic Backup",
                description = "Automatic Daily backup"
            )

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}