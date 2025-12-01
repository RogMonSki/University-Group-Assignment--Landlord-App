package com.mintakaaaa.teamproject.data.cloud

import android.content.Context
import android.util.Log
import com.mintakaaaa.teamproject.data.cloud.SupabaseClient.supabase
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import io.github.jan.supabase.storage.upload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class BackupRepository(private val context: Context) {

    private val storage: Storage = supabase.storage
    private val postgrest: Postgrest = supabase.postgrest

    //upload db file to supabase storage and create a backup row in backups_table
    suspend fun uploadBackup(
        dbName: String,
        userId: String,
        title: String,
        description: String
    ): BackupVersion = withContext(Dispatchers.IO) {

        // copy current DB file to local temp
        val dbFile = context.getDatabasePath(dbName)
        val backupFile = File(context.filesDir, "${dbName}-upload.db")
        dbFile.copyTo(backupFile, overwrite = true)

        val path = "$userId/backup_${System.currentTimeMillis()}.db"
        storage.from("user_backups").upload(path, backupFile)

        val now = Instant.now().toString() // iso format, supabase wants datetime
        val new = BackupItem( // backup item represents a row in metadata table
            backup_key = userId,
            file_path = path,
            title = title,
            description = description,
            created_at = now
        )

        // insert record into backups table for metadata and displaying
        val inserted: BackupItem = supabase
            .from("backups_table")
            .insert(new) {
                select() // returns inserted row
            }
            .decodeSingle<BackupItem>()

        BackupVersion( // this thing is used to display on UI
            id = inserted.id ?: 0L,
            userId = inserted.backup_key,
            filePath = inserted.file_path,
            title = inserted.title,
            description = inserted.description,
            createdAt = formatTimestamp(inserted.created_at)
        )
    }

    suspend fun getUserBackups(userId: String): List<BackupVersion> = withContext(Dispatchers.IO) {
        val rows: List<BackupItem> = supabase
            .from("backups_table")
            .select {
                filter {
                    BackupItem::backup_key eq userId // or
//                eq("name", "The Shire")
                }
            }
            .decodeList<BackupItem>()

        rows.map { item ->
            BackupVersion(
                id = item.id ?: 0L,
                userId = item.backup_key,
                filePath = item.file_path,
                title = item.title,
                description = item.description,
                createdAt = formatTimestamp(item.created_at)
            )
        }
    }

    suspend fun deleteAllUserBackups(userId: String) = withContext(Dispatchers.IO) {
        try {
            val backups = getUserBackups(userId)
            backups.forEach { backup -> // delete all files belonging to user in storage
                storage.from("user_backups").delete(listOf(backup.filePath))
            }

            postgrest.from("backups_table") //delete all rows in the table
                .delete {
                    filter { BackupItem::backup_key eq userId }
                }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun downloadBackup(backup: BackupVersion, targetFile: File): Boolean {
        return try {
            Log.d("BACKUP_RESTORE", "file path before download = ${backup.filePath}")
            Log.d("BACKUP_RESTORE", "target file path before download = ${targetFile.path}")

            val bytes = storage.from("user_backups").downloadAuthenticated(backup.filePath)
            Log.d("BACKUP_RESTORE", "Downloaded size = ${bytes.size}")
            targetFile.writeBytes(bytes)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }


    suspend fun updateBackupMetadata(item: BackupVersion): BackupVersion = withContext(Dispatchers.IO) {
        // column names as supabase expects them (backup_key file_path etc)
        val updatePayload = mapOf(
            "title" to item.title,
            "description" to item.description
        )

        // update  row, return updated record
        val updated: BackupItem = supabase
            .from("backups_table")
            .update(updatePayload) {
                filter {
                    BackupItem::id eq item.id
                }
                select() // returning updated row
            }
            .decodeSingle<BackupItem>()

        // make ui-nice component
        BackupVersion(
            id = updated.id ?: 0L,
            userId = updated.backup_key,
            filePath = updated.file_path,
            title = updated.title,
            description = updated.description,
            createdAt = formatTimestamp(updated.created_at)
        )
    }

    suspend fun deleteBackupById(id: Long) = withContext(Dispatchers.IO) {
        try {
            val row = supabase.from("backups_table")
                .select{
                    filter {
                        BackupItem::id eq id
                    }
                }
                .decodeSingleOrNull<BackupItem>()

            supabase.from("backups_table")
                .delete {
                    filter { BackupItem::id eq id }
                }
            if (row != null) {
                storage.from("user_backups").delete(listOf(row.file_path))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}


fun formatTimestamp(ts: String): String {
    val instant = Instant.parse(ts)
    val dt = instant.atZone(ZoneId.systemDefault()).toLocalDateTime()
    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss - dd/MM/yy")
    return dt.format(formatter)
}

