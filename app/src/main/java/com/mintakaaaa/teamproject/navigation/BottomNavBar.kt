package com.mintakaaaa.teamproject.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem.Bills,
        BottomNavItem.Portfolio,
        BottomNavItem.Dashboard,
        BottomNavItem.Settings
    )

    NavigationBar {
        val currentRoute =
            navController.currentBackStackEntryAsState().value?.destination?.route
        items.forEach { item ->
            NavigationBarItem(

                selected = currentRoute == item.route, //highlight if active
                /*onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true } //remember state when leaving
                        launchSingleTop = true //prevent duplicates
                        restoreState = true
                    }
                }*/
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            // Pop everything back to the start destination
                            popUpTo(navController.graph.startDestinationId) {
                                inclusive = false //  inclusive = false keeps Portfolio as the "root" of your app, so you always have proper back navigation. inclusive = true would remove Portfolio and break the back stack!
                            }
                            launchSingleTop = true
                        }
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