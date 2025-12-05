package com.mintakaaaa.teamproject.screens

import android.location.Location
import androidx.compose.material3.Text
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.rememberCameraPositionState
import com.mintakaaaa.teamproject.GeolocationManager
import com.mintakaaaa.teamproject.ui.components.BillCard
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.components.TenantSmall
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.ui.menus.Map
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun PropertyDetailsScreen(
    userLocation: Location?,
    propertyId: Long,
    viewModel: LandlordViewModel,
    navController: NavHostController,
    geoManager: GeolocationManager
) {
    val properties by viewModel.allProperties
        .collectAsState(initial = emptyList())

    val property = properties.firstOrNull { it.propertyId == propertyId }
    val propertyAddress = geoManager.getLatLngFromAddress(property?.address ?: "")

    val uriHandler = LocalUriHandler.current

    val tenants by viewModel.getTenantsOfProperty(propertyId).collectAsState(initial = emptyList())
    val billCompanies by viewModel.getBillCompaniesOfProperty(propertyId).collectAsState(initial = emptyList())
    val bills by viewModel.getPropertyBills(propertyId).collectAsState(initial = emptyList())


    val defaultCameraPos = CameraPosition.fromLatLngZoom(
        LatLng(53.3829, -1.4659), // Sheffield
        12f,
    )
    var cameraPositionState = rememberCameraPositionState {
        position = defaultCameraPos
    }

    var columnScrollingEnabled by remember { mutableStateOf(true)}

    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            columnScrollingEnabled = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8EBF4))
    ) {

        MenuHeader("Property Details")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState(), columnScrollingEnabled)
        ) {
            Row(
                Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bills (${bills.size})",
                    color = Color(0xFF333333),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { navController.navigate("addBill/$propertyId") },
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF193371),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 10.dp
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add bill",
                        tint = Color.White
                    )
                    Text(text = "ADD BILL", modifier = Modifier.padding(start = 4.dp))
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(10.dp)
                    .height(500.dp)
                    .verticalScroll(rememberScrollState(), columnScrollingEnabled)
            ) {
                // for every bill in property, generate...
                val bills by viewModel.getPropertyBills(propertyId).collectAsState(initial = emptyList())
                val billsSorted = bills.sortedBy{it.dueDate}
                billsSorted.forEach { bill ->
                    if(bill.dueDate > System.currentTimeMillis() || bill.amountDue > bill.amountPaid ) {
                        BillCard(bill.billId, viewModel, navController)
                    }
                }
                Text("Past Bills",
                    color = Color(0xFF333333),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold)
                billsSorted.forEach { bill ->
                    if(bill.dueDate <= System.currentTimeMillis() && bill.amountDue <= bill.amountPaid ) {
                        BillCard(bill.billId, viewModel, navController)
                    }
                }

            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 3.dp
                ),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Row {
                        Column {
                            Text(text = "Address", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = buildString {
                                if (property?.name?.isNotEmpty() == true) {
                                    append(property.name)
                                    append(", ")
                                }
                                append(property?.address ?: "Loading...")
                            })

                        }
                        Spacer(Modifier.weight(1f))
                        OutlinedIconButton(
                            onClick = {
                                uriHandler.openUri("http://maps.google.com/?q=${propertyAddress?.latitude}, ${propertyAddress?.longitude}")
                            },
                            shape = RoundedCornerShape(5.dp),
                            border = BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PinDrop,
                                contentDescription = "A",
                                tint = Color(0xFFFF5122)
                            )
                        }
                    }

                    Text(
                        text = "Directions",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(text = property?.directions?.ifEmpty { "No directions added" } ?:
                    "Loading...")

                    Text(
                        text = "Utility Suppliers",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    Text(text = if (billCompanies.isEmpty()) {
                        "No utility suppliers added"
                    } else {
                        billCompanies.distinctBy { it.billCompanyId }.joinToString(", ") { it.companyName }
                    })
                    //println("YOGURT!!!: " + propertyAddress) // DEBUG print
                    Map(
                        location = userLocation,
                        propertyAddress,
                        false,
                        mutableListOf(propertyAddress),
                        camPosState = cameraPositionState,
                        columnScrollingEnabled = columnScrollingEnabled,
                        modifier = Modifier
                            .height(250.dp)
                            .padding(all = 10.dp),
                        onMapTouched =  {
                            columnScrollingEnabled = false
                        },
                        onMapLoaded = { }
                    )

                    Button(
                        onClick = { navController.navigate("editProperty/${propertyId}")},
                        shape = RoundedCornerShape(5.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF193371),
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 10.dp
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "A",
                            tint = Color.White
                        )
                        Text(text = "EDIT PROPERTY", modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }

            Row(
                Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tenants (${tenants.size})",
                    color = Color(0xFF333333),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { navController.navigate("addTenant/${propertyId}") }, shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF193371),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 10.dp
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "A",
                        tint = Color.White
                    )
                    Text(text = "ADD TENANT", modifier = Modifier.padding(start = 4.dp))
                }

            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // for each tenant in property generate...
                    tenants.forEach { tenant ->
                        TenantSmall(navController, viewModel, tenant.tenantId)
                    }
                }
            }




        }

    }
}