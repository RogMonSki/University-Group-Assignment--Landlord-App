package com.mintakaaaa.teamproject.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun TenantSmall (
    navController: NavHostController,
    viewModel: LandlordViewModel,
    tenantId: Long
) {
    val tenant by viewModel.getTenantById(tenantId).collectAsState(initial = null)

    Row(modifier = Modifier
        .fillMaxWidth()
        .background(
            color = Color(0xFFFFFFFF),
            shape = RoundedCornerShape(8.dp)
        ),
        verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).clickable(
            onClick = {
                navController.navigate("tenantDetails/${tenantId}")
            }
        )) {
            tenant?.fullName?.let { Text(text = it) }
            tenant?.email?.let { Text(text = it, fontSize = 14.sp, color = Color(0xFF333333)) }
        }

        OutlinedIconButton(
            onClick = {
                tenant?.let { navController.navigate("editTenant/${tenantId}") }
            },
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
            onClick = {
                tenant?.let { viewModel.deleteTenant(it) }
            },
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