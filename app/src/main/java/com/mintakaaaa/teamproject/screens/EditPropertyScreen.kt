package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.background
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.location.Address
import android.location.Location
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInteropFilter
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
import com.mintakaaaa.teamproject.ui.menus.Map
import kotlinx.coroutines.runBlocking

@Composable
fun EditPropertyScreen(
    propertyId: Long,
    navController: NavHostController,
    viewModel: LandlordViewModel,
    geolocationManager: GeolocationManager,
    location: Location?,
    internet: Boolean
) {
    val property by viewModel.getPropertyById(propertyId).collectAsState(initial = null)
    var address by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var directions by rememberSaveable { mutableStateOf("") }
    var selectedSupplierIds by rememberSaveable { mutableStateOf(setOf<Long>()) }
    var expandedDropdown by remember { mutableStateOf(false) }
    var expandedSupplierDropdown by remember { mutableStateOf(false) }
    var propertyImageUri by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val userAddress by geolocationManager.address.collectAsState(null)
    val allSuppliers by viewModel.allBillCompanies.collectAsState(initial = emptyList())
    //val location by geolocationManager.location.collectAsState(null)
    var hiddenMap by remember {mutableStateOf(true)}
    var markerLocation by remember {mutableStateOf(null)}
    var coords by rememberSaveable {mutableStateOf(LatLng(0.0,0.0))}

    val enabledButtonColours = listOf(Color(0xFF193371), Color.White)
    val disabledButtonColours = listOf(Color(0xFF787E94), Color.DarkGray)

    var buttonColour by remember {mutableStateOf(enabledButtonColours)}

    var latLngPos = LatLng(
        location?.latitude ?: 53.3829,
        location?.longitude ?: -1.4659
    )

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            // Take persistent permission
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            propertyImageUri = it.toString()
        }
    }

    var showDeleteDialog by remember { mutableStateOf(false)}
    var showNoWIFIDialog by remember {mutableStateOf(false)}
    var showInvalidAddressDialog by remember {mutableStateOf(false)}
    var showNoWIFIAddressWarningDialog by remember {mutableStateOf(false)}

    var newProperty: Property

    var displayedAddress by remember {mutableStateOf(address)}
    //println(displayedAddress)

    // ---MAP---
    var columnScrollingEnabled by remember { mutableStateOf(true)}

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

    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            columnScrollingEnabled = true
        }
    }

    LaunchedEffect(property) {
        property?.let {
            address = it.address
            name = it.name
            directions = it.directions
            propertyImageUri = it.propertyImageUri
<<<<<<< HEAD
            selectedSupplierIds = if (it.supplierIds.isNotEmpty()) {
                it.supplierIds.split(",").mapNotNull { id -> id.toLongOrNull() }.toSet()
            } else {
                emptySet()
            }
=======
            coords = LatLng(it.latitude, it.longitude)
>>>>>>> 76356543cd9af840375406d5e9a544ef716781c8
            // todo: other properties
        }

        displayedAddress = address
    }

    LaunchedEffect(internet) {
        if (!internet) {
            showNoWIFIDialog = true
            buttonColour = disabledButtonColours
        } else {
            buttonColour = enabledButtonColours
        }

    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8EBF4))
    ) {
        MenuHeader("Edit Property")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState(), columnScrollingEnabled)
        ) {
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

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Property Name (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = displayedAddress,
                        onValueChange = { displayedAddress = it },
                        label = { Text("Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = "$coords",
                        onValueChange = {},
                        label = { Text("Coordinate Location (Not Editable)") },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = disabledButtonColours[1]
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // these buttons are dummy for now
                    Row (
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (internet) {
                                    if (userAddress != null && property != null) {
                                        displayedAddress =
                                            userAddress?.getAddressLine(0) ?: property!!.address
                                    }
                                } else {
                                }
                                coords = latLngPos
                            },
                            shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = enabledButtonColours[0],
                                contentColor = enabledButtonColours[1]
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Text("Get Address From My Location")
                        }
//                    }
//                    Row (
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.spacedBy(8.dp)
//                    ) {
//                        Button(
//                            onClick = {
//                                if (internet) {
//                                    if (userAddress != null && property != null) {
//                                        displayedAddress =
//                                            geolocationManager.getAddressFromLatLng(coords)
//                                                ?.getAddressLine(0) ?: displayedAddress
//                                    }
//                                } else {
//                                }
//                                coords = latLngPos
//                            },
//                            shape = RoundedCornerShape(5.dp),
//                            colors = ButtonDefaults.buttonColors(
//                                containerColor = buttonColour[0],
//                                contentColor = buttonColour[1]
//                            ),
//                            elevation = ButtonDefaults.buttonElevation(
//                                defaultElevation = 6.dp,
//                                pressedElevation = 10.dp
//                            ),
//                            modifier = Modifier
//                                .weight(1f)
//                                .fillMaxHeight()
//                        ) {
//                            Text("Get Address From Co-ordinates")
//                        }
//                    }
//                    Row (
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.spacedBy(8.dp)
//                    ) {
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
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            if (hiddenMap) {
                                Text("Get Address From Map")
                            } else {
                                Text("Close Map")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (!hiddenMap) {
                        GoogleMap(
                            modifier = Modifier
                                .fillMaxSize()
                                .height(300.dp)
                                .pointerInteropFilter(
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
                                cameraPositionState.move(
                                    CameraUpdateFactory.newLatLngZoom(latLngPos, 17f)
                                )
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
                                            17f
                                        )
                                    )
                                    startLocationGained = true
                                }
                            }

                            Marker(state = MarkerState(position = cameraPositionState.position.target))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (internet) {
                                        try {
                                            val temp_address = geolocationManager.getAddressFromLatLng(
                                                cameraPositionState.position.target)
                                            if (temp_address != null && property != null
                                            ) {
                                                displayedAddress =
                                                    temp_address.getAddressLine(0)
                                            }
                                        } catch (e: Exception) {}
                                    } else {
                                    }
                                    coords = cameraPositionState.position.target
                                },
                                shape = RoundedCornerShape(5.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = buttonColour[0],
                                    contentColor = buttonColour[1]
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 6.dp,
                                    pressedElevation = 10.dp
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Save Address")
                            }
                        }
                    }

//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.spacedBy(8.dp)
//                    ) {
//                        Button(
//                            onClick = {
//                                if (internet) {
//                                    if (userAddress != null && property != null) {
//                                        var newCoords =
//                                            geolocationManager.getLatLngFromAddress(displayedAddress)
//                                        coords = LatLng(newCoords!!.latitude, newCoords!!.longitude)
//                                    }
//                                } else {
//                                }
//                            },
//                            shape = RoundedCornerShape(5.dp),
//                            colors = ButtonDefaults.buttonColors(
//                                containerColor = buttonColour[0],
//                                contentColor = buttonColour[1]
//                            ),
//                            elevation = ButtonDefaults.buttonElevation(
//                                defaultElevation = 6.dp,
//                                pressedElevation = 10.dp
//                            ),
//                            modifier = Modifier.weight(1f)
//                        ) {
//                            Text("Get co-ordinates from Address")
//                        }
//                    }

                    OutlinedTextField(
                        value = directions,
                        onValueChange = { directions = it },
                        label = { Text("Directions (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Utility Suppliers")
                    Spacer(modifier = Modifier.height(8.dp))

                    Box {
                        OutlinedTextField(
                            value = if (selectedSupplierIds.isEmpty()) {
                                ""
                            } else {
                                allSuppliers.filter { selectedSupplierIds.contains(it.billCompanyId) }
                                    .joinToString(", ") { it.companyName }
                            },
                            onValueChange = {},
                            placeholder = { Text("Select Suppliers", color = Color.DarkGray) },
                            readOnly = true,
                            enabled = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedSupplierDropdown = true },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown"
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledBorderColor = Color.Black,
                                disabledLabelColor = Color.Black,
                                disabledTextColor = Color.Black,
                                disabledPlaceholderColor = Color.DarkGray
                            )
                        )

                        DropdownMenu(
                            expanded = expandedSupplierDropdown,
                            onDismissRequest = { expandedSupplierDropdown = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            allSuppliers.forEach { supplier ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = selectedSupplierIds.contains(supplier.billCompanyId),
                                                onCheckedChange = null
                                            )
                                            Text(
                                                text = "${supplier.companyName} (${supplier.billType})",
                                                modifier = Modifier.padding(start = 8.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedSupplierIds = if (selectedSupplierIds.contains(supplier.billCompanyId)) {
                                            selectedSupplierIds - supplier.billCompanyId
                                        } else {
                                            selectedSupplierIds + supplier.billCompanyId
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Property Image placeholder
                    Text("Property Image (optional)")
                    Spacer(modifier = Modifier.height(8.dp))

                    // Show current image if exists
                    propertyImageUri?.let { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = "Property image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Remove image button
                        OutlinedButton(
                            onClick = { propertyImageUri = null },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFDC3545),
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove Image",
                                tint = Color(0xFFDC3545)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Remove Image")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Add/Change image button
                    Button(
                        onClick = {
                            imagePickerLauncher.launch(

                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Add Image",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (propertyImageUri != null) "Change Image" else "Add Image")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Cancel and save buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TextButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF193371)
                            )
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                if (!internet) {
                                    showNoWIFIAddressWarningDialog = true
                                } else if (geolocationManager.getLatLngFromAddress(displayedAddress) == null) {
                                    // Alert user
                                    showInvalidAddressDialog = true
                                } else if (address.isNotEmpty()) {
                                    property?.let {
                                        val updatedProperty = it.copy(
                                            address = displayedAddress,
                                            name = name,
                                            directions = directions,
                                            propertyImageUri = propertyImageUri,
<<<<<<< HEAD
                                            supplierIds = selectedSupplierIds.joinToString(",")
=======
                                            latitude = coords.latitude,
                                            longitude = coords.longitude
>>>>>>> 76356543cd9af840375406d5e9a544ef716781c8
                                        )
                                        viewModel.updateProperty(updatedProperty)
                                        navController.popBackStack()
                                    }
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
                                .padding(top = 4.dp)
                                .weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = "Save",
                                tint = Color.White
                            )
                            Text(text = "Save", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                    Button(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC3545),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete",
                            tint = Color.White
                        )
                        Text(
                            text = "Delete", modifier = Modifier.padding(
                                start =
                                    4.dp
                            )
                        )
                    }

                    //---DIALOGS---

                    // Delete confirmation dialog
                    if (showDeleteDialog) {
                        AlertDialog(
                            onDismissRequest = { showDeleteDialog = false },
                            title = { Text("Delete Property") },
                            text = {
                                Text("Are you sure you want to delete this property? This action cannot be undone.")
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        property?.let {
                                            viewModel.deleteProperty(it)
                                            showDeleteDialog = false
                                            navController.navigate("portfolio") {
                                                popUpTo("portfolio") { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFDC3545)
                                    )
                                ) {
                                    Text("Delete")
                                }
                            },
                            dismissButton = {
                                OutlinedButton(
                                    onClick = { showDeleteDialog = false },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFF193371)
                                    )
                                ) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                    // No connection dialog
                    if (showNoWIFIDialog) {
                        AlertDialog(
                            onDismissRequest = { showNoWIFIDialog = false },
                            title = { Text("No Connection") },
                            text = {
                                Text("WARNING: No connection could be found. \n\n" +
                                        "Geolocation features can still be used and the map " +
                                        "may be used if recently connected to the internet, however " +
                                        "the property address will need to be manually entered by you.")
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showNoWIFIDialog = false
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

                    if (showInvalidAddressDialog) {
                        AlertDialog(
                            onDismissRequest = { showInvalidAddressDialog = false },
                            title = { Text("Invalid Address") },
                            text = {
                                Text("WARNING: The entered address is invalid and cannot be" +
                                        " found. Please enter a valid address and try again.")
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
                    if (showNoWIFIAddressWarningDialog) {
                        AlertDialog(
                            onDismissRequest = { showNoWIFIAddressWarningDialog = false },
                            title = { Text("Address alert") },
                            text = {
                                Text("Due to a lack of internet connection, the address " +
                                        "cannot be verified. If you continue, it shall be reverified " +
                                        "when a connection is gained and you may be prompted to change it. " +
                                        "\n\n" +
                                        "Continue with this address?")
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showNoWIFIAddressWarningDialog = false
                                        property?.let {
                                            val updatedProperty = it.copy(
                                                address = displayedAddress,
                                                name = name,
                                                directions = directions,
                                                propertyImageUri = propertyImageUri,
<<<<<<< HEAD
                                                supplierIds = selectedSupplierIds.joinToString(",")
=======
                                                latitude = coords.latitude,
                                                longitude = coords.longitude
>>>>>>> 76356543cd9af840375406d5e9a544ef716781c8
                                            )
                                            viewModel.updateProperty(updatedProperty)
                                            navController.popBackStack()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF29DA41)
                                    )
                                ) {
                                    Text("Save property")
                                }
                            },
                            dismissButton = {
                                OutlinedButton(
                                    onClick = { showNoWIFIAddressWarningDialog = false },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFF193371)
                                    )
                                ) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}