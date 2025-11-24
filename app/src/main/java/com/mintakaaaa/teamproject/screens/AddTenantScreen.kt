package com.mintakaaaa.teamproject.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun AddTenantScreen(
    propertyId: Long,
    navController: NavHostController,
    viewModel: LandlordViewModel
) {
    Text("Add Tenant Screen")

}