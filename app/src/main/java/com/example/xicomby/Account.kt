package com.example.xicomby

internal data class Account(val id: Long, val role: Role, val perfil: Perfil)

internal data class Perfil(
    val nombre: String,
    val apellidos: String,
    val direccion: String,
    val telefono: String,
    val correo: String
)
