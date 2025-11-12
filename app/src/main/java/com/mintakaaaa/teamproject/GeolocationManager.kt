package com.mintakaaaa.teamproject

import android.Manifest
import android.app.Activity
import android.location.Location
import android.util.Log
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class GeolocationManager(private val mainActivity: Activity, private val registry: ActivityResultRegistry)
    : DefaultLifecycleObserver {

    private var latestLocation: Location? = null
    // Use a flow here for a simple way of updating the coords automatically :3
    val location: Flow<Location?> = flow {
        // Call once to cause permission request...
        updateLocation()
        // Once we know if the user has consented or not
        while (hasPermission == null) {
            delay(100)
        }
        // If they have, then
        if (hasPermission ?: false) {
            // Continually emit updated values of the location
            while (true) {
                updateLocation()
                // Wait for location to be obtained...
                while (latestLocation == null) {
                    delay(100)
                }
                // Then emit the new location
                emit(latestLocation)
                // Updating once every 10 seconds seems cheap enough...
                delay(10000)
            }
        }
        // If the user has not consented to geolocation, do nothing :(
    }

    var hasPermission: Boolean? = null
        private set

    private var fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(mainActivity)

    private fun updateLocation() {
        latestLocation = null
        if (hasPermission == null) {
            val locationPermissionRequest = registry.register("geolocation",
                ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->
                when {
                    // Callback for permission update
                    permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                        // If we now have permissions, update the location to initialize the variable
                        hasPermission = true
                        updateLocation()
                    }

                    else -> {
                        hasPermission = false
                    }
                }
            }
            locationPermissionRequest.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION))
        }
        else if ((hasPermission ?: false)) {
            fusedLocationClient.lastLocation.addOnSuccessListener {
                latestLocation = it
            }
        }
    }
}