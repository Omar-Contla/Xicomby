package com.example.xicomby

import android.app.Activity
import android.content.Context
import android.content.Intent

private val Context.preferenciasXicomby get() = getSharedPreferences("xicomby", Context.MODE_PRIVATE)

internal val Context.idCuentaActual get() = preferenciasXicomby.getLong("session", -1)

internal fun Context.cuentaActual(): Personal? =
    DatabaseHelper(this).use { it.obtenerPersonal(idCuentaActual) }

internal val Activity.rolDeAcceso: String
    get() = if (intent.getStringExtra("rol") == Personal.ADMINISTRADOR) Personal.ADMINISTRADOR else Personal.PASAJERO

internal fun Activity.mostrarLogin(cerrarSesion: Boolean = false) {
    if (cerrarSesion) preferenciasXicomby.edit().remove("session").apply()
    startActivity(Intent(this, activity_login::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
}

internal fun Activity.abrirMenu(usuario: Personal? = null) {
    if (usuario != null) preferenciasXicomby.edit().putLong("session", usuario.id).apply()
    startActivity(Intent(this, MenuPrincipal::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
}
