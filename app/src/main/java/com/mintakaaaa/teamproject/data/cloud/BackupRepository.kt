package com.mintakaaaa.teamproject.data.cloud

import android.content.Context
import com.mintakaaaa.teamproject.data.cloud.SupabaseClient.supabase
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import io.github.jan.supabase.storage.upload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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

        // create local copy of db
        val file = DatabaseBackupHelper.createBackupFile(context, dbName)
        val path = "user_backups/$userId/${file.name}"

        storage.from("user_backups").upload(path = path, file = file)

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

    suspend fun downloadBackupFile(filePath: String): ByteArray { // download from supabase storage
        return supabase.storage.from("user_backups").downloadAuthenticated(filePath)
    }
}


fun formatTimestamp(ts: String): String {
    val instant = Instant.parse(ts)
    val dt = instant.atZone(ZoneId.systemDefault()).toLocalDateTime()
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yy")
    return dt.format(formatter)
}

