package com.example.aplicacion_healthcare

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacion_healthcare.data.MedicosRepository
import com.example.aplicacion_healthcare.models.Medico
import com.example.aplicacion_healthcare.utils.FotoMedico

class FormularioMedicoActivity : AppCompatActivity() {

    private var medicoId = 0
    private var fotoOriginal = ""
    private var fotoActual = ""
    private var guardado = false

    private val modalidades = listOf(
        "Presencial",
        "Virtual",
        "Ambas"
    )

    private val camara = CamaraHelper(this) { bitmap ->

        if (bitmap != null) {

            try {

                val nueva = FotoMedico.guardar(this, bitmap)

                if (fotoActual != fotoOriginal) {
                    FotoMedico.eliminar(this, fotoActual)
                }

                fotoActual = nueva

                FotoMedico.mostrar(
                    findViewById<ImageView>(R.id.ivFotoMedico),
                    fotoActual
                )

            } catch (_: Exception) {
                aviso("No se pudo guardar la foto")
            }

        } else {
            aviso(getString(R.string.foto_cancelada))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formulario_medico)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { vista, insets ->

            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            vista.setPadding(
                barras.left,
                barras.top,
                barras.right,
                barras.bottom
            )

            insets
        }

        medicoId = intent.getIntExtra("medico_id", 0)

        try {

            MedicosRepository(this).use { repo ->

                val especialidades = repo.obtenerEspecialidades()

                check(especialidades.isNotEmpty())

                configurarSpinner(
                    R.id.spEspecialidadMedico,
                    especialidades
                )

                configurarSpinner(
                    R.id.spModalidadMedico,
                    modalidades
                )

                if (medicoId > 0) {

                    val medico = requireNotNull(
                        repo.obtenerPorId(medicoId)
                    )

                    fotoOriginal = medico.foto

                    findViewById<TextView>(
                        R.id.tvFormularioMedico
                    ).text = "Editar médico"

                    if (savedInstanceState == null) {

                        campo(R.id.etNombreMedico).setText(medico.nombre)

                        campo(R.id.etApellidoMedico)
                            .setText(medico.primerApellido)

                        campo(R.id.etSegundoApellidoMedico)
                            .setText(medico.segundoApellido)

                        campo(R.id.etExperienciaMedico)
                            .setText(medico.experiencia.toString())

                        campo(R.id.etPrecioMedico).setText(

                            medico.precio?.let {

                                java.math.BigDecimal.valueOf(it)
                                    .stripTrailingZeros()
                                    .toPlainString()

                            }.orEmpty()
                        )

                        campo(R.id.etDescripcionMedico)
                            .setText(medico.descripcion)

                        findViewById<Spinner>(
                            R.id.spEspecialidadMedico
                        ).setSelection(
                            especialidades.indexOf(medico.especialidad)
                                .coerceAtLeast(0)
                        )

                        findViewById<Spinner>(
                            R.id.spModalidadMedico
                        ).setSelection(
                            modalidades.indexOf(medico.modalidad)
                                .coerceAtLeast(0)
                        )
                    }
                }
            }

        } catch (_: Exception) {

            aviso("No se pudo cargar el formulario")
            finish()
            return
        }

        fotoActual = savedInstanceState?.getString("foto")
            ?: fotoOriginal

        FotoMedico.mostrar(
            findViewById<ImageView>(R.id.ivFotoMedico),
            fotoActual
        )

        findViewById<View>(R.id.btnFotoMedico).setOnClickListener {
            camara.solicitarFoto()
        }

        findViewById<View>(R.id.btnGuardarMedico).setOnClickListener {
            guardar()
        }

        findViewById<View>(R.id.btnCancelarMedico).setOnClickListener {
            finish()
        }
    }

    private fun configurarSpinner(id: Int, opciones: List<String>) {

        findViewById<Spinner>(id).adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            opciones
        ).apply {

            setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )
        }
    }

    private fun campo(id: Int): EditText =
        findViewById(id)

    private fun texto(id: Int) =
        campo(id).text.toString().trim()

    private fun aviso(texto: String) {
        Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()
    }

    private fun guardar() {

        if (guardado) return

        val nombre = texto(R.id.etNombreMedico)
        val apellido = texto(R.id.etApellidoMedico)
        val experiencia = texto(R.id.etExperienciaMedico).toIntOrNull()
        val precioTexto = texto(R.id.etPrecioMedico).replace(',', '.')
        val precio = precioTexto.toDoubleOrNull()

        if (nombre.isBlank()) {

            campo(R.id.etNombreMedico).error = "Ingresa el nombre"
            return
        }

        if (apellido.isBlank()) {

            campo(R.id.etApellidoMedico).error = "Ingresa el apellido"
            return
        }

        if (experiencia == null || experiencia !in 0..80) {

            campo(R.id.etExperienciaMedico).error =
                "Ingresa entre 0 y 80 años"

            return
        }

        if (
            precioTexto.isNotEmpty() &&
            (precio == null || !precio.isFinite() || precio !in 0.0..100000000.0)
        ) {

            campo(R.id.etPrecioMedico).error = "Ingresa un precio válido"
            return
        }

        val medico = Medico(
            id = medicoId,
            nombre = nombre,
            especialidad = findViewById<Spinner>(
                R.id.spEspecialidadMedico
            ).selectedItem.toString(),
            descripcion = texto(R.id.etDescripcionMedico),
            modalidad = findViewById<Spinner>(
                R.id.spModalidadMedico
            ).selectedItem.toString(),
            precio = precio,
            experiencia = experiencia,
            foto = fotoActual,
            primerApellido = apellido,
            segundoApellido = texto(R.id.etSegundoApellidoMedico)
        )

        try {

            MedicosRepository(this).use { repo ->

                check(
                    if (medicoId > 0) {
                        repo.actualizar(medico) == 1
                    } else {
                        repo.insertar(medico) > 0
                    }
                )
            }

            guardado = true

            if (fotoOriginal != fotoActual) {
                FotoMedico.eliminar(this, fotoOriginal)
            }

            aviso("Médico guardado correctamente")
            finish()

        } catch (_: Exception) {
            aviso("No se pudo guardar el médico")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {

        super.onSaveInstanceState(outState)

        outState.putString("foto", fotoActual)
    }

    override fun onDestroy() {

        if (isFinishing && !guardado && fotoActual != fotoOriginal) {
            FotoMedico.eliminar(this, fotoActual)
        }

        super.onDestroy()
    }
}