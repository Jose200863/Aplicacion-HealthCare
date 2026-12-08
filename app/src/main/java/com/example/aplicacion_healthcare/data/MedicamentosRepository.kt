package com.example.aplicacion_healthcare.data

import android.content.ContentValues
import android.content.Context
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Medicamento

class MedicamentosRepository(context: Context) : AutoCloseable {
    private val helper = HealthCareDbHelper(context)
    fun listar(): List<Medicamento> {
        val db = helper.readableDatabase
        val c = db.query(HealthCareDbHelper.TABLE_MEDICAMENTO, null, "${HealthCareDbHelper.COL_MEDICAMENTO_PACIENTE_ID} = ?", arrayOf(HealthCareDbHelper.PACIENTE_ID_DEFAULT.toString()), null, null, "${HealthCareDbHelper.COL_MEDICAMENTO_NOMBRE} COLLATE NOCASE")
        return c.use { cursor -> buildList { while (cursor.moveToNext()) add(Medicamento(cursor.getInt(cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_MEDICAMENTO_ID)), cursor.getString(cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_MEDICAMENTO_NOMBRE)), cursor.getString(cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_MEDICAMENTO_DOSIS)), cursor.getString(cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_MEDICAMENTO_HORA_TOMA)) ?: "", cursor.getInt(cursor.getColumnIndexOrThrow(HealthCareDbHelper.COL_MEDICAMENTO_ACTIVO)) == 1)) } }
    }
    fun guardar(m: Medicamento): Long {
        val values = ContentValues().apply { put(HealthCareDbHelper.COL_MEDICAMENTO_NOMBRE, m.nombre); put(HealthCareDbHelper.COL_MEDICAMENTO_DOSIS, m.dosis); put(HealthCareDbHelper.COL_MEDICAMENTO_HORA_TOMA, m.hora); put(HealthCareDbHelper.COL_MEDICAMENTO_ACTIVO, if (m.activo) 1 else 0) }
        return if (m.id == 0) helper.writableDatabase.insert(HealthCareDbHelper.TABLE_MEDICAMENTO, null, values) else helper.writableDatabase.update(HealthCareDbHelper.TABLE_MEDICAMENTO, values, "${HealthCareDbHelper.COL_MEDICAMENTO_ID} = ?", arrayOf(m.id.toString())).toLong()
    }
    fun eliminar(id: Int) = helper.writableDatabase.delete(HealthCareDbHelper.TABLE_MEDICAMENTO, "${HealthCareDbHelper.COL_MEDICAMENTO_ID} = ?", arrayOf(id.toString()))
    override fun close() = helper.close()
}
