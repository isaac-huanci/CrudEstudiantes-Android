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
import edu.pe.idat.crudestudiantes.databinding.FragmentLoginBinding
import edu.pe.idat.crudestudiantes.util.Validaciones
import edu.pe.idat.crudestudiantes.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Completa correo y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val errorEmail = Validaciones.validarEmail(email)
            if (errorEmail.isNotEmpty()) {
                binding.tilEmail.error = errorEmail
                return@setOnClickListener
            }
            viewModel.login(email, password)
        }

        binding.tvIrRegistro.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, RegistroFragment())
                .commit()
        }

        binding.etEmail.doAfterTextChanged { binding.tilEmail.error = null }

        observarViewModel()
    }

    private fun observarViewModel() {
        lifecycleScope.launch {
            viewModel.autenticado.collect { ok ->
                if (ok) {
                    viewModel.resetAutenticado()
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, EstudianteFragment())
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
                binding.progressLogin.visibility = if (cargando) View.VISIBLE else View.GONE
                binding.btnLogin.isEnabled = !cargando
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}