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
import com.example.aplicacion_healthcare.models.Examen
import com.example.aplicacion_healthcare.utils.FechaUtils

class ExamenesAdapter(
    private val alEditar: (Examen) -> Unit,
    private val alEliminar: (Examen) -> Unit
) : ListAdapter<Examen, ExamenesAdapter.ExamenViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Examen>() {
            override fun areItemsTheSame(a: Examen, b: Examen) = a.id == b.id
            override fun areContentsTheSame(a: Examen, b: Examen) = a == b
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExamenViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_examen, parent, false)
        return ExamenViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ExamenViewHolder, position: Int) {
        holder.enlazar(getItem(position))
    }

    inner class ExamenViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {

        private val tvNombre: TextView = vista.findViewById(R.id.tvExamenNombre)
        private val tvEstado: TextView = vista.findViewById(R.id.tvExamenEstado)
        private val tvFecha: TextView = vista.findViewById(R.id.tvExamenFecha)
        private val tvResultado: TextView = vista.findViewById(R.id.tvExamenResultado)
        private val btnEditar: ImageButton = vista.findViewById(R.id.btnExamenEditar)
        private val btnEliminar: ImageButton = vista.findViewById(R.id.btnExamenEliminar)

        fun enlazar(examen: Examen) {
            val contexto = itemView.context

            tvNombre.text = examen.nombre
            tvFecha.text = FechaUtils.fechaHoraBdAPantalla(examen.fecha)
            tvResultado.text = examen.resultado.ifBlank {
                contexto.getString(R.string.examenes_sin_resultado)
            }

            val colorRes = if (examen.esNuevo) R.color.azul_ojo else R.color.verde_salud
            val color = ContextCompat.getColor(contexto, colorRes)
            tvEstado.setText(
                if (examen.esNuevo) R.string.examenes_estado_nuevo
                else R.string.examenes_estado_visto
            )
            tvEstado.setTextColor(color)
            tvEstado.backgroundTintList =
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 38))

            itemView.setOnClickListener { alEditar(examen) }
            btnEditar.setOnClickListener { alEditar(examen) }
            btnEliminar.setOnClickListener { alEliminar(examen) }
        }
    }
}
