package com.example.proyectotec.ui.theme.home

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
@Composable
fun HomeScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()

    val user = FirebaseAuth.getInstance().currentUser
    val email = user?.email ?: "Correo no disponible"

    Text(text = "Bienvenido: $email")


    Column {

        Button(onClick = {
            auth.signOut()

            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        }) {
            Text("Cerrar sesión")
        }

    }
}

