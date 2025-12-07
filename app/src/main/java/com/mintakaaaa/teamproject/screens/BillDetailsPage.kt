package com.mintakaaaa.teamproject.screens

import android.util.Log
import android.widget.Space
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mintakaaaa.teamproject.data.model.Bill
import androidx.navigation.NavHostController
import androidx.room.util.TableInfo
import coil.compose.AsyncImage
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.ui.components.ChooseColor
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun BillDetails(billID : Long, viewModel: LandlordViewModel, navController: NavHostController ) {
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
        bill?.let {
            propertyID.value = it.propertyId
            billCompanyID.value = it.billCompanyId
            dueDate.value = it.dueDate
            due.value = it.amountDue
            paid.value = it.amountPaid
            if (it.photoUri != null) image.value = it.photoUri
            if (it.notes != null) notes.value = it.notes
            Log.d("A", "Loaded bill: " + it.toString())
        }
    }
    val property by viewModel.getPropertyById(propertyID.value).collectAsState(null)
    val billCompany by viewModel.getBillCompanyById(billCompanyID.value).collectAsState(null)
    LaunchedEffect(property, billCompany) {
        property?.let {
            if (it.name != null) {
                address.value = it.name + ", " + it.address
            } else {
                address.value = it.address
            }
        }
        billCompany?.let {
            billType.value = it.billType
            companyName.value = it.companyName

        }

    }

    Column {
        MenuHeader("Bill Details")
        CompositionLocalProvider(LocalTextStyle provides TextStyle(fontSize = 18.sp)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Log.d("A", bill.toString())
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
                        Column {
                            Text("Property address", fontWeight = FontWeight.Bold)
                            Text(address.value)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth(1f)
                        ) {
                            Text(
                                text = companyName.value,
                                modifier = Modifier
                                    .background(
                                        color = ChooseColor(billType.value),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        if (image.value != null) {
                            Spacer(Modifier.height(10.dp))
                            Row {
                                Text("Bill image:")
                            }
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
                        }
                        Spacer(Modifier.height(10.dp))

                        Row {
                            Text("Amount Paid:")
                            Spacer(Modifier.weight(0.25f))
                            Text(String.format("£%.2f / £%.2f", paid.value, due.value))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            Text("Amount Due:")
                            Spacer(Modifier.weight(0.25f))
                            Text(String.format("£%.2f", due.value - paid.value))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            Text("Date Due:")
                            Spacer(Modifier.weight(0.25f))
                            Text(getDate(dueDate.value, "dd/MM/yyyy"))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Update amount paid: ")
                        Spacer(modifier = Modifier.height(8.dp))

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

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                viewModel.updateBillAmountPaid(billID, addPaid.value)
                            }, shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF193371),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier.fillMaxWidth(1f)
                        ) {
                            Text(text = "Update amount", modifier = Modifier.padding(start = 4.dp))
                        }
                        if (notes.value != null && notes.value != "") {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row {
                                Text("Notes: \n" + notes.value)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { navController.navigate("editBill/${billID}") },
                            shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF193371),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier.fillMaxWidth(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit",
                                tint = Color.White
                            )
                            Text(text = "Edit", modifier = Modifier.padding(start = 4.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { navController.popBackStack() },
                                shape = RoundedCornerShape(5.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF193371),
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 6.dp,
                                    pressedElevation = 10.dp
                                ),
                                modifier = Modifier.fillMaxWidth(0.5f)
                            ) {
                                Text(text = "Back", modifier = Modifier.padding(start = 4.dp))
                            }
//                    delete button
                            Button(
                                onClick = { showDeleteDialog = true },
                                shape = RoundedCornerShape(5.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFDC3545),
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 6.dp,
                                    pressedElevation = 10.dp
                                ),
                                modifier = Modifier.fillMaxWidth(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.White
                                )
                                Text(text = "Delete", modifier = Modifier.padding(start = 4.dp))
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
                    Text(
                        text = "Tenant Payments",
                        color = Color(0xFF333333),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    val tenants by viewModel.getTenantsOfProperty(propertyID.value)
                        .collectAsState(emptyList())
                    tenants.forEach { tenant ->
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
                                val tenantBill by viewModel.getTenantBill(
                                    tenant.tenantId,
                                    billID
                                )
                                    .collectAsState(null)
                                val checked = rememberSaveable { mutableStateOf(false) }
                                val tenantPaid = rememberSaveable { mutableStateOf(0.0) }
                                LaunchedEffect(tenantBill) {
                                    var present = false
                                    tenantBill?.let {
                                        checked.value = it.hasPayed >= due.value / tenants.size
                                        tenantPaid.value = it.hasPayed
                                        present = true
                                    }
                                    if (!present) {
                                        try {

                                            val newTB = TenantBill(
                                                tenantId = tenant.tenantId,
                                                billID
                                            )
                                            viewModel.insertTenantBill(newTB)
                                        } catch (e: Exception) {

                                        }
                                    }
                                }
                                val tenantBillR by viewModel.getTenantBill(
                                    tenant.tenantId,
                                    billID
                                )
                                    .collectAsState(null)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(tenant.fullName + " has paid ")
                                    Spacer(Modifier.weight(1f))
                                    OutlinedTextField(
                                        placeholder = @Composable {
                                            Text(
                                                "100.00",
                                                color = Color.LightGray
                                            )
                                        },
                                        value = String.format("%.2f", tenantPaid.value),
                                        prefix = { Text("£") },
                                        onValueChange = {
                                            try {
                                                tenantPaid.value = it.toDouble()
                                            } catch (e: Exception) {
                                                tenantPaid.value = 0.0
                                            }
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.width(100.dp),
                                        singleLine = true
                                    )
                                    Text("/" + String.format("£%.2f", due.value / tenants.size))
                                }
                                Row {
                                    Button(
                                        onClick = {
                                            viewModel.setTenantBillPaid(
                                                tenant.tenantId,
                                                billID,
                                                tenantPaid.value
                                            )
                                        }, shape = RoundedCornerShape(5.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF193371),
                                            contentColor = Color.White
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(
                                            defaultElevation = 6.dp,
                                            pressedElevation = 10.dp
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Update amount",
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                }
                                Row {
                                    Text("Full amount paid?")
                                    Spacer(Modifier.weight(1f))
                                    Switch(
                                        checked = checked.value,
                                        onCheckedChange = {
                                            checked.value = it
                                            if (checked.value) {
                                                viewModel.setTenantBillPaid(
                                                    tenant.tenantId,
                                                    tenantBillR!!.billId,
                                                    due.value / tenants.size
                                                )
                                            } else {
                                                viewModel.setTenantBillPaid(
                                                    tenant.tenantId,
                                                    tenantBillR!!.billId,
                                                    0.0
                                                )
                                            }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color(0xFF193371),
                                            checkedTrackColor = Color(0xFFC4C9D0)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

