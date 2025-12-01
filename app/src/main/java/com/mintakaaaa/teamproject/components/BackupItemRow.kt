package com.mintakaaaa.teamproject.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mintakaaaa.teamproject.data.cloud.BackupVersion

@Composable
fun BackupItemRow(
    backup: BackupVersion,
    onUse: (BackupVersion) -> Unit,
    onDelete: (BackupVersion) -> Unit,
    onUpdate: (BackupVersion) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .background(Color(0xFFF3F3F3), RoundedCornerShape(5.dp))
            .fillMaxWidth()
            .clickable { showDialog = true }
            .padding(8.dp)
    ) {
        Text("Title: ${backup.title}")
        Text("Description: ${backup.description}")
        Text("Date created: ${backup.createdAt}")
    }

    if (showDialog) {
        BackupDetailDialog(
            backup = backup,
            onDismiss = { showDialog = false },
            onUse = {
                showDialog = false
                onUse(it)
            },
            onUpdate = {
                showDialog = false
                onUpdate(it)
            },
            onDelete = {
                showDialog = false
                onDelete(it)
            },
        )
    }
}
