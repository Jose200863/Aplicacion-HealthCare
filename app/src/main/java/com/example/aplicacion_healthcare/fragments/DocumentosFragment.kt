package com.example.aplicacion_healthcare.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.FormularioDocumentoActivity
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.adapters.DocumentosAdapter
import com.example.aplicacion_healthcare.data.DocumentosRepository
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Documento
import com.example.aplicacion_healthcare.utils.ImagenDocumento
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

class DocumentosFragment : Fragment(R.layout.fragment_documentos) {

    private lateinit var repositorio: DocumentosRepository
    private lateinit var adapter: DocumentosAdapter

    private lateinit var etBuscar: TextInputEditText
    private lateinit var chipsTipo: ChipGroup
    private lateinit var tvCantidad: TextView
    private lateinit var tvVacio: TextView
    private lateinit var rvDocumentos: RecyclerView
    private lateinit var fabAgregar: FloatingActionButton

    private var tipoFiltro: String? = null

    private val lanzadorFormulario =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
            if (resultado.resultCode == Activity.RESULT_OK) {
                cargarDocumentos()
                val mensaje = resultado.data
                    ?.getStringExtra(FormularioDocumentoActivity.EXTRA_MENSAJE)
                if (!mensaje.isNullOrBlank()) mostrarMensaje(mensaje)
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repositorio = DocumentosRepository(requireContext())

        etBuscar = view.findViewById(R.id.etBuscarDocumento)
        chipsTipo = view.findViewById(R.id.chipsTipoDocumento)
        tvCantidad = view.findViewById(R.id.tvDocumentosCantidad)
        tvVacio = view.findViewById(R.id.tvDocumentosVacio)
        rvDocumentos = view.findViewById(R.id.rvDocumentos)
        fabAgregar = view.findViewById(R.id.fabAgregarDocumento)

        configurarLista()
        configurarBusqueda()
        configurarChips()

        fabAgregar.setOnClickListener { abrirFormulario(null) }
    }

    override fun onResume() {
        super.onResume()
        cargarDocumentos()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) cargarDocumentos()
    }

    override fun onDestroyView() {
        if (::repositorio.isInitialized) repositorio.close()
        super.onDestroyView()
    }

    private fun configurarLista() {
        adapter = DocumentosAdapter(
            alEditar = { abrirFormulario(it.id) },
            alEliminar = { confirmarEliminar(it) },
            alVerImagen = { mostrarVistaPreviaImagen(it) }
        )

        rvDocumentos.layoutManager = GridLayoutManager(
            requireContext(),
            resources.getInteger(R.integer.cirugias_columnas)
        )
        rvDocumentos.adapter = adapter
    }

    private fun configurarBusqueda() {
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                cargarDocumentos()
            }
        })
    }

    private fun configurarChips() {
        chipsTipo.removeAllViews()

        agregarChip(getString(R.string.documentos_filtro_todos), null, true)
        HealthCareDbHelper.TIPOS_DOCUMENTO.forEach { agregarChip(it, it, false) }

        chipsTipo.setOnCheckedStateChangeListener { grupo, ids ->
            val chip = ids.firstOrNull()?.let { grupo.findViewById<Chip>(it) }
            tipoFiltro = chip?.tag as? String
            cargarDocumentos()
        }
    }

    private fun agregarChip(texto: String, tipo: String?, seleccionado: Boolean) {
        val chip = Chip(requireContext()).apply {
            id = View.generateViewId()
            text = texto
            tag = tipo
            isCheckable = true
            isChecked = seleccionado
        }
        chipsTipo.addView(chip)
    }

    private fun cargarDocumentos() {
        if (!isAdded) return

        try {
            val texto = etBuscar.text?.toString().orEmpty()
            val lista = repositorio.filtrar(texto, tipoFiltro)

            adapter.submitList(lista)
            actualizarEstadoVacio(
                lista.isEmpty(),
                texto.isNotBlank() || tipoFiltro != null
            )
            tvCantidad.text = resources.getQuantityString(
                R.plurals.documentos_cantidad,
                lista.size,
                lista.size
            )
        } catch (_: Exception) {
            mostrarMensaje(getString(R.string.documentos_error_cargar))
        }
    }

    private fun actualizarEstadoVacio(vacio: Boolean, hayFiltros: Boolean) {
        rvDocumentos.visibility = if (vacio) View.GONE else View.VISIBLE
        tvVacio.visibility = if (vacio) View.VISIBLE else View.GONE
        tvVacio.setText(
            if (hayFiltros) R.string.documentos_sin_resultados else R.string.documentos_vacio
        )
    }

    private fun abrirFormulario(documentoId: Int?) {
        val intent = Intent(requireContext(), FormularioDocumentoActivity::class.java)
        if (documentoId != null) {
            intent.putExtra(FormularioDocumentoActivity.EXTRA_ID, documentoId)
        }
        lanzadorFormulario.launch(intent)
    }

    private fun mostrarVistaPreviaImagen(documento: Documento) {
        val ctx = requireContext()
        val bitmap = ImagenDocumento.cargarBitmap(ctx, documento.urlArchivo)
        if (bitmap == null) {
            mostrarMensaje(getString(R.string.documentos_error_imagen))
            return
        }

        val vistaImagen = ImageView(ctx).apply {
            setImageBitmap(bitmap)
            adjustViewBounds = true
            setPadding(32, 24, 32, 8)
            contentDescription = getString(R.string.documentos_imagen_descripcion)
        }

        MaterialAlertDialogBuilder(ctx)
            .setTitle(documento.titulo)
            .setView(vistaImagen)
            .setPositiveButton(R.string.documentos_cerrar, null)
            .show()
    }

    private fun confirmarEliminar(documento: Documento) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.documentos_eliminar_titulo)
            .setMessage(getString(R.string.documentos_eliminar_mensaje, documento.titulo))
            .setNegativeButton(R.string.documentos_cancelar, null)
            .setPositiveButton(R.string.documentos_eliminar) { _, _ -> eliminar(documento) }
            .show()
    }

    private fun eliminar(documento: Documento) {
        val filas = try {
            repositorio.eliminar(documento.id)
        } catch (_: Exception) {
            0
        }

        if (filas > 0) {
            ImagenDocumento.eliminar(requireContext(), documento.urlArchivo)
            cargarDocumentos()
            mostrarMensaje(getString(R.string.documentos_eliminado))
        } else {
            mostrarMensaje(getString(R.string.documentos_error_eliminar))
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
