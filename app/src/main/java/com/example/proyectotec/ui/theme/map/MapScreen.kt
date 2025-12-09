package com.example.proyectotec.ui.theme.map

import android.annotation.SuppressLint
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.math.*

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.EnergySavingsLeaf
import androidx.compose.material.icons.filled.Circle

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*




@Composable
fun MapScreen(navController: NavController) {

    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()
    val sensorManager = context.getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager
    val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    var isMoving by remember { mutableStateOf(false) }
    var lastAcceleration by remember { mutableStateOf(0f) }
    val movementThreshold = 1.2f  // Ajustable

    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid
    val realtimeDb = FirebaseDatabase.getInstance().reference

    var viajeIdActual by remember { mutableStateOf("") }

    // 🚲 Bicicletas disponibles (ya lo tenías)
    var bicicletasDisponibles by remember { mutableStateOf(listOf<Map<String, Any>>()) }

    // 👤 Ubicación actual del usuario
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }

    // 🧵 Ruta recorrida (lista de puntos)
    val routePoints = remember { mutableStateListOf<LatLng>() }

    // Estado de la cámara
    val cameraPositionState = rememberCameraPositionState {
        // Posición inicial (por mientras, Tec o centro de la ciudad)
        position = CameraPosition.fromLatLngZoom(LatLng(19.1655, -96.1145), 13f)
    }

    val centroZona = LatLng(19.1738, -96.1342)  // Veracruz (ejemplo)
    val radioPermitido = 3000.0 // 3 km
    var fueraDeZona by remember { mutableStateOf(false) }

    // Distancia total en metros
     var totalDistance by remember { mutableStateOf(0.0) }

     // Velocidad actual (m/s)
     var currentSpeed by remember { mutableStateOf(0.0) }

     // Tiempo inicial del viaje
     var startTime by remember { mutableStateOf<Long?>(null) }

      // CO2 ahorrado
    var co2Saved by remember { mutableStateOf(0.0) }

    var tiempoDetenido by remember { mutableStateOf(0L) }
    val tiempoMaxDetenido = 600_000L// 10 minutos en milisegundos (ajustable)
    var ultimoMovimiento by remember { mutableStateOf(System.currentTimeMillis()) }

    // --- 1. Escuchar bicis en Firestore (igual que antes) ---
    DisposableEffect(Unit) {
        val listener = firestore.collection("bicicleta")
            .whereEqualTo("estado", "disponible")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    bicicletasDisponibles = snapshot.documents.map { it.data ?: emptyMap() }
                }
            }

        onDispose { listener.remove() }
    }

    // --- 2. Manejo de permisos de ubicación ---
    var hasLocationPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val fineGranted = perms[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = perms[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = fineGranted || coarseGranted
    }

    LaunchedEffect(Unit) {
        // Pedimos permisos al abrir el mapa
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // --- 3. Cliente de ubicación y callback ---
    val fusedClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Callback que recibe las nuevas ubicaciones
    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val newLatLng = LatLng(loc.latitude, loc.longitude)

                // 🟥 GEO-CERCA — detectar si sale del área permitida
                val distanciaZona = haversineDistance(centroZona, newLatLng) // metros

                val fueraDeZona = distanciaZona > radioPermitido

                currentLocation = newLatLng

                // Inicializar tiempo al primer punto del recorrido
                if (startTime == null) {
                    startTime = System.currentTimeMillis()
                }

                // 🟦 PASO 2 — Contador de tiempo detenido
                if (isMoving) {
                    // Si hay movimiento, reinicia el temporizador
                    ultimoMovimiento = System.currentTimeMillis()
                    tiempoDetenido = 0L
                } else {
                    // Si NO hay movimiento, medimos cuánto tiempo lleva detenido
                    tiempoDetenido = System.currentTimeMillis() - ultimoMovimiento
                }

                //  PASO 3 — Finalizar viaje automáticamente si está demasiado tiempo detenido
                if (tiempoDetenido > tiempoMaxDetenido && viajeIdActual.isNotEmpty()) {
                    tiempoDetenido = 0L

                    val distanciaKm = totalDistance / 1000.0
                    val velocidadKmh = currentSpeed * 3.6
                    val co2 = co2Saved

                    navController.navigate(
                        "finalizar_viaje/$distanciaKm/$velocidadKmh/$co2"
                    ) {
                        popUpTo("mapa") { inclusive = true }   // tu ruta del mapa es "mapa"
                    }

                    return
                }

                // 🟥 AUTO-FINALIZACIÓN POR GEO-CERCA
                if (fueraDeZona && viajeIdActual.isNotEmpty()) {

                    val distanciaKm = totalDistance / 1000.0
                    val velocidadKmh = currentSpeed * 3.6
                    val co2 = co2Saved

                    navController.navigate(
                        "finalizar_viaje/$distanciaKm/$velocidadKmh/$co2"
                    ) {
                        popUpTo("mapa") { inclusive = true }
                    }

                    return
                }
                // 🟦 FIN PASO 2


                // Si ya hay puntos previos, calcular distancia desde el último punto
                if (routePoints.isNotEmpty()) {

                    if (isMoving) {
                        // --- SOLO sumamos distancia si hay movimiento ---
                        val lastPoint = routePoints.last()
                        val delta = haversineDistance(lastPoint, newLatLng)
                        totalDistance += delta

                        // Tiempo transcurrido
                        val elapsedTimeSec = (System.currentTimeMillis() - startTime!!) / 1000.0

                        if (elapsedTimeSec > 0) {
                            currentSpeed = totalDistance / elapsedTimeSec
                        }

                        co2Saved = (totalDistance / 1000.0) * 120.0

                    } else {
                        // --- Si está detenido ---
                        currentSpeed = 0.0
                    }
                }

                // Guardar punto en la ruta
                routePoints.add(newLatLng)

                // 🚀 NUEVO: subir resumen del viaje a Firebase en tiempo real
                if (userId != null && viajeIdActual.isNotEmpty()) {
                    val resumen = mapOf(
                        "distancia_km" to (totalDistance / 1000.0),
                        "velocidad_kmh" to (currentSpeed * 3.6),
                        "co2" to co2Saved
                    )

                    realtimeDb
                        .child("usuarios")
                        .child(userId)
                        .child("historial")
                        .child(viajeIdActual)
                        .updateChildren(resumen)
                }
            }
        }
    }

    // --- Listener del Acelerómetro ---
    val sensorEventListener = remember {
        object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val acceleration = sqrt((x * x + y * y + z * z).toDouble()).toFloat()

                // Detectamos si hay movimiento
                isMoving = abs(acceleration - lastAcceleration) > movementThreshold

                lastAcceleration = acceleration
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
    }

    // --- 4. Iniciar / detener actualizaciones de GPS ---
    @SuppressLint("MissingPermission")
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                2000L // cada 2 segundos
            )
                .setMinUpdateDistanceMeters(5f) // solo si se movió 5m
                .build()

            fusedClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        }
    }

    // Detener actualizaciones cuando se sale de la pantalla
    DisposableEffect(Unit) {
        onDispose {
            fusedClient.removeLocationUpdates(locationCallback)
        }
    }

    // --- Registrar acelerómetro ---
    DisposableEffect(Unit) {
        sensorManager.registerListener(
            sensorEventListener,
            accelerometer,
            SensorManager.SENSOR_DELAY_NORMAL
        )

        onDispose {
            sensorManager.unregisterListener(sensorEventListener)
        }
    }

    // --- 5. Dibujar el mapa ---
    Box(modifier = Modifier.fillMaxSize()) {

        // === MAPA (FONDO) ===
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {

            // a) Marcadores de bicicletas
            bicicletasDisponibles.forEach { bici ->
                val lat = bici["lat"] as? Double ?: 0.0
                val long = bici["long"] as? Double ?: 0.0
                val codigo = bici["codigo"] as? String ?: "Sin código"
                val bateria = bici["bateria"] as? Long ?: 0

                if (lat != 0.0 && long != 0.0) {
                    Marker(
                        state = MarkerState(position = LatLng(lat, long)),
                        title = "Bici $codigo",
                        snippet = "🔋 Batería: $bateria% - Toca para rentar",
                        onInfoWindowClick = {
                            navController.navigate("preparar_viaje/$codigo")
                        }
                    )
                }
            }

            // b) Marcador de ubicación actual
            currentLocation?.let { loc ->
                Marker(
                    state = MarkerState(position = loc),
                    title = "Tú estás aquí"
                )
            }

            // c) Polyline con la ruta recorrida
            if (routePoints.size > 1) {
                Polyline(
                    points = routePoints
                )
            }
        }

        Card(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xAA1E1E1E) // negro semitransparente
            ),
            elevation = CardDefaults.cardElevation(8.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                // --- Distancia ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBike,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Distancia: ${"%.2f".format(totalDistance / 1000)} km",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(6.dp))

                // --- Velocidad ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Velocidad: ${"%.1f".format(currentSpeed * 3.6)} km/h",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(6.dp))

                // --- CO2 ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EnergySavingsLeaf,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "CO₂ ahorrado: ${"%.1f".format(co2Saved)} g",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(6.dp))

                // --- Estado ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Circle,
                        contentDescription = null,
                        tint = if (isMoving) Color(0xFF00E676) else Color(0xFFFF1744)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isMoving) "En movimiento" else "Detenido",
                        color = if (isMoving) Color(0xFF00E676) else Color(0xFFFF1744),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(8.dp))
                // --- GEO-CERCA ---
                if (fueraDeZona) {
                    Text(
                        text = "⚠ Fuera de zona permitida",
                        color = Color.Yellow,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

            }
        }


    }



    // --- 6. Mover la cámara cuando tenemos la primera ubicación ---
    LaunchedEffect(currentLocation) {
        currentLocation?.let { loc ->
            cameraPositionState.animate(
                update = CameraUpdateFactory.newCameraPosition(
                    CameraPosition.fromLatLngZoom(loc, 17f)
                )
            )
        }
    }

    LaunchedEffect(userId) {
        if (userId != null) {
            realtimeDb.child("usuarios").child(userId).child("historial")
                .orderByChild("estado").equalTo("en curso")
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        val viajeSnapshot = snapshot.children.first()
                        viajeIdActual = viajeSnapshot.key ?: ""
                    }
                }
        }
    }

}

fun haversineDistance(start: LatLng, end: LatLng): Double {
    val R = 6371000.0 // Radio de la tierra en metros
    val lat1 = Math.toRadians(start.latitude)
    val lon1 = Math.toRadians(start.longitude)
    val lat2 = Math.toRadians(end.latitude)
    val lon2 = Math.toRadians(end.longitude)

    val dlat = lat2 - lat1
    val dlon = lon2 - lon1

    val a = sin(dlat / 2).pow(2.0) + cos(lat1) * cos(lat2) * sin(dlon / 2).pow(2.0)
    val c = 2 * asin(sqrt(a))

    return R * c
}
