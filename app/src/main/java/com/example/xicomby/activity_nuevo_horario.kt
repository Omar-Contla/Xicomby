package com.example.xicomby

import android.os.Bundle

class activity_nuevo_horario : FormularioHorario() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_nuevo_horario)
        prepararHorario(editando = false, inicial = savedInstanceState == null)
    }
}
