package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class activity_nueva_parada : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_parada)
        prepararVentana()

        val idCuenta = idCuentaActual
        val codigoRuta = intent.getStringExtra("ruta").orEmpty()
        val (administrador, ruta) = DatabaseHelper(this).use { db ->
            val usuario = db.obtenerPersonal(idCuenta)?.takeIf { it.rol == Personal.ADMINISTRADOR }
            if (usuario == null) {
                finish()
                return
            }
            val registro = db.routes().firstOrNull { it.code == codigoRuta }
            if (registro == null) {
                Toast.makeText(this, "La ruta ya no está disponible.", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            usuario to registro
        }

        MenuPrincipal.configurarNavegacionFormulario(this, R.id.nav_paradas, administrador = true)
        val campoParada = findViewById<EditText>(R.id.txtParada)
        val error = findViewById<TextView>(R.id.lblError)
        findViewById<TextView>(R.id.lblRuta).text = ruta.title

        findViewById<View>(R.id.btnGuardar).setOnClickListener {
            val nombreParada = campoParada.text.toString().trim()
            if (nombreParada.isBlank()) {
                error.setText(R.string.parada_nombre_requerido)
                return@setOnClickListener
            }
            val paradas = ruta.stops + nombreParada
            val guardada = DatabaseHelper(this).use { it.updateStops(administrador, ruta, paradas) }
            if (guardada) {
                Toast.makeText(this, "Paradas actualizadas.", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                error.setText(R.string.registro_cambio)
            }
        }
    }
}
