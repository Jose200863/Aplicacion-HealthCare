package com.example.aplicacion_healthcare.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Cita

class CitasRepository(context: Context) {

    private val dbHelper = HealthCareDbHelper(context)

    companion object {
        private val QUERY_BASE = """
            SELECT c.*, 
                   m.${HealthCareDbHelper.COL_MEDICO_NOMBRE} AS medico_nombre, 
                   e.${HealthCareDbHelper.COL_ESPECIALIDAD_NOMBRE} AS medico_especialidad
            FROM ${HealthCareDbHelper.TABLE_CITA} c
            LEFT JOIN ${HealthCareDbHelper.TABLE_MEDICO} m ON c.${HealthCareDbHelper.COL_CITA_MEDICO_ID} = m.${HealthCareDbHelper.COL_MEDICO_ID}
            LEFT JOIN ${HealthCareDbHelper.TABLE_ESPECIALIDAD} e ON m.${HealthCareDbHelper.COL_MEDICO_ESPECIALIDAD_ID} = e.${HealthCareDbHelper.COL_ESPECIALIDAD_ID}
        """.trimIndent()
    }
    fun obtenerProximas(): List<Cita> {
        val db = dbHelper.readableDatabase
        val sql = "$QUERY_BASE WHERE c.${HealthCareDbHelper.COL_CITA_FECHA} >= date('now', 'localtime') AND c.${HealthCareDbHelper.COL_CITA_ESTADO} != 'Cancelada' ORDER BY c.${HealthCareDbHelper.COL_CITA_FECHA} ASC, c.${HealthCareDbHelper.COL_CITA_HORA} ASC"
        val cursor = db.rawQuery(sql, null)

        val lista = mutableListOf<Cita>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(cursorACita(it))
            }
        }
        return lista
    }

    fun obtenerAnteriores(): List<Cita> {
        val db = dbHelper.readableDatabase
        val sql = "$QUERY_BASE WHERE (c.${HealthCareDbHelper.COL_CITA_FECHA} < date('now', 'localtime') OR c.${HealthCareDbHelper.COL_CITA_ESTADO} = 'Completada') ORDER BY c.${HealthCareDbHelper.COL_CITA_FECHA} DESC, c.${HealthCareDbHelper.COL_CITA_HORA} DESC"
        val cursor = db.rawQuery(sql, null)

        val lista = mutableListOf<Cita>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(cursorACita(it))
            }
        }
        return lista
    }

    fun obtenerPorId(id: Int): Cita? {
        val db = dbHelper.readableDatabase
        val sql = "$QUERY_BASE WHERE c.${HealthCareDbHelper.COL_CITA_ID} = ?"
        val cursor = db.rawQuery(sql, arrayOf(id.toString()))

        cursor.use {
            if (it.moveToFirst()) {
                return cursorACita(it)
            }
        }
        return null
    }

    fun obtenerProxima(): Cita? {
        val sql = """
            $QUERY_BASE
            WHERE c.id_paciente = ?
            AND c.estado = 'Programada'
            AND c.fecha_hora >= strftime('%Y-%m-%d %H:%M','now','localtime')
            ORDER BY c.fecha_hora ASC, c.id_cita ASC
            LIMIT 1
        """.trimIndent()

        return dbHelper.readableDatabase.rawQuery(
            sql,
            arrayOf(HealthCareDbHelper.PACIENTE_ID_DEFAULT.toString())
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                cursorACita(cursor)
            } else {
                null
            }
        }
    }

    fun insertar(cita: Cita): Long {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(HealthCareDbHelper.COL_CITA_MEDICO_ID, cita.medicoId)
            put(HealthCareDbHelper.COL_CITA_FECHA, cita.fecha)
            put(HealthCareDbHelper.COL_CITA_HORA, cita.hora)
            put(HealthCareDbHelper.COL_CITA_FECHA_HORA, "${cita.fecha} ${cita.hora}")
            put(HealthCareDbHelper.COL_CITA_MOTIVO, cita.motivo)
            put(HealthCareDbHelper.COL_CITA_MODALIDAD, cita.modalidad)
            put(HealthCareDbHelper.COL_CITA_NOTAS, cita.notas)
            cita.latitud?.let { put(HealthCareDbHelper.COL_CITA_LATITUD, it) }
            cita.longitud?.let { put(HealthCareDbHelper.COL_CITA_LONGITUD, it) }
            put(HealthCareDbHelper.COL_CITA_FOTO, cita.fotoAdjunta)
        }

        return db.insert(
            HealthCareDbHelper.TABLE_CITA,
            null,
            values
        )
    }

    fun actualizar(cita: Cita): Int {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(HealthCareDbHelper.COL_CITA_MEDICO_ID, cita.medicoId)
            put(HealthCareDbHelper.COL_CITA_FECHA, cita.fecha)
            put(HealthCareDbHelper.COL_CITA_HORA, cita.hora)
            put(HealthCareDbHelper.COL_CITA_FECHA_HORA, "${cita.fecha} ${cita.hora}")
            put(HealthCareDbHelper.COL_CITA_MOTIVO, cita.motivo)
            put(HealthCareDbHelper.COL_CITA_MODALIDAD, cita.modalidad)
            put(HealthCareDbHelper.COL_CITA_NOTAS, cita.notas)
            cita.latitud?.let { put(HealthCareDbHelper.COL_CITA_LATITUD, it) }
            cita.longitud?.let { put(HealthCareDbHelper.COL_CITA_LONGITUD, it) }
            put(HealthCareDbHelper.COL_CITA_FOTO, cita.fotoAdjunta)
        }

        return db.update(
            HealthCareDbHelper.TABLE_CITA,
            values,
            "${HealthCareDbHelper.COL_CITA_ID} = ?",
            arrayOf(cita.id.toString())
        )
    }

    fun eliminar(id: Int): Int {
        val db = dbHelper.writableDatabase

        return db.delete(
            HealthCareDbHelper.TABLE_CITA,
            "${HealthCareDbHelper.COL_CITA_ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun guardarUbicacion(id: Int, latitud: Double, longitud: Double): Int {
        val values = ContentValues().apply {
            put(HealthCareDbHelper.COL_CITA_LATITUD, latitud)
            put(HealthCareDbHelper.COL_CITA_LONGITUD, longitud)
        }
        return dbHelper.writableDatabase.update(HealthCareDbHelper.TABLE_CITA, values, "${HealthCareDbHelper.COL_CITA_ID} = ?", arrayOf(id.toString()))
    }

    private fun cursorACita(it: Cursor): Cita {
        val getColString = { colName: String ->
            val idx = it.getColumnIndex(colName)
            if (idx != -1 && !it.isNull(idx)) it.getString(idx) else ""
        }
        val getColInt = { colName: String ->
            val idx = it.getColumnIndex(colName)
            if (idx != -1 && !it.isNull(idx)) it.getInt(idx) else 0
        }

        return Cita(
            id = getColInt(HealthCareDbHelper.COL_CITA_ID),
            medicoId = getColInt(HealthCareDbHelper.COL_CITA_MEDICO_ID),
            fecha = getColString(HealthCareDbHelper.COL_CITA_FECHA),
            hora = getColString(HealthCareDbHelper.COL_CITA_HORA),
            motivo = getColString(HealthCareDbHelper.COL_CITA_MOTIVO),
            modalidad = getColString(HealthCareDbHelper.COL_CITA_MODALIDAD),
            notas = getColString(HealthCareDbHelper.COL_CITA_NOTAS),
            medicoNombre = getColString("medico_nombre"),
            medicoEspecialidad = getColString("medico_especialidad"),
            latitud = getColDouble(it, HealthCareDbHelper.COL_CITA_LATITUD),
            longitud = getColDouble(it, HealthCareDbHelper.COL_CITA_LONGITUD),
            fotoAdjunta = getColString(HealthCareDbHelper.COL_CITA_FOTO)
        )
    }

    private fun getColDouble(cursor: Cursor, colName: String): Double? {
        val idx = cursor.getColumnIndex(colName)
        return if (idx >= 0 && !cursor.isNull(idx)) cursor.getDouble(idx) else null
    }

    fun cerrar() {
        dbHelper.close()
    }
}
