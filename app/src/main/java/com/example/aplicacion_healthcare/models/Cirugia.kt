package com.example.aplicacion_healthcare.models

// Cirugía del paciente.
// fecha se guarda como yyyy-MM-dd.
// El progreso se calcula con las etapas: completadas / totales.

data class Cirugia(
    val id: Int = 0,
    val pacienteId: Int = 1,
    val nombre: String,
    val fecha: String,
    val etapasTotales: Int,
    val etapasCompletadas: Int,
    val estado: String
) {
    // Porcentaje de 0 a 100 para la barra de progreso
    val progreso: Int
        get() = if (etapasTotales <= 0) 0 else etapasCompletadas * 100 / etapasTotales
}