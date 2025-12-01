package com.mintakaaaa.teamproject.data.cloud

// object returned from supabase for ui
data class BackupVersion(
    val id: Long,
    val userId: String,
    val filePath: String,
    val title: String,
    val description: String,
    val createdAt: String
)
