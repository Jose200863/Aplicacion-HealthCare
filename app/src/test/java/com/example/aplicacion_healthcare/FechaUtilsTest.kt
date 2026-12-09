package com.example.aplicacion_healthcare

import com.example.aplicacion_healthcare.utils.FechaUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FechaUtilsTest {

    @Test
    fun `esHoraValida valida formato estricto HH_mm`() {
        assertTrue(FechaUtils.esHoraValida("08:30"))
        assertTrue(FechaUtils.esHoraValida("00:00"))
        assertTrue(FechaUtils.esHoraValida("23:59"))
        assertFalse(FechaUtils.esHoraValida("24:00"))
        assertFalse(FechaUtils.esHoraValida("08:60"))
        assertFalse(FechaUtils.esHoraValida("8:30"))
        assertFalse(FechaUtils.esHoraValida("08:30:00"))
        assertFalse(FechaUtils.esHoraValida(""))
    }

    @Test
    fun `extraerFechaBd y extraerHoraBd separan fecha y hora`() {
        assertEquals("2026-12-08", FechaUtils.extraerFechaBd("2026-12-08 14:15"))
        assertEquals("14:15", FechaUtils.extraerHoraBd("2026-12-08 14:15"))
        assertEquals("2026-12-08", FechaUtils.extraerFechaBd("2026-12-08"))
        assertEquals("", FechaUtils.extraerHoraBd("2026-12-08"))
    }

    @Test
    fun `fechaHoraBdAPantalla formatea con y sin hora`() {
        assertEquals("08/12/2026 · 14:15", FechaUtils.fechaHoraBdAPantalla("2026-12-08 14:15"))
        assertEquals("08/12/2026", FechaUtils.fechaHoraBdAPantalla("2026-12-08"))
    }

    @Test
    fun `pantallaABd rechaza fechas invalidas`() {
        assertEquals("2026-12-08", FechaUtils.pantallaABd("08/12/2026"))
        assertNull(FechaUtils.pantallaABd("31/02/2026"))
        assertNull(FechaUtils.pantallaABd(""))
    }
}
