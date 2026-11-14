package com.example.xicomby

import android.os.Bundle

class activity_nueva_parada : FormularioParada() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_nueva_parada)
        prepararParada(editando = false, inicial = savedInstanceState == null)
    }
}
