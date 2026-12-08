package com.example.aplicacion_healthcare.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.DetalleCitaActivity
import com.example.aplicacion_healthcare.DetalleMedicoActivity
import com.example.aplicacion_healthcare.MainActivity
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.adapters.MedicoAdapter
import com.example.aplicacion_healthcare.data.CitasRepository
import com.example.aplicacion_healthcare.data.MedicosRepository
import com.example.aplicacion_healthcare.utils.FechaUtils
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class InicioFragment : Fragment(R.layout.fragment_inicio) {

    private lateinit var adapter: MedicoAdapter

    private val inicio
        get() = requireActivity() as MainActivity

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        adapter = MedicoAdapter { medico ->

            startActivity(
                Intent(
                    requireContext(),
                    DetalleMedicoActivity::class.java
                ).putExtra("medico_id", medico.id)
            )
        }

        view.findViewById<RecyclerView>(
            R.id.rvInicioRecientes
        ).apply {

            layoutManager = LinearLayoutManager(context)
            adapter = this@InicioFragment.adapter
        }

        view.findViewById<View>(R.id.btnInicioMedicos)
            .setOnClickListener {
                inicio.abrirMedicos()
            }

        view.findViewById<View>(R.id.btnInicioCitas)
            .setOnClickListener {
                inicio.irAPestana(R.id.nav_citas)
            }

        view.findViewById<View>(R.id.btnInicioSalud)
            .setOnClickListener {
                inicio.irAPestana(R.id.nav_mi_salud)
            }

        val chips = view.findViewById<ChipGroup>(R.id.chipsInicio)

        val especialidades = runCatching {

            MedicosRepository(requireContext()).use {
                it.obtenerEspecialidades()
            }

        }.getOrDefault(emptyList())

        especialidades.forEach { especialidad ->

            chips.addView(

                Chip(requireContext()).apply {

                    text = especialidad

                    setOnClickListener {
                        inicio.abrirMedicos(especialidad)
                    }
                }
            )
        }
    }

    override fun onResume() {

        super.onResume()
        actualizar()
    }

    override fun onHiddenChanged(hidden: Boolean) {

        super.onHiddenChanged(hidden)

        if (!hidden) {
            actualizar()
        }
    }

    private fun actualizar() {

        val raiz = view ?: return

        val titulo = raiz.findViewById<TextView>(R.id.tvInicioCita)
        val fecha = raiz.findViewById<TextView>(R.id.tvInicioFecha)
        val boton = raiz.findViewById<Button>(R.id.btnInicioCita)

        val resultado = runCatching {

            val repo = CitasRepository(requireContext())
            try {
                repo.obtenerProxima()
            } finally {
                repo.cerrar()
            }
        }

        val cita = resultado.getOrNull()

        if (cita != null) {

            titulo.text = cita.medicoNombre

            fecha.text =
                "${FechaUtils.bdAPantalla(cita.fecha)} · ${cita.hora} · ${cita.modalidad}"

            boton.setText(R.string.detalle_cita)

            boton.setOnClickListener {

                startActivity(
                    Intent(
                        requireContext(),
                        DetalleCitaActivity::class.java
                    ).putExtra("cita_id", cita.id)
                )
            }

        } else {

            titulo.setText(
                if (resultado.isFailure) {
                    R.string.no_se_pudo_cargar_cita
                } else {
                    R.string.sin_citas_proximas
                }
            )

            fecha.setText(
                if (resultado.isFailure) {
                    R.string.intenta_de_nuevo
                } else {
                    R.string.agenda_tu_primera_cita
                }
            )

            boton.text =
                if (resultado.isFailure) {
                    "Reintentar"
                } else {
                    "Buscar médico"
                }

            boton.setOnClickListener {

                if (resultado.isFailure) {
                    actualizar()
                } else {
                    inicio.abrirMedicos()
                }
            }
        }

        val recientes = runCatching {

            MedicosRepository(requireContext()).use {
                it.obtenerRecientes()
            }
        }

        val lista = recientes.getOrDefault(emptyList())

        adapter.submitList(lista)

        raiz.findViewById<TextView>(R.id.tvInicioVacio).apply {

            setText(
                if (recientes.isFailure) {
                    R.string.no_se_pudieron_cargar_medicos
                } else {
                    R.string.sin_medicos_recientes
                }
            )

            visibility =
                if (lista.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}