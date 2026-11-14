package com.example.xicomby

import androidx.appcompat.app.AlertDialog

abstract class FormularioHorario : PantallaXicomby() {
    internal fun prepararHorario(editando: Boolean, inicial: Boolean) {
        val admin = cuenta?.takeIf { it.role == Role.Admin } ?: run { finish(); return }
        val ruta = rutaActual() ?: return
        mostrar(R.id.lblRuta, ruta.title)
        if (editando && inicial) {
            mostrar(R.id.txtFrecuencia, ruta.frequency)
            mostrar(R.id.txtSalida, ruta.first)
            mostrar(R.id.txtLlegada, ruta.last)
        }

        fun guardar(frecuencia: String, primera: String, ultima: String) {
            val cambios = ruta.copy(frequency = frecuencia, first = primera, last = ultima)
            if (db.saveRoute(admin, cambios, ruta.code)) {
                mensaje("Horario actualizado.")
                finish()
            } else mostrar(R.id.lblError, "La ruta ya no está disponible.")
        }

        accion(R.id.btnGuardar) {
            val frecuencia = texto(R.id.txtFrecuencia).trim()
            val primera = texto(R.id.txtSalida).trim()
            val ultima = texto(R.id.txtLlegada).trim()
            val formato = Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]")
            when {
                (frecuencia.toIntOrNull() ?: 0) <= 0 -> mostrar(R.id.lblError, "Escribe una frecuencia mayor que cero.")
                !formato.matches(primera) || !formato.matches(ultima) -> mostrar(R.id.lblError, "Usa el formato HH:mm en las dos salidas.")
                else -> guardar(frecuencia, primera, ultima)
            }
        }
        if (editando) accion(R.id.btnEliminar) {
            AlertDialog.Builder(this).setTitle("Eliminar horario").setMessage("El horario quedará por confirmar.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar") { _, _ -> guardar("", "", "") }.show()
        }
    }
}
