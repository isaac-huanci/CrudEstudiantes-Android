package edu.pe.idat.crudestudiantes.repository

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StorageRepository {

    // Referencia a Cloud Storage
    private val storage = FirebaseStorage.getInstance()

    // Sube una imagen y devuelve su URL de descarga
    suspend fun subirFoto(imagenUri: Uri): String {
        // Genera un nombre único para el archivo (evita que se sobrescriban)
        val nombreArchivo = "estudiantes/${UUID.randomUUID()}.jpg"

        // Referencia al lugar donde se guardará dentro del bucket
        val referencia = storage.reference.child(nombreArchivo)

        // Sube el archivo
        referencia.putFile(imagenUri).await()

        // Obtiene la URL pública de descarga y la devuelve
        return referencia.downloadUrl.await().toString()
    }
}