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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                if(anyOverdue.value) {
                    Row {
                        Text(text = "Overdue bills", color = Color(0xFF333333), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp))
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
                    Row {
                        Text(text = "All bills", color = Color(0xFF333333), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp))
                    }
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
            Column{
                val tennatBills by viewModel.allTenantBills.collectAsState(emptyList())
                tennatBills.forEach { tb ->
                    Text(tb.billId.toString()+ ", " + tb.tenantId.toString())

                }
            }

        }
    }
}