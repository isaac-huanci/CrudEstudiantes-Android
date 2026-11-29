package edu.pe.idat.crudestudiantes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.pe.idat.crudestudiantes.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _autenticado = MutableStateFlow(false)
    val autenticado: StateFlow<Boolean> = _autenticado

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    fun registrar(nombres: String, apellidos: String, email: String, password: String) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                repository.registrar(nombres, apellidos, email, password)
                _mensaje.value = "Registro exitoso. Ahora inicia sesión."
                _autenticado.value = true
            } catch (e: Exception) {
                _mensaje.value = "Error al registrar: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                repository.login(email, password)
                _mensaje.value = "Bienvenido"
                _autenticado.value = true
            } catch (e: Exception) {
                _mensaje.value = "Error al iniciar sesión: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun logout() {
        repository.logout()
        _autenticado.value = false
    }

    fun haySesionActiva(): Boolean {
        return repository.usuarioActual() != null
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun resetAutenticado() {
        _autenticado.value = false
    }
}