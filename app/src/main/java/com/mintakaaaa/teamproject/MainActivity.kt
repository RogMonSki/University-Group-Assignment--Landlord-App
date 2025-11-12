package com.mintakaaaa.teamproject

import AddPropertyScreen
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.withTransaction
import com.mintakaaaa.teamproject.data.AppDatabase
import com.mintakaaaa.teamproject.data.BillCompany
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.mintakaaaa.teamproject.navigation.BottomNavigationBar
import com.mintakaaaa.teamproject.screens.*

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
            TeamProjectTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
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
            composable("portfolio") { PortfolioScreen(navController) }
            composable("bills") { BillsScreen() }
            composable("dashboard") { DashboardScreen() }
            composable("settings") { SettingsScreen() }

            //Property screens
            composable("addProperty") { AddPropertyScreen(navController) }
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

@Composable
fun DBExample() {
  TeamProjectTheme {
      // Do NOT create viewModel in a function!!!!!
      // this is just to demonstrate how the viewModel is created...
      val landlordViewModel: LandlordViewModel = viewModel()
      val appDb = AppDatabase.getDB(applicationContext)
      val scope = rememberCoroutineScope()
      val allProperties by landlordViewModel.allProperties.collectAsState(listOf())
      Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          for (property in allProperties) {
              for (bill in landlordViewModel.getBillCompaniesOfProperty(property).collectAsState(listOf()).value) {
                  Button(onClick = {
                      Log.d("DEBUG", "Button Clicked!")
                      scope.launch {
                          // N.B. only update with NEW objects!!!!
                          // otherwise, the Flow<> will not notice the DB change (since the object will remain the same)
                          // and compose will not trigger re-composition!!
                          landlordViewModel.updateProperty(
                              Property(
                                  property.address + "a",
                                  property.name,
                                  property.propertyId
                              )
                          )
                      }
                  }) {
                      Greeting(
                          greeting = property.address + bill.billName,
                          modifier = Modifier.padding(innerPadding)
                      )
                  }
              }
          }
      }
  }
}
