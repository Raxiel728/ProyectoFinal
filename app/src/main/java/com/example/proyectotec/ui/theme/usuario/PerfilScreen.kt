package com.example.proyectotec.ui.theme.usuario

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference
    val user = auth.currentUser
    val uid = user?.uid

    // Colores
    val GreenPrimary = Color(0xFF2E7D32)
    val RedDanger = Color(0xFFC62828)

    // Estados de Datos
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    // Estados de UI
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) } // Cargando al guardar
    var mensaje by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) } // Alerta borrar cuenta

    // --- LEER DATOS ---
    LaunchedEffect(Unit) {
        if (uid != null) {
            database.child("usuarios").child(uid).get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    nombre = snapshot.child("nombre").value.toString()
                    email = snapshot.child("email").value.toString()
                    // Si el teléfono no existe, ponemos vacío
                    telefono = snapshot.child("telefono").value?.toString() ?: ""
                }
                isLoading = false
            }.addOnFailureListener {
                mensaje = "Error al cargar perfil"
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        }
    ) { paddingValues ->

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GreenPrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // --- AVATAR  ---
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(GreenPrimary.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = GreenPrimary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(email, color = Color.Gray, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(24.dp))

                // --- FORMULARIO ---

                // Campo Nombre
                ProfileTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = "Nombre Completo",
                    icon = Icons.Default.Person
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Campo Teléfono Nuevo dato para el Update
                ProfileTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = "Teléfono",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Campo Email (Solo lectura)
                OutlinedTextField(
                    value = email,
                    onValueChange = {},
                    label = { Text("Correo Electrónico") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false, // No editable
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledBorderColor = Color.Gray,
                        disabledLabelColor = Color.Gray
                    )
                )
                Text("El correo no se puede cambiar.", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.align(Alignment.Start))

                Spacer(modifier = Modifier.height(32.dp))

                // --- ACTUALIZAR DATOS ---
                Button(
                    onClick = {
                        isSaving = true
                        if (uid != null) {
                            val updates = mapOf<String, Any>(
                                "nombre" to nombre,
                                "telefono" to telefono
                            )

                            database.child("usuarios").child(uid).updateChildren(updates)
                                .addOnSuccessListener {
                                    isSaving = false
                                    mensaje = "¡Perfil actualizado correctamente!"
                                }
                                .addOnFailureListener {
                                    isSaving = false
                                    mensaje = "Error al guardar: ${it.message}"
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    enabled = !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Guardar Cambios")
                    }
                }

                if (mensaje.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(mensaje, color = if(mensaje.contains("Error")) Color.Red else GreenPrimary)
                }

                Spacer(modifier = Modifier.height(40.dp))
                Divider()
                Spacer(modifier = Modifier.height(24.dp))

                // ---  ELIMINAR CUENTA---
                TextButton(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = RedDanger)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Eliminar mi cuenta")
                }
            }
        }

        // --- DIÁLOGO DE CONFIRMACIÓN  ---
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("¿Eliminar cuenta?") },
                text = { Text("Esta acción borrará tus datos y no se puede deshacer. ¿Estás seguro?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            // Lógica de borrado
                            if (uid != null) {
                                // 1. Borrar datos de Realtime DB
                                database.child("usuarios").child(uid).removeValue()

                                // 2. Borrar usuario de Auth
                                user?.delete()?.addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        // 3. Volver al Login
                                        navController.navigate("login") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    } else {
                                        mensaje = "Error: Necesitas iniciar sesión nuevamente para borrar la cuenta."
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = RedDanger)
                    ) {
                        Text("Sí, eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

// Componente auxiliar para campos de texto limpios
@Composable
fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(10.dp)
    )
}