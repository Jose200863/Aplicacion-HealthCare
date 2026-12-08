package com.example.aplicacion_healthcare.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.DetalleCitaActivity
import com.example.aplicacion_healthcare.FormularioCitaActivity
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.adapters.CitasRecyclerAdapter
import com.example.aplicacion_healthcare.data.CitasRepository
import com.example.aplicacion_healthcare.models.Cita
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText

class CitasFragment : Fragment(R.layout.fragment_citas) {
    private var citas: List<Cita> = emptyList()
    private var filtro: Int = R.id.chipProximas
    private lateinit var adapter: CitasRecyclerAdapter
    private lateinit var lista: RecyclerView
    private lateinit var vacio: TextView
    private lateinit var busqueda: TextInputEditText

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        lista = view.findViewById(R.id.rvCitas)
        vacio = view.findViewById(R.id.tvCitasVacio)
        busqueda = view.findViewById(R.id.etBuscarCita)
        adapter = CitasRecyclerAdapter { cita -> startActivity(Intent(requireContext(), DetalleCitaActivity::class.java).putExtra("cita_id", cita.id)) }
        lista.layoutManager = LinearLayoutManager(requireContext())
        lista.adapter = adapter
        view.findViewById<Button>(R.id.btnNuevaCita).setOnClickListener {
            startActivity(Intent(requireContext(), FormularioCitaActivity::class.java).putExtra("medico_id", 1))
        }
        view.findViewById<ChipGroup>(R.id.chipsFiltroCita).setOnCheckedStateChangeListener { _, ids ->
            if (ids.isNotEmpty()) filtro = ids.first()
            mostrarFiltradas()
        }
        busqueda.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = mostrarFiltradas()
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    override fun onResume() { super.onResume(); cargar() }
    private fun cargar() {
        try { val repo = CitasRepository(requireContext()); citas = repo.obtenerProximas() + repo.obtenerAnteriores(); repo.cerrar() }
        catch (_: Exception) { Toast.makeText(requireContext(), "No se pudieron cargar las citas", Toast.LENGTH_SHORT).show(); citas = emptyList() }
        mostrarFiltradas()
    }
    private fun mostrarFiltradas() {
        if (!isAdded || !::adapter.isInitialized) return
        val query = busqueda.text?.toString()?.trim().orEmpty()
        val datos = citas.filter { cita ->
            val coincideFecha = when (filtro) {
                R.id.chipAnteriores -> cita.fecha < java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                R.id.chipPresencial -> cita.modalidad.equals("Presencial", true)
                R.id.chipVirtual -> cita.modalidad.equals("Virtual", true)
                else -> cita.fecha >= java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            }
            coincideFecha && (query.isBlank() || cita.medicoNombre.contains(query, true) || cita.motivo.contains(query, true))
        }
        adapter.actualizar(datos)
        lista.visibility = if (datos.isEmpty()) View.GONE else View.VISIBLE
        vacio.visibility = if (datos.isEmpty()) View.VISIBLE else View.GONE
    }
}
