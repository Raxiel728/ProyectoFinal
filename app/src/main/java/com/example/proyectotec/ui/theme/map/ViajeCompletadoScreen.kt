package com.example.proyectotec.ui.theme.map

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun ViajeCompletadoScreen(
    navController: NavController,
    distancia: Double,
    duracion: Int,
    costo: Double,
    co2: Double
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "🚲 ¡Viaje completado!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Distancia: ${"%.2f".format(distancia)} km", fontSize = 18.sp)
        Text("Duración: $duracion min", fontSize = 18.sp)
        Text("CO₂ ahorrado: ${"%.2f".format(co2)} g", fontSize = 18.sp)
        Text("Costo final: ${"%.2f".format(costo)} MXN", fontSize = 18.sp)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = {
            navController.navigate("home") {
                popUpTo("home") { inclusive = true }
            }
        }) {
            Text("Volver al inicio")
        }
    }
}