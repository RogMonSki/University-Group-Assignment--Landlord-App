package com.mintakaaaa.teamproject.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mintakaaaa.teamproject.data.cloud.BackupVersion

@Composable
fun BackupItemRow(backup: BackupVersion) {
    Column(modifier = Modifier
        .background(color = Color(0xFFF3F3F3), shape = RoundedCornerShape(5.dp))
        .fillMaxWidth()
        .padding(8.dp)) {
        Text("Title: ${backup.title}")
        Text("Description: ${backup.description}")
        Text("Date created: ${backup.createdAt}")
    }
}