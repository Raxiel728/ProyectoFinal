package com.example.proyectotec.ui.theme.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PedalBike
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

import android.net.Uri
import android.graphics.Bitmap
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.core.net.toUri
import coil.compose.rememberAsyncImagePainter
import com.example.proyectotec.ui.theme.firebase.FirebaseStorageManager

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult

@Composable
fun FinalizarViaje(
    navController: NavController,
    distanciaTotal: Double,
    velocidadPromedio: Double,
    co2Ahorrado: Double
) {

    // --- Configuración y Variables ---
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference
    val userId = auth.currentUser?.uid

    // Tarifa por minuto
    val tarifaPorMinuto = 2.50

    // Estados de la UI
    var tiempoTranscurridoStr by remember { mutableStateOf("00:00:00") }
    var costoActual by remember { mutableStateOf(0.0) }
    var isLoading by remember { mutableStateOf(true) }
    var isFinishing by remember { mutableStateOf(false) } // Cargando al dar clic en finalizar
    var mensajeError by remember { mutableStateOf("") }

    // Datos del viaje actual recuperados de Firebase
    var viajeIdActual by remember { mutableStateOf("") }
    var biciIdActual by remember { mutableStateOf("") }
    var fechaInicio by remember { mutableStateOf(0L) }

    val GreenPrimary = Color(0xFF2E7D32)
    val context = LocalContext.current
    var fotoFinalUri by remember { mutableStateOf<Uri?>(null) }

    var mensaje by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val launcherCamaraFinal = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val uri = FirebaseStorageManager.guardarImagenTemporal(context, bitmap)
            fotoFinalUri = uri
        }
    }

    val requestCameraPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launcherCamaraFinal.launch()
        } else {
            mensaje = "Se requiere permiso de cámara para tomar la foto final"
            isError = true
        }
    }

    // --- 1. BUSCAR VIAJE ACTIVO AL INICIAR ---
    LaunchedEffect(Unit) {
        if (userId != null) {
            // Buscamos en el historial del usuario cual viaje dice "en curso"
            database.child("usuarios").child(userId).child("historial")
                .orderByChild("estado").equalTo("en curso")
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            // Debería haber solo uno activo, tomamos el primero
                            val viajeSnapshot = snapshot.children.first()
                            viajeIdActual = viajeSnapshot.key ?: ""
                            biciIdActual = viajeSnapshot.child("biciId").value.toString()
                            fechaInicio = viajeSnapshot.child("fecha").value.toString().toLongOrNull() ?: System.currentTimeMillis()

                            isLoading = false
                        } else {
                            isLoading = false
                            mensajeError = "No se encontró ningún viaje activo."
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        isLoading = false
                        mensajeError = error.message
                    }
                })
        }
    }

    // --- 2. CRONÓMETRO ---
    LaunchedEffect(fechaInicio, isFinishing) {
        while (!isFinishing && fechaInicio > 0) {
            val now = System.currentTimeMillis()
            val diff = now - fechaInicio

            // Formatear tiempo HH:MM:SS
            val hours = TimeUnit.MILLISECONDS.toHours(diff)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
            val seconds = TimeUnit.MILLISECONDS.toSeconds(diff) % 60
            tiempoTranscurridoStr = String.format("%02d:%02d:%02d", hours, minutes, seconds)

            // Calcular costo en tiempo real
            val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(diff)
            costoActual = totalMinutes * tarifaPorMinuto

            delay(1000L) // Esperar 1 segundo
        }
    }

    // --- UI DE LA PANTALLA ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        if (isLoading) {
            CircularProgressIndicator(color = GreenPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Sincronizando viaje...", color = Color.Gray)
        }
        else if (mensajeError.isNotEmpty()) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(60.dp))
            Text(mensajeError, color = Color.Red, modifier = Modifier.padding(top = 16.dp))
            Button(onClick = { navController.popBackStack() }, modifier = Modifier.padding(top = 16.dp)) {
                Text("Volver")
            }
        }
        else {
            // --- CONTENIDO PRINCIPAL ---
            Text(
                text = "Viaje en Curso",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary
            )

            Text(
                text = "Bici ID: $biciIdActual",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // CIRCULO DEL CRONÓMETRO
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(220.dp)
                    .background(Color.White, CircleShape)
                    .padding(8.dp)
            ) {
                // Borde decorativo
                CircularProgressIndicator(
                    progress = 1f, // Círculo completo
                    modifier = Modifier.fillMaxSize(),
                    color = GreenPrimary,
                    strokeWidth = 8.dp
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = GreenPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = tiempoTranscurridoStr,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "Tiempo transcurrido",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // TARJETA DE COSTO
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Costo Estimado", color = Color.Gray, fontSize = 14.sp)
                        Text(
                            text = "$${String.format("%.2f", costoActual)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                    }
                    Icon(Icons.Default.PedalBike, contentDescription = null, tint = Color.LightGray)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // BOTÓN FINALIZAR
            Button(
                onClick = {

                    // 🟥 1. VALIDAR FOTO FINAL
                    if (fotoFinalUri == null) {
                        mensaje = "Debes tomar una foto final para terminar el viaje."
                        isError = true
                        return@Button  // ⛔ DETIENE TODO
                    }

                    isFinishing = true
                    if (userId != null && viajeIdActual.isNotEmpty()) {

                        // 🟨  SUBIR FOTO FINAL AQUÍ
                        if (fotoFinalUri != null) {
                            FirebaseStorageManager.subirImagen(
                                uri = fotoFinalUri!!,
                                onSuccess = { url ->
                                    database.child("usuarios")
                                        .child(userId)
                                        .child("historial")
                                        .child(viajeIdActual)
                                        .child("foto_fin")
                                        .setValue(url)
                                },
                                onError = { }
                            )
                        }

                        // 1. Datos finales
                        val tiempoFinal = System.currentTimeMillis()
                        val duracionFinalMin = TimeUnit.MILLISECONDS.toMinutes(tiempoFinal - fechaInicio).toInt()
                        // Costo mínimo de $5 si duró menos de 2 mins, por ejemplo
                        val costoFinal = if (costoActual < 5.0) 5.0 else costoActual

                        // 2. Actualizar Historial del Usuario (ahora con datos reales)
                        val userUpdates = mapOf<String, Any>(
                            "estado" to "terminado",
                            "duracionMin" to duracionFinalMin,
                            "costo" to costoFinal,
                            "fechaFin" to tiempoFinal
                        )

                        database.child("usuarios").child(userId).child("historial").child(viajeIdActual)
                            .updateChildren(userUpdates)

                        // 3. Actualizar Estado de la Bicicleta para liberarla
                        val bikeUpdates = mapOf<String, Any>(
                            "estado" to "disponible",
                            "bloqueada" to true,       //  Bloquear candado físico
                            "usuario_actual" to ""     // Limpiar usuario
                        )
                        database.child("bicicletas").child(biciIdActual)
                            .updateChildren(bikeUpdates)
                            .addOnSuccessListener {
                                isFinishing = false

                                navController.navigate(
                                    "viaje_completado/${distanciaTotal}/${duracionFinalMin}/${costoFinal}/${co2Ahorrado}"
                                ) {
                                    popUpTo("home") { inclusive = false }
                                }
                            }
                            .addOnFailureListener {
                                isFinishing = false
                                mensajeError = "Error al finalizar: ${it.message}"
                            }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)), // Rojo para acción destructiva
                shape = RoundedCornerShape(12.dp),
                enabled = !isFinishing
            ) {
                if (isFinishing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Lock, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bloquear Bici y Finalizar", fontSize = 16.sp)
                }
            }
        }

        Button(onClick = {

            val permisoCamara = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            )

            if (permisoCamara == PackageManager.PERMISSION_GRANTED) {
                launcherCamaraFinal.launch()
            } else {
                requestCameraPermission.launch(Manifest.permission.CAMERA)
            }

        }) {
            Text("Tomar foto final")
        }

        fotoFinalUri?.let { uri ->
            Image(
                painter = rememberAsyncImagePainter(uri),
                contentDescription = null,
                modifier = Modifier.size(150.dp)
            )
        }

    }
}