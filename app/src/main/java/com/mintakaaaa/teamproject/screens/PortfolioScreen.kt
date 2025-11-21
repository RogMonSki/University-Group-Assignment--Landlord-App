package com.mintakaaaa.teamproject.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun PortfolioScreen(navController: NavHostController, viewModel: LandlordViewModel) {
    val user by viewModel.user.collectAsState(initial = User(userId = 0, contactText = "", paymentText = "", emailText= ""))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ){
        Text("Portfolio Screen")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { navController.navigate("addProperty") }) {
            Text("Add Property")
        }

        Button(onClick = { navController.navigate("mapTest") }) {
            Text("Test Map")
        }

        Text("${user.userId}, email: ${user.emailText}")
    }
}