package com.example.aplicacion_healthcare.models

data class Cirugia(
    val id: Int = 0,
    val pacienteId: Int = 1,
    val nombre: String,
    val fecha: String,
    val etapasTotales: Int,
    val etapasCompletadas: Int,
    val estado: String
) {

    val progreso: Int
        get() = if (etapasTotales <= 0) 0 else etapasCompletadas * 100 / etapasTotales
}