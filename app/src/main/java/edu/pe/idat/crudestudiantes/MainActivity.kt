package edu.pe.idat.crudestudiantes

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import edu.pe.idat.crudestudiantes.repository.AuthRepository
import edu.pe.idat.crudestudiantes.ui.EstudianteFragment
import edu.pe.idat.crudestudiantes.ui.LoginFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Solo la primera vez que se abre la app
        if (savedInstanceState == null) {
            // ¿Ya hay una sesión activa?
            val haySesion = AuthRepository().usuarioActual() != null

            // Si hay sesión -> va directo al CRUD. Si no -> muestra el Login
            val fragmentInicial = if (haySesion) EstudianteFragment() else LoginFragment()

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragmentInicial)
                .commit()
        }
    }
}