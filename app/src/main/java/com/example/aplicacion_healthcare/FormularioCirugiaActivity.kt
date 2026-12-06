package com.example.aplicacion_healthcare

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacion_healthcare.data.CirugiasRepository
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Cirugia
import com.example.aplicacion_healthcare.utils.FechaUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Formulario para crear o editar una cirugía.
// Si llega EXTRA_ID es edición; si no, es una cirugía nueva.

class FormularioCirugiaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "cirugia_id"
        const val EXTRA_MENSAJE = "mensaje"
        private const val SIN_ID = -1
    }

    private lateinit var repositorio: CirugiasRepository

    private lateinit var tvTitulo: TextView
    private lateinit var btnAtras: ImageButton
    private lateinit var tilNombre: TextInputLayout
    private lateinit var etNombre: TextInputEditText
    private lateinit var tilFecha: TextInputLayout
    private lateinit var etFecha: TextInputEditText
    private lateinit var tilTotales: TextInputLayout
    private lateinit var etTotales: TextInputEditText
    private lateinit var tilCompletadas: TextInputLayout
    private lateinit var etCompletadas: TextInputEditText
    private lateinit var tilEstado: TextInputLayout
    private lateinit var actEstado: AutoCompleteTextView
    private lateinit var btnGuardar: MaterialButton

    private var cirugiaId = SIN_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formulario_cirugia)

        // Respeta las barras del sistema (estado y navegación).
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.main)) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        repositorio = CirugiasRepository(this)
        cirugiaId = intent.getIntExtra(EXTRA_ID, SIN_ID)

        enlazarVistas()
        configurarEstados()
        configurarFecha()

        btnAtras.setOnClickListener { finish() }
        btnGuardar.setOnClickListener { guardar() }

        if (cirugiaId != SIN_ID) {
            tvTitulo.setText(R.string.cirugias_form_titulo_editar)
            if (savedInstanceState == null) cargarCirugia(cirugiaId)
        }
    }

    // Conecta las variables con las vistas del layout.
    private fun enlazarVistas() {
        tvTitulo = findViewById(R.id.tvTituloFormCirugia)
        btnAtras = findViewById(R.id.btnAtrasCirugia)
        tilNombre = findViewById(R.id.tilCirugiaNombre)
        etNombre = findViewById(R.id.etCirugiaNombre)
        tilFecha = findViewById(R.id.tilCirugiaFecha)
        etFecha = findViewById(R.id.etCirugiaFecha)
        tilTotales = findViewById(R.id.tilCirugiaTotales)
        etTotales = findViewById(R.id.etCirugiaTotales)
        tilCompletadas = findViewById(R.id.tilCirugiaCompletadas)
        etCompletadas = findViewById(R.id.etCirugiaCompletadas)
        tilEstado = findViewById(R.id.tilCirugiaEstado)
        actEstado = findViewById(R.id.actCirugiaEstado)
        btnGuardar = findViewById(R.id.btnGuardarCirugia)
    }

    // Lista desplegable de estados
    private fun configurarEstados() {
        actEstado.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                HealthCareDbHelper.ESTADOS_CIRUGIA
            )
        )
        // setText(..., false) evita que el desplegable quede filtrado
        actEstado.setText(HealthCareDbHelper.ESTADOS_CIRUGIA[0], false)
        actEstado.setOnItemClickListener { _, _, _, _ -> tilEstado.error = null }
    }

    // La fecha se elige con un selector: así nunca hay formatos incorrectos.
    private fun configurarFecha() {
        val abrir = View.OnClickListener {
            val selector = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.cirugias_form_fecha)
                .build()

            selector.addOnPositiveButtonClickListener { millis ->
                etFecha.setText(FechaUtils.utcMillisAPantalla(millis))
                tilFecha.error = null
            }
            selector.show(supportFragmentManager, "selector_fecha_cirugia")
        }
        etFecha.setOnClickListener(abrir)
        tilFecha.setEndIconOnClickListener(abrir)
    }

    // Carga los datos de la cirugía cuando se está editando.
    private fun cargarCirugia(id: Int) {
        val cirugia = try {
            repositorio.obtenerPorId(id)
        } catch (e: Exception) {
            null
        }

        if (cirugia == null) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        etNombre.setText(cirugia.nombre)
        etFecha.setText(FechaUtils.bdAPantalla(cirugia.fecha))
        etTotales.setText(cirugia.etapasTotales.toString())
        etCompletadas.setText(cirugia.etapasCompletadas.toString())
        actEstado.setText(cirugia.estado, false)
    }

    // --------------------------------------------------
    // Validaciones
    // --------------------------------------------------
    private fun validar(): Boolean {
        var valido = true

        // Nombre obligatorio, mínimo 3 caracteres
        val nombre = etNombre.text?.toString().orEmpty().trim()
        when {
            nombre.isEmpty() -> {
                tilNombre.error = getString(R.string.cirugias_error_nombre_vacio)
                valido = false
            }
            nombre.length < 3 -> {
                tilNombre.error = getString(R.string.cirugias_error_nombre_corto)
                valido = false
            }
            else -> tilNombre.error = null
        }

        // Estado: debe ser uno de la lista
        val estado = actEstado.text?.toString().orEmpty()
        if (estado !in HealthCareDbHelper.ESTADOS_CIRUGIA) {
            tilEstado.error = getString(R.string.cirugias_error_estado)
            valido = false
        } else {
            tilEstado.error = null
        }

        // Fecha obligatoria; una cirugía completada no puede ser futura
        val fecha = fechaSeleccionadaBd()
        if (fecha == null) {
            tilFecha.error = getString(R.string.cirugias_error_fecha_vacia)
            valido = false
        } else if (estado == "Completada" && fecha > FechaUtils.hoyBd()) {
            tilFecha.error = getString(R.string.cirugias_error_fecha_futura)
            valido = false
        } else {
            tilFecha.error = null
        }

        // Etapas totales: numérico y mayor que 0
        val totalTexto = etTotales.text?.toString().orEmpty().trim()
        val total = totalTexto.toIntOrNull()
        var totalOk = false
        when {
            totalTexto.isEmpty() -> {
                tilTotales.error = getString(R.string.cirugias_error_totales_vacio)
                valido = false
            }
            total == null || total <= 0 -> {
                tilTotales.error = getString(R.string.cirugias_error_totales_positivo)
                valido = false
            }
            else -> {
                tilTotales.error = null
                totalOk = true
            }
        }

        // Etapas completadas: numérico, no negativo y no mayor que las totales
        val compTexto = etCompletadas.text?.toString().orEmpty().trim()
        val completadas = compTexto.toIntOrNull()
        var compOk = false
        when {
            compTexto.isEmpty() -> {
                tilCompletadas.error = getString(R.string.cirugias_error_completadas_vacio)
                valido = false
            }
            completadas == null || completadas < 0 -> {
                tilCompletadas.error = getString(R.string.cirugias_error_completadas_negativo)
                valido = false
            }
            totalOk && completadas > total!! -> {
                tilCompletadas.error = getString(R.string.cirugias_error_completadas_mayor)
                valido = false
            }
            else -> {
                tilCompletadas.error = null
                compOk = true
            }
        }

        // El estado debe ser coherente con las etapas completadas
        if (totalOk && compOk && estado in HealthCareDbHelper.ESTADOS_CIRUGIA) {
            val c = completadas!!
            val t = total!!
            val coherente = when (estado) {
                "Programada" -> c == 0
                "En recuperación" -> c in 1 until t
                "Completada" -> c == t
                else -> true // Cancelada
            }
            if (!coherente) {
                tilCompletadas.error = when (estado) {
                    "Programada" -> getString(R.string.cirugias_error_programada)
                    "En recuperación" -> getString(R.string.cirugias_error_recuperacion)
                    else -> getString(R.string.cirugias_error_completada)
                }
                valido = false
            }
        }

        return valido
    }

    // dd/MM/yyyy del campo -> yyyy-MM-dd (null si está vacío o inválido)
    private fun fechaSeleccionadaBd(): String? =
        FechaUtils.pantallaABd(etFecha.text?.toString().orEmpty())

    // --------------------------------------------------
    // Guardado: crea o actualiza según exista el id
    // --------------------------------------------------
    private fun guardar() {
        if (!validar()) {
            Snackbar.make(btnGuardar, R.string.cirugias_error_revisar, Snackbar.LENGTH_SHORT).show()
            return
        }

        val cirugia = Cirugia(
            id = if (cirugiaId == SIN_ID) 0 else cirugiaId,
            nombre = etNombre.text.toString().trim(),
            fecha = fechaSeleccionadaBd()!!,
            etapasTotales = etTotales.text.toString().trim().toInt(),
            etapasCompletadas = etCompletadas.text.toString().trim().toInt(),
            estado = actEstado.text.toString()
        )

        val exito = try {
            if (cirugiaId == SIN_ID) repositorio.insertar(cirugia) > 0
            else repositorio.actualizar(cirugia) > 0
        } catch (e: Exception) {
            false
        }

        if (exito) {
            val mensaje = getString(
                if (cirugiaId == SIN_ID) R.string.cirugias_guardada
                else R.string.cirugias_actualizada
            )
            setResult(RESULT_OK, Intent().putExtra(EXTRA_MENSAJE, mensaje))
            finish()
        } else {
            Snackbar.make(btnGuardar, R.string.cirugias_error_guardar, Snackbar.LENGTH_LONG).show()
        }
    }
}