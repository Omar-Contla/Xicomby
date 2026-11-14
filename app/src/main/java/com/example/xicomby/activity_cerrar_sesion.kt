package com.example.xicomby

import android.os.Bundle

class activity_cerrar_sesion : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_cerrar_sesion)
        accion(R.id.btnCancelar) { finish() }
        accion(R.id.btnCerrarSesion) { volverAlInicio() }
    }
}
