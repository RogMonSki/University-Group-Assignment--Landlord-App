package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import com.mintakaaaa.teamproject.ui.components.NavBar
import com.mintakaaaa.teamproject.ui.components.TenantButton
import com.mintakaaaa.teamproject.ui.components.TenantButtons


@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun AddBill() {
    val name = rememberSaveable { mutableStateOf("") }
    val address = rememberSaveable { mutableStateOf("") }
    val rate = rememberSaveable { mutableStateOf("") }
    val billingDate = rememberSaveable { mutableStateOf("") }
    val notes = rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF122B68))) {
            Text(
                text = "Add Bill",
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
                    text = "Bill name",
                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {
                OutlinedTextField(
                    placeholder = @Composable { Text("Rent", color = Color.LightGray) },
                    value = name.value,
                    onValueChange = { name.value = it },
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
                val addresses = listOf(
                    "123 Main St, Springfield",
                    "456 Oak Ave, Smalltown",
                    "789 Pine Rd, Lakeview",
                    "101 Maple Blvd, Rivertown"
                )

                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = address.value,
                        onValueChange = { address.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded.value = true },
                        placeholder = @Composable { Text("Select address", color = Color.DarkGray) },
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
                        addresses.forEach { addr ->
                            DropdownMenuItem(
                                text = { Text(addr) },
                                onClick = {
                                    address.value = addr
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
                    text = "Monthly Rate",
                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {
                OutlinedTextField(
                    placeholder = @Composable { Text("£100", color = Color.LightGray) },
                    value = rate.value,
                    onValueChange = { rate.value = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.padding(vertical = 10.dp))

            Row {
                Text(
                    text = "Billing Date",
                    color = Color.Black,
                    fontSize = 15.sp
                )
            }


            Row {
                @Composable
                fun DatePickerModalInput(
                    onDateSelected: (Long?) -> Unit,
                    onDismiss: () -> Unit
                ){
                    val datePickerState = rememberDatePickerState()

                    DatePickerDialog(
                        onDismissRequest = onDismiss,
                        confirmButton = {
                            TextButton(onClick = {
                                onDateSelected(datePickerState.selectedDateMillis)
                                onDismiss()
                            }) {
                                Text("OK")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = onDismiss) {
                                Text("Cancel")
                            }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

            }

            Spacer(Modifier.padding(vertical = 10.dp))



            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TenantButton("Cancel", TenantButtons.CANCEL)
                TenantButton("Add", TenantButtons.ADD)
            }
        }

        NavBar()
    }

}

