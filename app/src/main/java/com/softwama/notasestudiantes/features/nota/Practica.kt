package com.softwama.notasestudiantes.features.nota

data class Practica(
    val id: Int,
    val usuarioId: Int,
    val modulo: String,
    val practica: Int,
    val nota: Int
)