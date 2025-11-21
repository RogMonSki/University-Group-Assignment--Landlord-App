package com.mintakaaaa.teamproject

import AddPropertyScreen
import android.location.Geocoder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.navigation.BottomNavigationBar
import com.mintakaaaa.teamproject.screens.*
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModelFactory


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize the geolocation manager class (maybe this would count as a ViewModel??
        // - should we move it into LandlordViewModel????)
        val geolocationManager = GeolocationManager(this, this.activityResultRegistry)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Easy to get location (and will automatically update itself)
            val location by geolocationManager.location.collectAsState(initial = null)
            val addressName by geolocationManager.address.collectAsState(initial = null)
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
            // Main bottom nav screens
            composable("portfolio") { PortfolioScreen(navController, viewModel) }
            composable("bills") { BillsScreen() }
            composable("dashboard") { DashboardScreen() }
            composable("settings") { SettingsScreen() }

            // Property screens
            composable("addProperty") { AddPropertyScreen(navController) }

            // Tenant screens
            composable("tenantDetails/{tenantId}") { backStackEntry: NavBackStackEntry ->
                val tenantId = backStackEntry.arguments?.getString("tenantId")?.toLongOrNull()

                if (tenantId != null) {
                    TenantDetailsScreen(navController, viewModel, tenantId)
                }
            }
            composable("addTenant") { AddTenantScreen(navController, viewModel) }
            composable("editTenant/{tenantId}") { backStackEntry: NavBackStackEntry ->
                val tenantId = backStackEntry.arguments?.getString("tenantId")?.toLongOrNull()

                if (tenantId != null) {
                    EditTenantScreen(navController, viewModel, tenantId)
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