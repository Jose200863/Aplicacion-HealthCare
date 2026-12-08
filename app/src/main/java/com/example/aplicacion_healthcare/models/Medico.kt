package com.example.aplicacion_healthcare.models

data class Medico(
    val id: Int = 0,
    val nombre: String,
    val especialidad: String,
    val descripcion: String,
    val modalidad: String,
    val precio: Double?,
    val experiencia: Int,
    val foto: String,
    val primerApellido: String = "",
    val segundoApellido: String = ""
) {
    val nombreCompleto: String
        get() = listOf(
            nombre,
            primerApellido,
            segundoApellido
        ).filter { it.isNotBlank() }.joinToString(" ")
}