package com.example.proyectotec.ui.theme.media

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage

@Composable
fun MediaScreen(navController: NavController) {

    val storage = FirebaseStorage.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    // Estado para la imagen seleccionada (PREVISUALIZACIÓN)
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }

    // Lista de URLs que vienen de la base de datos
    var listaImagenes by remember { mutableStateOf(listOf<String>()) }

    // MEJORA 1: Usar addSnapshotListener para actualizaciones en TIEMPO REAL
    // Esto hace que cuando subas la foto, la lista se actualice sola automágicamente.
    DisposableEffect(Unit) {
        val listener = firestore.collection("imagenes")
            .orderBy("fecha", Query.Direction.DESCENDING) // Las más nuevas arriba
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Firestore", "Error al escuchar cambios", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val urls = snapshot.documents.mapNotNull { it.getString("url") }
                    listaImagenes = urls
                }
            }

        // Limpiamos el listener cuando salimos de la pantalla para ahorrar memoria
        onDispose { listener.remove() }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
        mensaje = "" // Limpiar mensajes anteriores
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Galería GreenWheels", fontSize = 24.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Previsualización de la imagen seleccionada ANTES de subir
        if (imageUri != null) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Previsualización",
                modifier = Modifier
                    .size(150.dp)
                    .padding(8.dp),
                contentScale = ContentScale.Crop
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { launcher.launch("image/*") }) {
                Text(if (imageUri == null) "Seleccionar Foto" else "Cambiar Foto")
            }

            Button(
                enabled = imageUri != null && !cargando, // Deshabilitar si no hay foto o está cargando
                onClick = {
                    val uri = imageUri ?: return@Button
                    val userId = auth.currentUser?.uid ?: return@Button

                    cargando = true
                    mensaje = "Subiendo..."

                    // Referencia única
                    val ref = storage.reference.child("imagenes/$userId/${System.currentTimeMillis()}.jpg")

                    ref.putFile(uri)
                        .addOnSuccessListener {
                            ref.downloadUrl.addOnSuccessListener { url ->
                                val datos = hashMapOf(
                                    "url" to url.toString(),
                                    "fecha" to System.currentTimeMillis()
                                )

                                firestore.collection("imagenes")
                                    .add(datos)
                                    .addOnSuccessListener {
                                        mensaje = "¡Subida exitosa!"
                                        cargando = false
                                        imageUri = null
                                        // No necesitamos actualizar 'listaImagenes' manualmente
                                        // el SnapshotListener lo hará por nosotros :)
                                    }
                                    .addOnFailureListener {
                                        mensaje = "Error al guardar datos"
                                        cargando = false
                                    }
                            }
                        }
                        .addOnFailureListener {
                            mensaje = "Error al subir archivo"
                            cargando = false
                        }
                }
            ) {
                Text("Subir")
            }
        }

        if (cargando) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }

        if (mensaje.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = mensaje)
        }

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        Text("Imágenes en la Nube:", fontSize = 18.sp)

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(listaImagenes) { url ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    AsyncImage(
                        model = url,
                        contentDescription = "Imagen de Firebase",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        Button(onClick = { navController.popBackStack() }) {
            Text("Volver")
        }
    }
}