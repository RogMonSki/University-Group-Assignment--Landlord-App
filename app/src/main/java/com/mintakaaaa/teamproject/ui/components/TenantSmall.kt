package com.mintakaaaa.teamproject.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TenantSmall (
    // pass in tenant from property tenants list...
) {
    Row(modifier = Modifier
        .fillMaxWidth()
        .background(
            color = Color(0xFFFFFFFF),
            shape = RoundedCornerShape(8.dp)
        ),
        verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "John Doe")
            Text(text = "johndoe@gmail.com", fontSize = 14.sp, color = Color(0xFF333333))
        }

        OutlinedIconButton(
            onClick = { /**/ },
            shape = RoundedCornerShape(5.dp),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit tenant",
                tint = Color(0xFF363636)
            )
        }

        OutlinedIconButton(
            onClick = { /**/ },
            shape = RoundedCornerShape(5.dp),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Remove tenant",
                tint = Color(0xFFEB3130)
            )
        }
    }
}