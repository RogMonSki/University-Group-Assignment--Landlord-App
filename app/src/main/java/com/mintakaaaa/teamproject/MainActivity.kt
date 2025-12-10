package com.mintakaaaa.teamproject

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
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
import androidx.compose.runtime.remember
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.mintakaaaa.teamproject.data.cloud.BackupRepository
import com.mintakaaaa.teamproject.data.cloud.BackupViewModel
import com.mintakaaaa.teamproject.data.cloud.BackupViewModelFactory
import com.mintakaaaa.teamproject.navigation.BottomNavigationBar
import com.mintakaaaa.teamproject.screens.*
import com.mintakaaaa.teamproject.screens.SettingsScreen
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModelFactory
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.telephony.PreciseDataConnectionState
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import java.util.UUID
import androidx.core.content.edit
import com.mintakaaaa.teamproject.helper.EmailScreenType

import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    @SuppressLint("BatteryLife")
    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize the geolocation manager class (maybe this would count as a ViewModel??
        // - should we move it into LandlordViewModel????)
        val geolocationManager = GeolocationManager(this, this.activityResultRegistry)

        // notification for auto db backup
//        requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS,
//            ), 1001)
        createBackupNotificationChannel(this)

        // must have this battery optimisation disabling code ONLY BECAUSE
        // when the app is off, or in focus the cloud DB client can get access to the network and make calls
        // BUT when the app is in the background (not even off - just not in focus),
        // it CAN'T GET NETWORK ACCESS, so cloud db client cant make calls.
        // so to combat this in-background-cant-make-call problem, battery optimisation has to be turned off.
        // its really dumb. make it make sense.
        val intent = Intent()
        val packageName = packageName
        val pm = getSystemService(POWER_SERVICE) as PowerManager

        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            intent.action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
            intent.data = "package:$packageName".toUri()
            startActivity(intent)
        }

        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(applicationContext)
        val seeder = Seeder(db)
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                seeder.seed()
            }
            enableEdgeToEdge()
            setContent {
                TeamProjectTheme {
                    MainScreen(geolocationManager, db)
                }
            }
        }
    }
}

@Composable
fun MainScreen(geolocationManager: GeolocationManager, db: AppDatabase) {
    val context = LocalContext.current

    val repository = Repository(
        db.userDAO(),
        db.tenantDAO(),
        db.tenantBillDAO(),
        db.propertyDAO(),
        db.billDAO(),
        db.billCompanyDAO()
    )
    val viewModel: LandlordViewModel = viewModel(factory = LandlordViewModelFactory(repository))

    val backupRepository = remember { BackupRepository(context) }
    val backupViewModel: BackupViewModel = viewModel(factory = BackupViewModelFactory(backupRepository, repository))

    val navController = rememberNavController()
    val location by geolocationManager.location.collectAsState(initial = null)

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "bills",
            modifier = Modifier.padding(paddingValues)
        ) {
            //Main bottom nav screens
            composable("bills/{overdue}") { backStackEntry ->
                val overdue = backStackEntry.arguments?.getString("overdue")?.toBooleanStrictOrNull() ?: true
                BillsScreen(
                    navController = navController,
                    viewModel = viewModel,
                    overdue = overdue,
                    due = !overdue,
                    past = false
                )
            }
            composable("bills") { BillsScreen(navController = navController, viewModel = viewModel, overdue = true, past = true, due = true) }
            composable("portfolio") { PortfolioScreen(navController, viewModel,
                location, geolocationManager, isInternetAvailable(context)) }
            composable("dashboard") { DashboardScreen(navController, viewModel) }
            composable("settings") { SettingsScreen(navController, viewModel, backupViewModel) }

            //Property screens
            composable("addProperty") { AddPropertyScreen(navController, viewModel,
                geolocationManager, location, isInternetAvailable(context)) }
            composable("propertyDetails/{propertyId}") { backStackEntry ->
                val propertyId =
                    backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()
                if (propertyId != null) {
                    PropertyDetailsScreen(
                        userLocation = location,
                        propertyId = propertyId,
                        viewModel = viewModel,
                        navController = navController,
                        geolocationManager,
                        isInternetAvailable(context)
                    )
                }
            }
            composable("addProperty") { AddPropertyScreen(navController,viewModel,
                geolocationManager, location, isInternetAvailable(context)) }
            composable("editProperty/{propertyId}") { backStackEntry ->
                val propertyId =
                    backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()
                if (propertyId != null) {
                    EditPropertyScreen(
                        propertyId = propertyId,
                        navController = navController,
                        viewModel = viewModel,
                        geolocationManager = geolocationManager,
                        location = location,
                        isInternetAvailable(context)
                    )
                }
            }

            composable("emailBillCreator/{type}/{billId}/{propertyId}") { backStackEntry ->
                val typeArg = backStackEntry.arguments?.getString("type")
                val billId = backStackEntry.arguments?.getString("billId")?.toLongOrNull()
                val propertyId = backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()

                val type = when (typeArg) {
                    "issue" -> EmailScreenType.ISSUE_BILL
                    "reminder" -> EmailScreenType.REMINDER
                    else -> null
                }

                if (billId != null && propertyId != null && type != null) {
                    BillEmailCreatorScreen(
                        navController = navController,
                        viewModel = viewModel,
                        billId = billId,
                        propertyId = propertyId,
                        screenType = type
                    )
                } else {
                    //todo handle invalid params
                }
            }

            composable("emailBillPreview/{type}/{billId}/{propertyId}") { backStackEntry ->
                val typeArg = backStackEntry.arguments?.getString("type")
                val billId = backStackEntry.arguments?.getString("billId")?.toLongOrNull()
                val propertyId = backStackEntry.arguments?.getString("propertyId")?.toLongOrNull()

                val type = when (typeArg) {
                    "issue" -> EmailScreenType.ISSUE_BILL
                    "reminder" -> EmailScreenType.REMINDER
                    else -> null
                }

                if (billId != null && propertyId != null && type != null) {
                    BillEmailPreviewScreen(
                        navController = navController,
                        viewModel = viewModel,
                        billId = billId,
                        propertyId = propertyId,
                        screenType = type
                    )
                } else {
                    ///todo handle invalid params
                }
            }

            composable("emailReminderTenant/{tenantId}") { backStackEntry ->
                val tenantId = backStackEntry.arguments?.getString("tenantId")?.toLongOrNull()
                if (tenantId != null) {
                    TenantUnpaidEmailReminderScreen(navController, viewModel, tenantId)
                }
            }
            composable("tenantUnpaidEmailReminderPreview/{tenantId}") { backStackEntry ->
                val tenantId = backStackEntry.arguments?.getString("tenantId")?.toLongOrNull()
                if (tenantId != null) {
                    TenantUnpaidEmailReminderPreviewScreen(navController, viewModel, tenantId)
                }
            }

            // Tenant screens
            composable("tenantList") { TenantListScreen(navController, viewModel) }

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
                    AddBillScreen(
                        propertyId = propertyId,
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }
            composable("addBill") { backStackEntry ->
                AddBillScreen(
                    propertyId = null,
                    navController = navController,
                    viewModel = viewModel
                )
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


fun getUserId(context: Context): String {
    val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    var userId = prefs.getString("user_id", null)
    if (userId == null) {
        userId = UUID.randomUUID().toString()
        prefs.edit { putString("user_id", userId) }
    }
    return userId
}

fun createBackupNotificationChannel(context: Context) {
    val channel = NotificationChannel(
        "backup_channel",
        "Database Backup",
        NotificationManager.IMPORTANCE_LOW
    ).apply {
        description = "Notifications for database backup"
    }
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(channel)
}

/*
    TODO: Need to monitor performance of this and determine if it is impacting performance.

        -the whole function is getting passed into the screens to ensure the user doesn't have
            to refresh to update internet status, but this might be causing slowdown - need to find
            out!!
 */
private fun isInternetAvailable(context: Context): Boolean {
    var result = false
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val networkCapabilities = connectivityManager.activeNetwork ?: return false
        val actNw = connectivityManager.getNetworkCapabilities(networkCapabilities) ?: return false
        result = when {
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    } else {
        connectivityManager.run {
            connectivityManager.activeNetworkInfo?.run {
                result = when (type) {
                    ConnectivityManager.TYPE_WIFI -> true
                    ConnectivityManager.TYPE_MOBILE -> true
                    ConnectivityManager.TYPE_ETHERNET -> true
                    else -> false
                }
            }
        }
    }
    return result
}