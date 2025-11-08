package com.mintakaaaa.teamproject

import AddPropertyScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.composable
import androidx.compose.ui.tooling.preview.Preview
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.mintakaaaa.teamproject.navigation.BottomNavigationBar
import com.mintakaaaa.teamproject.screens.*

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