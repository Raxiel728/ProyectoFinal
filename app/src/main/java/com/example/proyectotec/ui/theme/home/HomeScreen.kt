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
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import kotlinx.coroutines.launch

// Definimos el color de marca "GreenWheels"
val GreenPrimary = Color(0xFF2E7D32)
val GreenLight = Color(0xFFA5D6A7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val nombreUsuario = user?.displayName ?: "Ciclista"
    val emailUsuario = user?.email ?: ""

    // Estado para el Menú Lateral (Drawer)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // --- 1. ESTRUCTURA DEL MENÚ LATERAL ---
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(GreenPrimary),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(nombreUsuario, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(emailUsuario, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Opción: Historial
                NavigationDrawerItem(
                    icon = { Icon(Icons.Outlined.History, contentDescription = null) },
                    label = { Text("Historial de Viajes") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        // Navegar a la pantalla de historial (debes crearla o definir la ruta)
                        // navController.navigate("historial")
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Divider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp))

                // Opción: Cerrar Sesión
                NavigationDrawerItem(
                    icon = { Icon(Icons.Outlined.Logout, contentDescription = null, tint = Color.Red) },
                    label = { Text("Cerrar Sesión", color = Color.Red) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        auth.signOut()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        // --- 2. CONTENIDO PRINCIPAL
        Scaffold(
            // BOTÓN FLOTANTE PARA RENTAR
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate("rent_bike") },
                    containerColor = GreenPrimary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                    text = { Text("Rentar Bici") }
                )
            }
        ) { paddingValues ->

            // Scroll por si la pantalla es pequeña
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5)) // Fondo gris muy claro
                    .padding(paddingValues) // Padding del Scaffold
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                // 3. HEADER: Saludo y Perfil
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Lado Izquierdo: Logo y Textos
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Si no esta el recurso R.drawable.logo, usa un Icono temporal
                        //Image(painter = painterResource(id = R.drawable.logo), ...)
                        Icon(
                            imageVector = Icons.Default.PedalBike,
                            contentDescription = "Logo",
                            tint = GreenPrimary,
                            modifier = Modifier.size(40.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(text = "GreenWheels", fontSize = 14.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Hola, $nombreUsuario",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Lado Derecho: Icono Perfil
                    IconButton(
                        onClick = {
                            scope.launch { drawerState.open() }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Abrir Menu",
                            modifier = Modifier
                                .size(45.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(8.dp),
                            tint = GreenPrimary
                        )
                    }
                }

                Text(
                    text = "¿Listo para rodar?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 4. TARJETA PRINCIPAL (MAPA)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clickable { navController.navigate("mapa") }, // Navegar al mapa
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
                                imageVector = Icons.Default.Map,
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

                // 5. GRID DE ACCIONES SECUNDARIAS
                Text("Accesos Rápidos", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    // Botón Historial aqune es Redundante con el menú, pero útil acceso rápido
                    QuickActionCard(
                        title = "Mis Viajes",
                        icon = Icons.Outlined.History,
                        color = Color(0xFFE3F2FD),
                        iconColor = Color(0xFF1565C0),
                        onClick = {
                            // Navegar al historial
                            // navController.navigate("historial")
                        }
                    )

                    // Botón Reportar
                    QuickActionCard(
                        title = "Reportar",
                        icon = Icons.Default.Build, // Cambié CameraAlt por Build para que coincida con el icono
                        color = Color(0xFFFFEBEE),
                        iconColor = Color(0xFFC62828),
                        onClick = { navController.navigate("media") }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Espacio extra al final para que el botón flotante no tape contenido
                Spacer(modifier = Modifier.height(80.dp))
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