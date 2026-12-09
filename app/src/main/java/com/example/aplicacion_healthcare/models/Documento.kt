package com.example.aplicacion_healthcare.models

import com.example.aplicacion_healthcare.database.HealthCareDbHelper

data class Documento(
    val id: Int = 0,
    val pacienteId: Int = HealthCareDbHelper.PACIENTE_ID_DEFAULT,
    val titulo: String,
    val tipo: String,
    val urlArchivo: String = "",
    val fechaEmision: String
)
