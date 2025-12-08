package com.example.proyectotec.ui.theme.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import androidx.navigation.NavController
/*
@Composable
fun MapScreen(navController: NavController) {
    // Coordenadas iniciales (ej. Ciudad de México)
    val cdmx = LatLng(19.4326, -99.1332)

    // Estado de la cámara
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(cdmx, 10f)
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        // Marcador de ejemplo
        Marker(
            state = rememberMarkerState(position = veracruz),
            title = "Veracruz",
            snippet = "Marcador en el centro"
        )
    }
    Button(onClick = { navController.popBackStack() }) {
        Text("Volver")
    }
}*/

@Composable
fun MapScreen(navController: NavController) {
    val inicio = LatLng(19.1656, -96.1141)

    // 1. Creamos el estado del marcador
    val markerState = rememberMarkerState(position = inicio)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(inicio, 15f)
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        // al hacer clic, actualizamos la posición del marcador
        onMapClick = { nuevaPosicion ->
            markerState.position = nuevaPosicion
        }
    ) {
        Marker(
            state = markerState,
            draggable = true, // <--- Permite arrastrar
            title = "¡Arrástrame!",
            snippet = "Manten presionado para mover"
        )
    }
}