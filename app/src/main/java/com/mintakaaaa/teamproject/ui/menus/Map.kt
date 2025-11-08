package com.mintakaaaa.teamproject.ui.menus

import android.app.Notification
import android.graphics.Paint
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutInfoCompat
import com.mintakaaaa.teamproject.ui.components.NavBar
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.Style
import org.ramani.compose.MapLibre

@Preview
@Composable

fun Map(
){
    Column (modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFE8EBF4))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            MapLibre(modifier = Modifier.fillMaxSize(),
                styleBuilder = Style.Builder().fromUri("https://tiles.openfreemap.org/styles/liberty"))
        }

        NavBar()

    }


}