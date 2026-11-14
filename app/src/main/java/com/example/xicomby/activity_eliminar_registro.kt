package com.example.xicomby

import android.app.Activity
import android.os.Bundle

class activity_eliminar_registro : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_eliminar_registro)
        val administrador = cuenta?.takeIf { it.role == Role.Admin } ?: run { finish(); return }
        val ruta = rutaActual() ?: return
        mostrar(R.id.lblConfirmar, "¿Quieres eliminar ${ruta.code} · ${ruta.title}? También se quitará de los favoritos.")
        accion(R.id.btnCancelar) { finish() }
        accion(R.id.btnEliminar) {
            db.deleteRoute(administrador, ruta.code)
            setResult(Activity.RESULT_OK)
            finish()
        }
    }
}
