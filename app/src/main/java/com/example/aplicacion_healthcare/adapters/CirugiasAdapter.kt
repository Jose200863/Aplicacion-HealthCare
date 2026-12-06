package com.example.aplicacion_healthcare.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.models.Cirugia
import com.example.aplicacion_healthcare.utils.FechaUtils
import com.google.android.material.progressindicator.LinearProgressIndicator

// Adapter del RecyclerView de cirugías.
// Usa ListAdapter + DiffUtil: con submitList() solo se actualizan
// las filas que cambiaron.

class CirugiasAdapter(
    private val alEditar: (Cirugia) -> Unit,
    private val alEliminar: (Cirugia) -> Unit
) : ListAdapter<Cirugia, CirugiasAdapter.CirugiaViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Cirugia>() {
            override fun areItemsTheSame(a: Cirugia, b: Cirugia) = a.id == b.id
            override fun areContentsTheSame(a: Cirugia, b: Cirugia) = a == b
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CirugiaViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cirugia, parent, false)
        return CirugiaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: CirugiaViewHolder, position: Int) {
        holder.enlazar(getItem(position))
    }

    // ViewHolder: guarda las vistas de una fila
    inner class CirugiaViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {

        private val tvNombre: TextView = vista.findViewById(R.id.tvCirugiaNombre)
        private val tvEstado: TextView = vista.findViewById(R.id.tvCirugiaEstado)
        private val tvFecha: TextView = vista.findViewById(R.id.tvCirugiaFecha)
        private val tvEtapas: TextView = vista.findViewById(R.id.tvCirugiaEtapas)
        private val barra: LinearProgressIndicator = vista.findViewById(R.id.pbCirugiaProgreso)
        private val tvProgreso: TextView = vista.findViewById(R.id.tvCirugiaProgreso)
        private val btnEditar: ImageButton = vista.findViewById(R.id.btnCirugiaEditar)
        private val btnEliminar: ImageButton = vista.findViewById(R.id.btnCirugiaEliminar)

        fun enlazar(cirugia: Cirugia) {
            val contexto = itemView.context

            tvNombre.text = cirugia.nombre
            tvFecha.text = FechaUtils.bdAPantalla(cirugia.fecha)
            tvEtapas.text = contexto.getString(
                R.string.cirugias_etapas,
                cirugia.etapasCompletadas,
                cirugia.etapasTotales
            )

            // Chip de estado con color según el estado
            val color = ContextCompat.getColor(contexto, colorDeEstado(cirugia.estado))
            tvEstado.text = cirugia.estado
            tvEstado.setTextColor(color)
            tvEstado.backgroundTintList =
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 38))

            // Barra de progreso (etapas completadas / etapas totales)
            barra.setIndicatorColor(color)
            barra.setProgressCompat(cirugia.progreso, false)
            tvProgreso.text = contexto.getString(
                R.string.cirugias_progreso_porcentaje,
                cirugia.progreso
            )

            itemView.setOnClickListener { alEditar(cirugia) }
            btnEditar.setOnClickListener { alEditar(cirugia) }
            btnEliminar.setOnClickListener { alEliminar(cirugia) }
        }

        private fun colorDeEstado(estado: String): Int = when (estado) {
            "Completada" -> R.color.verde_salud
            "En recuperación" -> R.color.naranja_estrella
            "Cancelada" -> R.color.rojo_peligro
            else -> R.color.azul_ojo // Programada
        }
    }
}