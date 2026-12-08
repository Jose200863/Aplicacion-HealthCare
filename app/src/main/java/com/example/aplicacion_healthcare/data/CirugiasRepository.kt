package com.example.aplicacion_healthcare.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Cirugia

class CirugiasRepository(context: Context) {

    private val dbHelper = HealthCareDbHelper(context)

    fun obtenerTodas(): List<Cirugia> {
        return consultar(null, null)
    }

    fun obtenerPorId(id: Int): Cirugia? {
        return consultar(
            "${HealthCareDbHelper.COL_CIRUGIA_ID} = ?",
            arrayOf(id.toString())
        ).firstOrNull()
    }

    fun filtrar(texto: String, estado: String?): List<Cirugia> {

        val condiciones = mutableListOf<String>()
        val argumentos = mutableListOf<String>()

        if (texto.isNotBlank()) {
            condiciones.add(
                "${HealthCareDbHelper.COL_CIRUGIA_NOMBRE} LIKE ? ESCAPE '\\'"
            )
            argumentos.add("%${escaparLike(texto.trim())}%")
        }

        if (!estado.isNullOrBlank()) {
            condiciones.add("${HealthCareDbHelper.COL_CIRUGIA_ESTADO} = ?")
            argumentos.add(estado)
        }

        return consultar(
            if (condiciones.isEmpty()) null else condiciones.joinToString(" AND "),
            if (argumentos.isEmpty()) null else argumentos.toTypedArray()
        )
    }

    fun insertar(cirugia: Cirugia): Long {
        val db = dbHelper.writableDatabase

        return db.insert(
            HealthCareDbHelper.TABLE_CIRUGIA,
            null,
            aValores(cirugia)
        )
    }

    fun actualizar(cirugia: Cirugia): Int {
        val db = dbHelper.writableDatabase

        return db.update(
            HealthCareDbHelper.TABLE_CIRUGIA,
            aValores(cirugia),
            "${HealthCareDbHelper.COL_CIRUGIA_ID} = ?",
            arrayOf(cirugia.id.toString())
        )
    }

    fun eliminar(id: Int): Int {
        val db = dbHelper.writableDatabase

        return db.delete(
            HealthCareDbHelper.TABLE_CIRUGIA,
            "${HealthCareDbHelper.COL_CIRUGIA_ID} = ?",
            arrayOf(id.toString())
        )
    }

    private fun escaparLike(texto: String): String {
        return texto
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }

    private fun aValores(cirugia: Cirugia): ContentValues {
        return ContentValues().apply {
            put(HealthCareDbHelper.COL_CIRUGIA_PACIENTE_ID, cirugia.pacienteId)
            put(HealthCareDbHelper.COL_CIRUGIA_NOMBRE, cirugia.nombre)
            put(HealthCareDbHelper.COL_CIRUGIA_FECHA, cirugia.fecha)
            put(HealthCareDbHelper.COL_CIRUGIA_ETAPAS_TOTALES, cirugia.etapasTotales)
            put(HealthCareDbHelper.COL_CIRUGIA_ETAPAS_COMPLETADAS, cirugia.etapasCompletadas)
            put(HealthCareDbHelper.COL_CIRUGIA_ESTADO, cirugia.estado)
        }
    }

    private fun consultar(
        seleccion: String?,
        argumentos: Array<String>?
    ): List<Cirugia> {

        val db = dbHelper.readableDatabase

        val cursor = db.query(
            HealthCareDbHelper.TABLE_CIRUGIA,
            null,
            seleccion,
            argumentos,
            null,
            null,
            "${HealthCareDbHelper.COL_CIRUGIA_FECHA} DESC, " +
                    "${HealthCareDbHelper.COL_CIRUGIA_ID} DESC"
        )

        val lista = mutableListOf<Cirugia>()

        cursor.use {
            while (it.moveToNext()) {
                lista.add(cursorACirugia(it))
            }
        }

        return lista
    }

    private fun cursorACirugia(it: Cursor): Cirugia {

        return Cirugia(
            id = it.getInt(
                it.getColumnIndexOrThrow(HealthCareDbHelper.COL_CIRUGIA_ID)
            ),
            pacienteId = it.getInt(
                it.getColumnIndexOrThrow(HealthCareDbHelper.COL_CIRUGIA_PACIENTE_ID)
            ),
            nombre = it.getString(
                it.getColumnIndexOrThrow(HealthCareDbHelper.COL_CIRUGIA_NOMBRE)
            ) ?: "",
            fecha = it.getString(
                it.getColumnIndexOrThrow(HealthCareDbHelper.COL_CIRUGIA_FECHA)
            ) ?: "",
            etapasTotales = it.getInt(
                it.getColumnIndexOrThrow(HealthCareDbHelper.COL_CIRUGIA_ETAPAS_TOTALES)
            ),
            etapasCompletadas = it.getInt(
                it.getColumnIndexOrThrow(HealthCareDbHelper.COL_CIRUGIA_ETAPAS_COMPLETADAS)
            ),
            estado = it.getString(
                it.getColumnIndexOrThrow(HealthCareDbHelper.COL_CIRUGIA_ESTADO)
            ) ?: ""
        )
    }

    fun cerrar() {
        dbHelper.close()
    }
}