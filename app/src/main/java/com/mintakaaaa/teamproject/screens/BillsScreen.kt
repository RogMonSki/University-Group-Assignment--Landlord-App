package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun BillsScreen(navController: NavHostController) {

    Text("Bills Screen")
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = { navController.navigate("addBill") }) {
        Text("Add Bill")
    }
}