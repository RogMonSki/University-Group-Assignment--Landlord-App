package com.mintakaaaa.teamproject.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

enum class TenantButtons {
    CANCEL, ADD, EDIT
}

@Composable
fun TenantButton(navController: NavController, button: TenantButtons, label: String, details: List<MutableState<String>>?) {
    Button(
        onClick = {
            when (button) {
                TenantButtons.ADD -> { }
                TenantButtons.EDIT -> { }
                TenantButtons.CANCEL -> navController.popBackStack()
            }
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF122B68)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .height(64.dp)
            .width(180.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 15.sp
        )
    }
}