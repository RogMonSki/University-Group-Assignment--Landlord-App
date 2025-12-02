package com.mintakaaaa.teamproject.screens

import android.location.Location
import android.util.Log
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.GeolocationManager
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.ui.components.PropertyCard
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

@Composable
fun PortfolioScreen(navController: NavHostController, viewModel: LandlordViewModel, geolocationManager: GeolocationManager) {
    val user by viewModel.user.collectAsState(initial = User(userId = 0, contactText = "", paymentText = "", emailText = ""))
    var expandedPropertyId by remember { mutableStateOf<Long?>(null) }
    val featuresToSortBy = listOf("Distance", "Bills Due", "# Of tenants")
    var selectedFeature by remember { mutableIntStateOf(0) }
    var sortingAscended by remember { mutableStateOf(false) }
    var featuresDropdownExtended by remember { mutableStateOf(false) }
    var searchTextFieldEnabled by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    val currentLocation by geolocationManager.location.collectAsState(null)

    val focusRequester = remember {FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val properties by
    when (selectedFeature) {
        0 -> viewModel.sortPropertiesByDistance(currentLocation, geolocationManager, sortingAscended)
        1 -> viewModel.sortPropertiesByAmountDue(sortingAscended)
        2 -> viewModel.sortPropertiesByTenants(sortingAscended)
        else -> {viewModel.allProperties}
    }.collectAsState(initial = listOf())

    val searchedProperties = properties.filter {
        // Filters by name OR address
        it.address.uppercase().trim().startsWith(searchText.uppercase().trim()) ||
                it.name.uppercase().trim().startsWith(searchText.uppercase().trim())
    }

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
                DropdownMenu(expanded = featuresDropdownExtended,
                    onDismissRequest = {featuresDropdownExtended = false},
                    shape = RoundedCornerShape(5.dp)) {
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
                        focusRequester.requestFocus()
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

            Row(horizontalArrangement = Arrangement.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                if (searchTextFieldEnabled) {
                    TextField(value = searchText,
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
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                searchedProperties.forEach { property ->
                    PropertyCard(
                        property = property,
                        actionNeeded = false,
                        expanded = expandedPropertyId == property.propertyId,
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