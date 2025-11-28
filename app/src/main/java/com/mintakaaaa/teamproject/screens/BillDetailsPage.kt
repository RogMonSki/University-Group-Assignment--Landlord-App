package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mintakaaaa.teamproject.data.model.Bill
import androidx.navigation.NavHostController
import androidx.room.util.TableInfo
import coil.compose.AsyncImage
import com.mintakaaaa.teamproject.ui.components.ChooseColor
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun BillDetails(billID : Long, viewModel: LandlordViewModel, navController: NavHostController ){
    val bill by viewModel.getBillById(billID).collectAsState(initial = null)
    val propertyID = rememberSaveable { mutableStateOf(0L) }
    val billCompanyID = rememberSaveable { mutableStateOf(0L) }
    val due = rememberSaveable { mutableStateOf(0.0) }
    val dueDate = rememberSaveable { mutableStateOf(0L) }
    val paid = rememberSaveable { mutableStateOf(0.0) }
    val image = rememberSaveable { mutableStateOf<String?>(null) }
    val notes = rememberSaveable { mutableStateOf<String?>(null) }
    val address = rememberSaveable { mutableStateOf("") }
    val billType = rememberSaveable { mutableStateOf("") }
    val companyName = rememberSaveable { mutableStateOf("") }
    val addPaid = rememberSaveable { mutableStateOf(0.0) }
    var showDeleteDialog by remember { mutableStateOf(false) }


    LaunchedEffect(bill) {
        bill?.let{
            propertyID.value = it.propertyId
            billCompanyID.value = it.propertyId
            dueDate.value = it.dueDate
            due.value = it.amountDue
            paid.value = it.amountPaid
            if(it.photoUri != null) image.value = it.photoUri
            if(it.notes != null) notes.value = it.notes
        }
    }
    val property by viewModel.getPropertyById(propertyID.value).collectAsState(null)
    val billCompany by viewModel.getBillCompanyById(billCompanyID.value).collectAsState(null)
    LaunchedEffect(property,billCompany) {
        property?.let{
            if(it.name != null) {
                address.value = it.name + ", " + it.address
            }
            else{
                address.value = it.address
            }
        }
        billCompany?.let{
            billType.value = it.billType
            companyName.value = it.companyName
        }

    }
    CompositionLocalProvider(LocalTextStyle provides TextStyle(fontSize = 18.sp)) {
        Column(Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
        ) {
            Row {
                MenuHeader("Bill Details")
            }
            Column(Modifier.padding(10.dp)) {
                Row {
                    Text(address.value)
                    Spacer(Modifier.weight(2f))
                    Text(
                        text = companyName.value,
                        Modifier
                            .background(
                                color = ChooseColor(billType.value),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    image.value?.let { uri ->
                        Spacer(modifier = Modifier.height(16.dp))
                        AsyncImage(
                            model = uri,
                            contentDescription = "Selected property image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(400.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth(0.5f)) {
                        Row {
                            Text("Bill Cost:")
                            Spacer(Modifier.weight(0.25f))
                            Text(String.format("£%.2f", due.value))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row{
                            Text("Amount Paid:")
                            Spacer(Modifier.weight(0.25f))
                            Text(String.format("£%.2f", paid.value))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.fillMaxWidth()) {
                        Row {
                            Text("Amount Due:")
                            Spacer(Modifier.weight(0.25f))
                            Text(String.format("£%.2f", due.value - paid.value))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row{
                            Text("Due:")
                            Spacer(Modifier.weight(0.25f))
                            Text(getDate(dueDate.value, "dd/MM/yyyy"))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if(paid.value < due.value) {
                    Row{
                        Text("Add partial payment: ")

                    }
                    Row {
                        OutlinedTextField(
                            placeholder = @Composable { Text("100.00", color = Color.LightGray) },
                            value = String.format("%.2f", addPaid.value),
                            prefix = { Text("£") },
                            onValueChange = {
                                try {
                                    addPaid.value = it.toDouble()
                                } catch (e: Exception) {
                                    addPaid.value = 0.0
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {

                        Button(
                            onClick = {
                                if (addPaid.value != 0.0 && bill != null) {
                                    val updatedBill = bill?.copy(
                                        amountPaid = paid.value + addPaid.value
                                    )
                                    viewModel.updateBill(updatedBill!!)

                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF122B68)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(32.dp)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "Add",
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (notes.value != null && notes.value != "") {
                    Row {
                        Text("Notes: \n" + notes.value)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Row(
                        modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
                )
                {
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
                            text = "Back",
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    }

                    // Delete Button
                    Button(
                        onClick = { showDeleteDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC3545),
                            contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(64.dp)
                            .width(180.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete",
                            tint = Color.White
                        )
                        Text(
                            text = "Delete",
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    }
                    if (showDeleteDialog) {
                        AlertDialog(
                            onDismissRequest = { showDeleteDialog = false },
                            title = { Text("Delete Bill") },
                            text = {
                                Text("Are you sure you want to delete this bill? This action cannot be undone.")
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        bill?.let {
                                            viewModel.deleteBill(it)
                                            showDeleteDialog = false
                                            navController.popBackStack()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFDC3545)
                                    )
                                ) {
                                    Text("Delete")
                                }
                            },
                            dismissButton = {
                                OutlinedButton(
                                    onClick = { showDeleteDialog = false },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFF193371)
                                    )
                                ) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }

                }



            }

        }
    }
}
