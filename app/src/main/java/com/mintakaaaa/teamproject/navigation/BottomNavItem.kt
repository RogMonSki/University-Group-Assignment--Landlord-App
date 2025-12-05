package com.mintakaaaa.teamproject.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Portfolio : BottomNavItem(
        "portfolio",
        Icons.Default.Apartment,
        "Portfolio"
    )
    object Bills : BottomNavItem(
        "bills",
        Icons.Default.Receipt,
        "Bills")
    object Dashboard : BottomNavItem(
        "dashboard",
        Icons.Default.Dashboard,
        "Overview") //changed label from dashboard to overview as requested from feedback
    object Settings : BottomNavItem(
        "settings",
        Icons.Default.Settings,
        "Settings")
}