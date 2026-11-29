package edu.pe.idat.crudestudiantes.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.pe.idat.crudestudiantes.model.Estudiante
import edu.pe.idat.crudestudiantes.repository.EstudianteRepository
import edu.pe.idat.crudestudiantes.repository.StorageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EstudianteViewModel : ViewModel() {

    private val repository = EstudianteRepository()
    private val storageRepository = StorageRepository()

    private val _estudiantes = MutableStateFlow<List<Estudiante>>(emptyList())
    val estudiantes: StateFlow<List<Estudiante>> = _estudiantes

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    // Estado: indica si está subiendo/guardando (para mostrar un progreso)
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    init {
        listar()
    }

    fun listar() {
        viewModelScope.launch {
            try {
                _estudiantes.value = repository.listar()
            } catch (e: Exception) {
                _mensaje.value = "Error al listar: ${e.message}"
            }
        }
    }

    // Crea un estudiante. Si viene una foto (imagenUri != null), primero la sube.
    fun crear(estudiante: Estudiante, imagenUri: Uri?) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                // Si el usuario eligió una foto, la subimos y obtenemos su URL
                if (imagenUri != null) {
                    estudiante.fotoUrl = storageRepository.subirFoto(imagenUri)
                }
                repository.crear(estudiante)
                _mensaje.value = "Estudiante registrado correctamente"
                listar()
            } catch (e: Exception) {
                _mensaje.value = "Error al registrar: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    // Actualiza un estudiante. Si viene una foto nueva, la sube; si no, conserva la anterior.
    fun actualizar(estudiante: Estudiante, imagenUri: Uri?) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                if (imagenUri != null) {
                    estudiante.fotoUrl = storageRepository.subirFoto(imagenUri)
                }
                repository.actualizar(estudiante)
                _mensaje.value = "Estudiante actualizado correctamente"
                listar()
            } catch (e: Exception) {
                _mensaje.value = "Error al actualizar: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun eliminar(id: String) {
        viewModelScope.launch {
            try {
                repository.eliminar(id)
                _mensaje.value = "Estudiante eliminado correctamente"
                listar()
            } catch (e: Exception) {
                _mensaje.value = "Error al eliminar: ${e.message}"
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}