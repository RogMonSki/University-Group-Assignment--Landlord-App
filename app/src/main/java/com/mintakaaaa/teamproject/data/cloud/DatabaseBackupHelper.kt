package com.mintakaaaa.teamproject.data.cloud

import android.content.Context
import java.io.File
import kotlin.io.copyTo


//dbName = "app_database"(room db name)
//creates file like backup_1700000000000.db in cache directory




object DatabaseBackupHelper {

    fun createBackupFile(context: Context, dbName: String): File {
        val dbPath = context.getDatabasePath(dbName)

        if (!dbPath.exists()) {
            throw kotlin.IllegalStateException("DB not found at ${dbPath.absolutePath}")
        }

        // Copy to cache dir so we can upload
        val backupFile = File(context.cacheDir, "backup_${System.currentTimeMillis()}.db")
        dbPath.copyTo(backupFile, overwrite = true)

        return backupFile
    }
}
