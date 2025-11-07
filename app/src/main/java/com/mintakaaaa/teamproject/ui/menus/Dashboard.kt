package com.mintakaaaa.teamproject.ui.menus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.mintakaaaa.teamproject.ui.components.NavBar
import com.mintakaaaa.teamproject.ui.components.OwedPropertyRow
import java.util.Locale

@Preview
@Composable
fun Dashboard(
    // will pass in all properties
) {
    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF122B68))) {
            Text(
                text = "Dashboard",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 16.dp, horizontal = 10.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // can reduce repetition here with the cards inside this column by making enum with
            // gradient colours and just making a "KPI" card that takes some params...
            // for now leaving here like this
            Row(Modifier.padding(top = 10.dp)) {
                Card(
                    modifier = Modifier.weight(1f).height(80.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier.background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFA0D1FF), Color(0xFFF0F9FF))
                            )
                        ).fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Properties", color = Color(0xFF0A424D), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp))
                            Text(text = "8", color = Color(0xFF0A424D), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }

                Spacer(Modifier.width(10.dp))
                Card(
                    modifier = Modifier.weight(1f).height(80.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier.background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFAEFF85), Color(0xFFCAFFC3), Color(0xFFAEFF85)),
                                start = Offset.Infinite,
                                end = Offset.Zero
                            )
                        ).fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Tenants", color = Color(0xFF1F4F14), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp))
                            Text(text = "12", color = Color(0xFF1F4F14), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }
            }
            Row {
                Card(
                    modifier = Modifier.weight(1f).height(80.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier.background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFF7575), Color(0xFFFFB2B2), Color(0xFFFF7575)),
                                start = Offset(0f, 150f),
                                end = Offset(400f, 0f)
                            )
                        ).fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Overdue bills", color = Color(0xFF611A1A), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp))
                            Text(text = "3", color = Color(0xFF611A1A), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }

                Spacer(Modifier.width(10.dp))
                Card(
                    modifier = Modifier.weight(1f).height(80.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier.background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFD9A0FF), Color(0xFFF9F0FF)),
                                start = Offset.Infinite,
                                end = Offset.Zero
                            )
                        ).fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Bills due this month", color = Color(0xFF470953), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp))
                            Text(text = "0", color = Color(0xFF470953), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }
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
        NavBar()
    }
}
