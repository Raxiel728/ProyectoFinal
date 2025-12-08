package com.example.proyectotec.ui.theme.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.* // Importante para remember y mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.example.proyectotec.R

// Definimos el color de marca "GreenWheels"
val GreenPrimary = Color(0xFF2E7D32)
val GreenLight = Color(0xFFA5D6A7)

@Composable
fun HomeScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val nombreUsuario = user?.displayName ?: "Ciclista"

    // Variable para controlar el menú
    var mostrarMenu by remember { mutableStateOf(false) }

    // Scroll por si la pantalla es pequeña
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)) // Fondo gris muy claro
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        // 1. HEADER: Saludo, Logo y Perfil
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Lado Izquierdo: Logo y Textos
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo GreenWheels",
                    modifier = Modifier
                        .size(60.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(text = "GreenWheels", fontSize = 14.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Hola, $nombreUsuario",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "¿Listo para rodar?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            // Lado Derecho: Icono con Menú Desplegable
            Box {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Perfil",
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(8.dp)
                        .clickable { mostrarMenu = true }, // Al clic, abre menú
                    tint = GreenPrimary
                )

                // Menú Desplegable
                DropdownMenu(
                    expanded = mostrarMenu,
                    onDismissRequest = { mostrarMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Cerrar Sesión") },
                        leadingIcon = {
                            Icon(Icons.Default.ExitToApp, contentDescription = null)
                        },
                        onClick = {
                            mostrarMenu = false
                            // Lógica de salida
                            auth.signOut()
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. TARJETA PRINCIPAL (MAPA)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clickable { navController.navigate("mapa") },
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(GreenPrimary, GreenLight)
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBike,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Buscar Bicicleta",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ver mapa de disponibilidad",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }

                // Decoración flecha
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(20.dp)
                        .size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3. GRID DE ACCIONES SECUNDARIAS
        Text("Accesos Rápidos", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            // Botón Historial
            QuickActionCard(
                title = "Mis Viajes",
                icon = Icons.Outlined.History,
                color = Color(0xFFE3F2FD),
                iconColor = Color(0xFF1565C0),
                onClick = { /* TODO: Navegar a historial */ }
            )

            // Botón Reportar
            QuickActionCard(
                title = "Reportar",
                icon = Icons.Default.CameraAlt,
                color = Color(0xFFFFEBEE),
                iconColor = Color(0xFFC62828),
                onClick = { navController.navigate("media") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. ESTADO DEL SISTEMA
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Consejo de seguridad", fontWeight = FontWeight.Bold)
                    Text(
                        "Revisa los frenos antes de iniciar tu viaje.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }

    }
}

// Componente auxiliar
@Composable
fun RowScope.QuickActionCard(
    title: String,
    icon: ImageVector,
    color: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .weight(1f)
            .height(120.dp)
            .padding(4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontWeight = FontWeight.Medium, color = iconColor)
        }
    }
}