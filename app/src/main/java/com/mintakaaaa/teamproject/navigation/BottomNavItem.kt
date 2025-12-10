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
        "Properties"
    )
    object Bills : BottomNavItem(
        "bills",
        Icons.Default.Receipt,
        "Bills")
    object Dashboard : BottomNavItem(
        "dashboard",
        Icons.Default.Dashboard,
        "Summary") //changed label from dashboard as requested from feedback
    object Settings : BottomNavItem(
        "settings",
        Icons.Default.Settings,
        "Settings")
}