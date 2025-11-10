package com.mintakaaaa.teamproject.ui.menus.tenant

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.mintakaaaa.teamproject.ui.components.NavBar
import com.mintakaaaa.teamproject.ui.components.OwedPropertyRow
import java.util.Locale

@Preview
@Composable
fun AddTenant() {
    val name = rememberSaveable { mutableStateOf("") }
    val address = rememberSaveable { mutableStateOf("") }
    val email = rememberSaveable { mutableStateOf("") }
    val phone = rememberSaveable { mutableStateOf("") }
    val notes = rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF122B68))) {
            Text(
                text = "Add Tenant",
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
                    value = phone.value,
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TenantButton("Cancel")
                TenantButton("Add")
            }
        }

        NavBar()
    }
}

@Composable
fun TenantButton(label: String) {
    Button(
        onClick = { },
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