package com.example.aplicacion_healthcare

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacion_healthcare.data.DocumentosRepository
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Documento
import com.example.aplicacion_healthcare.utils.FechaUtils
import com.example.aplicacion_healthcare.utils.ImagenDocumento
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class FormularioDocumentoActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "documento_id"
        const val EXTRA_MENSAJE = "mensaje"
        private const val SIN_ID = -1
        private const val CLAVE_IMAGEN_ACTUAL = "imagen_actual"
        private const val CLAVE_IMAGEN_ORIGINAL = "imagen_original"
    }

    private lateinit var repositorio: DocumentosRepository

    private lateinit var tvTituloPantalla: TextView
    private lateinit var btnAtras: ImageButton
    private lateinit var tilTitulo: TextInputLayout
    private lateinit var etTitulo: TextInputEditText
    private lateinit var tilTipo: TextInputLayout
    private lateinit var actTipo: AutoCompleteTextView
    private lateinit var tilFecha: TextInputLayout
    private lateinit var etFecha: TextInputEditText
    private lateinit var cardPreview: MaterialCardView
    private lateinit var ivPreview: ImageView
    private lateinit var tvEstadoImagen: TextView
    private lateinit var btnAdjuntar: MaterialButton
    private lateinit var btnQuitarImagen: MaterialButton
    private lateinit var btnGuardar: MaterialButton

    private var documentoId = SIN_ID
    private var imagenOriginal = ""
    private var imagenActual = ""
    private var guardado = false

    private val lanzadorGaleria =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) procesarImagenSeleccionada(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formulario_documento)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.main)) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        repositorio = DocumentosRepository(this)
        documentoId = intent.getIntExtra(EXTRA_ID, SIN_ID)

        enlazarVistas()
        configurarTipos()
        configurarFecha()

        btnAtras.setOnClickListener { finish() }
        btnAdjuntar.setOnClickListener { lanzadorGaleria.launch("image/*") }
        btnQuitarImagen.setOnClickListener { quitarImagen() }
        btnGuardar.setOnClickListener { guardar() }

        if (savedInstanceState != null) {
            imagenOriginal = savedInstanceState.getString(CLAVE_IMAGEN_ORIGINAL).orEmpty()
            imagenActual = savedInstanceState.getString(CLAVE_IMAGEN_ACTUAL).orEmpty()
        }

        if (documentoId != SIN_ID) {
            tvTituloPantalla.setText(R.string.documentos_form_titulo_editar)
            if (savedInstanceState == null) cargarDocumento(documentoId)
        } else if (savedInstanceState == null) {
            etFecha.setText(FechaUtils.bdAPantalla(FechaUtils.hoyBd()))
        }

        actualizarPreviewImagen()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CLAVE_IMAGEN_ACTUAL, imagenActual)
        outState.putString(CLAVE_IMAGEN_ORIGINAL, imagenOriginal)
    }

    override fun onDestroy() {
        if (isFinishing && !guardado && imagenActual.isNotBlank() && imagenActual != imagenOriginal) {
            ImagenDocumento.eliminar(this, imagenActual)
        }
        if (::repositorio.isInitialized) repositorio.close()
        super.onDestroy()
    }

    private fun enlazarVistas() {
        tvTituloPantalla = findViewById(R.id.tvTituloFormDocumento)
        btnAtras = findViewById(R.id.btnAtrasDocumento)
        tilTitulo = findViewById(R.id.tilDocumentoTitulo)
        etTitulo = findViewById(R.id.etDocumentoTitulo)
        tilTipo = findViewById(R.id.tilDocumentoTipo)
        actTipo = findViewById(R.id.actDocumentoTipo)
        tilFecha = findViewById(R.id.tilDocumentoFecha)
        etFecha = findViewById(R.id.etDocumentoFecha)
        cardPreview = findViewById(R.id.cardDocumentoPreview)
        ivPreview = findViewById(R.id.ivDocumentoPreview)
        tvEstadoImagen = findViewById(R.id.tvDocumentoEstadoImagenForm)
        btnAdjuntar = findViewById(R.id.btnAdjuntarGaleria)
        btnQuitarImagen = findViewById(R.id.btnQuitarImagen)
        btnGuardar = findViewById(R.id.btnGuardarDocumento)
    }

    private fun configurarTipos() {
        actTipo.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                HealthCareDbHelper.TIPOS_DOCUMENTO
            )
        )
        actTipo.setText(HealthCareDbHelper.TIPOS_DOCUMENTO[0], false)
        actTipo.setOnItemClickListener { _, _, _, _ -> tilTipo.error = null }
    }

    private fun configurarFecha() {
        val abrir = View.OnClickListener {
            val selector = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.documentos_form_fecha)
                .build()

            selector.addOnPositiveButtonClickListener { millis ->
                etFecha.setText(FechaUtils.utcMillisAPantalla(millis))
                tilFecha.error = null
            }
            selector.show(supportFragmentManager, "selector_fecha_documento")
        }
        etFecha.setOnClickListener(abrir)
        tilFecha.setEndIconOnClickListener(abrir)
    }

    private fun cargarDocumento(id: Int) {
        val documento = try {
            repositorio.obtenerPorId(id)
        } catch (_: Exception) {
            null
        }

        if (documento == null) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        etTitulo.setText(documento.titulo)
        actTipo.setText(
            if (documento.tipo in HealthCareDbHelper.TIPOS_DOCUMENTO) {
                documento.tipo
            } else {
                HealthCareDbHelper.TIPOS_DOCUMENTO.last()
            },
            false
        )
        etFecha.setText(
            if (documento.fechaEmision.isNotBlank()) {
                FechaUtils.bdAPantalla(documento.fechaEmision)
            } else {
                FechaUtils.bdAPantalla(FechaUtils.hoyBd())
            }
        )
        imagenOriginal = documento.urlArchivo
        imagenActual = documento.urlArchivo
    }

    private fun procesarImagenSeleccionada(uri: Uri) {
        try {
            val nueva = ImagenDocumento.guardarDesdeUri(this, uri)
            if (imagenActual.isNotBlank() && imagenActual != imagenOriginal) {
                ImagenDocumento.eliminar(this, imagenActual)
            }
            imagenActual = nueva
            actualizarPreviewImagen()
            Snackbar.make(btnGuardar, R.string.documentos_imagen_cargada, Snackbar.LENGTH_SHORT)
                .show()
        } catch (_: Exception) {
            Snackbar.make(btnGuardar, R.string.documentos_error_imagen, Snackbar.LENGTH_LONG)
                .show()
        }
    }

    private fun quitarImagen() {
        if (imagenActual.isNotBlank() && imagenActual != imagenOriginal) {
            ImagenDocumento.eliminar(this, imagenActual)
        }
        imagenActual = ""
        actualizarPreviewImagen()
        Snackbar.make(btnGuardar, R.string.documentos_imagen_quitada, Snackbar.LENGTH_SHORT).show()
    }

    private fun actualizarPreviewImagen() {
        val visible = ImagenDocumento.mostrarEnVista(ivPreview, imagenActual)
        cardPreview.visibility = if (visible) View.VISIBLE else View.GONE
        btnQuitarImagen.visibility = if (visible) View.VISIBLE else View.GONE
        btnAdjuntar.setText(
            if (visible) R.string.documentos_form_cambiar_imagen
            else R.string.documentos_form_adjuntar
        )
        tvEstadoImagen.setText(
            if (visible) R.string.documentos_imagen_cargada
            else R.string.documentos_sin_imagen
        )
    }

    private fun validar(): Boolean {
        var valido = true

        val titulo = etTitulo.text?.toString().orEmpty().trim()
        when {
            titulo.isEmpty() -> {
                tilTitulo.error = getString(R.string.documentos_error_titulo_vacio)
                valido = false
            }
            titulo.length < 3 -> {
                tilTitulo.error = getString(R.string.documentos_error_titulo_corto)
                valido = false
            }
            else -> tilTitulo.error = null
        }

        val tipo = actTipo.text?.toString().orEmpty()
        if (tipo !in HealthCareDbHelper.TIPOS_DOCUMENTO) {
            tilTipo.error = getString(R.string.documentos_error_tipo)
            valido = false
        } else {
            tilTipo.error = null
        }

        val fecha = FechaUtils.pantallaABd(etFecha.text?.toString().orEmpty())
        when {
            fecha == null -> {
                tilFecha.error = getString(R.string.documentos_error_fecha_vacia)
                valido = false
            }
            fecha > FechaUtils.hoyBd() -> {
                tilFecha.error = getString(R.string.documentos_error_fecha_futura)
                valido = false
            }
            else -> tilFecha.error = null
        }

        return valido
    }

    private fun guardar() {
        if (!validar()) {
            Snackbar.make(btnGuardar, R.string.documentos_error_revisar, Snackbar.LENGTH_SHORT)
                .show()
            return
        }

        val documento = Documento(
            id = if (documentoId == SIN_ID) 0 else documentoId,
            titulo = etTitulo.text.toString().trim(),
            tipo = actTipo.text.toString(),
            urlArchivo = imagenActual,
            fechaEmision = FechaUtils.pantallaABd(etFecha.text?.toString().orEmpty())!!
        )

        val exito = try {
            if (documentoId == SIN_ID) repositorio.insertar(documento) > 0
            else repositorio.actualizar(documento) > 0
        } catch (_: Exception) {
            false
        }

        if (exito) {
            guardado = true
            if (imagenOriginal.isNotBlank() && imagenOriginal != imagenActual) {
                ImagenDocumento.eliminar(this, imagenOriginal)
            }
            val mensaje = getString(
                if (documentoId == SIN_ID) R.string.documentos_guardado
                else R.string.documentos_actualizado
            )
            setResult(RESULT_OK, Intent().putExtra(EXTRA_MENSAJE, mensaje))
            finish()
        } else {
            Snackbar.make(btnGuardar, R.string.documentos_error_guardar, Snackbar.LENGTH_LONG)
                .show()
        }
    }
}
