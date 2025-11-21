package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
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
import com.mintakaaaa.teamproject.ui.components.OwedPropertyRow
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import java.util.Locale

@Composable
fun DashboardScreen(navController: NavHostController, viewModel: LandlordViewModel) {
    val allProperties by viewModel.allProperties.collectAsState(initial = emptyList())
    val allTenants by viewModel.allTenants.collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {
        MenuHeader("Dashboard")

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
                    "Properties", allProperties.size.toString()
                )
                Spacer(Modifier.width(10.dp))
                KPICard(
                    maxWidth = true,
                    Color(0xFFAEFF85),
                    Color(0xFF1F4F14),
                    "Tenants", allTenants.size.toString()
                )
            }
            Row {
                KPICard(
                    maxWidth = false,
                    Color(0xFFFFB2B2),
                    Color(0xFF611A1A),
                    "Overdue bills", "8"
                )
                Spacer(Modifier.width(10.dp))
                KPICard(
                    maxWidth = true,
                    Color(0xFFE3B8FF),
                    Color(0xFF470953),
                    "Bills due this month", "8"
                )
            }

            Card(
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

                                // data setup
                                val entries = listOf(
                                    PieEntry(140.45f, "Octopus"),
                                    PieEntry(86.53f, "Yorkshire Water"),
                                    PieEntry(230.13f, "British Gas"),
                                    PieEntry(75.40f, "Eon")
                                )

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
                                            return "£%.2f".format(Locale.UK, value)
                                        }
                                    })
                                }
                                setUsePercentValues(false)

                                // chart style
                                apply {
                                    setDrawEntryLabels(false)
                                    this.data = data
                                    description.isEnabled = false
                                    holeRadius = 30f
                                    transparentCircleRadius = 35f
                                }

                                // legend style
                                legend.apply {
                                    textSize = 16f
                                    formSize = 14f
                                    formToTextSpace = 8f
                                    xEntrySpace = 12f
                                    isWordWrapEnabled = true
                                    horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                                }

                                invalidate()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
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
                OwedPropertyRow()
                OwedPropertyRow()
                OwedPropertyRow()
            }
        }
    }
}