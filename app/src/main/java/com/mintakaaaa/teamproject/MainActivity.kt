package com.mintakaaaa.teamproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.mintakaaaa.teamproject.navigation.BottomNavigationBar
import com.mintakaaaa.teamproject.screens.*
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModelFactory


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeamProjectTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)
    val repository = Repository(
        db.userDao(),
        db.tenantDAO(),
        db.tenantBillDao(),
        db.propertyDAO(),
        db.propertyBillDao(),
        db.billCompanyDAO()
    )
    val viewModel: LandlordViewModel = viewModel(factory = LandlordViewModelFactory(repository))

    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "portfolio",
            modifier = Modifier.padding(paddingValues)
        ) {
            //Main bottom nav screens
            composable("portfolio") { PortfolioScreen(navController, viewModel) }
            composable("bills") { BillsScreen(navController) }
            composable("dashboard") { DashboardScreen() }
            composable("settings") { SettingsScreen() }

            //Property screens
            composable("addProperty") { AddPropertyScreen(navController, viewModel) }
            composable("addBill") { AddBillScreen(navController, viewModel) }
            composable("propertyDetails/{propertyId}") { backStackEntry ->
                val propertyId =
                    backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()
                if (propertyId != null) {
                    PropertyDetailsScreen(
                        propertyId = propertyId,
                        viewModel = viewModel,
                        navController = navController
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TeamProjectTheme {
        MainScreen()
    }
}