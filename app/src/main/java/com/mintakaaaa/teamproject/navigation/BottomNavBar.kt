package com.mintakaaaa.teamproject.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem.Portfolio,
        BottomNavItem.Bills,
        BottomNavItem.Dashboard,
        BottomNavItem.Settings
    )

    NavigationBar {
        val currentRoute =
            navController.currentBackStackEntryAsState().value?.destination?.route
        items.forEach { item ->
            NavigationBarItem(

                selected = currentRoute == item.route, //highlight if active
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true } //remember state when leaving
                        launchSingleTop = true //prevent duplicates
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label)
                },
                label = { Text(item.label)
                }
            )
        }
    }
}