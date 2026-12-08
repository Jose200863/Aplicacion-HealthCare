package com.example.aplicacion_healthcare.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FechaUtils {

    private const val FORMATO_BD = "yyyy-MM-dd"
    private const val FORMATO_PANTALLA = "dd/MM/yyyy"

    private fun formato(patron: String) =
        SimpleDateFormat(patron, Locale.getDefault()).apply { isLenient = false }

    fun hoyBd(): String = formato(FORMATO_BD).format(Date())

    fun bdAPantalla(fechaBd: String): String = try {
        val fecha = formato(FORMATO_BD).parse(fechaBd)
        if (fecha == null) fechaBd else formato(FORMATO_PANTALLA).format(fecha)
    } catch (e: Exception) {
        fechaBd
    }

    fun pantallaABd(fechaPantalla: String): String? = try {
        val fecha = formato(FORMATO_PANTALLA).parse(fechaPantalla.trim())
        if (fecha == null) null else formato(FORMATO_BD).format(fecha)
    } catch (e: Exception) {
        null
    }

    fun utcMillisAPantalla(millis: Long): String {
        val f = SimpleDateFormat(FORMATO_PANTALLA, Locale.getDefault())
        f.timeZone = TimeZone.getTimeZone("UTC")
        return f.format(Date(millis))
    }
}