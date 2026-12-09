package com.example.aplicacion_healthcare

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacion_healthcare.data.ExamenesRepository
import com.example.aplicacion_healthcare.models.Examen
import com.example.aplicacion_healthcare.utils.FechaUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class FormularioExamenActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "examen_id"
        const val EXTRA_MENSAJE = "mensaje"
        private const val SIN_ID = -1
    }

    private lateinit var repositorio: ExamenesRepository

    private lateinit var tvTitulo: TextView
    private lateinit var btnAtras: ImageButton
    private lateinit var tilNombre: TextInputLayout
    private lateinit var etNombre: TextInputEditText
    private lateinit var tilFecha: TextInputLayout
    private lateinit var etFecha: TextInputEditText
    private lateinit var tilHora: TextInputLayout
    private lateinit var etHora: TextInputEditText
    private lateinit var tilResultado: TextInputLayout
    private lateinit var etResultado: TextInputEditText
    private lateinit var swNuevo: MaterialSwitch
    private lateinit var btnGuardar: MaterialButton

    private var examenId = SIN_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formulario_examen)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.main)) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        repositorio = ExamenesRepository(this)
        examenId = intent.getIntExtra(EXTRA_ID, SIN_ID)

        enlazarVistas()
        configurarFecha()

        btnAtras.setOnClickListener { finish() }
        btnGuardar.setOnClickListener { guardar() }

        if (examenId != SIN_ID) {
            tvTitulo.setText(R.string.examenes_form_titulo_editar)
            if (savedInstanceState == null) cargarExamen(examenId)
        } else if (savedInstanceState == null) {
            etFecha.setText(FechaUtils.bdAPantalla(FechaUtils.hoyBd()))
        }
    }

    override fun onDestroy() {
        if (::repositorio.isInitialized) repositorio.close()
        super.onDestroy()
    }

    private fun enlazarVistas() {
        tvTitulo = findViewById(R.id.tvTituloFormExamen)
        btnAtras = findViewById(R.id.btnAtrasExamen)
        tilNombre = findViewById(R.id.tilExamenNombre)
        etNombre = findViewById(R.id.etExamenNombre)
        tilFecha = findViewById(R.id.tilExamenFecha)
        etFecha = findViewById(R.id.etExamenFecha)
        tilHora = findViewById(R.id.tilExamenHora)
        etHora = findViewById(R.id.etExamenHora)
        tilResultado = findViewById(R.id.tilExamenResultado)
        etResultado = findViewById(R.id.etExamenResultado)
        swNuevo = findViewById(R.id.swExamenNuevo)
        btnGuardar = findViewById(R.id.btnGuardarExamen)
    }

    private fun configurarFecha() {
        val abrir = View.OnClickListener {
            val selector = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.examenes_form_fecha)
                .build()

            selector.addOnPositiveButtonClickListener { millis ->
                etFecha.setText(FechaUtils.utcMillisAPantalla(millis))
                tilFecha.error = null
            }
            selector.show(supportFragmentManager, "selector_fecha_examen")
        }
        etFecha.setOnClickListener(abrir)
        tilFecha.setEndIconOnClickListener(abrir)
    }

    private fun cargarExamen(id: Int) {
        val examen = try {
            repositorio.obtenerPorId(id)
        } catch (_: Exception) {
            null
        }

        if (examen == null) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        etNombre.setText(examen.nombre)
        etFecha.setText(FechaUtils.bdAPantalla(FechaUtils.extraerFechaBd(examen.fecha)))
        etHora.setText(FechaUtils.extraerHoraBd(examen.fecha))
        etResultado.setText(examen.resultado)
        swNuevo.isChecked = examen.esNuevo
    }

    private fun validar(): Boolean {
        var valido = true

        val nombre = etNombre.text?.toString().orEmpty().trim()
        when {
            nombre.isEmpty() -> {
                tilNombre.error = getString(R.string.examenes_error_nombre_vacio)
                valido = false
            }
            nombre.length < 3 -> {
                tilNombre.error = getString(R.string.examenes_error_nombre_corto)
                valido = false
            }
            else -> tilNombre.error = null
        }

        val fecha = FechaUtils.pantallaABd(etFecha.text?.toString().orEmpty())
        when {
            fecha == null -> {
                tilFecha.error = getString(R.string.examenes_error_fecha_vacia)
                valido = false
            }
            fecha > FechaUtils.hoyBd() -> {
                tilFecha.error = getString(R.string.examenes_error_fecha_futura)
                valido = false
            }
            else -> tilFecha.error = null
        }

        val hora = etHora.text?.toString().orEmpty().trim()
        if (hora.isNotEmpty() && !FechaUtils.esHoraValida(hora)) {
            tilHora.error = getString(R.string.examenes_error_hora_formato)
            valido = false
        } else {
            tilHora.error = null
        }

        val resultado = etResultado.text?.toString().orEmpty().trim()
        when {
            resultado.isEmpty() -> {
                tilResultado.error = getString(R.string.examenes_error_resultado_vacio)
                valido = false
            }
            resultado.length < 2 -> {
                tilResultado.error = getString(R.string.examenes_error_resultado_corto)
                valido = false
            }
            else -> tilResultado.error = null
        }

        return valido
    }

    private fun guardar() {
        if (!validar()) {
            Snackbar.make(btnGuardar, R.string.examenes_error_revisar, Snackbar.LENGTH_SHORT).show()
            return
        }

        val fechaBd = FechaUtils.pantallaABd(etFecha.text?.toString().orEmpty())!!
        val hora = etHora.text?.toString().orEmpty().trim()
        val fechaFinal = if (hora.isNotEmpty()) "$fechaBd $hora" else fechaBd

        val examen = Examen(
            id = if (examenId == SIN_ID) 0 else examenId,
            nombre = etNombre.text.toString().trim(),
            resultado = etResultado.text.toString().trim(),
            esNuevo = swNuevo.isChecked,
            fecha = fechaFinal
        )

        val exito = try {
            if (examenId == SIN_ID) repositorio.insertar(examen) > 0
            else repositorio.actualizar(examen) > 0
        } catch (_: Exception) {
            false
        }

        if (exito) {
            val mensaje = getString(
                if (examenId == SIN_ID) R.string.examenes_guardado
                else R.string.examenes_actualizado
            )
            setResult(RESULT_OK, Intent().putExtra(EXTRA_MENSAJE, mensaje))
            finish()
        } else {
            Snackbar.make(btnGuardar, R.string.examenes_error_guardar, Snackbar.LENGTH_LONG).show()
        }
    }
}
