package com.example.aplicacion_healthcare.models

import com.example.aplicacion_healthcare.database.HealthCareDbHelper

data class Examen(
    val id: Int = 0,
    val pacienteId: Int = HealthCareDbHelper.PACIENTE_ID_DEFAULT,
    val nombre: String,
    val resultado: String,
    val esNuevo: Boolean = true,
    val fecha: String
)
