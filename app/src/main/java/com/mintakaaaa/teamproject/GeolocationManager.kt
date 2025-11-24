package com.mintakaaaa.teamproject

import android.Manifest
import android.app.Activity
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.DefaultLifecycleObserver
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking

class GeolocationManager(mainActivity: Activity, private val registry: ActivityResultRegistry)
    : DefaultLifecycleObserver {

    // Force an update if the latest location is more than two minutes old
    var maxAllowedAge: Long = 120000
    // Updating once every 10 seconds seems cheap enough...
    var locationPeriod: Long = 10000
    // Allow 30 seconds for the expensive location update
    var expensiveTime: Long = 30000
    // Ensure the result of an expensive location update will be at most 10 seconds old
    var expensiveMaxAge: Long = 10000
    private var latestLocation: Location? = null

    private val geocoder = Geocoder(mainActivity.applicationContext)

    // Must be mutableStateFlow so that we can emit values from the geocoder callback
    private val _locationName: MutableStateFlow<Address?> = MutableStateFlow(null)

    // Public access to the address name
    val address: StateFlow<Address?> = _locationName

    // runBlocking is safe here, as this will only block in exceptional circumstances
    private val geocodeListener = Geocoder.GeocodeListener { addresses -> runBlocking{ _locationName.emit(addresses.last()) } }
    // Use a flow here for a simple way of updating the co-ords automatically :3
    // Why not use android's requestLocationUpdates()? Well...
    //      - As per android's own docs, "This is the recommended way...and is safer than alternatives
    //      like starting and managing location updates yourself using requestLocationUpdates()
    //      - We get more control over the regularity of updates, i.e. we could dynamically update
    //      more often when a certain screen is viewed
    //      - We can also choose to get the cheap getLastLocation(), or the more expensive getCurrentLocation()
    val location: Flow<Location?> = flow {
        // Call once to cheap location update to get a good initial guess of location
        updateLocation()
        // Once we know if the user has consented or not
        while (hasPermission == null) {
            delay(100)
        }
        // If they have, then
        if (hasPermission ?: false) {
            // Emit our initial cheap guess of location (otherwise, if this is out of date then
            // the UI will show null for a while, which is not good)
            emit(latestLocation)
            // Continually emit updated values of the location
            while (true) {
                gottenLocation = false
                val previousLocation = latestLocation
                // If we expect the latest location to be out of date in the time it would take to
                // perform an expensive location update, then
                if ((latestLocation?.elapsedRealtimeAgeMillis ?: maxAllowedAge) > maxAllowedAge - expensiveTime) {
                    // Force an expensive update
                    updateLocationExpensive()
                }
                // Otherwise,
                else {
                    // Rely on the cheap update instead
                    updateLocation()
                }
                // Wait for location to be obtained...
                while (!gottenLocation) {
                    delay(100)
                }
                // If the location has actually been updated, (i.e. if something goes wrong,
                // do not overwrite a good value with null)
                if (latestLocation != null) {
                    // Update the address
                    geocoder.getFromLocation(latestLocation!!.latitude, latestLocation!!.longitude, 1, geocodeListener)
                    // Then emit the new location
                    emit(latestLocation)
                }
                delay(locationPeriod)
            }
        }
        // If the user has not consented to geolocation, do nothing :(
    }

    var hasPermission: Boolean? = null
        private set

    private var fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(mainActivity)

    private var gottenLocation: Boolean = false

    // Attempts to get permission for coarse location, and executes the callback when the permission
    // is obtained
    private fun getPermission(callback: () -> Unit) {
        val locationPermissionRequest = registry.register("geolocation",
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            when {
                // Callback for permission update
                permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                    // If we now have permissions, execute the callback
                    hasPermission = true
                    callback()
                }

                else -> {
                    hasPermission = false
                }
            }
        }
        locationPermissionRequest.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
    }

    // Manages the boilerplate of adding the listeners to the location tasks
    private fun executeLocationTask(task: Task<Location>) {
        // We add the onComplete as well to ensure that even if the task fails,
        // we do not get stuck in a deadlock (as well as onCanceled)
        task.addOnSuccessListener {
            latestLocation = it
        }.addOnCompleteListener {
            gottenLocation = true
        }.addOnCanceledListener {
            gottenLocation = true
        }
    }

    private fun updateLocation() {
        latestLocation = null
        if (hasPermission == null) {
            getPermission {
                updateLocation()
            }
        }
        else if (hasPermission ?: false) {
            executeLocationTask(fusedLocationClient.lastLocation)
        }
    }

    // Forces the phone to update the location, with a specified max amount of time to wait
    // (defaults to 30 seconds), with a specified maximum age of the new location (defaults to 10 seconds)
    private fun updateLocationExpensive() {
        latestLocation = null
        if (hasPermission == null) {
            getPermission {
                updateLocationExpensive()
            }
        }
        else if (hasPermission ?: false) {
            val currentLocationRequest = CurrentLocationRequest.Builder().setDurationMillis(expensiveTime)
                .setMaxUpdateAgeMillis(expensiveMaxAge)
                .build()
            // Currently, we do not manage cancelling of the location task...
            executeLocationTask(fusedLocationClient.getCurrentLocation(currentLocationRequest, null))
        }
    }

    suspend fun getAddressFromLocation(location: Location): Address? {
        var address: Address? = null
        var errorOccurred = false
        val listener = object : Geocoder.GeocodeListener {
            override fun onGeocode(addresses: List<Address?>) {
                address = addresses.last()
            }

            override fun onError(errorMessage: String?) {
                errorOccurred = true
            }
        }
        geocoder.getFromLocation(location.latitude, location.longitude, 1, listener)
        while (address == null && !errorOccurred) {
            delay(100)
        }
        return address
    }

    suspend fun getAddressFromName(addressName: String): Address? {
        var address: Address? = null
        var errorOccurred = false
        val listener = object : Geocoder.GeocodeListener {
            override fun onGeocode(addresses: List<Address?>) {
                address = addresses.last()
            }

            override fun onError(errorMessage: String?) {
                errorOccurred = true
            }
        }
        geocoder.getFromLocationName(addressName, 1, listener)
        while (address == null && !errorOccurred) {
            delay(100)
        }
        return address
    }

    fun getLatLngFromAddress(addressName: String): LatLng? {

        try {
            var address: MutableList<Address>? = geocoder.getFromLocationName(addressName, 1)

            if (address == null) {
                return null
            }

            var desiredAddress = address[(0)]

            return LatLng(
                desiredAddress.latitude,
                desiredAddress.longitude
            )
        } catch (e:Exception) {
            return null
        }

    }
}