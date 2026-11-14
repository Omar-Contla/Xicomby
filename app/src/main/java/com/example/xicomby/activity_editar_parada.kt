package com.example.xicomby

import android.os.Bundle

class activity_editar_parada : FormularioParada() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_editar_parada)
        prepararParada(editando = true, inicial = savedInstanceState == null)
    }
}
