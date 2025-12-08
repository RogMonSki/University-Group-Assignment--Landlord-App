package com.mintakaaaa.teamproject.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun TenantLarge(
    navController: NavHostController,
    viewModel: LandlordViewModel,
    tenantId: Long
) {
    val tenant by viewModel.getTenantById(tenantId).collectAsState(initial = null)
    val allProperties by viewModel.allProperties.collectAsState(initial = emptyList())

    // Don't render anything if tenant is null (e.g., deleted)
    tenant?.let { currentTenant ->
        val property = allProperties.find { it.propertyId == currentTenant.propertyId }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = {
                        navController.navigate("tenantDetails/${tenantId}")
                    }
                ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currentTenant.fullName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF193371),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedIconButton(
                        onClick = {
                            navController.navigate("editTenant/${tenantId}")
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
                            viewModel.deleteTenant(currentTenant)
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

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Email",
                        tint = Color(0xFF666666),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = currentTenant.email.ifEmpty { "No email provided" },
                        fontSize = 15.sp,
                        color = Color(0xFF333333)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = "Phone",
                        tint = Color(0xFF666666),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = currentTenant.phone.ifEmpty { "No phone provided" },
                        fontSize = 15.sp,
                        color = Color(0xFF333333)
                    )
                }

                if (property != null) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = "Property",
                            tint = Color(0xFF666666),
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = buildString {
                                if (property.name.isNotEmpty()) {
                                    append(property.name)
                                    append(", ")
                                }
                                append(property.address)
                            },
                            fontSize = 15.sp,
                            color = Color(0xFF333333),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (currentTenant.notes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Notes",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF666666)
                    )

                    Text(
                        text = currentTenant.notes,
                        fontSize = 14.sp,
                        color = Color(0xFF555555),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

