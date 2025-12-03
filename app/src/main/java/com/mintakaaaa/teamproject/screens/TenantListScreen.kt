package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.components.TenantLarge
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun TenantListScreen(navController: NavHostController, viewModel: LandlordViewModel) {
    val allTenants by viewModel.allTenants.collectAsState(initial = emptyList())
    val allProperties by viewModel.allProperties.collectAsState(initial = emptyList())

    // Group tenants by property
    val tenantsByProperty = allTenants.groupBy { it.propertyId }
    val unassignedTenants = tenantsByProperty[null] ?: emptyList()
    val assignedTenants = tenantsByProperty.filterKeys { it != null }

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {
        MenuHeader("Tenant List")

        Spacer(Modifier.padding(vertical = 10.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Display tenants grouped by property
            assignedTenants.forEach { (propertyId, tenants) ->
                val property = allProperties.find { it.propertyId == propertyId }
                property?.let {
                    Text(
                        text = it.name.ifEmpty { it.address },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF193371),
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp)
                    )

                    // Card containing tenants for this property
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.elevatedCardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Column(
                            Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tenants.forEach { tenant ->
                                TenantLarge(navController, viewModel, tenant.tenantId)
                            }
                        }
                    }
                }
            }

            if (unassignedTenants.isNotEmpty()) {
                Text(
                    text = "Unassigned Tenants",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF193371),
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.elevatedCardElevation(
                        defaultElevation = 3.dp
                    )
                ) {
                    Column(
                        Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        unassignedTenants.forEach { tenant ->
                            TenantLarge(navController, viewModel, tenant.tenantId)
                        }
                    }
                }
            }

            Spacer(Modifier.padding(bottom = 10.dp))
        }
    }
}