package com.example.proyectotec.ui.theme.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.maps.android.compose.*

@Composable
fun MapScreen(navController: NavController) {
    val firestore = FirebaseFirestore.getInstance()

    // Usamos una lista de Maps para guardar los datos tal cual vienen de Firebase
    var bicicletasDisponibles by remember { mutableStateOf(listOf<Map<String, Any>>()) }

    // 1. Escuchar cambios en tiempo real en la colección "bicicleta"
    DisposableEffect(Unit) {
        val listener = firestore.collection("bicicleta") // Tu colección
            .whereEqualTo("estado", "disponible") // Solo las que se pueden rentar
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    // Mapeamos los documentos a una lista de datos
                    bicicletasDisponibles = snapshot.documents.map { doc ->
                        doc.data ?: emptyMap()
                    }
                }
            }
        onDispose { listener.remove() }
    }

    // Posición inicial de la cámara
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(19.1655, -96.1145), 13f)
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        // 2. Dibujar un marcador por cada bicicleta encontrada
        bicicletasDisponibles.forEach { bici ->
            // Extraemos los datos con seguridad (si es null, ponemos 0 o texto vacío)
            val lat = bici["lat"] as? Double ?: 0.0
            val long = bici["long"] as? Double ?: 0.0
            val codigo = bici["codigo"] as? String ?: "Sin código"
            val bateria = bici["bateria"] as? Long ?: 0

            // Solo dibujamos si las coordenadas son válidas
            if (lat != 0.0 && long != 0.0) {
                Marker(
                    state = MarkerState(position = LatLng(lat, long)),
                    title = "Bici $codigo",
                    snippet = "🔋 Batería: $bateria% - Toca para rentar",
                    onInfoWindowClick = {
                        // 3. Al tocar la ventanita, vamos a la pantalla de preparación
                        // Pasamos el código de la bici como argumento
                        navController.navigate("preparar_viaje/$codigo")
                    }
                )
            }
        }
    }
}