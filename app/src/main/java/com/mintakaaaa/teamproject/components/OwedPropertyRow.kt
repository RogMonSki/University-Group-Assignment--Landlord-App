package com.mintakaaaa.teamproject.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OwedPropertyRow(
    address: String,
    amount: Double,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .background(Color(0xFFEFEFEF))
            .padding(horizontal = 10.dp).clickable { onClick() }) {
        Text(
            text = address,
            fontSize = 16.sp,
            modifier = Modifier.padding(vertical = 10.dp)
        )
        Spacer(Modifier.weight(1f))
        Text(
//            text = "£$amount",
            text = "£%.2f".format(amount),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

