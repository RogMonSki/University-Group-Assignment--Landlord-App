package com.mintakaaaa.teamproject.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.mintakaaaa.teamproject.data.cloud.BackupVersion

@Composable
fun BackupDetailDialog(
    backup: BackupVersion,
    onDismiss: () -> Unit,
    onDelete: (BackupVersion) -> Unit,
    onUse: (BackupVersion) -> Unit,
    onUpdate: (BackupVersion) -> Unit
) {
    var title by remember { mutableStateOf(backup.title) }
    var description by remember { mutableStateOf(backup.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Backup Details") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                Text("Created: ${backup.createdAt}")
                Row() {
                    TextButton(onClick = { onUpdate(backup.copy(title = title, description = description)) }) {
                        Text("Save")
                    }
                    TextButton(onClick = { onDelete(backup) }) {
                        Text("Delete")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onUse(
                    backup.copy(
                        title = title,
                        description = description
                    )
                )
            }) {
                Text("Use this version")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
