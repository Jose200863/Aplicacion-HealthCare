package com.example.aplicacion_healthcare.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.View
import android.widget.ImageView
import java.io.File
import java.util.UUID

/**
 * Administra imágenes de documentos médicos seleccionadas desde la galería,
 * copiándolas al almacenamiento interno de la app para mantener persistencia.
 */
object ImagenDocumento {

    private val formatoArchivo = Regex("doc_[a-f0-9-]{36}\\.jpg")
    private const val MAX_DIMENSION_PX = 1600
    private const val MAX_BYTES_ARCHIVO = 5_000_000L

    private fun archivo(context: Context, nombre: String): File? =
        if (formatoArchivo.matches(nombre)) {
            File(File(context.filesDir, "documentos"), nombre)
        } else {
            null
        }

    fun tieneImagen(context: Context, nombre: String?): Boolean {
        if (nombre.isNullOrBlank()) return false
        val file = archivo(context, nombre) ?: return false
        return file.isFile && file.length() in 1..MAX_BYTES_ARCHIVO
    }

    fun guardarDesdeUri(context: Context, uri: Uri): String {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: error("No se pudo abrir la imagen seleccionada")

        check(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "El archivo seleccionado no es una imagen válida"
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = calcularSampleSize(bounds.outWidth, bounds.outHeight)
        }

        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: error("No se pudo decodificar la imagen seleccionada")

        val nombre = "doc_${UUID.randomUUID()}.jpg"
        val destino = requireNotNull(archivo(context, nombre))

        check(
            destino.parentFile?.mkdirs() == true ||
                destino.parentFile?.isDirectory == true
        )

        try {
            destino.outputStream().use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out))
            }
            check(destino.length() in 1..MAX_BYTES_ARCHIVO)
            return nombre
        } catch (e: Exception) {
            destino.delete()
            throw e
        } finally {
            bitmap.recycle()
        }
    }

    fun cargarBitmap(context: Context, nombre: String?): Bitmap? {
        if (nombre.isNullOrBlank()) return null
        val file = archivo(context, nombre) ?: return null
        if (!file.isFile || file.length() !in 1..MAX_BYTES_ARCHIVO) return null
        return BitmapFactory.decodeFile(file.path)
    }

    fun mostrarEnVista(vista: ImageView, nombre: String?): Boolean {
        val bitmap = cargarBitmap(vista.context, nombre)
        return if (bitmap != null) {
            vista.setImageBitmap(bitmap)
            vista.visibility = View.VISIBLE
            true
        } else {
            vista.setImageDrawable(null)
            vista.visibility = View.GONE
            false
        }
    }

    fun eliminar(context: Context, nombre: String?) {
        if (!nombre.isNullOrBlank()) {
            archivo(context, nombre)?.delete()
        }
    }

    private fun calcularSampleSize(width: Int, height: Int): Int {
        var sample = 1
        while (width / sample > MAX_DIMENSION_PX || height / sample > MAX_DIMENSION_PX) {
            sample *= 2
        }
        return sample
    }
}
