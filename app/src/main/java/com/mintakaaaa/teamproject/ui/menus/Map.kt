package com.mintakaaaa.teamproject.ui.menus

import android.app.Notification
import android.graphics.Paint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.pm.ShortcutInfoCompat
import com.mintakaaaa.teamproject.ui.components.NavBar
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.Style
import org.ramani.compose.MapLibre

@Preview
@Composable

fun Map(
){
    /*Box {
        Surface (
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MapLibre(
                modifier = Modifier.fillMaxSize(),
                styleBuilder = Style.Builder().fromUri("<Your style URL here")

            ){}
        }
    }*/

    MapLibre(modifier = Modifier.fillMaxSize())

    NavBar()


}