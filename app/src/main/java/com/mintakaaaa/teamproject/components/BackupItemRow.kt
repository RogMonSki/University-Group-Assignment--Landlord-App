package com.mintakaaaa.teamproject.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mintakaaaa.teamproject.data.cloud.BackupVersion

@Composable
fun BackupItemRow(backup: BackupVersion) {
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)) {
        Text("Title: ${backup.title ?: "Untitled"}")
        Text("File: ${backup.filePath}")
        Text("Created: ${backup.createdAt}")
    }
}
