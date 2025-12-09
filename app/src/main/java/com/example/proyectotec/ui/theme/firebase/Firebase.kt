package com.example.proyectotec.ui.theme.firebase

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

import android.content.Context
import android.graphics.Bitmap
import androidx.core.net.toUri
import java.io.File
import java.io.FileOutputStream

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

    fun guardarImagenTemporal(context: Context, bitmap: Bitmap): Uri {
        val file = File(context.cacheDir, "foto_${System.currentTimeMillis()}.jpg")
        val out = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        out.flush()
        out.close()
        return file.toUri()
    }
}


