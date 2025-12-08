package com.example.proyectotec.ui.theme.map

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.maps.android.compose.*

@Composable
fun PrepararViajeScreen(navController: NavController, codigoBici: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Reserva de Bici: $codigoBici", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(20.dp))

        Text("Paso 1: Revisa el estado de la bici")
        Text("Paso 2: Toma una foto como evidencia")

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { /* Abrir cámara */ }) {
            Text("Tomar Foto Inicial")
        }
    }
}