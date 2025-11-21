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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog

@Composable
fun EditPropertyScreen(
    propertyId: Long,
    navController: NavHostController,
    viewModel: LandlordViewModel
) {
    val property by viewModel.getPropertyById(propertyId).collectAsState(initial = null)
    var address by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var directions by rememberSaveable { mutableStateOf("") }
    var expandedDropdown by remember { mutableStateOf(false) }
    var propertyImageUri by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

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

    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(property) {
        property?.let {
            address = it.address
            name = it.name
            directions = it.directions
            propertyImageUri = it.propertyImageUri
            // todo: other properties
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8EBF4))
            .verticalScroll(rememberScrollState())
    ) {
        MenuHeader("Edit Property")

        Column(modifier = Modifier.padding(16.dp)) {

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Property Name (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // these buttons are dummy for now
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { /* TODO */ },
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF193371),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 10.dp
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("From Geolocation")
                }

                OutlinedButton(
                    onClick = { /* TODO*/ },
                    shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF193371),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 10.dp
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("From Map")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = directions,
                onValueChange = { directions = it },
                label = { Text("Directions (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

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

            /*
            // Utility Suppliers Multi-Select Dropdown
            Text("Utility Suppliers")
            Spacer(modifier = Modifier.height(8.dp))

            Box {
                OutlinedTextField(
                    value = if (selectedUtilities.isEmpty()) "" else selectedUtilities.joinToString(
                        ", "
                    ),
                    onValueChange = { },
                    label = { Text("Select utilities") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown",
                            modifier = Modifier.clickable { expandedDropdown = !expandedDropdown }
                        )
                    }
                )

                DropdownMenu(
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    utilityOptions.forEach { utility ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = utility in selectedUtilities,
                                        onCheckedChange = {
                                            selectedUtilitiesList = if (it) {
                                                selectedUtilitiesList + utility
                                            } else {
                                                selectedUtilitiesList - utility
                                            }
                                        }
                                    )
                                    Text(utility)
                                }
                            },
                            onClick = {
                                selectedUtilitiesList = if (utility in selectedUtilities) {
                                    selectedUtilitiesList - utility
                                } else {
                                    selectedUtilitiesList + utility
                                }
                            }
                        )
                    }
                }
            }
            */

            Spacer(modifier = Modifier.height(24.dp))

            // Cancel and save buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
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
                        if (address.isNotEmpty()) {
                            property?.let {
                                val updatedProperty = it.copy(
                                    address = address,
                                    name = name,
                                    directions = directions,
                                    propertyImageUri = propertyImageUri
                                )
                                viewModel.updateProperty(updatedProperty)
                                navController.popBackStack()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF193371)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 10.dp
                    )
                ) {
                    Text("Save")
                }
            }
            Button(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC3545),
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = Color.White
                )
                Text(text = "Delete", modifier = Modifier.padding(start =
                    4.dp))
            }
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
                                    navController.popBackStack()
                                }
                                showDeleteDialog = false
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

        }
    }
}