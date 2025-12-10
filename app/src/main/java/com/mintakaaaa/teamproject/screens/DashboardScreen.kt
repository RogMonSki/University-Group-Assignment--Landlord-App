package com.mintakaaaa.teamproject.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.mintakaaaa.teamproject.components.KPICard
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.components.OwedPropertyRow
import com.mintakaaaa.teamproject.helper.DashboardSummaryData
import com.mintakaaaa.teamproject.helper.PdfGenerator
import com.mintakaaaa.teamproject.helper.UnpaidTenantData
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import java.util.Calendar

@Composable
fun DashboardScreen(navController: NavHostController, viewModel: LandlordViewModel) {
    val allProperties by viewModel.allProperties.collectAsState(initial = emptyList())
    val allTenants by viewModel.allTenants.collectAsState(initial = emptyList())
    val allBills by viewModel.allBills.collectAsState(initial = emptyList())
    val spending by viewModel.spendingBySupplier.collectAsState(initial = emptyList())
    val owed by viewModel.owedProperties.collectAsState(initial = emptyList())
    val paymentCollection by viewModel.paymentCollection.collectAsState(initial = null)
    val unpaidTenants by viewModel.unpaidTenants.collectAsState(initial = emptyList())
    val cashFlow by viewModel.cashFlow.collectAsState(initial = null)

    val billsDueThisMonth = allBills.count { bill ->
        val billCal = Calendar.getInstance().apply { timeInMillis = bill.dueDate }
        val now = Calendar.getInstance()
        billCal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                billCal.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
                bill.amountPaid < bill.amountDue // unpaid bill
    }

    val overdueBills = allBills.count { bill -> bill.dueDate < System.currentTimeMillis() &&
            bill.amountPaid < bill.amountDue // unpaid
    }

    val context = LocalContext.current

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {
        MenuHeader("Bills Summary")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Row(Modifier.padding(top = 10.dp)) {
                KPICard(
                    maxWidth = false,
                    Color(0xFFA0D1FF),
                    Color(0xFF0A424D),
                    "Properties", allProperties.size.toString(),
                    onKPIClick = { navController.navigate("portfolio") }

                )
                Spacer(Modifier.width(10.dp))
                KPICard(
                    maxWidth = true,
                    Color(0xFFAEFF85),
                    Color(0xFF1F4F14),
                    "Tenants", allTenants.size.toString(),
                    onKPIClick = { navController.navigate("tenantList") }
                )
            }
            Row {
                KPICard(
                    maxWidth = false,
                    Color(0xFFFFB2B2),
                    Color(0xFF611A1A),
                    "Overdue bills",
                    overdueBills.toString(),
                    onKPIClick = { navController.navigate("bills/${true}") }
                )
                Spacer(Modifier.width(10.dp))
                KPICard(
                    maxWidth = true,
                    Color(0xFFFFE1B8),
                    Color(0xFF533D09),
                    "Bills due this month",
                    billsDueThisMonth.toString(),
                    onKPIClick = { navController.navigate("bills/${false}") }
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text(
                        text = "Cash Flow Summary",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .align(Alignment.CenterHorizontally)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Received from tenants
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Received from Tenants",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "£%.2f".format(cashFlow?.receivedFromTenants ?: 0.0),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        // Paid to suppliers
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Paid to Suppliers",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "£%.2f".format(cashFlow?.paidToSuppliers ?: 0.0),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 1.dp,
                        color = Color(0xFFE0E0E0)
                    )

                    // Net cash flow
                    val netCashFlow = (cashFlow?.receivedFromTenants ?: 0.0) - (cashFlow?.paidToSuppliers ?: 0.0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Net Cash Flow: ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "£%.2f".format(netCashFlow),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (netCashFlow >= 0) Color(0xFF6BD561) else Color(0xFFE42222)
                        )
                    }
                }
            }
            //TENANTS PAYMENT OVERVIEW SECTION
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text(
                        text = "Tenants Payment Overview",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .align(Alignment.CenterHorizontally)
                    )

                    // pie chart using the current library needs to be put inside android view...
                    // can make pie chart into its own component...

                    AndroidView(
                        factory = { context ->
                            PieChart(context).apply {
                                setUsePercentValues(false)
                                setDrawEntryLabels(false)
                                description.isEnabled = false

                                holeRadius = 30f
                                transparentCircleRadius = 35f

                                legend.apply {
                                    textSize = 16f
                                    formSize = 14f
                                    formToTextSpace = 8f
                                    xEntrySpace = 12f
                                    isWordWrapEnabled = true
                                    horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                                }
                            }
                        },
                        update = { chart ->
                            val collection = paymentCollection
                            if (collection != null &&
                            (collection.tenantsPaid > 0 || collection.tenantsUnpaid > 0)) {
                                val entries = mutableListOf<PieEntry>()

                                if (collection.tenantsPaid > 0) {
                                    entries.add(PieEntry(collection.tenantsPaid.toFloat(), "Paid"))
                                }
                                if (collection.tenantsUnpaid > 0) {
                                    entries.add(PieEntry(collection.tenantsUnpaid.toFloat(), "Unpaid/Partial Paid"))
                                }

                                val dataSet = PieDataSet(entries, "").apply {
                                    colors = listOf(
                                        Color(0xFF6BD561).toArgb(), // Green for paid
                                        Color(0xFFE42222).toArgb(), // Red for unpaid
                                    )
                                }

                                val data = PieData(dataSet).apply {
                                    setValueTextSize(16f)
                                    setValueTextColor(Color.White.toArgb())
                                    setValueFormatter(object : com.github.mikephil.charting.formatter.ValueFormatter() {
                                        override fun getFormattedValue(value: Float): String {
                                            return value.toInt().toString()
                                        }
                                    })
                                }

                                chart.data = data
                                chart.invalidate()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(300.dp)
                    )

                    // Display unpaid tenants list
                    if (unpaidTenants.isNotEmpty()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            thickness = 1.dp,
                            color = Color(0xFFE0E0E0)
                        )

                        Text(
                            text = "Tenants with Outstanding Payments",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        unpaidTenants.forEach { tenant ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tenant.fullName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Owes: £%.2f".format(tenant.totalOwed),
                                        fontSize = 12.sp,
                                        color = Color(0xFFE42222)
                                    )
                                }
                                Button(
                                    onClick = {
                                        navController.navigate("emailReminderTenant/${tenant.tenantId}")
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF193371)
                                    ),
                                    modifier = Modifier.height(36.dp),
                                    shape = RoundedCornerShape(5.dp)
                                ) {
                                    Text(
                                        text = "Send Reminder",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            if (tenant != unpaidTenants.last()) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = Color(0xFFE0E0E0)
                                )
                            }
                        }
                    }
                }
            }

            // PDF Export Button
            Button(
                onClick = {
                    val summaryData = DashboardSummaryData(
                        propertyCount = allProperties.size,
                        tenantCount = allTenants.size,
                        overdueBills = overdueBills,
                        billsDueThisMonth = billsDueThisMonth,
                        receivedFromTenants = cashFlow?.receivedFromTenants ?: 0.0,
                        paidToSuppliers = cashFlow?.paidToSuppliers ?: 0.0,
                        netCashFlow = (cashFlow?.receivedFromTenants ?: 0.0) - (cashFlow?.paidToSuppliers ?: 0.0),
                        tenantsPaid = paymentCollection?.tenantsPaid ?: 0,
                        tenantsUnpaid = paymentCollection?.tenantsUnpaid ?: 0,
                        unpaidTenants = unpaidTenants.map { tenant ->
                            UnpaidTenantData(
                                fullName = tenant.fullName,
                                totalOwed = tenant.totalOwed
                            )
                        }
                    )
                    PdfGenerator.generateDashboardPdf(context, summaryData)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF193371)
                ),
                shape = RoundedCornerShape(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "Export PDF",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Export PDF")
            }
            /*Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text(
                        text = "Spending by Utility Supplier",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .align(Alignment.CenterHorizontally)
                    )

                    // pie chart using the current library needs to be put inside android view...
                    // can make pie chart into its own component...
                    AndroidView(
                        factory = { context ->
                            PieChart(context).apply {
                                setUsePercentValues(false)
                                setDrawEntryLabels(false)
                                description.isEnabled = false

                                holeRadius = 30f
                                transparentCircleRadius = 35f

                                legend.apply {
                                    textSize = 16f
                                    formSize = 14f
                                    formToTextSpace = 8f
                                    xEntrySpace = 12f
                                    isWordWrapEnabled = true
                                    horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                                }
                            }
                        },
                        update = { chart ->
                            if (spending.isNotEmpty()) {
                                val entries = spending.map {
                                    PieEntry(it.total, it.supplierName)
                                }

                                // todo: make colours either random, settable or whatever...
                                val dataSet = PieDataSet(entries, "").apply {
                                    colors = listOf(
                                        Color(0XFFFF71CF).toArgb(),
                                        Color(0xff00B5EF).toArgb(),
                                        Color(0xff80BC00).toArgb(),
                                        Color(0xffEA1C0A).toArgb(),
                                    )
                                }

                                val data = PieData(dataSet).apply {
                                    setValueTextSize(16f)
                                    setValueTextColor(Color.White.toArgb())
                                    setValueFormatter(object : com.github.mikephil.charting.formatter.ValueFormatter() {
                                        override fun getFormattedValue(value: Float): String {
                                            return "£%.2f".format(value)
                                        }
                                    })
                                }

                                chart.data = data
                                chart.invalidate()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(300.dp)
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
            ) {
                Text(
                    text = "Top Owed Properties",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .align(Alignment.CenterHorizontally)
                )

                // for each property with unpaid bill(s)
                if (owed.isNotEmpty()) {
                    owed.forEach {
                        OwedPropertyRow(
                            address = it.address,
                            amount = it.totalOwed,
                            onClick = {
                                navController.navigate("propertyDetails/${it.propertyId}")
                            }
                        )
                    }
                } else {
                    Row(Modifier.fillMaxWidth().background(Color(0xFFEFEFEF)).padding(10.dp)) {
                        Text(text = "No properties owe", fontSize = 16.sp)
                    }
                }
            }*/
        }
    }
}