package com.mintakaaaa.teamproject.data.cloud

import kotlinx.serialization.Serializable

//data class representing row in backups table in supabase
@Serializable
data class BackupItem(
    val id: Long? = null,
    val backup_key: String,
    val file_path: String,
    val title: String = "",
    val description: String = "",
    val created_at: String? = null
)
