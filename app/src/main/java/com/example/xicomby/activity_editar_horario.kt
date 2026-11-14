package com.example.xicomby

import android.os.Bundle

class activity_editar_horario : FormularioHorario() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_editar_horario)
        prepararHorario(editando = true, inicial = savedInstanceState == null)
    }
}
