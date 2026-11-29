package edu.pe.idat.crudestudiantes.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import edu.pe.idat.crudestudiantes.model.Usuario
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // REGISTRO -> crea el usuario en Auth y guarda su perfil en Firestore
    suspend fun registrar(nombres: String, apellidos: String, email: String, password: String) {
        // 1. Crea la cuenta en Firebase Authentication
        val resultado = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = resultado.user?.uid ?: ""

        // 2. Guarda el perfil del usuario en la colección "usuarios"
        val usuario = Usuario(
            uid = uid,
            nombres = nombres,
            apellidos = apellidos,
            email = email
        )
        db.collection("usuarios").document(uid).set(usuario).await()
    }

    // LOGIN
    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    // LOGOUT
    fun logout() {
        auth.signOut()
    }

    // Usuario logueado actual (null si no hay sesión)
    fun usuarioActual(): FirebaseUser? {
        return auth.currentUser
    }
}