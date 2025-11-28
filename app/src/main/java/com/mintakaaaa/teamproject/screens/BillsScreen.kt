package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.ui.components.BillCard
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun BillsScreen(navController: NavHostController, viewModel: LandlordViewModel) {
    val bills by viewModel.allBills.collectAsState(initial = emptyList())
    val timeNowMs = System.currentTimeMillis()
    val billsSorted = bills.sortedBy{it.dueDate}
    val anyOverdue = rememberSaveable { mutableStateOf(false)}
    Column {
        MenuHeader("Bills")
        Column(modifier = Modifier
            .padding(10.dp)
            .verticalScroll(rememberScrollState())) {
            Column {
                if(anyOverdue.value){
                    Row{
                        Text("Overdue bills")
                    }
                }
                var empty = true
                billsSorted.forEach { bill ->

                    if(bill.dueDate - timeNowMs < 0 && bill.amountDue - bill.amountPaid >0) {
                        BillCard(bill.billId, viewModel, navController)
                        Spacer(Modifier.padding(vertical = 4.dp))
                        anyOverdue.value = true
                        empty = false
                    }

                }
                if(empty){
                    anyOverdue.value = false
                }
            }
            Column{
                Row{
                    Text("All bills")
                }
                billsSorted.forEach { bill ->
                    if(bill.amountDue - bill.amountPaid >0) {
                        BillCard(bill.billId, viewModel, navController)
                        Spacer(Modifier.padding(vertical = 4.dp))
                    }
                }
                billsSorted.forEach { bill ->
                    if(bill.amountDue - bill.amountPaid <= 0) {
                        BillCard(bill.billId, viewModel, navController)
                        Spacer(Modifier.padding(vertical = 4.dp))
                    }
                }
            }

        }
    }
}



//@Composable
//fun PropertyBills(
//    navController: NavHostController,
//    viewModel: LandlordViewModel,
//    property: Property,
//    timeNowMs: Long
//) {
//    val propertyBills by viewModel.getPropertyBills(property.propertyId).collectAsState(initial = emptyList())
//    propertyBills.forEach { bill ->
//        val billCompany by viewModel.getBillCompanyById(bill.billCompanyId)
//            .collectAsState(initial = null)
//        Text(billCompany?.companyName ?: "Loading...")
//        if (bill.dueDate < timeNowMs) {
//            Text("Overdue")
//            Button(
//                onClick = { navController.navigate("emailReminder/${bill.billId}/${property.propertyId}") },
//                shape = RoundedCornerShape(5.dp),
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = Color(0xFF193371),
//                    contentColor = Color.White
//                ),
//                elevation = ButtonDefaults.buttonElevation(
//                    defaultElevation = 6.dp,
//                    pressedElevation = 10.dp
//                ),
//                modifier = Modifier.padding(top = 4.dp)
//            ) {
//                Icon(
//                    imageVector = Icons.AutoMirrored.Filled.Send,
//                    contentDescription = "Send email",
//                    tint = Color.White
//                )
//                Text(text = "SEND REMINDER", modifier = Modifier.padding(start = 4.dp))
//            }
//        }
//        Button(
//            onClick = {navController.navigate("editBill/${bill.billId}")},
//            shape = RoundedCornerShape(5.dp),
//            colors = ButtonDefaults.buttonColors(
//                containerColor = Color(0xFF193371),
//                contentColor = Color.White
//            ),
//            elevation = ButtonDefaults.buttonElevation(
//                defaultElevation = 6.dp,
//                pressedElevation = 10.dp
//            ),
//            modifier = Modifier.padding(top = 4.dp)
//        ) { Text(text = "Edit Bill", modifier = Modifier.padding(start = 4.dp)) }
//    }
//
//    Spacer(modifier = Modifier.height(16.dp))
//}