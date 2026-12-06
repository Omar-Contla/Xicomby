package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class activity_seleccion_rol : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seleccion_rol)
        prepararVentana()
        findViewById<View>(R.id.btnPasajero).setOnClickListener { seleccionar(Personal.PASAJERO) }
        findViewById<View>(R.id.btnAdministrador).setOnClickListener { seleccionar(Personal.ADMINISTRADOR) }
    }

    private fun seleccionar(rol: String) {
        startActivity(Intent(this, activity_login::class.java).putExtra("rol", rol))
    }
}
