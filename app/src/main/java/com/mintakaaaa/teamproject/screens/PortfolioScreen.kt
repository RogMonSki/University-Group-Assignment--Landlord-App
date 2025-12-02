package com.mintakaaaa.teamproject.screens

import android.location.Location
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.google.android.gms.maps.model.LatLng
import com.mintakaaaa.teamproject.GeolocationManager
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.ui.components.PropertyCard
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.ui.menus.Map
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import androidx.compose.runtime.LaunchedEffect

@Composable
fun PortfolioScreen(
    navController: NavHostController,
    viewModel: LandlordViewModel,
    location: Location?,
    geoManager: GeolocationManager
) {
    val user by viewModel.user.collectAsState(initial = User(userId = 0, contactText = "", paymentText = "", emailText = ""))
    val properties by viewModel.allProperties.collectAsState(initial = emptyList())
    var expandedPropertyId by remember { mutableStateOf<Long?>(null) }

    var propertyLocations = mutableListOf<LatLng?>()

    for (property in properties) {
            propertyLocations.add(geoManager.getLatLngFromAddress(property.address))
    }

    var latLngPos = LatLng(
        location?.latitude ?: 53.3829,
        location?.longitude ?: -1.4659
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8EBF4))
        ) {
            MenuHeader("Property Portfolio")

            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { /*TODO: SORT BY*/ },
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

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = { /*TODO: ASCENDING/DESCENDING? */ },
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
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Ascending",
                        tint = Color.White
                    )
                }

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = { /*TODO: SEARCH*/ },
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
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "My Properties",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                )
                Map(location,
                    latLngPos,
                    true,
                    propertyLocations,
                    properties,
                    modifier = Modifier
                        .height(300.dp)
                        .padding(all = 10.dp)
                )

                properties.forEach { property ->
                    val tenants by viewModel.getTenantsOfProperty(property.propertyId)
                        .collectAsState(initial = emptyList())
                    val bills by viewModel.getPropertyBills(property.propertyId)
                        .collectAsState(initial = emptyList())
                    val uniqueSuppliers = bills.map { it.billCompanyId }.distinct().size
                    val outstandingBalance = bills.sumOf { it.amountDue - it.amountPaid }
                    val currentTime = System.currentTimeMillis()
                    val overdueBillsCount = bills.count {
                        it.dueDate < currentTime && it.amountPaid < it.amountDue
                    }

                    // Calculate distance to property
                    var distanceText by remember { mutableStateOf<String?>(null) }
                    LaunchedEffect(location, property.address) {
                        if (location != null) {
                            try {
                                val propertyAddress = geoManager.getAddressFromName(property.address)
                                if (propertyAddress != null) {
                                    val propertyLocation = Location("").apply {
                                        latitude = propertyAddress.latitude
                                        longitude = propertyAddress.longitude
                                    }
                                    val distanceMeters = location.distanceTo(propertyLocation)
                                    val distanceKm = distanceMeters / 1000
                                    distanceText = if (distanceKm < 1) {
                                        "${distanceMeters.toInt()}m"
                                    } else {
                                        "${"%.1f".format(distanceKm)}km"
                                    }
                                }
                            } catch (e: Exception) {
                                distanceText = null
                            }
                        }
                    }

                    PropertyCard(
                        property = property,
                        actionNeeded = overdueBillsCount > 0,
                        expanded = expandedPropertyId == property.propertyId,
                        tenantCount = tenants.size,
                        supplierCount = uniqueSuppliers,
                        outstandingBalance = outstandingBalance,
                        overdueBillsCount = overdueBillsCount,
                        distanceToUser = distanceText,
                        onToggleExpand = {
                            expandedPropertyId = if (expandedPropertyId == property.propertyId) {
                                null  // collapse if already expanded
                            } else {
                                property.propertyId  // expand the property
                            }
                        },
                        onClick = {
                            navController.navigate("propertyDetails/${property.propertyId}")
                        }
                    )
                }
            }

            //Text("${user.userId}, email: ${user.emailText}")
        }
        /* PropertyCard(false)
        PropertyCard(actionNeeded = true, expanded = true)
        PropertyCard(false)
        PropertyCard(false)
        PropertyCard(false)
        PropertyCard(false)*/

        FloatingActionButton(
            onClick = { navController.navigate("addProperty") },
            containerColor = Color(0xFF193371),
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }

//        FloatingActionButton(
//            onClick = { navController.navigate("tenantDetails/${3L}") },
//            containerColor = Color(0xFF193371),
//            contentColor = Color.White,,
//            modifier = Modifier
//                .align(Alignment)
//        )
    }
}