package com.example.xicomby

import android.content.Intent
import android.os.Bundle

class activity_seleccion_rol : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_seleccion_rol)
        accion(R.id.btnPasajero) { seleccionar(Personal.PASAJERO) }
        accion(R.id.btnAdministrador) { seleccionar(Personal.ADMINISTRADOR) }
    }

    private fun seleccionar(rol: String) {
        startActivity(Intent(this, activity_login::class.java).putExtra("rol", rol))
    }
}
