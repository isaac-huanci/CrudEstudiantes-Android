package edu.pe.idat.crudestudiantes.repository

import com.google.firebase.firestore.FirebaseFirestore
import edu.pe.idat.crudestudiantes.model.Estudiante
import kotlinx.coroutines.tasks.await

class EstudianteRepository {

    // Referencia a la base de datos Firestore
    private val db = FirebaseFirestore.getInstance()

    // Referencia a la colección "estudiantes"
    // (Firestore la crea automáticamente al insertar el primer documento)
    private val coleccion = db.collection("estudiantes")

    // CREATE -> agrega un nuevo documento con ID automático
    suspend fun crear(estudiante: Estudiante) {
        coleccion.add(estudiante).await()
    }

    // READ -> trae todos los documentos y los convierte a objetos Estudiante
    suspend fun listar(): List<Estudiante> {
        val snapshot = coleccion.get().await()
        return snapshot.toObjects(Estudiante::class.java)
    }

    // UPDATE -> sobrescribe el documento cuyo id coincide
    suspend fun actualizar(estudiante: Estudiante) {
        coleccion.document(estudiante.id).set(estudiante).await()
    }

    // DELETE -> elimina el documento por su id
    suspend fun eliminar(id: String) {
        coleccion.document(id).delete().await()
    }
}