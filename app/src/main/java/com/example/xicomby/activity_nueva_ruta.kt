package com.example.xicomby

import android.os.Bundle

class activity_nueva_ruta : FormularioRuta() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_nueva_ruta)
        preparar(null, savedInstanceState == null)
    }
}
