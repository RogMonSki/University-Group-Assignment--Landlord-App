package com.mintakaaaa.teamproject.ui.components

import androidx.compose.foundation.background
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
    // pass in real params like the actual property...
) {
    Row(
        Modifier
            .background(Color(0xFFEFEFEF))
            .padding(horizontal = 10.dp)) {
        Text(
            text = "Flat 31b, The Moor, S1 3AB", // comes from property object passed in...
            fontSize = 16.sp,
            modifier = Modifier.padding(vertical = 10.dp)
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "£67.00", // this too....
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

