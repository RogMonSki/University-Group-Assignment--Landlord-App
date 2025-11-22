package com.mintakaaaa.teamproject.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun KPICard(maxWidth: Boolean, backgroundColor: Color, textColor: Color, title: String, content: String, onKPIClick: () -> Unit) {
    Card(
        modifier = Modifier.height(80.dp).fillMaxWidth(if (maxWidth) 1f else 0.5f),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        onClick = { onKPIClick() }
    ) {
        Box(
            modifier = Modifier.background(backgroundColor).fillMaxSize(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, color = textColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp))
                Text(text = content, color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
            }
        }
    }

}