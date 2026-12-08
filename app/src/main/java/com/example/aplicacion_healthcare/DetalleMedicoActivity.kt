package com.example.aplicacion_healthcare

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacion_healthcare.data.MedicosRepository
import com.example.aplicacion_healthcare.utils.FotoMedico
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

class DetalleMedicoActivity : AppCompatActivity() {

    private var medicoId = -1

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_medico)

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

        medicoId = intent.getIntExtra("medico_id", -1)

        findViewById<View>(R.id.btnAtras).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.btnAgendar).setOnClickListener {

            startActivity(
                Intent(this, FormularioCitaActivity::class.java)
                    .putExtra("medico_id", medicoId)
            )
        }

        findViewById<View>(R.id.btnEditarMedico).setOnClickListener {

            startActivity(
                Intent(this, FormularioMedicoActivity::class.java)
                    .putExtra("medico_id", medicoId)
            )
        }

        findViewById<View>(R.id.btnEliminarMedico).setOnClickListener {

            MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar médico")
                .setMessage("¿Deseas eliminar este médico?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar") { _, _ ->
                    eliminar()
                }
                .show()
        }
    }

    override fun onResume() {

        super.onResume()

        val medico = try {

            MedicosRepository(this).use { repo ->

                repo.obtenerPorId(medicoId)?.also {
                    repo.registrarVisita(medicoId)
                }
            }

        } catch (_: Exception) {
            null
        }

        if (medico == null) {

            Toast.makeText(
                this,
                R.string.detalle_medico_no_encontrado,
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        findViewById<TextView>(R.id.tvNombre).text =
            medico.nombreCompleto

        findViewById<TextView>(R.id.tvEspecialidad).text =
            medico.especialidad

        findViewById<TextView>(R.id.tvExperiencia).text =
            getString(
                R.string.detalle_medico_experiencia,
                medico.experiencia
            )

        findViewById<TextView>(R.id.tvDescripcion).text =
            medico.descripcion.ifBlank { "Sin descripción" }

        findViewById<TextView>(R.id.tvModalidad).text =
            getString(
                R.string.detalle_medico_modalidad,
                medico.modalidad
            )

        findViewById<TextView>(R.id.tvPrecio).text =
            medico.precio?.let {

                getString(
                    R.string.detalle_medico_precio,
                    String.format(
                        Locale.forLanguageTag("es-CR"),
                        "%,.2f",
                        it
                    )
                )

            } ?: "Precio no registrado"

        FotoMedico.mostrar(
            findViewById<ImageView>(R.id.ivFoto),
            medico.foto
        )
    }

    private fun eliminar() {

        try {

            val eliminado = MedicosRepository(this).use { repo ->

                val medico = repo.obtenerPorId(medicoId)

                if (medico != null && repo.eliminar(medicoId)) {

                    FotoMedico.eliminar(this, medico.foto)
                    true

                } else {
                    false
                }
            }

            if (eliminado) {

                Toast.makeText(
                    this,
                    "Médico eliminado",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {

                Toast.makeText(
                    this,
                    "No se puede eliminar un médico con citas asociadas",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (_: Exception) {

            Toast.makeText(
                this,
                "No se pudo eliminar el médico",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}