package com.example.aplicacion_healthcare.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.DetalleMedicoActivity
import com.example.aplicacion_healthcare.FormularioMedicoActivity
import com.example.aplicacion_healthcare.MainActivity
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.adapters.MedicoAdapter
import com.example.aplicacion_healthcare.data.MedicosRepository
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class MedicosFragment : Fragment(R.layout.activity_medicos) {

    private var especialidad: String? = null
    private lateinit var adapter: MedicoAdapter

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        especialidad = savedInstanceState?.getString("especialidad")
            ?: arguments?.getString("especialidad")

        val atras = view.findViewById<View>(R.id.btnAtras)

        atras.visibility =
            if (activity is MainActivity) View.GONE else View.VISIBLE

        atras.setOnClickListener {
            requireActivity().finish()
        }

        view.findViewById<View>(R.id.btnNuevoMedico)
            .setOnClickListener {

                startActivity(
                    Intent(
                        requireContext(),
                        FormularioMedicoActivity::class.java
                    )
                )
            }

        adapter = MedicoAdapter { medico ->

            startActivity(
                Intent(
                    requireContext(),
                    DetalleMedicoActivity::class.java
                ).putExtra("medico_id", medico.id)
            )
        }

        view.findViewById<RecyclerView>(R.id.rvMedicos).apply {

            layoutManager = LinearLayoutManager(context)
            adapter = this@MedicosFragment.adapter
        }

        view.findViewById<EditText>(R.id.etBuscar)
            .doAfterTextChanged {
                cargar()
            }

        parentFragmentManager.setFragmentResultListener(
            MainActivity.RESULTADO_FILTRO_MEDICOS,
            viewLifecycleOwner
        ) { _, datos ->

            especialidad =
                datos.getString(MainActivity.CLAVE_ESPECIALIDAD)

            view.findViewById<EditText>(R.id.etBuscar).text.clear()

            configurarChips()
            cargar()
        }

        configurarChips()
    }

    private fun configurarChips() {

        val grupo = view?.findViewById<ChipGroup>(
            R.id.chipsEspecialidad
        ) ?: return

        val opciones = try {

            MedicosRepository(requireContext()).use {
                it.obtenerEspecialidades()
            }

        } catch (_: Exception) {
            emptyList()
        }

        if (especialidad !in opciones) {
            especialidad = null
        }

        grupo.setOnCheckedStateChangeListener(null)
        grupo.removeAllViews()

        val todas = listOf<String?>(null) + opciones

        todas.forEach { opcion ->

            val chip = Chip(requireContext()).apply {

                id = View.generateViewId()
                text = opcion ?: "Todas"
                tag = opcion
                isCheckable = true
            }

            grupo.addView(chip)

            if (opcion == especialidad) {
                grupo.check(chip.id)
            }
        }

        grupo.setOnCheckedStateChangeListener { _, ids ->

            especialidad = ids.firstOrNull()?.let {
                grupo.findViewById<Chip>(it)?.tag as? String
            }

            cargar()
        }
    }

    private fun cargar() {

        val raiz = view ?: return

        val texto = raiz.findViewById<EditText>(
            R.id.etBuscar
        ).text.toString()

        val lista = try {

            MedicosRepository(requireContext()).use {
                it.filtrar(texto, especialidad)
            }

        } catch (_: Exception) {

            Toast.makeText(
                requireContext(),
                R.string.medicos_error_cargar,
                Toast.LENGTH_SHORT
            ).show()

            emptyList()
        }

        adapter.submitList(lista)

        raiz.findViewById<TextView>(R.id.tvCantidad).text =
            resources.getQuantityString(
                R.plurals.medicos_cantidad,
                lista.size,
                lista.size
            )

        raiz.findViewById<View>(R.id.tvVacio).visibility =
            if (lista.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        cargar()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)

        if (!hidden) {
            cargar()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("especialidad", especialidad)
    }
}