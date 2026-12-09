package com.example.aplicacion_healthcare.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.models.Documento
import com.example.aplicacion_healthcare.utils.FechaUtils
import com.example.aplicacion_healthcare.utils.ImagenDocumento
import com.google.android.material.card.MaterialCardView

class DocumentosAdapter(
    private val alEditar: (Documento) -> Unit,
    private val alEliminar: (Documento) -> Unit,
    private val alVerImagen: (Documento) -> Unit
) : ListAdapter<Documento, DocumentosAdapter.DocumentoViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Documento>() {
            override fun areItemsTheSame(a: Documento, b: Documento) = a.id == b.id
            override fun areContentsTheSame(a: Documento, b: Documento) = a == b
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocumentoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_documento, parent, false)
        return DocumentoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: DocumentoViewHolder, position: Int) {
        holder.enlazar(getItem(position))
    }

    inner class DocumentoViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {

        private val tvTitulo: TextView = vista.findViewById(R.id.tvDocumentoTitulo)
        private val tvTipo: TextView = vista.findViewById(R.id.tvDocumentoTipo)
        private val tvFecha: TextView = vista.findViewById(R.id.tvDocumentoFecha)
        private val cardMiniatura: MaterialCardView = vista.findViewById(R.id.cardDocumentoMiniatura)
        private val ivMiniatura: ImageView = vista.findViewById(R.id.ivDocumentoMiniatura)
        private val tvEstadoImagen: TextView = vista.findViewById(R.id.tvDocumentoEstadoImagen)
        private val btnEditar: ImageButton = vista.findViewById(R.id.btnDocumentoEditar)
        private val btnEliminar: ImageButton = vista.findViewById(R.id.btnDocumentoEliminar)

        fun enlazar(documento: Documento) {
            val contexto = itemView.context

            tvTitulo.text = documento.titulo
            tvFecha.text = if (documento.fechaEmision.isNotBlank()) {
                FechaUtils.bdAPantalla(documento.fechaEmision)
            } else {
                contexto.getString(R.string.documentos_sin_fecha)
            }

            val color = ContextCompat.getColor(contexto, colorDeTipo(documento.tipo))
            tvTipo.text = documento.tipo
            tvTipo.setTextColor(color)
            tvTipo.backgroundTintList =
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 38))

            val tieneImagen = ImagenDocumento.mostrarEnVista(ivMiniatura, documento.urlArchivo)
            cardMiniatura.visibility = if (tieneImagen) View.VISIBLE else View.GONE
            tvEstadoImagen.setText(
                if (tieneImagen) R.string.documentos_con_imagen
                else R.string.documentos_sin_imagen
            )

            cardMiniatura.setOnClickListener {
                if (tieneImagen) alVerImagen(documento)
            }
            itemView.setOnClickListener { alEditar(documento) }
            btnEditar.setOnClickListener { alEditar(documento) }
            btnEliminar.setOnClickListener { alEliminar(documento) }
        }

        private fun colorDeTipo(tipo: String): Int = when (tipo) {
            "Receta" -> R.color.verde_salud
            "Resultado" -> R.color.azul_ojo
            "Orden médica" -> R.color.naranja_estrella
            "Informe" -> R.color.rojo_corazon
            else -> R.color.gris_secundario
        }
    }
}
