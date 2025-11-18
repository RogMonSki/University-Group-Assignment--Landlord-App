package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun BillsScreen(navController: NavHostController, viewModel: LandlordViewModel) {
    val properties by viewModel.allProperties.collectAsState(initial = emptyList())
//    val firstProperty = properties.firstOrNull()

    Column() {
        Text("Bills Screen")
        properties.forEach { PropertyBill(it) }
//        firstProperty?.let {
//            Text(firstProperty.name)
//        }
    }
}

@Composable
fun PropertyBill(property: Property) {

    Text(property.name)

}