package com.example.aplicacion_healthcare.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import com.example.aplicacion_healthcare.database.HealthCareDbHelper
import com.example.aplicacion_healthcare.models.Medico
import java.text.Normalizer
import java.util.Locale

class MedicosRepository(context: Context) : AutoCloseable {

    private val helper = HealthCareDbHelper(context.applicationContext)

    private val consulta = """
        SELECT m.*, e.nombre AS especialidad
        FROM medicos m
        JOIN especialidades e
        ON e.id_especialidad = m.id_especialidad
    """.trimIndent()

    fun obtenerTodos(): List<Medico> =
        consultar("", emptyArray())

    fun obtenerPorId(id: Int): Medico? =
        consultar("WHERE m.id_medico = ?", arrayOf(id.toString()))
            .firstOrNull()

    fun obtenerPorEspecialidad(especialidad: String) =
        filtrar("", especialidad)

    fun buscar(texto: String) =
        filtrar(texto, null)

    private fun normalizar(texto: String) =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(Locale.ROOT)
            .trim()

    fun filtrar(texto: String, especialidad: String?): List<Medico> {

        val lista = if (especialidad.isNullOrBlank()) {
            obtenerTodos()
        } else {
            consultar("WHERE e.nombre = ?", arrayOf(especialidad))
        }

        val termino = normalizar(texto)

        return lista.filter {
            normalizar(it.nombreCompleto).contains(termino)
        }
    }

    fun obtenerEspecialidades(): List<String> =
        helper.readableDatabase.rawQuery(
            "SELECT nombre FROM especialidades ORDER BY nombre COLLATE NOCASE",
            null
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.getString(0))
                }
            }
        }

    fun obtenerRecientes(): List<Medico> =
        consultar(
            "WHERE m.ultimo_acceso > 0",
            emptyArray(),
            "m.ultimo_acceso DESC, m.id_medico DESC LIMIT 5"
        )

    fun registrarVisita(id: Int) {

        val valores = ContentValues().apply {
            put("ultimo_acceso", System.currentTimeMillis())
        }

        helper.writableDatabase.update(
            "medicos",
            valores,
            "id_medico = ?",
            arrayOf(id.toString())
        )
    }

    fun insertar(medico: Medico): Long =
        helper.writableDatabase.insertOrThrow(
            "medicos",
            null,
            valores(medico)
        )

    fun actualizar(medico: Medico): Int =
        helper.writableDatabase.update(
            "medicos",
            valores(medico),
            "id_medico = ?",
            arrayOf(medico.id.toString())
        )

    fun eliminar(id: Int): Boolean = try {
        helper.writableDatabase.delete(
            "medicos",
            "id_medico = ?",
            arrayOf(id.toString())
        ) == 1
    } catch (_: SQLiteConstraintException) {
        false
    }

    private fun valores(m: Medico): ContentValues {

        require(m.nombre.isNotBlank() && m.nombre.length <= 80)
        require(m.primerApellido.isNotBlank() && m.primerApellido.length <= 80)
        require(m.segundoApellido.length <= 80)
        require(m.descripcion.length <= 1000)
        require(m.experiencia in 0..80)
        require(m.modalidad in listOf("Presencial", "Virtual", "Ambas"))

        require(
            m.precio == null ||
                    (m.precio.isFinite() && m.precio in 0.0..100000000.0)
        )

        require(
            m.foto.isEmpty() ||
                    m.foto.matches(Regex("doc_[a-z]+|medico_[a-f0-9-]{36}\\.jpg"))
        )

        val especialidadId = helper.readableDatabase.rawQuery(
            "SELECT id_especialidad FROM especialidades WHERE nombre = ?",
            arrayOf(m.especialidad)
        ).use {
            require(it.moveToFirst())
            it.getInt(0)
        }

        return ContentValues().apply {

            put("nombre", m.nombre.trim())
            put("primer_apellido", m.primerApellido.trim())
            put("segundo_apellido", m.segundoApellido.trim())
            put("id_especialidad", especialidadId)
            put("descripcion", m.descripcion.trim())
            put("modalidad", m.modalidad)

            if (m.precio == null) {
                putNull("precio")
            } else {
                put("precio", m.precio)
            }

            put("anios_experiencia", m.experiencia)
            put("foto", m.foto)
        }
    }

    private fun consultar(
        filtro: String,
        args: Array<String>,
        orden: String = "m.id_medico ASC"
    ): List<Medico> =
        helper.readableDatabase.rawQuery(
            "$consulta $filtro ORDER BY $orden",
            args
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(convertir(cursor))
                }
            }
        }

    private fun convertir(c: Cursor): Medico {

        fun texto(col: String) =
            c.getString(c.getColumnIndexOrThrow(col)).orEmpty()

        fun entero(col: String) =
            c.getInt(c.getColumnIndexOrThrow(col))

        val precio = c.getColumnIndexOrThrow("precio")

        return Medico(
            id = entero("id_medico"),
            nombre = texto("nombre"),
            especialidad = texto("especialidad"),
            descripcion = texto("descripcion"),
            modalidad = texto("modalidad"),
            precio = if (c.isNull(precio)) null else c.getDouble(precio),
            experiencia = entero("anios_experiencia"),
            foto = texto("foto"),
            primerApellido = texto("primer_apellido"),
            segundoApellido = texto("segundo_apellido")
        )
    }

    fun cerrar() = helper.close()

    override fun close() = cerrar()
}