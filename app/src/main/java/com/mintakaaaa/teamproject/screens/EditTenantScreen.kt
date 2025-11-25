package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun EditTenantScreen(navController: NavHostController, viewModel: LandlordViewModel, tenantId: Long) {
    val tenant = viewModel.getTenantById(tenantId).collectAsState(initial = null).value

    val fullName = rememberSaveable { mutableStateOf(tenant?.fullName ?: "") }
    val email = rememberSaveable { mutableStateOf(tenant?.email ?: "") }
    val phone = rememberSaveable { mutableLongStateOf(tenant?.phone ?: 0) }
    val notes = rememberSaveable { mutableStateOf(tenant?.notes ?: "") }
    val selectedProperty = rememberSaveable { mutableStateOf<Property?>(null) }

    // Fetch properties from the database
    val properties by viewModel.allProperties.collectAsState(initial = emptyList())

    // Initialise selectedProperty with the tenant's current property
    if (selectedProperty.value == null && tenant?.propertyId != null) {
        val currentProperty = properties.find { it.propertyId == tenant.propertyId }
        if (currentProperty != null) {
            selectedProperty.value = currentProperty
        }
    }

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF122B68))) {
            Text(
                text = "Edit Tenant",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 30.dp, bottom = 10.dp, start = 10.dp)
            )
        }

        Spacer(Modifier.padding(vertical = 10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row {
                Text(
                    text = "Full name",
                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {
                OutlinedTextField(
                    placeholder = @Composable { Text("Jimbob", color = Color.LightGray) },
                    value = fullName.value,
                    onValueChange = { fullName.value = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.padding(vertical = 10.dp))

            Row {
                Text(
                    text = "Property address",
                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {
                val expanded = rememberSaveable { mutableStateOf(false) }

                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedProperty.value?.address ?: "",
                        onValueChange = { },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded.value = true },
                        placeholder = @Composable {
                            Text(
                                "Select address",
                                color = Color.DarkGray
                            )
                        },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                imageVector = if (expanded.value) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                                contentDescription = null
                            )
                        }
                    )

                    DropdownMenu(
                        expanded = expanded.value,
                        onDismissRequest = { expanded.value = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        properties.forEach { property ->
                            DropdownMenuItem(
                                text = { Text(property.address) },
                                onClick = {
                                    selectedProperty.value = property
                                    expanded.value = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.padding(vertical = 10.dp))

            Row {
                Text(
                    text = "Email",
                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {
                OutlinedTextField(
                    placeholder = @Composable { Text("JimBob@email.com", color = Color.LightGray) },
                    value = email.value,
                    onValueChange = { email.value = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.padding(vertical = 10.dp))

            Row {
                Text(
                    text = "Phone",
                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {
                OutlinedTextField(
                    value = phone.longValue.toString(),
                    onValueChange = { phone.longValue = it.toLong() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.padding(vertical = 10.dp))

            Row {
                Text(
                    text = "Notes (optional)",
                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {
                OutlinedTextField(
                    value = notes.value,
                    onValueChange = { notes.value = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.padding(vertical = 10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cancel Button
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF122B68)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(64.dp)
                        .width(180.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Cancel",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }

                // Edit Button
                Button(
                    onClick = {
                        val fullName = fullName.value
                        val email = email.value
                        val phone = phone.longValue
                        val notes = notes.value.ifBlank { null }
                        val propertyId = selectedProperty.value?.propertyId

                        if (tenant != null && fullName.isNotBlank() && email.isNotBlank() && phone != 0.toLong() && propertyId != null) {
                            val updatedTenant = tenant.copy(
                                fullName = fullName,
                                email = email,
                                phone = phone,
                                notes = notes,
                                propertyId = propertyId
                            )
                            viewModel.updateTenant(updatedTenant)
                            navController.popBackStack()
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
                        text = "Edit",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}