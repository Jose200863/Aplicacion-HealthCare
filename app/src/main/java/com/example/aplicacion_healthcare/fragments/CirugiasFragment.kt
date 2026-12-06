package com.example.aplicacion_healthcare.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.FormularioCirugiaActivity
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.adapters.CirugiasAdapter
import com.example.aplicacion_healthcare.data.CirugiasRepository
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Cirugia
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

// Módulo de cirugías (pestaña de "Mi salud").
// RecyclerView + búsqueda por nombre + filtro por estado (funcionan a la vez),
// barra de progreso por cirugía, crear, editar y eliminar.

class CirugiasFragment : Fragment(R.layout.fragment_cirugias) {

    private lateinit var repositorio: CirugiasRepository
    private lateinit var adapter: CirugiasAdapter

    private lateinit var etBuscar: TextInputEditText
    private lateinit var chipsEstado: ChipGroup
    private lateinit var tvCantidad: TextView
    private lateinit var tvVacio: TextView
    private lateinit var rvCirugias: RecyclerView
    private lateinit var fabAgregar: FloatingActionButton

    // Estado seleccionado en el filtro (null = todos)
    private var estadoFiltro: String? = null

    // Resultado del formulario (crear / editar)
    private val lanzadorFormulario =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
            if (resultado.resultCode == Activity.RESULT_OK) {
                cargarCirugias()
                val mensaje = resultado.data
                    ?.getStringExtra(FormularioCirugiaActivity.EXTRA_MENSAJE)
                if (!mensaje.isNullOrBlank()) mostrarMensaje(mensaje)
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repositorio = CirugiasRepository(requireContext())

        etBuscar = view.findViewById(R.id.etBuscarCirugia)
        chipsEstado = view.findViewById(R.id.chipsEstadoCirugia)
        tvCantidad = view.findViewById(R.id.tvCirugiasCantidad)
        tvVacio = view.findViewById(R.id.tvCirugiasVacio)
        rvCirugias = view.findViewById(R.id.rvCirugias)
        fabAgregar = view.findViewById(R.id.fabAgregarCirugia)

        configurarLista()
        configurarBusqueda()
        configurarChips()

        fabAgregar.setOnClickListener { abrirFormulario(null) }
    }

    override fun onResume() {
        super.onResume()
        cargarCirugias()
    }

    // --------------------------------------------------
    // Configuración
    // --------------------------------------------------
    private fun configurarLista() {
        adapter = CirugiasAdapter(
            alEditar = { abrirFormulario(it.id) },
            alEliminar = { confirmarEliminar(it) }
        )

        // 1 columna en teléfono vertical, 2 en pantallas anchas (integers.xml)
        rvCirugias.layoutManager = GridLayoutManager(
            requireContext(),
            resources.getInteger(R.integer.cirugias_columnas)
        )
        rvCirugias.adapter = adapter
    }

    // Cada vez que cambia el texto se vuelve a consultar SQLite
    private fun configurarBusqueda() {
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                cargarCirugias()
            }
        })
    }

    // Chip "Todas" + un chip por cada estado
    private fun configurarChips() {
        chipsEstado.removeAllViews()

        agregarChip(getString(R.string.cirugias_filtro_todas), null, true)
        HealthCareDbHelper.ESTADOS_CIRUGIA.forEach { agregarChip(it, it, false) }

        chipsEstado.setOnCheckedStateChangeListener { grupo, ids ->
            val chip = ids.firstOrNull()?.let { grupo.findViewById<Chip>(it) }
            estadoFiltro = chip?.tag as? String
            cargarCirugias()
        }
    }

    private fun agregarChip(texto: String, estado: String?, seleccionado: Boolean) {
        val chip = Chip(requireContext()).apply {
            id = View.generateViewId()
            text = texto
            tag = estado
            isCheckable = true
            isChecked = seleccionado
        }
        chipsEstado.addView(chip)
    }

    // --------------------------------------------------
    // Datos
    // --------------------------------------------------
    private fun cargarCirugias() {
        if (!isAdded) return

        try {
            val texto = etBuscar.text?.toString().orEmpty()
            val lista = repositorio.filtrar(texto, estadoFiltro)

            adapter.submitList(lista)
            actualizarEstadoVacio(
                lista.isEmpty(),
                texto.isNotBlank() || estadoFiltro != null
            )
            tvCantidad.text = resources.getQuantityString(
                R.plurals.cirugias_cantidad, lista.size, lista.size
            )

        } catch (e: Exception) {
            mostrarMensaje(getString(R.string.cirugias_error_cargar))
        }
    }

    // Dos mensajes: no hay registros / la búsqueda o filtro no encontró nada
    private fun actualizarEstadoVacio(vacio: Boolean, hayFiltros: Boolean) {
        rvCirugias.visibility = if (vacio) View.GONE else View.VISIBLE
        tvVacio.visibility = if (vacio) View.VISIBLE else View.GONE
        tvVacio.setText(
            if (hayFiltros) R.string.cirugias_sin_resultados else R.string.cirugias_vacio
        )
    }

    // --------------------------------------------------
    // Acciones
    // --------------------------------------------------
    private fun abrirFormulario(cirugiaId: Int?) {
        val intent = Intent(requireContext(), FormularioCirugiaActivity::class.java)
        if (cirugiaId != null) {
            intent.putExtra(FormularioCirugiaActivity.EXTRA_ID, cirugiaId)
        }
        lanzadorFormulario.launch(intent)
    }

    // Confirmación antes de eliminar
    private fun confirmarEliminar(cirugia: Cirugia) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.cirugias_eliminar_titulo)
            .setMessage(getString(R.string.cirugias_eliminar_mensaje, cirugia.nombre))
            .setNegativeButton(R.string.cirugias_cancelar, null)
            .setPositiveButton(R.string.cirugias_eliminar) { _, _ -> eliminar(cirugia) }
            .show()
    }

    private fun eliminar(cirugia: Cirugia) {
        val filas = try {
            repositorio.eliminar(cirugia.id)
        } catch (e: Exception) {
            0
        }

        if (filas > 0) {
            cargarCirugias()
            mostrarMensaje(getString(R.string.cirugias_eliminada))
        } else {
            mostrarMensaje(getString(R.string.cirugias_error_eliminar))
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