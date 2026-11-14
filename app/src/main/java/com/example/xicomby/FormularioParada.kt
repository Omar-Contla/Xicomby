package com.example.xicomby

import androidx.appcompat.app.AlertDialog

abstract class FormularioParada : PantallaXicomby() {
    internal fun prepararParada(editando: Boolean, inicial: Boolean) {
        val admin = cuenta?.takeIf { it.role == Role.Admin } ?: run { finish(); return }
        val ruta = rutaActual() ?: return
        val indice = if (editando) intent.getIntExtra("parada", -1) else ruta.stops.size
        if (editando && indice !in ruta.stops.indices) { finish(); return }
        mostrar(R.id.lblRuta, ruta.title)
        if (editando && inicial) mostrar(R.id.txtParada, ruta.stops[indice])

        fun guardar(paradas: List<String>) {
            if (db.saveRoute(admin, ruta.copy(stops = paradas), ruta.code)) {
                mensaje("Paradas actualizadas.")
                finish()
            } else mostrar(R.id.lblError, "La ruta ya no está disponible.")
        }

        accion(R.id.btnGuardar) {
            val nombre = texto(R.id.txtParada).trim()
            if (nombre.isBlank()) {
                mostrar(R.id.lblError, "Escribe el nombre de la parada.")
            } else {
                val paradas = ruta.stops.toMutableList()
                if (editando) paradas[indice] = nombre else paradas.add(nombre)
                guardar(paradas)
            }
        }
        if (editando) accion(R.id.btnEliminar) {
            AlertDialog.Builder(this).setTitle("Eliminar parada")
                .setMessage(ruta.stops[indice]).setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar") { _, _ ->
                    guardar(ruta.stops.filterIndexed { i, _ -> i != indice })
                }.show()
        }
    }
}
