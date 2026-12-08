package com.example.aplicacion_healthcare.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.models.Medico
import com.example.aplicacion_healthcare.utils.FotoMedico

class MedicoAdapter(
    private val alSeleccionar: (Medico) -> Unit
) : ListAdapter<Medico, MedicoAdapter.Fila>(Diferencias) {

    class Fila(view: View) : RecyclerView.ViewHolder(view) {

        val foto: ImageView = view.findViewById(R.id.ivFoto)
        val nombre: TextView = view.findViewById(R.id.tvNombre)
        val especialidad: TextView = view.findViewById(R.id.tvEspecialidad)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): Fila {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medico, parent, false)

        return Fila(vista)
    }

    override fun onBindViewHolder(holder: Fila, position: Int) {

        val medico = getItem(position)

        holder.nombre.text = medico.nombreCompleto
        holder.especialidad.text = medico.especialidad

        FotoMedico.mostrar(holder.foto, medico.foto)

        holder.itemView.setOnClickListener {
            alSeleccionar(medico)
        }
    }

    object Diferencias : DiffUtil.ItemCallback<Medico>() {

        override fun areItemsTheSame(
            oldItem: Medico,
            newItem: Medico
        ) = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Medico,
            newItem: Medico
        ) = oldItem == newItem
    }
}