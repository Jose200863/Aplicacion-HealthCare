package com.example.aplicacion_healthcare.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Examen

class ExamenesRepository(context: Context) : AutoCloseable {

    private val dbHelper = HealthCareDbHelper(context)

    fun obtenerTodos(): List<Examen> = consultar(null, null)

    fun obtenerPorId(id: Int): Examen? = consultar(
        "${HealthCareDbHelper.COL_EXAMEN_ID} = ?",
        arrayOf(id.toString())
    ).firstOrNull()

    fun filtrar(texto: String, esNuevoFiltro: Boolean?): List<Examen> {
        val condiciones = mutableListOf(
            "${HealthCareDbHelper.COL_EXAMEN_PACIENTE_ID} = ?"
        )
        val argumentos = mutableListOf(
            HealthCareDbHelper.PACIENTE_ID_DEFAULT.toString()
        )

        if (texto.isNotBlank()) {
            val patron = "%${escaparLike(texto.trim())}%"
            condiciones.add(
                "(${HealthCareDbHelper.COL_EXAMEN_NOMBRE} LIKE ? ESCAPE '\\' OR " +
                    "COALESCE(${HealthCareDbHelper.COL_EXAMEN_RESULTADO}, '') LIKE ? ESCAPE '\\')"
            )
            argumentos.add(patron)
            argumentos.add(patron)
        }

        if (esNuevoFiltro != null) {
            condiciones.add("${HealthCareDbHelper.COL_EXAMEN_ES_NUEVO} = ?")
            argumentos.add(if (esNuevoFiltro) "1" else "0")
        }

        return consultar(
            condiciones.joinToString(" AND "),
            argumentos.toTypedArray()
        )
    }

    fun insertar(examen: Examen): Long =
        dbHelper.writableDatabase.insert(
            HealthCareDbHelper.TABLE_EXAMEN,
            null,
            aValores(examen)
        )

    fun actualizar(examen: Examen): Int =
        dbHelper.writableDatabase.update(
            HealthCareDbHelper.TABLE_EXAMEN,
            aValores(examen),
            "${HealthCareDbHelper.COL_EXAMEN_ID} = ?",
            arrayOf(examen.id.toString())
        )

    fun eliminar(id: Int): Int =
        dbHelper.writableDatabase.delete(
            HealthCareDbHelper.TABLE_EXAMEN,
            "${HealthCareDbHelper.COL_EXAMEN_ID} = ?",
            arrayOf(id.toString())
        )

    private fun escaparLike(texto: String): String =
        texto
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")

    private fun aValores(examen: Examen): ContentValues =
        ContentValues().apply {
            put(HealthCareDbHelper.COL_EXAMEN_PACIENTE_ID, examen.pacienteId)
            put(HealthCareDbHelper.COL_EXAMEN_NOMBRE, examen.nombre)
            put(HealthCareDbHelper.COL_EXAMEN_RESULTADO, examen.resultado)
            put(HealthCareDbHelper.COL_EXAMEN_ES_NUEVO, if (examen.esNuevo) 1 else 0)
            put(HealthCareDbHelper.COL_EXAMEN_FECHA, examen.fecha)
        }

    private fun consultar(
        seleccion: String?,
        argumentos: Array<String>?
    ): List<Examen> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            HealthCareDbHelper.TABLE_EXAMEN,
            null,
            seleccion,
            argumentos,
            null,
            null,
            "${HealthCareDbHelper.COL_EXAMEN_FECHA} DESC, " +
                "${HealthCareDbHelper.COL_EXAMEN_ID} DESC"
        )

        val lista = mutableListOf<Examen>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(cursorAExamen(it))
            }
        }
        return lista
    }

    private fun cursorAExamen(cursor: Cursor): Examen =
        Examen(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_EXAMEN_ID)),
            pacienteId = cursor.getInt(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_EXAMEN_PACIENTE_ID)
            ),
            nombre = cursor.getString(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_EXAMEN_NOMBRE)
            ) ?: "",
            resultado = cursor.getString(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_EXAMEN_RESULTADO)
            ) ?: "",
            esNuevo = cursor.getInt(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_EXAMEN_ES_NUEVO)
            ) == 1,
            fecha = cursor.getString(
                cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_EXAMEN_FECHA)
            ) ?: ""
        )

    override fun close() {
        dbHelper.close()
    }
}
