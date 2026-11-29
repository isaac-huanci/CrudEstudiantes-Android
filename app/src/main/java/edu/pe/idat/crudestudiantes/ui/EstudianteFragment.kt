package edu.pe.idat.crudestudiantes.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import edu.pe.idat.crudestudiantes.R
import edu.pe.idat.crudestudiantes.adapter.EstudianteAdapter
import edu.pe.idat.crudestudiantes.databinding.FragmentEstudianteBinding
import edu.pe.idat.crudestudiantes.model.Estudiante
import edu.pe.idat.crudestudiantes.util.Validaciones
import edu.pe.idat.crudestudiantes.viewmodel.AuthViewModel
import edu.pe.idat.crudestudiantes.viewmodel.EstudianteViewModel
import kotlinx.coroutines.launch

class EstudianteFragment : Fragment() {

    private var _binding: FragmentEstudianteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EstudianteViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var adapter: EstudianteAdapter

    private var estudianteEnEdicion: Estudiante? = null

    private var fotoSeleccionada: Uri? = null

    private val seleccionarImagen = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            fotoSeleccionada = uri
            binding.ivFotoPreview.setImageURI(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEstudianteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarRecyclerView()
        configurarBotones()
        configurarValidaciones()
        observarViewModel()
    }

    private fun configurarValidaciones() {
        binding.etNombres.doAfterTextChanged {
            binding.tilNombres.error = Validaciones.validarNombre(it.toString().trim(), "El nombre")
                .ifEmpty { null }
        }
        binding.etApellidos.doAfterTextChanged {
            binding.tilApellidos.error = Validaciones.validarNombre(it.toString().trim(), "El apellido")
                .ifEmpty { null }
        }
        binding.etCodigo.doAfterTextChanged {
            binding.tilCodigo.error = Validaciones.validarCodigo(it.toString().trim()).ifEmpty { null }
        }
        binding.etCarrera.doAfterTextChanged {
            binding.tilCarrera.error = Validaciones.validarCarrera(it.toString().trim()).ifEmpty { null }
        }
        binding.etPromedio.doAfterTextChanged {
            binding.tilPromedio.error = Validaciones.validarPromedio(it.toString().trim()).ifEmpty { null }
        }
    }

    private fun formularioValido(nombres: String, apellidos: String, codigo: String, carrera: String, promedioTexto: String): Boolean {
        val errorNombres = Validaciones.validarNombre(nombres, "El nombre")
        val errorApellidos = Validaciones.validarNombre(apellidos, "El apellido")
        val errorCodigo = Validaciones.validarCodigo(codigo)
        val errorCarrera = Validaciones.validarCarrera(carrera)
        val errorPromedio = Validaciones.validarPromedio(promedioTexto)

        binding.tilNombres.error = errorNombres.ifEmpty { null }
        binding.tilApellidos.error = errorApellidos.ifEmpty { null }
        binding.tilCodigo.error = errorCodigo.ifEmpty { null }
        binding.tilCarrera.error = errorCarrera.ifEmpty { null }
        binding.tilPromedio.error = errorPromedio.ifEmpty { null }

        if (errorNombres.isNotEmpty() || errorApellidos.isNotEmpty() || errorCodigo.isNotEmpty() ||
            errorCarrera.isNotEmpty() || errorPromedio.isNotEmpty()
        ) return false

        val yaExiste = viewModel.estudiantes.value.any {
            it.codigo.equals(codigo, ignoreCase = true) && it.id != (estudianteEnEdicion?.id ?: "")
        }
        if (yaExiste) {
            binding.tilCodigo.error = "Ya existe un estudiante con este código"
            return false
        }

        return true
    }

    private fun configurarRecyclerView() {
        adapter = EstudianteAdapter(
            lista = emptyList(),
            onEditar = { estudiante -> cargarEnFormulario(estudiante) },
            onEliminar = { estudiante -> confirmarEliminar(estudiante) }
        )
        binding.rvEstudiantes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEstudiantes.adapter = adapter
    }

    private fun confirmarEliminar(estudiante: Estudiante) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("¿Eliminar estudiante?")
            .setMessage("Se eliminará a ${estudiante.nombres} ${estudiante.apellidos} de forma permanente. Esta acción no se puede deshacer.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminar(estudiante.id)
            }
            .show()
    }

    private fun configurarBotones() {
        binding.btnGuardar.setOnClickListener { guardar() }
        binding.btnLimpiar.setOnClickListener { limpiarFormulario() }

        binding.btnSeleccionarFoto.setOnClickListener {
            seleccionarImagen.launch("image/*")
        }

        binding.btnCerrarSesion.setOnClickListener {
            authViewModel.logout()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, LoginFragment())
                .commit()
        }
    }

    private fun observarViewModel() {
        lifecycleScope.launch {
            viewModel.estudiantes.collect { lista ->
                adapter.actualizarLista(lista)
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
                binding.btnGuardar.isEnabled = !cargando
                binding.btnGuardar.text = if (cargando) "Guardando..." else
                    if (estudianteEnEdicion == null) "Guardar" else "Actualizar"
            }
        }
    }

    private fun guardar() {
        val nombres = binding.etNombres.text.toString().trim()
        val apellidos = binding.etApellidos.text.toString().trim()
        val codigo = binding.etCodigo.text.toString().trim()
        val carrera = binding.etCarrera.text.toString().trim()
        val promedioTexto = binding.etPromedio.text.toString().trim()

        if (!formularioValido(nombres, apellidos, codigo, carrera, promedioTexto)) return

        val promedio = promedioTexto.toDoubleOrNull() ?: 0.0

        val estudiante = Estudiante(
            id = estudianteEnEdicion?.id ?: "",
            nombres = nombres,
            apellidos = apellidos,
            codigo = codigo,
            carrera = carrera,
            promedio = promedio,
            fotoUrl = estudianteEnEdicion?.fotoUrl ?: ""
        )

        if (estudianteEnEdicion == null) {
            viewModel.crear(estudiante, fotoSeleccionada)
        } else {
            viewModel.actualizar(estudiante, fotoSeleccionada)
        }

        limpiarFormulario()
    }

    private fun cargarEnFormulario(estudiante: Estudiante) {
        estudianteEnEdicion = estudiante
        binding.etNombres.setText(estudiante.nombres)
        binding.etApellidos.setText(estudiante.apellidos)
        binding.etCodigo.setText(estudiante.codigo)
        binding.etCarrera.setText(estudiante.carrera)
        binding.etPromedio.setText(estudiante.promedio.toString())
        binding.tilNombres.error = null
        binding.tilApellidos.error = null
        binding.tilCodigo.error = null
        binding.tilCarrera.error = null
        binding.tilPromedio.error = null
        binding.btnGuardar.text = "Actualizar"
        fotoSeleccionada = null
        binding.ivFotoPreview.setImageResource(android.R.drawable.ic_menu_camera)
    }

    private fun limpiarFormulario() {
        estudianteEnEdicion = null
        binding.etNombres.text?.clear()
        binding.etApellidos.text?.clear()
        binding.etCodigo.text?.clear()
        binding.etCarrera.text?.clear()
        binding.etPromedio.text?.clear()
        binding.tilNombres.error = null
        binding.tilApellidos.error = null
        binding.tilCodigo.error = null
        binding.tilCarrera.error = null
        binding.tilPromedio.error = null
        binding.btnGuardar.text = "Guardar"
        fotoSeleccionada = null
        binding.ivFotoPreview.setImageResource(android.R.drawable.ic_menu_camera)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}