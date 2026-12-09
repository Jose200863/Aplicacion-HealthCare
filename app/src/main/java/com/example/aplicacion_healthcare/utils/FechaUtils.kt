package com.example.aplicacion_healthcare.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FechaUtils {

    private const val FORMATO_BD = "yyyy-MM-dd"
    private const val FORMATO_PANTALLA = "dd/MM/yyyy"
    private const val FORMATO_HORA = "HH:mm"
    private const val FORMATO_FECHA_HORA_BD = "yyyy-MM-dd HH:mm"

    private fun formato(patron: String) =
        SimpleDateFormat(patron, Locale.getDefault()).apply { isLenient = false }

    private fun formatoUs(patron: String) =
        SimpleDateFormat(patron, Locale.US).apply { isLenient = false }

    fun hoyBd(): String = formato(FORMATO_BD).format(Date())

    fun bdAPantalla(fechaBd: String): String = try {
        val fecha = formato(FORMATO_BD).parse(fechaBd)
        if (fecha == null) fechaBd else formato(FORMATO_PANTALLA).format(fecha)
    } catch (e: Exception) {
        fechaBd
    }

    fun fechaHoraBdAPantalla(fechaHoraBd: String): String {
        val limpio = fechaHoraBd.trim()
        if (limpio.length == 10) return bdAPantalla(limpio)
        return try {
            val fecha = formatoUs(FORMATO_FECHA_HORA_BD).parse(limpio)
            if (fecha == null) bdAPantalla(extraerFechaBd(limpio))
            else "${formato(FORMATO_PANTALLA).format(fecha)} · ${formatoUs(FORMATO_HORA).format(fecha)}"
        } catch (_: Exception) {
            bdAPantalla(extraerFechaBd(limpio))
        }
    }

    fun extraerFechaBd(fechaHoraBd: String): String {
        val limpio = fechaHoraBd.trim()
        return if (limpio.length >= 10) limpio.substring(0, 10) else limpio
    }

    fun extraerHoraBd(fechaHoraBd: String): String {
        val limpio = fechaHoraBd.trim()
        return if (limpio.length >= 16) limpio.substring(11, 16) else ""
    }

    fun esHoraValida(hora: String): Boolean {
        val limpio = hora.trim()
        if (!Regex("\\d{2}:\\d{2}").matches(limpio)) return false
        val formatoHora = formatoUs(FORMATO_HORA)
        val pos = java.text.ParsePosition(0)
        return formatoHora.parse(limpio, pos) != null && pos.index == limpio.length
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