package com.example.aplicacion_healthcare.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.models.Cita

class CitasRecyclerAdapter(private val alTocar: (Cita) -> Unit) : RecyclerView.Adapter<CitasRecyclerAdapter.CitaHolder>() {
    private var citas: List<Cita> = emptyList()
    fun actualizar(datos: List<Cita>) { citas = datos; notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = CitaHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_cita, parent, false))
    override fun getItemCount() = citas.size
    override fun onBindViewHolder(holder: CitaHolder, position: Int) = holder.bind(citas[position], alTocar)
    class CitaHolder(item: View) : RecyclerView.ViewHolder(item) {
        fun bind(cita: Cita, alTocar: (Cita) -> Unit) {
            itemView.findViewById<TextView>(R.id.tvMedicoNombre).text = cita.medicoNombre.ifBlank { "Médico #${cita.medicoId}" }
            itemView.findViewById<TextView>(R.id.tvEspecialidad).text = cita.medicoEspecialidad
            itemView.findViewById<TextView>(R.id.tvFechaHora).text = "${cita.fecha} · ${cita.hora}"
            itemView.findViewById<TextView>(R.id.tvMotivo).text = cita.motivo
            itemView.findViewById<TextView>(R.id.tvModalidad).text = cita.modalidad
            itemView.setOnClickListener { alTocar(cita) }
        }
    }
}
