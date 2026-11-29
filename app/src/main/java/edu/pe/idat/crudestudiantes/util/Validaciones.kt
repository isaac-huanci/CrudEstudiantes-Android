package edu.pe.idat.crudestudiantes.util

object Validaciones {

    fun validarNombre(valor: String, campo: String = "Este campo"): String {
        if (valor.isEmpty()) return "$campo es requerido"
        if (!Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$").matches(valor)) return "$campo solo debe contener letras"
        if (valor.trim().length < 2) return "$campo debe tener al menos 2 caracteres"
        return ""
    }

    fun validarCodigo(valor: String): String {
        if (valor.isEmpty()) return "El código es requerido"
        if (!Regex("^[a-zA-Z0-9-]+$").matches(valor)) return "El código solo debe contener letras, números o guiones"
        if (valor.length < 3) return "El código debe tener al menos 3 caracteres"
        return ""
    }

    fun validarCarrera(valor: String): String {
        if (valor.isEmpty()) return "La carrera es requerida"
        if (valor.trim().length < 3) return "La carrera debe tener al menos 3 caracteres"
        return ""
    }

    fun validarPromedio(valor: String): String {
        if (valor.isEmpty()) return "El promedio es requerido"
        val numero = valor.toDoubleOrNull() ?: return "Ingresa un número válido"
        if (numero < 0 || numero > 20) return "El promedio debe estar entre 0 y 20"
        return ""
    }

    fun validarEmail(valor: String): String {
        if (valor.isEmpty()) return "El email es requerido"
        if (!Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(valor)) return "Ingresa un email válido (ej: nombre@dominio.com)"
        return ""
    }

    fun validarPassword(valor: String): String {
        if (valor.isEmpty()) return "La contraseña es requerida"
        if (valor.length < 6) return "La contraseña debe tener al menos 6 caracteres"
        return ""
    }
}