package com.example.aplicacion_healthcare.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.ImageView
import com.example.aplicacion_healthcare.R
import java.io.File
import java.util.UUID

object FotoMedico {

    private val formato = Regex("medico_[a-f0-9-]{36}\\.jpg")

    private val recursos = mapOf(
        "doc_elena" to R.drawable.doc_elena,
        "doc_carlos" to R.drawable.doc_carlos,
        "doc_mateo" to R.drawable.doc_mateo,
        "doc_oftalmologia" to R.drawable.doc_oftalmologia,
        "doc_pediatria" to R.drawable.doc_pediatria
    )

    private fun archivo(context: Context, nombre: String): File? =
        if (formato.matches(nombre)) {
            File(File(context.filesDir, "medicos"), nombre)
        } else {
            null
        }

    fun guardar(context: Context, bitmap: Bitmap): String {

        val nombre = "medico_${UUID.randomUUID()}.jpg"
        val destino = requireNotNull(archivo(context, nombre))

        check(
            destino.parentFile?.mkdirs() == true ||
                    destino.parentFile?.isDirectory == true
        )

        try {

            destino.outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it))
            }

            check(destino.length() in 1..5_000_000)

            return nombre

        } catch (e: Exception) {
            destino.delete()
            throw e
        }
    }

    fun mostrar(vista: ImageView, nombre: String) {

        vista.setImageResource(
            recursos[nombre] ?: R.drawable.ic_medicos
        )

        val foto = archivo(vista.context, nombre) ?: return

        if (foto.isFile && foto.length() in 1..5_000_000) {

            BitmapFactory.decodeFile(foto.path)?.let {
                vista.setImageBitmap(it)
            }
        }
    }

    fun eliminar(context: Context, nombre: String) {
        archivo(context, nombre)?.delete()
    }
}