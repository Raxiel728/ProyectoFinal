package com.example.proyectotec.ui.theme.media

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Modelo de datos para mostrar en la lista
data class Reporte(
    val url: String = "",
    val comentario: String = "",
    val fecha: Long = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteScreen(navController: NavController) {

    val storage = FirebaseStorage.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val GreenPrimary = Color(0xFF2E7D32)

    // --- ESTADOS ---
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var comentario by remember { mutableStateOf("") } // Estado para el texto
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var listaReportes by remember { mutableStateOf(listOf<Reporte>()) }

    // --- LISTENER EN TIEMPO REAL ---
    DisposableEffect(Unit) {
        val listener = firestore.collection("reportes_averias") // Cambié el nombre de la colección para ser más específico
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Firestore", "Error al escuchar", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val reportes = snapshot.documents.map { doc ->
                        Reporte(
                            url = doc.getString("url") ?: "",
                            comentario = doc.getString("comentario") ?: "",
                            fecha = doc.getLong("fecha") ?: 0L
                        )
                    }
                    listaReportes = reportes
                }
            }
        onDispose { listener.remove() }
    }

    // --- SELECCIONADOR DE IMAGEN ---
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
        mensaje = ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportar Daño", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {

            // --- PARTE 1: FORMULARIO DE REPORTE ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Detalles del problema", fontWeight = FontWeight.Bold, color = GreenPrimary)

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEEEEEE))
                            .clickable { launcher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageUri != null) {
                            AsyncImage(
                                model = imageUri,
                                contentDescription = "Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                                Text("Toca para añadir foto", color = Color.Gray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Campo de Texto para el comentario
                    OutlinedTextField(
                        value = comentario,
                        onValueChange = { comentario = it },
                        label = { Text("Describe el daño...") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Comment, contentDescription = null) },
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Botón de Enviar
                    Button(
                        onClick = {
                            val uri = imageUri ?: return@Button
                            val userId = auth.currentUser?.uid ?: return@Button

                            cargando = true
                            mensaje = "Subiendo reporte..."

                            // a) Subir imagen a Storage
                            val ref = storage.reference.child("reportes/$userId/${System.currentTimeMillis()}.jpg")

                            ref.putFile(uri).addOnSuccessListener {
                                ref.downloadUrl.addOnSuccessListener { url ->

                                    // b) Guardar datos + comentario en Firestore
                                    val datosReporte = hashMapOf(
                                        "url" to url.toString(),
                                        "comentario" to comentario,
                                        "fecha" to System.currentTimeMillis(),
                                        "userId" to userId,
                                        "estado" to "pendiente" //  para administración
                                    )

                                    firestore.collection("reportes_averias")
                                        .add(datosReporte)
                                        .addOnSuccessListener {
                                            mensaje = "¡Reporte enviado exitosamente!"
                                            cargando = false
                                            imageUri = null
                                            comentario = "" // Limpiar campo
                                        }
                                        .addOnFailureListener {
                                            mensaje = "Error al guardar en base de datos"
                                            cargando = false
                                        }
                                }
                            }.addOnFailureListener {
                                mensaje = "Error al subir la imagen"
                                cargando = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        enabled = imageUri != null && !cargando // Validar que haya imagen
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enviar Reporte")
                        }
                    }

                    if (mensaje.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = mensaje,
                            color = if (mensaje.contains("Error")) Color.Red else GreenPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // --- PARTE 2: HISTORIAL (Abajo) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reportes Recientes", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(listaReportes) { reporte ->
                    ReportItemCard(reporte)
                }
            }
        }
    }
}

@Composable
fun ReportItemCard(reporte: Reporte) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault())
    val fechaStr = dateFormat.format(Date(reporte.fecha))

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Imagen miniatura
            AsyncImage(
                model = reporte.url,
                contentDescription = "Evidencia",
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Textos
            Column {
                Text(
                    text = fechaStr,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (reporte.comentario.isNotEmpty()) reporte.comentario else "Sin comentarios adicionales",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Estado: Pendiente revisión",
                    fontSize = 12.sp,
                    color = Color(0xFFE65100) // Naranja
                )
            }
        }
    }
}