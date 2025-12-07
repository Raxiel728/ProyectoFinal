package com.example.proyectotec.ui.theme.firebase

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

object FirebaseStorageManager {

    private val storage = FirebaseStorage.getInstance()
    private val storageRef = storage.reference

    fun subirImagen(
        uri: Uri,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val nombre = "imagenes/${UUID.randomUUID()}.jpg"
        val imagenRef = storageRef.child(nombre)

        imagenRef.putFile(uri)
            .addOnSuccessListener {
                imagenRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    onSuccess(downloadUri.toString())
                }
            }
            .addOnFailureListener {
                onError(it.message ?: "Error al subir imagen")
            }
    }
}
