package com.mintakaaaa.teamproject.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.screens.getDate
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import java.time.LocalDate
import kotlin.Long
import kotlin.math.abs


@Composable
fun BillCard (
    billId : Long,
    viewModel: LandlordViewModel,
    navController: NavHostController
) {
    val bill by viewModel.getBillById(billId).collectAsState(initial = null)
    val amountDue = rememberSaveable { mutableStateOf(0.0) }
    val dueDate = rememberSaveable { mutableStateOf(0L) }
    val billCompanyID = rememberSaveable { mutableStateOf(0L) }
    val billType = rememberSaveable { mutableStateOf("") }
    val billCom = rememberSaveable { mutableStateOf("") }
    val billId = rememberSaveable { mutableStateOf(0L) }
    val propertyName = rememberSaveable { mutableStateOf("") }
    val propertyID = rememberSaveable { mutableStateOf(0L) }
    val amountPaid = rememberSaveable { mutableStateOf(0.0) }
    val replaced = rememberSaveable { mutableStateOf(false) }
    val landlordPaid = rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(bill) {
        bill?.let{
            amountDue.value = it.amountDue
            amountPaid.value = it.amountPaid
            dueDate.value = it.dueDate
            billCompanyID.value = it.billCompanyId
            billId.value = it.billId
            propertyID.value = it.propertyId
            replaced.value = it.continued
            landlordPaid.value = it.landlordPaid
        }
    }
    val tenants by viewModel.getTenantsOfProperty(propertyID.value).collectAsState(emptyList())
    if(dueDate.value <= System.currentTimeMillis() ) {
        val billsInChain by viewModel.getBill(propertyID.value, billCompanyID.value).collectAsState(initial = emptyList())

        LaunchedEffect(billsInChain) {
            var replacmentNeeded = true
            billsInChain.forEach { b ->
                if (b.dueDate > System.currentTimeMillis()) {
                    replacmentNeeded = false
                }
            }
            if(replacmentNeeded && !replaced.value){

                bill?.let {
                    if(!it.continued) {
                        val newBill = Bill(
                            propertyId = it.propertyId,
                            billCompanyId = it.billCompanyId,
                            amountDue = it.amountDue,
                            dueDate = addOneMonth(it.dueDate),
                            photoUri = it.photoUri,
                            notes = it.notes
                        )
                        viewModel.archiveBill(it)
                        viewModel.insertBillTenant(newBill,tenants)
//                        val billConfirmed by viewModel.getBillById(billId).collectAsState(null)
                        replaced.value = true
                        Log.d("Tenants", tenants.toString())
//                        viewModel.addTenantBills(billId,tenants)
                    }
                }
            }
        }
    }


    val billCompany by viewModel.getBillCompanyById(billCompanyID.value).collectAsState(initial = null)
    LaunchedEffect(billCompany) {
        billCompany?.let{
            billType.value = it.billType
            billCom.value = it.companyName
        }
    }
    val property by viewModel.getPropertyById(propertyID.value).collectAsState(initial = null)
    LaunchedEffect(property) {
        property?.let{
            propertyName.value = it.address
        }
    }

    if(dueDate.value != 0L) {
        val overdue = (System.currentTimeMillis() - dueDate.value)/ 86400000
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("viewBill/${billId.value}") }
        ) {
            Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically){
                Text(propertyName.value, modifier = Modifier.weight(0.5f))
                Spacer(Modifier.width(10.dp))
                IconButton(
                    onClick = { navController.navigate("editBill/${billId.value}") },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit",
                        tint = Color.DarkGray
                    )
                }
            }
            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if(amountDue.value - amountPaid.value > 0 && overdue > -7) {
                    Icon(
                        imageVector = if (overdue > 0) Icons.Rounded.Warning else Icons.Rounded.Warning,
                        contentDescription = if (overdue > 0) "Warning" else "Due",
                        tint = if (overdue > 0) Color(0xFFE42222) else Color(0xFFDEB50D),

                        modifier = Modifier
                            .size(30.dp)
                            .align(Alignment.CenterVertically)
                            .padding(end = 4.dp)
                    )
                }else{
                    if(amountDue.value - amountPaid.value <= 0) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Check",
                            tint = Color(0xFF6BD561),

                            modifier = Modifier
                                .size(30.dp)
                                .align(Alignment.CenterVertically)
                                .padding(end = 4.dp)
                        )
                    }
                }
                if(amountDue.value - amountPaid.value > 0 && abs(overdue) > 0){
                    Text(
                        text = if(overdue > 0) "${overdue} days overdue" else "Due in ${overdue*-1} days",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }else{
                    if(amountDue.value - amountPaid.value > 0){
                        Text(
                            text = "Due today",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    else {
                        Text(
                            text = "Paid",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.weight(0.5f))

                Spacer(Modifier.weight(1f))
                Text(
                    text = billCom.value,
                    Modifier
                        .background(
                            color = ChooseColor(billType.value),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Amount paid")
                    Text(buildString {
                        append("£")
                        append(String.format("%.2f / %.2f", amountPaid.value, amountDue.value))
                    })
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Payment due")
                    Text(getDate(dueDate.value, "dd/MM/yyyy"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (bill?.issued == false) {
                        Button(
                            onClick = {
                                navController.navigate("emailBillCreator/issue/${bill?.billId}/${property?.propertyId}")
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
                                .padding(top = 4.dp, start = 2.dp).weight(1f)

                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "A",
                                tint = Color.White
                            )
                            Text(text = "Issue Bill", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                    else if (overdue > -7 && amountDue.value - amountPaid.value > 0) {
                        Button(
                            onClick = { navController.navigate("emailBillCreator/reminder/${bill?.billId}/${property?.propertyId}") }, shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF193371),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier.padding(top = 4.dp, end = 2.dp).fillMaxWidth(0.5f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "A",
                                tint = Color.White
                            )
                            Text(text = "Send reminder", modifier = Modifier.padding(start = 4.dp))
                        }
                        TextButton(
                            onClick = {
                                navController.navigate("emailBillCreator/issue/${bill?.billId}/${property?.propertyId}")
                            },
                            modifier = Modifier.padding(top = 4.dp).weight(1f)
                        ) {
                            Text(text = "Re-issue Bill", color = Color(0xFF193371), modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                    else {
                        TextButton(
                            onClick = {
                                navController.navigate("emailBillCreator/issue/${bill?.billId}/${property?.propertyId}")
                            },
                            modifier = Modifier.padding(top = 4.dp).weight(1f)
                        ) {
                            Text(text = "Re-issue Bill", color = Color(0xFF193371), modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(text = "Payment Status", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically){
                            Switch(
                                checked = landlordPaid.value,
                                onCheckedChange = {
                                    landlordPaid.value = it
                                    val updatedBill = bill?.copy(landlordPaid = landlordPaid.value)
                                    viewModel.updateBill(updatedBill!!)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF193371),
                                    checkedTrackColor = Color(0xFFC4C9D0)
                                )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Landlord Paid")
                            Spacer(Modifier.weight(1f))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (tenants.isNotEmpty()) {
                                var checked = amountDue.value <= amountPaid.value
                                Switch(
                                    checked = checked,
                                    onCheckedChange = {
                                        checked = it
                                        viewModel.toggleTenantsBillPaid(billId.value, checked, amountDue.value, tenants.size)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF193371),
                                        checkedTrackColor = Color(0xFFC4C9D0)
                                    )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Tenants Paid")
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}



fun ChooseColor(billType : String) : Color{
    if(billType == "Water"){
        return Color(0xFF097AD6)
    }
    else if(billType == "Electric"){
        return Color(0xFFF0E005)
    }
    else if(billType == "Internet"){
        return Color(0XFFFF71CF)
    }
    else if(billType == "Gas"){
        return Color(0xFFD61A09)
    }
    else{
        return Color(0xFFFFFFFF)
    }
}

fun addOneMonth(dateMillis: Long) : Long {
    var date = LocalDate.parse(getDate(dateMillis, "yyyy-MM-dd"))
    date = date.plusMonths(1)
    return date.toEpochDay() * 86400000L
}


