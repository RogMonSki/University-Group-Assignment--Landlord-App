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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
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
        db.userDAO(),
        db.tenantDAO(),
        db.tenantBillDAO(),
        db.propertyDAO(),
        db.billDAO(),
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
            composable("bills") { BillsScreen(navController, viewModel) }
            composable("dashboard") { DashboardScreen(navController, viewModel) }
            composable("settings") { SettingsScreen(navController, viewModel) }

            //Property screens
            composable("addProperty") { AddPropertyScreen(navController, viewModel) }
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
            composable("addProperty") { AddPropertyScreen(navController,viewModel) }
            composable("editProperty/{propertyId}") { backStackEntry ->
                val propertyId =
                    backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()
                if (propertyId != null) {
                    EditPropertyScreen(
                        propertyId = propertyId,
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }

            composable("emailReminder/{billId}/{propertyId}") { backStackEntry: NavBackStackEntry ->
                val billId = backStackEntry.arguments?.getString("billId")?.toLongOrNull()
                val propertyId = backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()

                if (billId != null && propertyId != null) {
                    EmailReminderScreen(navController, viewModel, billId, propertyId)
                } else {
                    //todo: handle invalid params
                }
            }

            composable("emailReminderPreview/{propertyId}") { backStackEntry: NavBackStackEntry ->
                val propertyId = backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()
                if (propertyId != null) {
                    EmailReminderPreviewScreen(navController, viewModel, propertyId)
                } else {
                    // todo; handle null
                }
            }

            // Tenant screens
            composable("tenantDetails/{tenantId}") { backStackEntry ->
                val tenantId = backStackEntry.arguments?.getString("tenantId")?.toLongOrNull()
                if (tenantId != null) {
                    TenantDetailsScreen(
                        navController = navController,
                        viewModel = viewModel,
                        tenantId = tenantId
                    )
                }
            }

            composable("addTenant/{propertyId}") { backStackEntry ->
                val propertyId = backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()
                if (propertyId != null) {
                    AddTenantScreen(
                        navController = navController,
                        viewModel = viewModel,
                        propertyId = propertyId
                    )
                }
            }

            composable("editTenant/{tenantId}") { backStackEntry ->
                val tenantId = backStackEntry.arguments?.getString("tenantId")?.toLongOrNull()
                if (tenantId != null) {
                    EditTenantScreen(
                        navController = navController,
                        viewModel = viewModel,
                        tenantId = tenantId
                    )
                }
            }

            composable("addBill/{propertyId}") { backStackEntry ->
                val propertyId =
                    backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()
                if (propertyId != null) {
                    AddBill(
                        propertyId = propertyId,
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }
            composable("editBill/{billId}") { backStackEntry ->
                val billId =
                    backStackEntry.arguments?.getString("billId")?.toLongOrNull()
                if (billId != null) {
                    EditBill(
                        billId = billId,
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }
            composable("viewBill/{billId}") { backStackEntry ->
                val billId =
                    backStackEntry.arguments?.getString("billId")?.toLongOrNull()
                if (billId != null) {
                    BillDetails(
                        billID = billId,
                        navController = navController,
                        viewModel = viewModel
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