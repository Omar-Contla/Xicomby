package com.example.xicomby

internal class Personal(
    val id: Long,
    val nombre: String,
    val apellidos: String,
    val direccion: String,
    val telefono: String,
    val correo: String,
    val rol: String
) {
    companion object {
        const val PASAJERO = "Passenger"
        const val ADMINISTRADOR = "Admin"
    }
}
