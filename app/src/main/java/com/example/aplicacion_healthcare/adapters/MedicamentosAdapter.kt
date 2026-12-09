package com.example.aplicacion_healthcare.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.models.Medicamento

class MedicamentosAdapter(private val editar: (Medicamento) -> Unit, private val borrar: (Medicamento) -> Unit) : RecyclerView.Adapter<MedicamentosAdapter.Holder>() {
    private var items = emptyList<Medicamento>()
    fun actualizar(datos: List<Medicamento>) { items = datos; notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_medicamento, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position], editar, borrar)
    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        fun bind(m: Medicamento, editar: (Medicamento) -> Unit, borrar: (Medicamento) -> Unit) {
            itemView.findViewById<TextView>(R.id.tvMedicamentoNombre).text = m.nombre + if (m.activo) " · Activo" else " · Inactivo"
            itemView.findViewById<TextView>(R.id.tvMedicamentoInfo).text = "${m.dosis} · ${m.hora.ifBlank { "Sin hora" }}"
            itemView.findViewById<ImageButton>(R.id.btnEditarMedicamento).setOnClickListener { editar(m) }
            itemView.findViewById<ImageButton>(R.id.btnEliminarMedicamento).setOnClickListener { borrar(m) }
            itemView.setOnClickListener { editar(m) }
        }
    }
}
