package com.example.xicomby

import android.os.Bundle

class activity_bienvenida : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_bienvenida)
        if (cuenta != null) abrirMenu()
        accion(R.id.btnComenzar) { ir(activity_seleccion_rol::class.java) }
    }
}
