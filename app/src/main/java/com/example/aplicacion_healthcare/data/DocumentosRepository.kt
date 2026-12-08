package com.example.aplicacion_healthcare.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Documento

class DocumentosRepository(context: Context) : AutoCloseable {

    private val dbHelper = HealthCareDbHelper(context)

    fun obtenerTodos(): List<Documento> = consultar(null, null)

    fun obtenerPorId(id: Int): Documento? = consultar(
        "${HealthCareDbHelper.COL_DOCUMENTO_ID} = ?",
        arrayOf(id.toString())
    ).firstOrNull()

    fun filtrar(texto: String, tipo: String?): List<Documento> {
        val condiciones = mutableListOf(
            "${HealthCareDbHelper.COL_DOCUMENTO_PACIENTE_ID} = ?"
        )
        val argumentos = mutableListOf(
            HealthCareDbHelper.PACIENTE_ID_DEFAULT.toString()
        )

        if (texto.isNotBlank()) {
            condiciones.add(
                "${HealthCareDbHelper.COL_DOCUMENTO_TITULO} LIKE ? ESCAPE '\\'"
            )
            argumentos.add("%${escaparLike(texto.trim())}%")
        }

        if (!tipo.isNullOrBlank()) {
            condiciones.add("${HealthCareDbHelper.COL_DOCUMENTO_TIPO} = ?")
            argumentos.add(tipo)
        }

        return consultar(
            condiciones.joinToString(" AND "),
            argumentos.toTypedArray()
        )
    }

    fun insertar(documento: Documento): Long =
        dbHelper.writableDatabase.insert(
            HealthCareDbHelper.TABLE_DOCUMENTO,
            null,
            aValores(documento)
        )

    fun actualizar(documento: Documento): Int =
        dbHelper.writableDatabase.update(
            HealthCareDbHelper.TABLE_DOCUMENTO,
            aValores(documento),
            "${HealthCareDbHelper.COL_DOCUMENTO_ID} = ?",
            arrayOf(documento.id.toString())
        )

    fun eliminar(id: Int): Int =
        dbHelper.writableDatabase.delete(
            HealthCareDbHelper.TABLE_DOCUMENTO,
            "${HealthCareDbHelper.COL_DOCUMENTO_ID} = ?",
            arrayOf(id.toString())
        )

    private fun escaparLike(texto: String): String =
        texto
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")

    private fun aValores(documento: Documento): ContentValues =
        ContentValues().apply {
            put(HealthCareDbHelper.COL_DOCUMENTO_PACIENTE_ID, documento.pacienteId)
            put(HealthCareDbHelper.COL_DOCUMENTO_TITULO, documento.titulo)
            put(HealthCareDbHelper.COL_DOCUMENTO_TIPO, documento.tipo)
            put(
                HealthCareDbHelper.COL_DOCUMENTO_URL,
                documento.urlArchivo.ifBlank { null }
            )
            put(HealthCareDbHelper.COL_DOCUMENTO_FECHA_EMISION, documento.fechaEmision)
        }

    private fun consultar(
        seleccion: String?,
        argumentos: Array<String>?
    ): List<Documento> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            HealthCareDbHelper.TABLE_DOCUMENTO,
            null,
            seleccion,
            argumentos,
            null,
            null,
            "${HealthCareDbHelper.COL_DOCUMENTO_FECHA_EMISION} DESC, " +
                "${HealthCareDbHelper.COL_DOCUMENTO_ID} DESC"
        )

        val lista = mutableListOf<Documento>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(cursorADocumento(it))
            }
        }
        return lista
    }

    private fun cursorADocumento(cursor: Cursor): Documento =
        Documento(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_DOCUMENTO_ID)),
            pacienteId = cursor.getInt(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_DOCUMENTO_PACIENTE_ID)
            ),
            titulo = cursor.getString(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_DOCUMENTO_TITULO)
            ) ?: "",
            tipo = cursor.getString(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_DOCUMENTO_TIPO)
            ) ?: HealthCareDbHelper.TIPOS_DOCUMENTO.last(),
            urlArchivo = cursor.getString(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_DOCUMENTO_URL)
            ) ?: "",
            fechaEmision = cursor.getString(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_DOCUMENTO_FECHA_EMISION)
            ) ?: ""
        )

    override fun close() {
        dbHelper.close()
    }
}
