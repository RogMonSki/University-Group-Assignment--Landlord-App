package com.mintakaaaa.teamproject.screens

import android.R
import android.icu.text.SimpleDateFormat
import android.util.Log
import androidx.collection.longListOf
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
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.ui.components.NavBar
import com.mintakaaaa.teamproject.ui.components.TenantButton
import com.mintakaaaa.teamproject.ui.components.TenantButtons
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import java.util.Calendar
import kotlin.math.sin




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBill(viewModel: LandlordViewModel, navController: NavHostController, billId : Long) {
    val provider = rememberSaveable { mutableStateOf("") }
    val address = rememberSaveable { mutableStateOf<Long?>(null)}
    val bill by viewModel.getBillById(billId).collectAsState(initial = null)
    val addressName = rememberSaveable { mutableStateOf("") }
    val providerId = rememberSaveable { mutableLongStateOf(-1) }
    val rate = rememberSaveable { mutableStateOf("") }
    val billingDate = rememberSaveable { mutableStateOf("") }
    val notes = rememberSaveable { mutableStateOf("") }
    val dateMillis = rememberSaveable { mutableStateOf<Long?>(null) }
    val currentCompany = rememberSaveable { mutableStateOf<Long>(0L) }
    val currentAddress = rememberSaveable { mutableStateOf<Long>(0L) }
    var unavailable = mutableListOf<Long>()
    LaunchedEffect(bill) {

        bill?.let{
            providerId.value = it.billCompanyId
            address.value = it.propertyId
            rate.value = it.amountDue.toString()
            currentCompany.value = it.billCompanyId

            billingDate.value = it.dueDate.toString()
            dateMillis.value = it.dueDate
            if(it.notes != null) {
                notes.value = it.notes
            }
        }
    }

    val company by viewModel.getBillCompanyById(providerId.value).collectAsState(initial = null)
    val pId = address.value

    if(pId != null){
        val property by viewModel.getPropertyById(pId).collectAsState(initial = null)
        property?.let{
            addressName.value = it.address
        }
    }

    LaunchedEffect(company) {
        company?.let {
            provider.value = it.companyName + ", " + it.billType
        }
    }
    Column(Modifier
        .fillMaxSize()
    ){
        Row(Modifier
            .fillMaxWidth()
        ) {
            Text(
                text = "Edit Bill",
//                color = Color.White,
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
                    text = "Bill provider",
//                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {
                val expanded = rememberSaveable { mutableStateOf(false) }
                val bills by viewModel.allBillCompanies.collectAsState(initial = emptyList())
                val propertyId = address.value
                if (propertyId != null){
                    val billCompanyiesUsed by viewModel.getBillCompaniesOfProperty(propertyId).collectAsState(initial = emptyList())
                    unavailable = mutableListOf<Long>()
                    billCompanyiesUsed.forEach{ company ->
                        if(company.billCompanyId != currentCompany.value || propertyId != currentAddress.value) {
                            unavailable.add(company.billCompanyId)
                        }
                    }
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
                        placeholder = @Composable { Text("Select provider", color = Color.LightGray) },
                        readOnly = true,
                        enabled = false,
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
                Text(
                    text = "Property address",
//                    color = Color.Black,
                    fontSize = 15.sp
                )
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
                        placeholder = @Composable { Text("Select address", color = Color.LightGray) },
                        readOnly = true,
                        enabled = false,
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
                        addresses.forEach { property ->
                            DropdownMenuItem(
                                text = { Text(property.address) },
                                onClick = {
                                    address.value = property.propertyId
                                    addressName.value = property.address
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
//                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            Row {

                OutlinedTextField(
                    placeholder = @Composable { Text("100.00", color = Color.LightGray) },
                    value = rate.value,
                    prefix = {Text("£")},
                    onValueChange = { rate.value = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            Spacer(Modifier.padding(vertical = 10.dp))

            Row {
                Text(
                    text = "Billing Date",
//                    color = Color.Black,
                    fontSize = 15.sp
                )
            }
            if(dateMillis.value != null) {
                val datePickerState =
                    rememberDatePickerState(initialSelectedDateMillis = dateMillis.value)
                val expanded = rememberSaveable { mutableStateOf(false) }
                Row {

                    billingDate.value = getDate(datePickerState.selectedDateMillis, "dd/MM/yyyy")
                    dateMillis.value = datePickerState.selectedDateMillis
                    OutlinedTextField(

                        placeholder = @Composable { Text("", color = Color.LightGray) },
                        //state = getDate(datePickerState.selectedDateMillis, "dd/MM/yyyy hh:mm:ss.SSS"),
                        supportingText = { Text("Future months will be due on the same date (or last day of the month depending on month length)") },
                        value = billingDate.value,
                        onValueChange = {
                            billingDate.value = it
                             },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded.value = !expanded.value },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null
                            )
                        },
                        enabled = false
                    )
                }
                if (expanded.value) {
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
            }

            Spacer(Modifier.padding(vertical = 10.dp))

            Row{
                Text("Notes", fontSize = 15.sp)
            }
            Row{
                OutlinedTextField(
                    value = notes.value,
                    onValueChange = {notes.value = it},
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

                // Add Button
                Button(
                    onClick = {
                        val propertyId = address.value
                        val billCompanyId =providerId.value

                        var amountDue : Double?
                        try{
                            amountDue = rate.value.toDouble()
                        }
                        catch(e: Exception){
                            amountDue = null
                        }


                        val dueDate = dateMillis.value
                        val photoUri = null
                        val notes = notes.value
                        var unString = ""
                        unavailable.forEach { long ->
                            unString += long.toString()
                        }
                        Log.d("Unavailable List",unString)
                        if (propertyId != null && billCompanyId != -1L && amountDue != null && dueDate != null && !unavailable.contains(billCompanyId)) {
                            bill?.let {
                                val newBill = it.copy(
                                    propertyId = propertyId,
                                    billCompanyId = billCompanyId,
                                    amountDue = amountDue,
                                    dueDate = dueDate,
                                    reminderDate = dueDate,
                                    amountPaid = 0.0,
                                    notes = notes
                                )
                                viewModel.updateBill(newBill)
                                navController.popBackStack()
                            }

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
                        text = "Update",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }
            }
        }

    }

}






