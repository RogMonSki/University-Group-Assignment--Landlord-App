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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun EditTenantScreen(navController: NavHostController, viewModel: LandlordViewModel, tenantId: Long) {
    val tenant by viewModel.getTenantById(tenantId).collectAsState(initial = null)

    val fullName = rememberSaveable { mutableStateOf("") }
    val email = rememberSaveable { mutableStateOf("") }
    val phone = rememberSaveable { mutableStateOf("") }
    val notes = rememberSaveable { mutableStateOf("") }
    val selectedPropertyId = rememberSaveable { mutableStateOf<Long?>(null) }

    // Fetch properties from the database
    val properties by viewModel.allProperties.collectAsState(initial = emptyList())

    // Populate form fields when tenant loads from database
    LaunchedEffect(tenant) {
        tenant?.let { t ->
            if (fullName.value.isEmpty()) {
                fullName.value = t.fullName
                email.value = t.email
                phone.value = t.phone
                notes.value = t.notes ?: ""
                selectedPropertyId.value = t.propertyId
            }
        }
    }

    val selectedProperty = properties.find { it.propertyId == selectedPropertyId.value }
    val expanded = rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8EBF4))
    ) {
        MenuHeader("Edit Tenant")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 3.dp
                ),
            ) {
                Column(Modifier.padding(10.dp)) {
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

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clickable { expanded.value = !expanded.value }
                    ) {
                        OutlinedTextField(
                            value = selectedProperty?.address ?: "",
                            onValueChange = { },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = @Composable { Text("Select address", color = Color.DarkGray) },
                            readOnly = true,
                            enabled = false,
                            colors = TextFieldDefaults.colors(
                                disabledTextColor = Color.Black,
                                disabledContainerColor = Color.Transparent,
                                disabledIndicatorColor = Color(0xFF79747E),
                                disabledPlaceholderColor = Color.DarkGray
                            ),
                            trailingIcon = {
                                Icon(
                                    imageVector = if (expanded.value) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color(0xFF49454F)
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
                                        selectedPropertyId.value = property.propertyId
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
                        value = if (phone.value != "") phone.value else "",
                        onValueChange = { phone.value = it },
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cancel Button
                    Button(onClick = { navController.popBackStack() }, shape = RoundedCornerShape(5.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF193371),
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 10.dp
                        ),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cancel,
                            contentDescription = "Cancel",
                            tint = Color.White
                        )
                        Text(text = "Cancel", modifier = Modifier.padding(start = 4.dp))
                    }
                    // Edit Button
                    Button(
                        onClick = {
                            val fullName = fullName.value
                            val email = email.value
                            val phone = phone.value
                            val notes = notes.value.ifBlank { null }
                            val propertyId = selectedPropertyId.value

                            if (tenant != null && fullName.isNotBlank() && email.isNotBlank() && phone != "" && propertyId != null) {
                                val updatedTenant = tenant?.copy(
                                    fullName = fullName,
                                    email = email,
                                    phone = phone,
                                    notes = notes ?: "",
                                    propertyId = propertyId
                                )
                                viewModel.updateTenant(updatedTenant!!)
                                navController.popBackStack()
                            }
                        },
                        shape = RoundedCornerShape(5.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF193371),
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 10.dp
                        ),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit",
                            tint = Color.White
                        )
                        Text(text = "Edit", modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
            }
        }
    }
}