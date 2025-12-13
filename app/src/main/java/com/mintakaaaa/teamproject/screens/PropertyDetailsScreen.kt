package com.mintakaaaa.teamproject.screens

import android.icu.text.DecimalFormat
import android.location.Location
import android.view.MotionEvent
import androidx.compose.material3.Text
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.room.util.getColumnIndex
import kotlinx.coroutines.flow.flowOf
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.mintakaaaa.teamproject.GeolocationManager
import com.mintakaaaa.teamproject.ui.components.BillCard
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.components.TenantSmall
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.ui.menus.Map
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun PropertyDetailsScreen(
    userLocation: Location?,
    propertyId: Long,
    viewModel: LandlordViewModel,
    navController: NavHostController,
    geoManager: GeolocationManager,
    internet: Boolean
) {
    val coroutineScope = rememberCoroutineScope()

    val properties by viewModel.allProperties
        .collectAsState(initial = emptyList())

    val property = properties.firstOrNull { it.propertyId == propertyId }
    var propertyAddressGot by remember{mutableStateOf(false)}
    var propertyAddress: LatLng? by remember{mutableStateOf(LatLng(0.0,0.0))}

    var showNoValidCoords by remember {mutableStateOf(false)}
    var showNoValidAddress by remember {mutableStateOf(false)}
    var showSameAddresses by remember {mutableStateOf(false)}
    var changeMade by remember {mutableStateOf(false)}

    var propertyLatLng by remember{ mutableStateOf(
        LatLng(0.0, 0.0))}

    var addressFromCoords by remember {
        mutableStateOf("")
    }

    var addressMismatch by remember {
        mutableStateOf(false)
    }

    if (!propertyAddressGot) {
        propertyAddress = geoManager.getLatLngFromAddress(property?.address ?: "")
        println("here!")
        if (propertyAddress != null) {
            propertyAddressGot = true
        }
    }

    println(propertyAddress)


    val uriHandler = LocalUriHandler.current

    val tenants by viewModel.getTenantsOfProperty(propertyId).collectAsState(initial = emptyList())
    val billCompanies by (property?.let { viewModel.getPropertySuppliers(it) }
        ?: flowOf(emptyList())).collectAsState(initial = emptyList())
    val bills by viewModel.getPropertyBills(propertyId).collectAsState(initial = emptyList())

    // ---MAP---
    var columnScrollingEnabled by remember { mutableStateOf(true)}
    var hiddenMap by remember {mutableStateOf(true)}

    var latLngPos = LatLng(
        userLocation?.latitude ?: 53.3829,
        userLocation?.longitude ?: -1.4659
    )

    var latLngAddress = LatLng(
        propertyAddress?.latitude ?: 0.0,
        propertyAddress?.longitude ?: 0.0
    )

    var isMyLocationEnabled by remember {
        if (userLocation != null) {
            mutableStateOf(true)
        } else {
            mutableStateOf(false)
        }
    }

    // Const settings
    val mapType = MapType.NORMAL
    val isTrafficEnabled = false
    val isIndoorEnabled = true
    val isBuildingsEnabled = true
    val minZoomPreference = 2f
    val maxZoomPreference = 20f

    // Set as remember as otherwise it would be reset to false every
    //  update, making it useless
    var startLocationGained by remember { mutableStateOf(false) }

    // Setting camera position and giving it an initial value of Sheffield
    // Will be set to this position on load unless otherwise changed

    // IMPORTANT - this composable often loads before startinglocation
    //  so there is a check later for if this changes and will update camera accordingly
    val cameraPositionState = rememberCameraPositionState {
        if (latLngAddress != LatLng(0.0,0.0)) {
            position = CameraPosition.fromLatLngZoom(
                LatLng(
                    latLngAddress.latitude,
                    latLngAddress.longitude
                ), // Given start location
                15f,
            )
            startLocationGained = true
        } else {
            position = CameraPosition.fromLatLngZoom(
                LatLng(53.3829, -1.4659), // Sheffield
                12f,
            )
        }
    }

    val rounding = DecimalFormat("#.###")

    LaunchedEffect(property) {
        if (property!=null && !changeMade) {
            propertyLatLng = LatLng(property!!.latitude, property!!.longitude)

            if (internet) {
                val addressCoords = geoManager.getLatLngFromAddress(property!!.address)
                if (addressCoords == null) {
                    showNoValidAddress = true
                }

                try{
                    addressFromCoords = geoManager.getAddressFromLatLng(propertyLatLng)
                        ?.getAddressLine(0) ?: ""
                } catch (ex: Exception) {
                    showNoValidCoords = true
                }

                if (addressCoords == null ||
                    rounding.format(addressCoords.latitude) != rounding.format(propertyLatLng.latitude)
                    || rounding.format(addressCoords.longitude) != rounding.format(propertyLatLng.longitude)
                ) {
                    addressMismatch = true
                }
                if (addressMismatch && addressCoords != null) {
                    val latLngAddressCoords = LatLng(addressCoords!!.latitude, addressCoords.longitude)
                    if (addressFromCoords == geoManager.getAddressFromLatLng(latLngAddressCoords)
                            ?.getAddressLine(0) ?: "") {
                        showSameAddresses = true
                    }
                }
                changeMade = true
            }
        }
    }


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
                    .height(if (bills.isEmpty()) 0.dp else 500.dp)
                    .verticalScroll(rememberScrollState())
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
                            if (addressMismatch && (!showNoValidCoords && !showNoValidAddress)) {
                                Text(text = "Address/Co-ordinate mismatch detected. Please select " +
                                        "the desired address from the following options:",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB60D0D),
                                    textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.height(16.dp))
                                Row( ) {
                                    Button(
                                        onClick = {
                                            val new_coords = geoManager.getLatLngFromAddress(property!!.address)
                                            property?.let {
                                                val updatedProperty = it.copy(
                                                    address = property.address ,
                                                    name = property.name,
                                                    directions = property.directions,
                                                    propertyImageUri = property.propertyImageUri,
                                                    latitude = new_coords!!.latitude,
                                                    longitude = new_coords!!.longitude
                                                )
                                                viewModel.updateProperty(updatedProperty)
                                                navController.popBackStack()
                                            }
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
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        Text(property!!.address + " (from stored address)",
                                            fontSize = 20.sp, textAlign = TextAlign.Center)
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row () {
                                    Button(
                                        onClick = {
                                            property?.let {
                                                val updatedProperty = it.copy(
                                                    address = addressFromCoords,
                                                    name = property.name,
                                                    directions = property.directions,
                                                    propertyImageUri = property.propertyImageUri,
                                                    latitude = property!!.latitude,
                                                    longitude = property!!.longitude
                                                )
                                                viewModel.updateProperty(updatedProperty)
                                                navController.popBackStack()
                                            }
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
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        Text(addressFromCoords + " (from stored co-ordinates)",
                                            fontSize = 20.sp, textAlign = TextAlign.Center)
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            } else {
                                Text(text = buildString {
                                    if (property?.name?.isNotEmpty() == true) {
                                        append(property.name)
                                        append(", ")
                                    }
                                    append(property?.address ?: "Loading...")
                                })
                            }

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
                    OutlinedButton(
                        onClick = {
                            hiddenMap = !hiddenMap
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
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        if (hiddenMap) {
                            Text("View on Map")
                        } else {
                            Text("Close Map")
                        }
                    }
                    if (!hiddenMap) {
                        if (!internet) {
                            Text(
                                text = "WARNING: Internet connection lost. Please regain connection" +
                                        " to ensure proper map functionality.",
                                fontSize = 16.sp,
                                color = Color(0xFFB60D0D),
                                modifier = Modifier
                            )
                        }
                        GoogleMap(
                            modifier = Modifier
                                .fillMaxSize()
                                .height(300.dp)
                                .pointerInteropFilter(
                                    //Allows the column to stop scrolling when the map is touched
                                    //  Necessary to move the map properly
                                    onTouchEvent = {
                                        when (it.action) {
                                            MotionEvent.ACTION_DOWN -> {
                                                columnScrollingEnabled = false
                                                false
                                            }
                                            else -> {
                                                true
                                            }
                                        }
                                    }
                                ),
                            cameraPositionState = cameraPositionState,

                            properties = MapProperties(
                                // Map display type: NORMAL, SATELLITE, TERRAIN, HYBRID
                                mapType = mapType,

                                // Show user's current location dot
                                isMyLocationEnabled = isMyLocationEnabled,

                                // Show real-time traffic information
                                isTrafficEnabled = isTrafficEnabled,

                                // Enable indoor maps for malls, airports, etc.
                                isIndoorEnabled = isIndoorEnabled,

                                // Zoom level constraints
                                minZoomPreference = minZoomPreference,
                                maxZoomPreference = maxZoomPreference,

                                // Restrict camera movement to specific bounds
                                latLngBoundsForCameraTarget = null, // LatLngBounds for area restriction
                            ),

                            onMyLocationButtonClick = {
                                coroutineScope.launch {
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newLatLngZoom(latLngPos, 15f)
                                    )
                                }
//                                cameraPositionState.move(
//                                    CameraUpdateFactory.newLatLngZoom(latLngPos, 15f)
//                                )
                                true
                            },
                        ) {
                            // Moves camera to start position once finally obtained, since
                            //  it can sometimes be obtained after the composable has loaded initially
                            if (startLocationGained == false) {
                                if (latLngPos != null) {
                                    cameraPositionState.move(
                                        CameraUpdateFactory.newLatLngZoom(
                                            LatLng(
                                                latLngPos.latitude,
                                                latLngPos.longitude
                                            ),
                                            12f
                                        )
                                    )
                                    startLocationGained = true
                                }
                            }
                            Marker(
                                state = MarkerState(position = latLngAddress),
                                title = "",

                                // All marker attributes
                                alpha = 1.0f,                    // Transparency (0.0 - 1.0)
                                anchor = Offset(
                                    0.5f,
                                    1.0f
                                ),     // Anchor point (bottom center)
                                flat = false,                    // Lies flat against map surface
                                visible = true,                  // Visibility
                                zIndex = 0.toFloat(),        // Stack order
                            ) {

                            }
                        }
                    }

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

            if (showSameAddresses) {
                AlertDialog(
                    onDismissRequest = { showNoValidCoords = false },
                    title = { Text("Same addresses") },
                    text = {
                        Text("Both addresses are the same." +
                                "This property's address will be automatically assigned to ${property?.address ?: ""}")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showNoValidCoords = false
                                val new_coords = geoManager.getLatLngFromAddress(property!!.address)
                                property?.let {
                                    val updatedProperty = it.copy(
                                        address = property.address ,
                                        name = property.name,
                                        directions = property.directions,
                                        propertyImageUri = property.propertyImageUri,
                                        latitude = new_coords!!.latitude,
                                        longitude = new_coords!!.longitude
                                    )
                                    viewModel.updateProperty(updatedProperty)
                                    navController.popBackStack()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF29DA41)
                            )
                        ) {
                            Text("Okay")
                        }
                    },
                )
            } else if (showNoValidCoords && !showNoValidAddress) {
                AlertDialog(
                    onDismissRequest = { showNoValidCoords = false },
                    title = { Text("Invalid Co-ordinates") },
                    text = {
                        Text("No valid address can be found from the given co-ordinates." +
                                "This property's address will be automatically assigned to ${property?.address ?: ""}")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showNoValidCoords = false
                                val new_coords = geoManager.getLatLngFromAddress(property!!.address)
                                property?.let {
                                    val updatedProperty = it.copy(
                                        address = property.address ,
                                        name = property.name,
                                        directions = property.directions,
                                        propertyImageUri = property.propertyImageUri,
                                        latitude = new_coords!!.latitude,
                                        longitude = new_coords!!.longitude
                                    )
                                    viewModel.updateProperty(updatedProperty)
                                    navController.popBackStack()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF29DA41)
                            )
                        ) {
                            Text("Okay")
                        }
                    },
                )
            } else if (showNoValidAddress && !showNoValidCoords) {
                AlertDialog(
                    onDismissRequest = { showNoValidAddress = false },
                    title = { Text("Invalid Address") },
                    text = {
                        Text("No valid co-ordinates can be found from the address." +
                                "This property's address will be automatically assigned to " +
                                "${addressFromCoords}")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showNoValidAddress = false

                                val new_coords = geoManager.getLatLngFromAddress(property!!.address)
                                property?.let {
                                    val updatedProperty = it.copy(
                                        address = addressFromCoords ,
                                        name = property.name,
                                        directions = property.directions,
                                        propertyImageUri = property.propertyImageUri,
                                        latitude = property!!.latitude,
                                        longitude = property!!.longitude
                                    )
                                    viewModel.updateProperty(updatedProperty)
                                    navController.popBackStack()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF29DA41)
                            )
                        ) {
                            Text("Okay")
                        }
                    },
                )
            } else if (showNoValidAddress && showNoValidCoords) {
                AlertDialog(
                    onDismissRequest = {
                        showNoValidCoords = false
                        showNoValidAddress = false
                        addressMismatch = false
                    },
                    title = { Text("Invalid Address and Co-ordinates") },
                    text = {
                        Text("No valid co-ordinates or address can be found for this property." +
                                "Please edit this property with the correct address as soon as possible.")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                println("Clicked!")
                                showNoValidCoords = false
                                showNoValidAddress = false
                                addressMismatch = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF29DA41)
                            )
                        ) {
                            Text("Okay")
                        }
                    },
                )
            }


        }

    }
}