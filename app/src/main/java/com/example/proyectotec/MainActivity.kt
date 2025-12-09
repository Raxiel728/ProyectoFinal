package com.example.proyectotec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyectotec.ui.theme.ProyectoTecTheme
import com.example.proyectotec.ui.theme.home.HomeScreen
import com.example.proyectotec.ui.theme.login.LoginScreen
import com.example.proyectotec.ui.theme.map.MapScreen
import com.example.proyectotec.ui.theme.map.PrepararViajeScreen
import com.example.proyectotec.ui.theme.media.MediaScreen
import com.example.proyectotec.ui.theme.register.RegisterScreen
import com.example.proyectotec.ui.theme.map.HistoryScreen
import com.example.proyectotec.ui.theme.map.FinalizarViaje
import com.example.proyectotec.ui.theme.media.ReporteScreen
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

import com.example.proyectotec.ui.theme.map.ViajeCompletadoScreen
import com.example.proyectotec.ui.theme.home.BuscarBiciScreen



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar Firebase
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        setContent {
            ProyectoTecTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "loading") {

                    composable("loading") {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }

                        // Lógica de decisión automática
                        LaunchedEffect(Unit) {
                            val user = FirebaseAuth.getInstance().currentUser
                            if (user != null) {
                                // Si hay usuario -> Home
                                navController.navigate("home") {
                                    popUpTo("loading") { inclusive = true } // Borra carga del historial
                                }
                            } else {
                                // Si no hay usuario -> Login
                                navController.navigate("login") {
                                    popUpTo("loading") { inclusive = true }
                                }
                            }
                        }
                    }
                    composable("register") {
                        RegisterScreen(navController)
                    }
                    // 2. LOGIN
                    composable("login") {
                        LoginScreen(navController)
                    }

                    // 3. HOME
                    composable("home") {
                        HomeScreen(navController)
                    }

                    // 4. MAPA
                    composable("mapa") {
                        MapScreen(navController)
                    }

                    // 5. MEDIA
                    composable("media") {
                        MediaScreen(navController)
                    }
                    composable("historial") {
                        HistoryScreen(navController)
                    }
                    composable("reporte") {
                        ReporteScreen(navController)
                    }

                    composable(
                        route = "finalizar_viaje/{distancia}/{velocidad}/{co2}"
                    ) { backStackEntry ->

                        val distancia = backStackEntry.arguments?.getString("distancia")?.toDoubleOrNull() ?: 0.0
                        val velocidad = backStackEntry.arguments?.getString("velocidad")?.toDoubleOrNull() ?: 0.0
                        val co2 = backStackEntry.arguments?.getString("co2")?.toDoubleOrNull() ?: 0.0

                        FinalizarViaje(
                            navController = navController,
                            distanciaTotal = distancia,
                            velocidadPromedio = velocidad,
                            co2Ahorrado = co2
                        )
                    }
                    composable(
                        route = "viaje_completado/{distancia}/{duracion}/{costo}/{co2}",
                        arguments = listOf(
                            navArgument("distancia") { type = NavType.StringType },
                            navArgument("duracion") { type = NavType.StringType },
                            navArgument("costo") { type = NavType.StringType },
                            navArgument("co2") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->

                        val distancia = backStackEntry.arguments?.getString("distancia")?.toDoubleOrNull() ?: 0.0
                        val duracion = backStackEntry.arguments?.getString("duracion")?.toIntOrNull() ?: 0
                        val costo = backStackEntry.arguments?.getString("costo")?.toDoubleOrNull() ?: 0.0
                        val co2 = backStackEntry.arguments?.getString("co2")?.toDoubleOrNull() ?: 0.0

                        ViajeCompletadoScreen(
                            navController = navController,
                            distancia = distancia,
                            duracion = duracion,
                            costo = costo,
                            co2 = co2
                        )
                    }
                    // 6. PREPARAR VIAJE
                    composable(
                        route = "preparar_viaje/{codigoBici}",
                        arguments = listOf(navArgument("codigoBici") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val codigo = backStackEntry.arguments?.getString("codigoBici") ?: ""
                        PrepararViajeScreen(navController, codigo)
                    }

                    composable("buscar_bici") {
                        BuscarBiciScreen(navController)
                    }
                }
            }
        }
    }
}


/*
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ProyectoTecTheme {
        Greeting("Android")
    }
}*/