package com.mintakaaaa.teamproject.screens

import android.content.Intent
import android.icu.text.SimpleDateFormat
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import kotlinx.coroutines.flow.flowOf
import java.util.Calendar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBillScreen(propertyId: Long?, viewModel: LandlordViewModel, navController: NavHostController) {
    val provider = rememberSaveable { mutableStateOf("") }
    val address = rememberSaveable { mutableStateOf<Long?>(null)}
    val property by (
            if (propertyId != null) viewModel.getPropertyById(propertyId)
            else flowOf(null)
            ).collectAsState(initial = null)
    val addressName = rememberSaveable { mutableStateOf("") }
    val providerId = rememberSaveable { mutableLongStateOf(-1) }
    val rate = rememberSaveable { mutableStateOf(0.0) }
    val amountPaid = rememberSaveable { mutableStateOf(0.0) }
    val billingDate = rememberSaveable { mutableStateOf("") }
    var billImageUri by rememberSaveable { mutableStateOf<String?>(null) }
    val notes = rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val repeatBill = rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(propertyId, property) {
        if (propertyId != null && property != null) {
            address.value = property!!.propertyId
            addressName.value = property!!.address
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            // Take persistent permission
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            billImageUri = it.toString()
        }
    }


    Column {
        MenuHeader("Add Bill")
        Column(Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 3.dp
                ),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Row {
                        Text(text = "Property Address", fontSize = 15.sp)
                    }
                    Row {

                        val addresses by viewModel.allProperties.collectAsState(initial = emptyList())
                        val expanded = rememberSaveable { mutableStateOf(false) }

                        Box(Modifier
                            .fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value =  addressName.value,
                                onValueChange = { addressName.value = it},
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded.value = true },
                                placeholder = @Composable { Text("Select Address", color = Color.LightGray) },
                                readOnly = true,
                                enabled = false,
                                trailingIcon = {
                                    Icon(
                                        imageVector = if (expanded.value) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                                        contentDescription = null
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledBorderColor = Color.Black,
                                    disabledLabelColor = Color.Black,
                                    disabledTextColor = Color.Black
                                )
                            )
                            DropdownMenu(
                                expanded = expanded.value,
                                onDismissRequest = { expanded.value = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                addresses.forEach { property ->
                                    DropdownMenuItem(
                                        text = { Text(property.address) },
                                        onClick = {
                                            address.value = property.propertyId
                                            addressName.value = property.address
                                            expanded.value = false

                                            provider.value = ""
                                            providerId.longValue = -1

                                            expanded.value = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.padding(vertical = 10.dp))

                    Text(
                        text = "Utility Supplier",
                        fontSize = 15.sp
                    )
                    Row {
                        val expanded = rememberSaveable { mutableStateOf(false) }
                        val allBills by viewModel.allBillCompanies.collectAsState(initial = emptyList())
                        val allProperties by viewModel.allProperties.collectAsState(initial = emptyList())

                        // Filter bills based on property's selected suppliers
                        // check both: property from propertyId and selected property from dropdown
                        val selectedProperty = property ?: allProperties.firstOrNull { it.propertyId == address.value }
                        val bills = if (selectedProperty != null && selectedProperty.supplierIds.isNotEmpty()) {
                            val selectedSupplierIds = selectedProperty.supplierIds.split(",").mapNotNull { it.toLongOrNull() }
                            allBills.filter { selectedSupplierIds.contains(it.billCompanyId) }
                        } else {
                            allBills
                        }

                        Box(Modifier
                            .fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = provider.value,
                                onValueChange = { provider.value = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded.value = true },
                                placeholder = @Composable { Text("Select Supplier", color = Color.DarkGray) },
                                readOnly = true,
                                enabled = false,
                                trailingIcon = {
                                    Icon(
                                        imageVector = if (expanded.value) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                                        contentDescription = null
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledBorderColor = Color.Black,
                                    disabledLabelColor = Color.Black,
                                    disabledTextColor = Color.Black
                                )
                            )

                            DropdownMenu(
                                expanded = expanded.value,
                                onDismissRequest = { expanded.value = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                bills.forEach { billProvider ->

                                    DropdownMenuItem(
                                        text = { Text(billProvider.companyName + ", " + billProvider.billType) },
                                        onClick = {
                                            provider.value = billProvider.companyName + ", " + billProvider.billType
                                            providerId.longValue = billProvider.billCompanyId
                                            expanded.value = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.padding(vertical = 10.dp))

                    Row {
                        Text(text = "Amount Due", fontSize = 15.sp)
                    }
                    Row {

                        OutlinedTextField(
                            placeholder = @Composable { Text("100.00", color = Color.LightGray) },
                            value =String.format("%.2f",rate.value),
                            prefix = {Text("£")},
                            onValueChange = { try { rate.value = it.toDouble() }catch(e : Exception){ rate.value = 0.0 }  },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    Spacer(Modifier.padding(vertical = 10.dp))

                    Row {
                        Text("Amount Paid", fontSize = 15.sp)
                    }
                    Row {
                        OutlinedTextField(
                            placeholder = { Text("0.00", color = Color.LightGray) },
                            value = String.format("%.2f", amountPaid.value),
                            prefix = { Text("£") },
                            onValueChange = { v ->
                                amountPaid.value = v.toDoubleOrNull() ?: 0.0
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    Spacer(Modifier.padding(vertical = 10.dp))

                    Row {
                        Text(
                            text = "Billing Date",
                            fontSize = 15.sp
                        )
                    }

                    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
                    val expanded = rememberSaveable { mutableStateOf(false) }
                    Row {

                        billingDate.value = getDate(datePickerState.selectedDateMillis, "dd/MM/yyyy")
                        OutlinedTextField(

                            placeholder = @Composable { Text("", color = Color.LightGray) },
                            //state = getDate(datePickerState.selectedDateMillis, "dd/MM/yyyy hh:mm:ss.SSS"),
                            supportingText = {Text("Future months will be due on the same date (or last day of the month depending on month length)")},
                            value = billingDate.value,
                            onValueChange = { billingDate.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded.value = !expanded.value },
                            readOnly = true,
                            trailingIcon = {
                                Icon(imageVector = Icons.Filled.CalendarMonth,contentDescription = null)
                            },
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledBorderColor = Color.Black,
                                disabledLabelColor = Color.Black,
                                disabledTextColor = Color.Black
                            )
                        )
                    }
                    if(expanded.value) {
                        Row {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 24.dp)
                                    .fillMaxWidth()
                            )
                            {
                                DatePicker(
                                    state = datePickerState,
                                    showModeToggle = false
                                )
                            }
                        }
                    }

                    Spacer(Modifier.padding(vertical = 10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically){
                        Text("Repeat Bill?")
                        Spacer(Modifier.weight(1f))
                        Checkbox(
                            checked = repeatBill.value,
                            onCheckedChange={ repeatBill.value = it }
                        )
                    }

                    Row{
                        Text("Notes (optional)", fontSize = 15.sp)
                    }
                    Row{
                        OutlinedTextField(
                            value = notes.value,
                            onValueChange = {notes.value = it},
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.padding(vertical = 10.dp))
                    Row {
                        Text("Bill Image (optional)")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row {

                        Button(
                            onClick = {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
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
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Add Image",
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Image")
                        }
                    }

                    // Show selected image if available
                    billImageUri?.let { uri ->
                        Spacer(modifier = Modifier.height(8.dp))
                        AsyncImage(
                            model = uri,
                            contentDescription = "Selected bill image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                    }
                    var id : Long? = 0L
                    if(address.value != null){ id = address.value}
                    val tenants by viewModel.getTenantsOfProperty(id!!)
                        .collectAsState(emptyList())

                    Spacer(Modifier.padding(vertical = 10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF193371)
                            )
                        ) {
                            Text("Cancel")
                        }
                        // Add Button
                        Button(
                            onClick = {
                                val propertyId = address.value
                                val billCompanyId =providerId.value
                                val amountDue = rate.value
                                val amountPaid = amountPaid.value
                                val dueDate = datePickerState.selectedDateMillis
                                val photoUri = billImageUri
                                val notes = notes.value
                                val continued = !repeatBill.value

                                if (propertyId != null && billCompanyId != -1L && dueDate != null) {
                                    val newBill = Bill(
                                        propertyId = propertyId,
                                        billCompanyId = billCompanyId,
                                        amountDue = amountDue,
                                        dueDate = dueDate,
                                        reminderDate = dueDate,
                                        amountPaid = amountPaid,
                                        notes = notes,
                                        photoUri = photoUri,
                                        continued = continued
                                    )

                                    viewModel.insertBillTenant(newBill,tenants)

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
                            modifier = Modifier.fillMaxWidth(0.5f)
                        ) {
                            Text("Add Bill")
                        }
                    }
                }
            }
        }

    }

}




fun getDate(milliSeconds : Long?, dateFormat : String) : String{
    if(milliSeconds != null) {
        // Create a DateFormatter object for displaying date in specified format.
        val formatter = SimpleDateFormat(dateFormat)


        // Create a calendar object that will convert the date and time value in milliseconds to date.
        val calendar = Calendar.getInstance()

        calendar.setTimeInMillis(milliSeconds)
        return formatter.format(calendar.getTime())
    }
    else{
        return ""
    }
}



