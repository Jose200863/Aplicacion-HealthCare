package com.example.aplicacion_healthcare.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.ImageView
import com.example.aplicacion_healthcare.R
import java.io.File
import java.util.UUID

/** Persiste las fotos de apoyo de cada cita en el almacenamiento privado de la app. */
object FotoCita {
    private val formato = Regex("cita_[a-f0-9-]{36}\\.jpg")

    private fun archivo(context: Context, nombre: String): File? =
        if (formato.matches(nombre)) File(File(context.filesDir, "citas"), nombre) else null

    fun guardar(context: Context, bitmap: Bitmap): String {
        val nombre = "cita_${UUID.randomUUID()}.jpg"
        val destino = requireNotNull(archivo(context, nombre))
        check(destino.parentFile?.mkdirs() == true || destino.parentFile?.isDirectory == true)
        try {
            destino.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
            check(destino.length() in 1..5_000_000)
            return nombre
        } catch (e: Exception) {
            destino.delete()
            throw e
        }
    }

    fun mostrar(context: Context, vista: ImageView, nombre: String): Boolean {
        val foto = archivo(context, nombre)
        if (foto == null || !foto.isFile || foto.length() !in 1..5_000_000) {
            vista.setImageResource(android.R.drawable.ic_menu_camera)
            return false
        }
        val bitmap = BitmapFactory.decodeFile(foto.path)
        if (bitmap == null) {
            vista.setImageResource(android.R.drawable.ic_menu_camera)
            return false
        }
        vista.setImageBitmap(bitmap)
        return true
    }

    fun eliminar(context: Context, nombre: String) {
        archivo(context, nombre)?.delete()
    }
}
