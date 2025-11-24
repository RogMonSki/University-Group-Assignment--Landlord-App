package com.mintakaaaa.teamproject.ui.menus

import android.R
import android.app.Notification
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.location.Location
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutInfoCompat
import com.mintakaaaa.teamproject.MapStyle
import com.mintakaaaa.teamproject.ui.components.NavBar
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdate
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.maps.android.ktx.model.cameraPosition
import com.mintakaaaa.teamproject.MainActivity
import kotlinx.coroutines.coroutineScope


/*
        TODO! : -Turn this into a mini box that can be added to any screen
                -Loads of other stuff
                -Add location map markers w/ property info on
     */
@Composable
fun Map(
    location: Location?,
    startLocation: LatLng? = null,
    shouldFocusOnMe: Boolean = true,
    locations: MutableList<LatLng?> = mutableListOf(null),
    modifier: Modifier = Modifier
){
    // Should only remember states that change
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var currentLocation = location
    var latLngPos = LatLng(
        currentLocation?.latitude ?: 0.0,
        currentLocation?.longitude ?: 0.0
    )
    var isMyLocationEnabled by remember { mutableStateOf(true) }

    // Const settings
    val mapType = MapType.NORMAL
    val isTrafficEnabled = false
    val isIndoorEnabled = true
    val isBuildingsEnabled = true
    val minZoomPreference = 2f
    val maxZoomPreference = 20f

    // UI Settings constants
    val zoomControlsEnabled = false
    val zoomGesturesEnabled = true
    val scrollGesturesEnabled = true
    val tiltGesturesEnabled = true
    val rotationGesturesEnabled = true
    val scrollGesturesEnabledDuringRotateOrZoom = true
    val mapToolbarEnabled = true
    val compassEnabled = true
    val myLocationButtonEnabled = true
    val indoorLevelPickerEnabled = false

    // Set as remember as otherwise it would be reset to false every
    //  update, making it useless
    var startLocationGained by remember { mutableStateOf(false) }

    // Setting camera position and giving it an initial value of Sheffield
    // Will be set to this position on load unless otherwise changed

    // IMPORTANT - this composable often loads before startinglocation
    //  so there is a check later for if this changes and will update camera accordingly
    val cameraPositionState = rememberCameraPositionState {
        println("STARTING LOCATION: " + startLocation)
        if (startLocation != null) {
            position = CameraPosition.fromLatLngZoom(
                LatLng(
                    startLocation.latitude,
                    startLocation.longitude
                ), // Given start location
                18f,
            )
            startLocationGained = true
        } else {
            position = CameraPosition.fromLatLngZoom(
                LatLng(53.3829, -1.4659), // Sheffield
                12f,
            )
        }
    }

    Row(
        modifier = modifier
    ) {
        GoogleMap (
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,

            properties = MapProperties(
                // Map display type: NORMAL, SATELLITE, TERRAIN, HYBRID
                mapType = mapType,

                // Show user's current location dot
                isMyLocationEnabled = isMyLocationEnabled,

                // Show real-time traffic information
                isTrafficEnabled = isTrafficEnabled,

                // Enable indoor maps for malls, airports, etc.
                isIndoorEnabled = isIndoorEnabled,

                // Zoom level constraints
                minZoomPreference = minZoomPreference,
                maxZoomPreference = maxZoomPreference,

                // Restrict camera movement to specific bounds
                latLngBoundsForCameraTarget = null, // LatLngBounds for area restriction
            ),

            onMyLocationButtonClick = {

                //println("My location: ${latLngPos.latitude}, ${latLngPos.longitude}")
                if (shouldFocusOnMe) {
                    cameraPositionState.move(
                        CameraUpdateFactory.newLatLngZoom(latLngPos, 17f)
                    )
                } else {
                    cameraPositionState.move(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(
                                startLocation?.latitude ?: 0.0,
                                startLocation?.longitude ?: 0.0),
                            17f)
                    )
                }
                true
            },
        ) {
            // Moves camera to start position once finally obtained, since
            //  it can sometimes be obtained after the composable has loaded initially
            if (startLocationGained == false) {
                if (startLocation != null) {
                    cameraPositionState.move(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(startLocation.latitude,
                            startLocation.longitude),
                            17f)
                    )
                    startLocationGained = true
                }
            }

            locations.forEachIndexed { index, position ->
                if (position != null) {
                    var position = LatLng(
                        position?.latitude ?: 0.0,
                        position?.longitude ?: 0.0
                    )

                    Marker(
                        state = MarkerState(position = position),
                        title = "",
                        snippet = "",

                        // All marker attributes
                        alpha = 1.0f,                    // Transparency (0.0 - 1.0)
                        anchor = Offset(0.5f, 1.0f),     // Anchor point (bottom center)
                        draggable = index == 0,          // Only first marker draggable
                        flat = false,                    // Lies flat against map surface
                        rotation = (index * 45f),        // Rotation in degrees
                        visible = true,                  // Visibility
                        zIndex = index.toFloat(),        // Stack order


                    )
                }
            }


        }

    }
}

/*
    Credits: BoltUIX @https://www.youtube.com/watch?v=sZNzKsG11z0

    Two functions to create a custom map marker using a bitmap image
    stored inside the src/main/res/drawable/ folder
 */
@Composable
fun MapMarker(
    context: Context,
    position: LatLng,
    title: String,
    @DrawableRes iconResourceId: Int
) {
    val icon = bitmapDescriptorFromVector(
        context, iconResourceId
    )
    Marker (
        state = MarkerState(position = position),
        title = title,
        icon = icon,
    )
}

fun bitmapDescriptorFromVector(
    context: Context,
    vectorResId: Int
): BitmapDescriptor {

    val drawable = ContextCompat.getDrawable(context, vectorResId)
    drawable!!.setBounds(0,0,drawable.intrinsicWidth/100, drawable.intrinsicHeight/100)
    val bm = Bitmap.createBitmap(
        drawable.intrinsicWidth/100,
        drawable.intrinsicHeight/100,
        Bitmap.Config.ARGB_8888
    )

    val canvas = android.graphics.Canvas(bm)
    drawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bm)
}