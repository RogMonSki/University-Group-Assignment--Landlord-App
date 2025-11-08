package com.mintakaaaa.teamproject.ui.menus

import android.app.Notification
import android.graphics.Paint
import android.net.Uri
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
import org.maplibre.android.MapLibre
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.Style
import org.ramani.compose.CameraPosition
import org.ramani.compose.MapLibre

@Preview
@Composable
fun Map(
    modifier: Modifier = Modifier
){
    val context = LocalContext.current

    val styleBuilder = remember {
        val styleManager = MapStyle(context)
        val style = when (val result = styleManager.setupStyle()) {
            is MapStyle.StyleSetupResult.Error -> {
                throw result.exception
            }

            is MapStyle.StyleSetupResult.Success -> result.styleFile
        }
        Style.Builder().fromUri(
            Uri.fromFile(style).toString()
        )
    }

    val cameraPosition = rememberSaveable {
        CameraPosition(
            target = LatLng(35.9103, 14.419),
            zoom = 11.0,
        )
    }
    Box () {
        Surface (
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MapLibre(
                modifier = modifier,
                styleBuilder = styleBuilder,
                cameraPosition = cameraPosition
            ) {

            }
        }
        NavBar()
    }

}