package edu.pe.idat.crudestudiantes.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import edu.pe.idat.crudestudiantes.R
import edu.pe.idat.crudestudiantes.databinding.FragmentRegistroBinding
import edu.pe.idat.crudestudiantes.util.Validaciones
import edu.pe.idat.crudestudiantes.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class RegistroFragment : Fragment() {

    private var _binding: FragmentRegistroBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRegistrar.setOnClickListener {
            val nombres = binding.etNombresReg.text.toString().trim()
            val apellidos = binding.etApellidosReg.text.toString().trim()
            val email = binding.etEmailReg.text.toString().trim()
            val password = binding.etPasswordReg.text.toString().trim()

            if (formularioValido(nombres, apellidos, email, password)) {
                viewModel.registrar(nombres, apellidos, email, password)
            }
        }

        binding.tvIrLogin.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, LoginFragment())
                .commit()
        }

        configurarValidaciones()
        observarViewModel()
    }

    private fun configurarValidaciones() {
        binding.etNombresReg.doAfterTextChanged {
            binding.tilNombresReg.error = Validaciones.validarNombre(it.toString().trim(), "El nombre")
                .ifEmpty { null }
        }
        binding.etApellidosReg.doAfterTextChanged {
            binding.tilApellidosReg.error = Validaciones.validarNombre(it.toString().trim(), "El apellido")
                .ifEmpty { null }
        }
        binding.etEmailReg.doAfterTextChanged {
            binding.tilEmailReg.error = Validaciones.validarEmail(it.toString().trim()).ifEmpty { null }
        }
        binding.etPasswordReg.doAfterTextChanged {
            binding.tilPasswordReg.error = Validaciones.validarPassword(it.toString().trim()).ifEmpty { null }
        }
    }

    private fun formularioValido(nombres: String, apellidos: String, email: String, password: String): Boolean {
        val errorNombres = Validaciones.validarNombre(nombres, "El nombre")
        val errorApellidos = Validaciones.validarNombre(apellidos, "El apellido")
        val errorEmail = Validaciones.validarEmail(email)
        val errorPassword = Validaciones.validarPassword(password)

        binding.tilNombresReg.error = errorNombres.ifEmpty { null }
        binding.tilApellidosReg.error = errorApellidos.ifEmpty { null }
        binding.tilEmailReg.error = errorEmail.ifEmpty { null }
        binding.tilPasswordReg.error = errorPassword.ifEmpty { null }

        return errorNombres.isEmpty() && errorApellidos.isEmpty() &&
                errorEmail.isEmpty() && errorPassword.isEmpty()
    }

    private fun observarViewModel() {
        lifecycleScope.launch {
            viewModel.autenticado.collect { ok ->
                if (ok) {
                    viewModel.resetAutenticado()
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, LoginFragment())
                        .commit()
                }
            }
        }
        lifecycleScope.launch {
            viewModel.mensaje.collect { msg ->
                if (msg != null) {
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    viewModel.limpiarMensaje()
                }
            }
        }
        lifecycleScope.launch {
            viewModel.cargando.collect { cargando ->
                binding.progressRegistro.visibility = if (cargando) View.VISIBLE else View.GONE
                binding.btnRegistrar.isEnabled = !cargando
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}