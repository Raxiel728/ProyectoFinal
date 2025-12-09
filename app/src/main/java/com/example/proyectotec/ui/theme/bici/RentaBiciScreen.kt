package com.example.proyectotec.ui.theme.bici

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import android.net.Uri
import android.graphics.Bitmap
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.core.net.toUri
import coil.compose.rememberAsyncImagePainter
import com.example.proyectotec.ui.theme.firebase.FirebaseStorageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult

@Composable
fun RentaBiciScreen(navController: NavController) {

    // --- Estados ---
    var codigoBici by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // --- Firebase ---
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    val context = LocalContext.current
    var fotoInicialUri by remember { mutableStateOf<Uri?>(null) }

    val launcherCamaraInicio = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val uri = FirebaseStorageManager.guardarImagenTemporal(context, bitmap)
            fotoInicialUri = uri
        }
    }

    val requestCameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launcherCamaraInicio.launch()
        } else {
            mensaje = "Se requiere permiso de cámara."
            isError = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // --- Icono Decorativo ---
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsBike,
                contentDescription = "Bicicleta",
                modifier = Modifier.size(60.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Rentar Bicicleta",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Ingresa el código (ej: GW-001)",
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        // --- Input del Código ---
        OutlinedTextField(
            value = codigoBici,
            onValueChange = {
                // Convertimos a mayúsculas automáticamente
                codigoBici = it.uppercase()
                isError = false
            },
            label = { Text("Código de la Bicicleta") },
            placeholder = { Text("GW-001") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Botón QR (Simulado) ---
        OutlinedButton(
            onClick = { mensaje = "Escáner próximamente" },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Escanear QR")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- BOTÓN DE ACCIÓN PRINCIPAL ---
        Button(
            onClick = {
                if (codigoBici.isBlank()) {
                    mensaje = "Por favor ingresa un código"
                    isError = true
                    return@Button
                }

                isLoading = true
                mensaje = ""

                val userId = auth.currentUser?.uid ?: return@Button

                // Referencia exacta usando el código como ID del nodo
                // Asumiendo estructura: bicicletas -> GW-001 -> {datos}
                val bikeRef = database.child("bicicletas").child(codigoBici)

                // 1. Leer datos primero
                bikeRef.get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {

                        val estado = snapshot.child("estado").value.toString()
                        val bateria = snapshot.child("bateria").value.toString().toIntOrNull() ?: 0

                        // Validaciones de negocio
                        if (estado != "disponible") {
                            isLoading = false
                            isError = true
                            mensaje = "Esta bicicleta no está disponible ($estado)"
                            return@addOnSuccessListener
                        }

                        if (bateria < 20) {
                            isLoading = false
                            isError = true
                            mensaje = "Batería insuficiente ($bateria%) para iniciar viaje"
                            return@addOnSuccessListener
                        }

                        // 2. Preparar actualización de datos
                        val fechaActual = SimpleDateFormat("dd 'de' MMMM 'de' yyyy 'a las' HH:mm", Locale.getDefault()).format(Date())

                        val updates = mapOf(
                            "estado" to "ocupada",     // Cambiamos estado
                            "bloqueada" to false,      // Desbloqueamos el candado
                            "usuario_actual" to userId,// Asignamos al usuario
                            "ultimaact" to fechaActual // Actualizamos fecha
                        )

                        // 3. Escribir cambios en la BD
                        bikeRef.updateChildren(updates)
                            .addOnSuccessListener {
                                val nuevoViajeKey = database.child("usuarios").child(userId).child("historial").push().key

                                if (nuevoViajeKey != null) {
                                    val viajeData = mapOf(
                                        "biciId" to codigoBici,
                                        "fecha" to System.currentTimeMillis(),
                                        "estado" to "en curso", // Clave para que FinalizarViaje lo encuentre
                                        "costo" to 0.0,
                                        "duracionMin" to 0
                                    )

                                    database.child("usuarios").child(userId).child("historial").child(nuevoViajeKey)
                                        .setValue(viajeData)
                                        .addOnSuccessListener {

                                            // ✔ SUBIR FOTO INICIAL SI EXISTE
                                            if (fotoInicialUri != null) {
                                                FirebaseStorageManager.subirImagen(
                                                    uri = fotoInicialUri!!,
                                                    onSuccess = { url ->

                                                        // Guardar URL en el viaje
                                                        database.child("usuarios")
                                                            .child(userId)
                                                            .child("historial")
                                                            .child(nuevoViajeKey)
                                                            .child("foto_inicio")
                                                            .setValue(url)
                                                    },
                                                    onError = { }
                                                )
                                            }

                                            isLoading = false
                                            navController.navigate("finalizar_viaje")
                                        }
                                }

                            }
                            .addOnFailureListener {
                                isLoading = false
                                isError = true
                                mensaje = "Error al rentar: ${it.message}"
                            }

                    } else {
                        isLoading = false
                        isError = true
                        mensaje = "El código $codigoBici no existe en la base de datos"
                    }
                }.addOnFailureListener {
                    isLoading = false
                    isError = true
                    mensaje = "Error de conexión"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Desbloquear Bicicleta", fontSize = 16.sp)
            }


        }

        // --- Mensajes de Feedback ---
        if (mensaje.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isError) Icon(Icons.Default.BatteryAlert, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = mensaje,
                        color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Button(onClick = {

            val permisoCamara = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            )

            if (permisoCamara == PackageManager.PERMISSION_GRANTED) {
                launcherCamaraInicio.launch()
            } else {
                requestCameraPermission.launch(Manifest.permission.CAMERA)
            }

        }) {
            Text("Tomar foto inicial")
        }

        fotoInicialUri?.let { uri ->
            Image(
                painter = rememberAsyncImagePainter(uri),
                contentDescription = null,
                modifier = Modifier.size(150.dp)
            )
        }
    }
}