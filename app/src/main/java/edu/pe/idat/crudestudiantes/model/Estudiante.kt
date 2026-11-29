package edu.pe.idat.crudestudiantes.model

import com.google.firebase.firestore.DocumentId

data class Estudiante(
    @DocumentId
    var id: String = "",
    var nombres: String = "",
    var apellidos: String = "",
    var codigo: String = "",
    var carrera: String = "",
    var promedio: Double = 0.0,
    var fotoUrl: String = ""
)