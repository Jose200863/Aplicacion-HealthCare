package com.example.aplicacion_healthcare.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.FormularioExamenActivity
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.adapters.ExamenesAdapter
import com.example.aplicacion_healthcare.data.ExamenesRepository
import com.example.aplicacion_healthcare.models.Examen
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

class ExamenesFragment : Fragment(R.layout.fragment_examenes) {

    private lateinit var repositorio: ExamenesRepository
    private lateinit var adapter: ExamenesAdapter

    private lateinit var etBuscar: TextInputEditText
    private lateinit var chipsFiltro: ChipGroup
    private lateinit var tvCantidad: TextView
    private lateinit var tvVacio: TextView
    private lateinit var rvExamenes: RecyclerView
    private lateinit var fabAgregar: FloatingActionButton

    private var filtroEsNuevo: Boolean? = null

    private val lanzadorFormulario =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
            if (resultado.resultCode == Activity.RESULT_OK) {
                cargarExamenes()
                val mensaje = resultado.data
                    ?.getStringExtra(FormularioExamenActivity.EXTRA_MENSAJE)
                if (!mensaje.isNullOrBlank()) mostrarMensaje(mensaje)
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repositorio = ExamenesRepository(requireContext())

        etBuscar = view.findViewById(R.id.etBuscarExamen)
        chipsFiltro = view.findViewById(R.id.chipsFiltroExamen)
        tvCantidad = view.findViewById(R.id.tvExamenesCantidad)
        tvVacio = view.findViewById(R.id.tvExamenesVacio)
        rvExamenes = view.findViewById(R.id.rvExamenes)
        fabAgregar = view.findViewById(R.id.fabAgregarExamen)

        configurarLista()
        configurarBusqueda()
        configurarChips()

        fabAgregar.setOnClickListener { abrirFormulario(null) }
    }

    override fun onResume() {
        super.onResume()
        cargarExamenes()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) cargarExamenes()
    }

    override fun onDestroyView() {
        if (::repositorio.isInitialized) repositorio.close()
        super.onDestroyView()
    }

    private fun configurarLista() {
        adapter = ExamenesAdapter(
            alEditar = { abrirFormulario(it.id) },
            alEliminar = { confirmarEliminar(it) }
        )

        rvExamenes.layoutManager = GridLayoutManager(
            requireContext(),
            resources.getInteger(R.integer.cirugias_columnas)
        )
        rvExamenes.adapter = adapter
    }

    private fun configurarBusqueda() {
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                cargarExamenes()
            }
        })
    }

    private fun configurarChips() {
        chipsFiltro.removeAllViews()

        agregarChip(getString(R.string.examenes_filtro_todos), null, true)
        agregarChip(getString(R.string.examenes_filtro_nuevos), true, false)
        agregarChip(getString(R.string.examenes_filtro_vistos), false, false)

        chipsFiltro.setOnCheckedStateChangeListener { grupo, ids ->
            val chip = ids.firstOrNull()?.let { grupo.findViewById<Chip>(it) }
            filtroEsNuevo = chip?.tag as? Boolean
            cargarExamenes()
        }
    }

    private fun agregarChip(texto: String, valor: Boolean?, seleccionado: Boolean) {
        val chip = Chip(requireContext()).apply {
            id = View.generateViewId()
            text = texto
            tag = valor
            isCheckable = true
            isChecked = seleccionado
        }
        chipsFiltro.addView(chip)
    }

    private fun cargarExamenes() {
        if (!isAdded) return

        try {
            val texto = etBuscar.text?.toString().orEmpty()
            val lista = repositorio.filtrar(texto, filtroEsNuevo)

            adapter.submitList(lista)
            actualizarEstadoVacio(
                lista.isEmpty(),
                texto.isNotBlank() || filtroEsNuevo != null
            )
            tvCantidad.text = resources.getQuantityString(
                R.plurals.examenes_cantidad,
                lista.size,
                lista.size
            )
        } catch (_: Exception) {
            mostrarMensaje(getString(R.string.examenes_error_cargar))
        }
    }

    private fun actualizarEstadoVacio(vacio: Boolean, hayFiltros: Boolean) {
        rvExamenes.visibility = if (vacio) View.GONE else View.VISIBLE
        tvVacio.visibility = if (vacio) View.VISIBLE else View.GONE
        tvVacio.setText(
            if (hayFiltros) R.string.examenes_sin_resultados else R.string.examenes_vacio
        )
    }

    private fun abrirFormulario(examenId: Int?) {
        val intent = Intent(requireContext(), FormularioExamenActivity::class.java)
        if (examenId != null) {
            intent.putExtra(FormularioExamenActivity.EXTRA_ID, examenId)
        }
        lanzadorFormulario.launch(intent)
    }

    private fun confirmarEliminar(examen: Examen) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.examenes_eliminar_titulo)
            .setMessage(getString(R.string.examenes_eliminar_mensaje, examen.nombre))
            .setNegativeButton(R.string.examenes_cancelar, null)
            .setPositiveButton(R.string.examenes_eliminar) { _, _ -> eliminar(examen) }
            .show()
    }

    private fun eliminar(examen: Examen) {
        val filas = try {
            repositorio.eliminar(examen.id)
        } catch (_: Exception) {
            0
        }

        if (filas > 0) {
            cargarExamenes()
            mostrarMensaje(getString(R.string.examenes_eliminado))
        } else {
            mostrarMensaje(getString(R.string.examenes_error_eliminar))
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        view?.let {
            Snackbar.make(it, mensaje, Snackbar.LENGTH_SHORT)
                .setAnchorView(fabAgregar)
                .show()
        }
    }
}
