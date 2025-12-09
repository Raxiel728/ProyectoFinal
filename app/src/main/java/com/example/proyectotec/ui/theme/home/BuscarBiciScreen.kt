package com.example.proyectotec.ui.theme.home

import android.annotation.SuppressLint
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscarBiciScreen(navController: NavController) {

    val context = LocalContext.current
    val database = FirebaseDatabase.getInstance().reference

    var bicicletasDisponibles by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }
    var hasPermission by remember { mutableStateOf(false) }

    // === PERMISOS ===
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val fine = perms[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = perms[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasPermission = fine || coarse
    }

    LaunchedEffect(true) {
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // === CLIENTE DE UBICACIÓN ===
    val fusedClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(20.5888, -100.3899),
            15f
        )
    }

    // === CALLBACK GPS ===
    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val latLng = LatLng(loc.latitude, loc.longitude)

                // NO ANIMAR AQUÍ
                currentLocation = latLng
            }
        }
    }

    // === MOVER CÁMARA DESDE UN LUGAR SEGURO ===
    LaunchedEffect(currentLocation) {
        currentLocation?.let { loc ->
            cameraPositionState.animate(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.fromLatLngZoom(loc, 17f)
                ),
                durationMs = 900
            )
        }
    }

    // === ACTIVAR GPS ===
    @SuppressLint("MissingPermission")
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            val req = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                2000L
            )
                .setMinUpdateDistanceMeters(5f)
                .build()

            fusedClient.requestLocationUpdates(
                req,
                locationCallback,
                Looper.getMainLooper()
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            fusedClient.removeLocationUpdates(locationCallback)
        }
    }

    // === CARGAR BICIS ===
    LaunchedEffect(Unit) {
        database.child("bicicletas").get().addOnSuccessListener { snap ->
            val temp = mutableListOf<Map<String, Any>>()
            snap.children.forEach { obj ->
                val data = obj.value as? Map<String, Any>
                if (data != null) temp.add(data)
            }
            bicicletasDisponibles = temp
        }
    }

    // === UI ===
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Buscar bicicleta") }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {

                // Bicis
                bicicletasDisponibles.forEach { bici ->
                    val lat = bici["lat"] as? Double ?: 0.0
                    val long = bici["long"] as? Double ?: 0.0
                    val codigo = bici["codigo"] as? String ?: ""
                    val bateria = bici["bateria"] as? Long ?: 0L

                    Marker(
                        state = MarkerState(position = LatLng(lat, long)),
                        title = "Bici $codigo",
                        snippet = "Batería: $bateria%",
                        onInfoWindowClick = {
                            navController.navigate("preparar_viaje/$codigo")
                        }
                    )
                }

                // Tu ubicación
                currentLocation?.let { loc ->
                    Marker(
                        state = MarkerState(position = loc),
                        title = "Tú estás aquí"
                    )
                }
            }

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text("Volver")
            }
        }
    }
}
