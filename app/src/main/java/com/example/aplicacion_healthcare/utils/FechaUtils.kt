package com.example.aplicacion_healthcare.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Convierte fechas entre lo que ve el usuario (dd/MM/yyyy)
// y lo que se guarda en SQLite (yyyy-MM-dd).

object FechaUtils {

    private const val FORMATO_BD = "yyyy-MM-dd"
    private const val FORMATO_PANTALLA = "dd/MM/yyyy"

    private fun formato(patron: String) =
        SimpleDateFormat(patron, Locale.getDefault()).apply { isLenient = false }

    // Fecha de hoy en formato de base de datos
    fun hoyBd(): String = formato(FORMATO_BD).format(Date())

    // "2026-12-25" -> "25/12/2026"
    fun bdAPantalla(fechaBd: String): String = try {
        val fecha = formato(FORMATO_BD).parse(fechaBd)
        if (fecha == null) fechaBd else formato(FORMATO_PANTALLA).format(fecha)
    } catch (e: Exception) {
        fechaBd
    }

    // "25/12/2026" -> "2026-12-25" (null si no es una fecha válida)
    fun pantallaABd(fechaPantalla: String): String? = try {
        val fecha = formato(FORMATO_PANTALLA).parse(fechaPantalla.trim())
        if (fecha == null) null else formato(FORMATO_BD).format(fecha)
    } catch (e: Exception) {
        null
    }

    // Milisegundos UTC (MaterialDatePicker) -> dd/MM/yyyy
    fun utcMillisAPantalla(millis: Long): String {
        val f = SimpleDateFormat(FORMATO_PANTALLA, Locale.getDefault())
        f.timeZone = TimeZone.getTimeZone("UTC")
        return f.format(Date(millis))
    }
}