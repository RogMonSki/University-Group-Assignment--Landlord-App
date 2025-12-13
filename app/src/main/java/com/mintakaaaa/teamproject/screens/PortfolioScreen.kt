package com.mintakaaaa.teamproject.screens

import android.R
import android.icu.text.DecimalFormat
import android.location.Location
import android.util.Log
import android.view.MotionEvent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.GeolocationManager
import com.google.android.gms.maps.model.LatLng
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.ui.components.PropertyCard
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.ui.menus.Map
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInteropFilter
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.mintakaaaa.teamproject.data.model.Property
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun PortfolioScreen(
    navController: NavHostController,
    viewModel: LandlordViewModel,
    location: Location?,
    geoManager: GeolocationManager,
    internet: Boolean
) {
    val coroutineScope = rememberCoroutineScope()

    val user by viewModel.user.collectAsState(
        initial = User(
            userId = 0,
            contactText = "",
            paymentText = "",
            emailText = ""
        )
    )
    val allProperties by viewModel.allProperties.collectAsState(initial = emptyList())
    var expandedPropertyId by remember { mutableStateOf<Long?>(null) }
    val featuresToSortBy = listOf("Distance", "Bills Due", "# Of tenants")
    var selectedFeature by remember { mutableIntStateOf(1) }
    var sortingAscended by remember { mutableStateOf(false) }
    var featuresDropdownExtended by remember { mutableStateOf(false) }
    var searchTextFieldEnabled by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    val currentLocation by geoManager.location.collectAsState(null)
    var sort by remember { mutableStateOf(true)}

    var showInvalidAddressDialog by remember {mutableStateOf(false)}

    //val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val initProperties by remember {viewModel.allProperties}.collectAsState(initial = listOf())
    var propertiesByDistance by remember {
        mutableStateOf(
            viewModel.sortPropertiesByDistance(
                currentLocation, geoManager, sortingAscended)
        )
    }
    val properties by
    when (selectedFeature) {
        0 -> propertiesByDistance
        1 -> viewModel.sortPropertiesByAmountDue(sortingAscended)
        2 -> viewModel.sortPropertiesByTenants(sortingAscended)
        else -> {
            viewModel.allProperties
        }
    }.collectAsState(initial = listOf())


    val searchedProperties = properties.filter {
        // Filters by name OR address
        it.address.uppercase().trim().contains(searchText.uppercase().trim()) ||
                it.name.uppercase().trim().contains(searchText.uppercase().trim())
    }

    var propertyLocations = remember {mutableListOf<LatLng?>()}
    var invalidAddresses = remember {mutableListOf<String>()}
    var changeMade by remember {mutableStateOf(false)}

    var isMapLoaded by remember { mutableStateOf(false) }
    var areCardsLoaded by remember {mutableStateOf(false)}


    // ---MAP---
    var columnScrollingEnabled by remember { mutableStateOf(true)}
    var hiddenMap by remember {mutableStateOf(false)}

    var latLngPos = LatLng(
        location?.latitude ?: 53.3829,
        location?.longitude ?: -1.4659
    )

    var isMyLocationEnabled by remember {
        if (location != null) {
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

    val rounding = DecimalFormat("#.##")

    // Set as remember as otherwise it would be reset to false every
    //  update, making it useless
    var startLocationGained by remember { mutableStateOf(false) }

    // Setting camera position and giving it an initial value of Sheffield
    // Will be set to this position on load unless otherwise changed

    // IMPORTANT - this composable often loads before startinglocation
    //  so there is a check later for if this changes and will update camera accordingly
    val cameraPositionState = rememberCameraPositionState {
        if (latLngPos != null) {
            position = CameraPosition.fromLatLngZoom(
                LatLng(
                    latLngPos.latitude,
                    latLngPos.longitude
                ), // Given start location
                12f,
            )
            startLocationGained = true
        } else {
            position = CameraPosition.fromLatLngZoom(
                LatLng(53.3829, -1.4659), // Sheffield
                12f,
            )
        }
    }

    // Launched effect for the distance sort.
    // Will run when the selected feature or ascended value changes.
    // Recalculates the distance sorting only once instead of on every recompose.
    LaunchedEffect(selectedFeature, sortingAscended) {
        if (selectedFeature == 0) {
            propertiesByDistance = viewModel.sortPropertiesByDistance(
                currentLocation, geoManager, sortingAscended
            )
        }
    }

    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            columnScrollingEnabled = true
        }
    }
    LaunchedEffect(properties.isNotEmpty()) {
        for (property in properties) {
            val propertyLatLng = LatLng(property.latitude, property.longitude)
            if (internet) {
                val addressCoords = geoManager.getLatLngFromAddress(property.address)
                if (addressCoords == null ||
                    rounding.format(addressCoords.latitude) != rounding.format(propertyLatLng.latitude)
                    || rounding.format(addressCoords.longitude) != rounding.format(propertyLatLng.longitude)
                ) {
                    showInvalidAddressDialog = true
                    invalidAddresses.add(property.address)
                }
            }
            propertyLocations.add(propertyLatLng)
        }
        if (changeMade) {
            changeMade = false
        }
    }

    LaunchedEffect(internet) {
        if (!internet) {
            isMapLoaded = true
        } else {

        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8EBF4))
        ) {
            MenuHeader("Properties")

            if (!isMapLoaded || !areCardsLoaded) {
                androidx.compose.animation.AnimatedVisibility(
                    modifier = Modifier
                        .fillMaxSize(),

                    visible = !isMapLoaded || !areCardsLoaded,
                    enter = EnterTransition.None,
                    exit = fadeOut()
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.background)
                            .wrapContentSize()
                    )
                }
            }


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

                Button(
                    onClick = {
                        //focusRequester.requestFocus()
                        searchTextFieldEnabled = !searchTextFieldEnabled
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
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                if (searchTextFieldEnabled) {
                    TextField(
                        value = searchText,
                        onValueChange = {
                            searchText = it
                        },
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                        /* TODO: Fix this so that the keyboard pops up when the search bar is loaded */
//                            .focusRequester(focusRequester)
//                            .onFocusChanged {
//                                if (it.hasFocus) {
//                                    keyboardController?.show()
//                                }
//                            }
//                            .focusable()
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState(), columnScrollingEnabled)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "My Properties",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                )
                if (!internet) {
                    Text(
                        text = "WARNING: Internet connection lost. Please regain connection"+
                                    " to ensure proper map functionality.",
                        fontSize = 16.sp,
                        color = Color(0xFFB60D0D),
                        modifier = Modifier
                    )
                }
                Box()
                {
                    //If the map should be visible, display it
                    GoogleMap (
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
                                        } else -> {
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

                        onMapLoaded = {isMapLoaded = true}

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
                        propertyLocations.forEachIndexed { index, position ->
                            if (position != null) {
                                println(position)
                                var addressTitle = ""
                                var name = ""
                                if (properties != listOf<Property>()) {
                                    addressTitle = initProperties[index].address
                                    name = initProperties[index].name
                                }
                                if (name == "") {
                                    Marker(
                                        state = MarkerState(position = position),
                                        title = addressTitle,

                                        // All marker attributes
                                        alpha = 1.0f,                    // Transparency (0.0 - 1.0)
                                        anchor = Offset(
                                            0.5f,
                                            1.0f
                                        ),     // Anchor point (bottom center)
                                        flat = false,                    // Lies flat against map surface
                                        visible = true,                  // Visibility
                                        zIndex = index.toFloat(),        // Stack order

                                    )
                                } else {
                                    Marker(
                                        state = MarkerState(position = position),
                                        snippet = name,
                                        title = addressTitle,

                                        // All marker attributes
                                        alpha = 1.0f,                    // Transparency (0.0 - 1.0)
                                        anchor = Offset(
                                            0.5f,
                                            1.0f
                                        ),     // Anchor point (bottom center)
                                        flat = false,                    // Lies flat against map surface
                                        visible = true,                  // Visibility
                                        zIndex = index.toFloat(),        // Stack order

                                    )
                                }
                            }
                        }
                    }
                }
                searchedProperties.forEach { property ->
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
                    var mismatch = false

                    var i = 0
                    if (invalidAddresses.size > 0) {
                        for (ad in invalidAddresses) {
                            if (ad == property.address) {
                                mismatch = true
                                break
                            }
                            i += 1
                        }
                    }

                    // Calculate distance to property
                    var distanceText by remember { mutableStateOf<String?>(null) }
                    LaunchedEffect(location, property.address) {
                        if (location != null) {
                            try {
                                if (property.latitude != 0.0 || property.longitude != 0.0) {
                                    val propertyLocation = Location("").apply {
                                        latitude = property.latitude
                                        longitude = property.longitude
                                    }
                                    val distanceMeters = location.distanceTo(propertyLocation)
                                    val distanceKm = distanceMeters / 1000
                                    distanceText = if (distanceKm < 1) {
                                        "${distanceMeters.toInt()}m"
                                    } else {
                                        "${"%.1f".format(distanceKm)}km"
                                    }
                                } else {
                                    distanceText = "Unknown"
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
                        addressMistmatch = mismatch,
                        address1 = property.address,
                        address2 = geoManager.getAddressFromLatLng(
                            LatLng(property.latitude, property.longitude))
                            ?.getAddressLine(0) ?: "",
                        onToggleExpand = {
                            expandedPropertyId =
                                if (expandedPropertyId == property.propertyId) {
                                    null  // collapse if already expanded
                                } else {
                                    property.propertyId  // expand the property
                                }
                        },
                        onClick = {
                            navController.navigate("propertyDetails/${property.propertyId}")
                        },
                        onLoad = {
                            if (property == searchedProperties.last()) {
                                areCardsLoaded = true
                            }
                        },
                        onAddress1Click = {
                            val new_coords = geoManager.getLatLngFromAddress(property.address)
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

                            }
                            navController.navigate("portfolio")
                            //invalidAddresses.removeAt(i)
                        }
                    )
                }
            }
        }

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

        if (showInvalidAddressDialog) {
            AlertDialog(
                onDismissRequest = { showInvalidAddressDialog = false },
                title = { Text("Addresses/co-ordinate mismatch detected") },
                text = {
                    Text("WARNING: Properties with mismatching addresses and co-ordinates" +
                            " have been detected. These are: \n\n" +
                            "${generateInvalidAddressText(invalidAddresses)}" +
                            "\n These will " +
                            "have a warning displayed above. " +
                            "Please remedy as soon as possible.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showInvalidAddressDialog = false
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

private fun generateInvalidAddressText(addressList: MutableList<String>) : String {
    var addresses = ""
    for (address in addressList) {
        addresses += " -$address \n"
    }
    return addresses
}

