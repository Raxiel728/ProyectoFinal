package com.example.proyectotec.ui.theme.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.History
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 1. MODELO DE DATOS 
data class Viaje(
    val id: String = "",
    val biciId: String = "",
    val fecha: Long = 0,
    val duracionMin: Int = 0,
    val costo: Double = 0.0,
    val distanciaKm: Double = 0.0,
    val velocidadKmh: Double = 0.0,
    val co2: Double = 0.0,
    val estado: String = "Finalizado"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference

    // Estados
    var listaViajes by remember { mutableStateOf<List<Viaje>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    val GreenPrimary = Color(0xFF2E7D32)

    LaunchedEffect(Unit) {
        if (userId != null) {
            val historyRef = database.child("usuarios").child(userId).child("historial")

            historyRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val viajesTemp = mutableListOf<Viaje>()

                    for (child in snapshot.children) {
                        val biciId = child.child("biciId").value.toString()
                        val fecha = child.child("fecha").value.toString().toLongOrNull() ?: 0L
                        val duracion = child.child("duracionMin").value.toString().toIntOrNull() ?: 0
                        val costo = child.child("costo").value.toString().toDoubleOrNull() ?: 0.0
                        // Leemos el estado, si no existe asumimos Finalizado
                        val estado = child.child("estado").value.toString().ifBlank { "Finalizado" }
                        val distancia = child.child("distancia_km").value.toString().toDoubleOrNull() ?: 0.0
                        val velocidad = child.child("velocidad_kmh").value.toString().toDoubleOrNull() ?: 0.0
                        val co2 = child.child("co2").value.toString().toDoubleOrNull() ?: 0.0

                        viajesTemp.add(
                            Viaje(
                                id = child.key ?: "",
                                biciId = biciId,
                                fecha = fecha,
                                duracionMin = duracion,
                                costo = costo,
                                distanciaKm = distancia,
                                velocidadKmh = velocidad,
                                co2 = co2,
                                estado = estado
                            )
                        )
                    }

                    // ORDENAMIENTO:
                    // 1. Primero los "en curso"
                    // 2. Luego por fecha (los más recientes primero)
                    listaViajes = viajesTemp.sortedWith(
                        compareByDescending<Viaje> { it.estado == "en curso" }
                            .thenByDescending { it.fecha }
                    )

                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    errorMessage = "Error: ${error.message}"
                    isLoading = false
                }
            })
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Viajes", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = GreenPrimary)
            } else if (listaViajes.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.DirectionsBike, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color.Gray)
                    Text("No tienes viajes registrados", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listaViajes) { viaje ->
                        TripCard(viaje, GreenPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun TripCard(viaje: Viaje, primaryColor: Color) {

    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val fechaString = dateFormat.format(Date(viaje.fecha))

    // Determinar si está en curso
    val isEnCurso = viaje.estado == "en curso"

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Fila Superior: Fecha y Estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = fechaString,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )

                // BADGE DE ESTADO
                Surface(
                    color = if (isEnCurso) Color(0xFFE8F5E9) else Color(0xFFEEEEEE),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.wrapContentSize()
                ) {
                    Text(
                        text = if (isEnCurso) "EN CURSO" else "Finalizado",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEnCurso) primaryColor else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Fila Inferior: Detalles
            Row(verticalAlignment = Alignment.CenterVertically) {

                // Icono circular
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(if (isEnCurso) primaryColor else Color.LightGray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBike,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "ID: ${viaje.biciId}", fontWeight = FontWeight.SemiBold)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        // Si está en curso, mostramos "Rodando..."
                        Text(
                            text = if (isEnCurso) "Rodando..." else "${viaje.duracionMin} min",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Distancia: ${"%.2f".format(viaje.distanciaKm)} km",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                Text(
                    text = "Velocidad: ${"%.1f".format(viaje.velocidadKmh)} km/h",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                Text(
                    text = "CO₂: ${"%.1f".format(viaje.co2)} g",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                // Precio
                Text(
                    text = if (isEnCurso) "$ --" else "$${viaje.costo}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = if (isEnCurso) primaryColor else Color.Black
                )
            }
        }
    }
}