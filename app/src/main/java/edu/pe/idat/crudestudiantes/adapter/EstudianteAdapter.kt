package edu.pe.idat.crudestudiantes.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import edu.pe.idat.crudestudiantes.databinding.ItemEstudianteBinding
import edu.pe.idat.crudestudiantes.model.Estudiante
import coil.load

class EstudianteAdapter(
    private var lista: List<Estudiante>,
    private val onEditar: (Estudiante) -> Unit,
    private val onEliminar: (Estudiante) -> Unit
) : RecyclerView.Adapter<EstudianteAdapter.EstudianteViewHolder>() {

    // El ViewHolder guarda las referencias a las vistas de UNA fila
    inner class EstudianteViewHolder(val binding: ItemEstudianteBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Crea una fila nueva (infla el item_estudiante.xml)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EstudianteViewHolder {
        val binding = ItemEstudianteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EstudianteViewHolder(binding)
    }

    // Llena una fila con los datos del estudiante en esa posición
    override fun onBindViewHolder(holder: EstudianteViewHolder, position: Int) {
        val estudiante = lista[position]
        with(holder.binding) {
            tvNombreCompleto.text = "${estudiante.nombres} ${estudiante.apellidos}"
            tvCodigo.text = "Código: ${estudiante.codigo}"
            tvCarrera.text = "Carrera: ${estudiante.carrera}"
            tvPromedio.text = "Promedio: ${estudiante.promedio}"
            // Carga la foto desde su URL (si no tiene, muestra un ícono por defecto)
            if (estudiante.fotoUrl.isNotEmpty()) {
                ivFotoEstudiante.load(estudiante.fotoUrl)
            } else {
                ivFotoEstudiante.setImageResource(android.R.drawable.ic_menu_myplaces)
            }

            btnEditar.setOnClickListener { onEditar(estudiante) }
            btnEliminar.setOnClickListener { onEliminar(estudiante) }
        }
    }

    // Cuántas filas hay en total
    override fun getItemCount(): Int = lista.size

    // Reemplaza la lista y refresca el RecyclerView
    fun actualizarLista(nuevaLista: List<Estudiante>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}