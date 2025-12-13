package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.room.util.TableInfo
import com.mintakaaaa.teamproject.ui.components.BillCard
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun BillsScreen(navController: NavHostController, viewModel: LandlordViewModel, overdue: Boolean, due: Boolean, past: Boolean) {
    val bills by viewModel.allBills.collectAsState(initial = emptyList())
    val timeNowMs = System.currentTimeMillis()

    val featuresToSortBy = listOf("Amount Due", "Date Due")
    var selectedFeature by remember { mutableIntStateOf(0) }
    var sortingAscended by remember { mutableStateOf(false) }
    var featuresDropdownExtended by remember { mutableStateOf(false) }
    var filterDropdown by remember { mutableStateOf(false) }

    val billsSorted by when (selectedFeature) {
        0 -> {
            viewModel.sortBillsByAmountDue(sortingAscended)
        }
        1 -> {
            // Invert here so that by default earlier bills will display first
            viewModel.sortBillsByDueDate(!sortingAscended)
        }
        else -> {
            viewModel.allBills
        }
    }.collectAsState(listOf())

    val overdueBills = billsSorted.filter {
        it.dueDate < timeNowMs && it.amountPaid < it.amountDue
    }

    var viewingOverdue by remember {mutableStateOf(overdue)}
    var viewingpastbills by remember { mutableStateOf(past) }
    var viewingduebills by remember { mutableStateOf(due) }
    Box(Modifier.fillMaxWidth(1f)) {

        Column(Modifier.fillMaxSize(1f)) {
            MenuHeader("Bills")
            // What do we want to filter by?
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        featuresDropdownExtended = true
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
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.padding(top = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = "Sort",
                        tint = Color(0xFFFFFFFF)
                    )
                    Text(text = "Sort by", modifier = Modifier.padding(start = 4.dp))
                }
                DropdownMenu(
                    expanded = featuresDropdownExtended,
                    onDismissRequest = { featuresDropdownExtended = false },
                    shape = RoundedCornerShape(5.dp)
                ) {
                    for ((featureIndex, feature) in featuresToSortBy.withIndex()) {
                        Button(onClick = {
                            selectedFeature = featureIndex
                            featuresDropdownExtended = false
                        }) {
                            Text(text = feature)
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = {
                        sortingAscended = !sortingAscended
                    },
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF193371),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(0.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 10.dp
                    ),
                    modifier = Modifier
                        .width(48.dp)
                        .padding(top = 5.dp)
                ) {
                    Icon(
                        imageVector = if (sortingAscended) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = if (sortingAscended) "Ascending" else "Descending",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.weight(1f))
                Column {
                    Button(
                        onClick = {
                            filterDropdown = true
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
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.padding(top = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterAlt,
                            contentDescription = "Filter",
                            tint = Color(0xFFFFFFFF)
                        )
                        Text(text = "Filter", modifier = Modifier.padding(start = 4.dp))
                    }
                    DropdownMenu(
                        expanded = filterDropdown,
                        onDismissRequest = { filterDropdown = false },
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Row(modifier = Modifier.padding(5.dp)) {
                            Text("Overdue bills")
                            Spacer(Modifier.weight(1f))
                            Checkbox(checked = viewingOverdue, onCheckedChange = {
                                viewingOverdue = it
                            })
                        }
                        Row(modifier = Modifier.padding(5.dp)) {
                            Text("Past bills")
                            Spacer(Modifier.weight(1f))
                            Checkbox(checked = viewingpastbills, onCheckedChange = {
                                viewingpastbills = it
                            })
                        }
                        Row(modifier = Modifier.padding(5.dp)) {
                            Text("Bills due this month")
                            Spacer(Modifier.weight(1f))
                            Checkbox(checked = viewingduebills, onCheckedChange = {
                                viewingduebills = it
                            })
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .padding(10.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Column {
                    if (viewingOverdue) {
                        Row {
                            Text(
                                text = "Overdue bills",
                                color = Color(0xFF333333),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        if (overdueBills.isEmpty()) {
                            Text(
                                text = "No bills here",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        else {
                            overdueBills.forEach { bill ->
                                if (bill.amountDue > bill.amountPaid) {
                                    BillCard(bill.billId, viewModel, navController)
                                    Spacer(Modifier.padding(vertical = 4.dp))
                                }
                            }
                        }
                    }
                    if (viewingduebills) {
                        Row(Modifier.padding(top = 20.dp)) {
                            Text(
                                text = "All bills",
                                color = Color(0xFF333333),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        if (billsSorted.isEmpty()) {
                            Text(
                                text = "No bills here",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        else {
                            billsSorted.forEach { bill ->
                                if (bill.amountDue > bill.amountPaid) {
                                    BillCard(bill.billId, viewModel, navController)
                                    Spacer(Modifier.padding(vertical = 4.dp))
                                }
                            }
                        }
                    }
                    if (viewingpastbills) {
                        Row(Modifier.padding(top = 20.dp)) {
                            Text(
                                text = "Past bills",
                                color = Color(0xFF333333),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        if (billsSorted.isEmpty()) {
                            Text(
                                text = "No bills here",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        else {
                            billsSorted.forEach { bill ->
                                if (bill.amountDue <= bill.amountPaid) {
                                    BillCard(bill.billId, viewModel, navController)
                                    Spacer(Modifier.padding(vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { navController.navigate("addBill") },
            containerColor = Color(0xFF193371),
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }
    }
}