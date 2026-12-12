package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible

class activity_detalle_ruta : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_ruta)
        prepararVentana()
        val usuario = cuentaActual() ?: run { mostrarLogin(); return }
        val administrador = usuario.rol == Personal.ADMINISTRADOR
        MenuPrincipal.configurarNavegacionFormulario(this, if (administrador) R.id.nav_gestion else R.id.nav_rutas, administrador)

        val clave = intent.getStringExtra("ruta")
        val ruta = DatabaseHelper(this).use { db -> db.routes().firstOrNull { it.code == clave } }
        if (ruta == null) {
            Toast.makeText(this, "La ruta ya no está disponible.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        findViewById<TextView>(R.id.lblClave).aplicarLetrero(ruta)
        val favorito = findViewById<ImageButton>(R.id.btnFavorito)
        favorito.isVisible = usuario.rol == Personal.PASAJERO
        if (favorito.isVisible) {
            var guardada = DatabaseHelper(this).use { ruta.code in it.favorites(usuario) }
            favorito.mostrarFavorito(ruta, guardada)
            favorito.setOnClickListener {
                DatabaseHelper(this).use { it.setFavorite(usuario, ruta.code, !guardada) }
                guardada = !guardada
                favorito.mostrarFavorito(ruta, guardada)
            }
        }
        findViewById<TextView>(R.id.lblRuta).text = ruta.title
        findViewById<TextView>(R.id.lblEstado).text = if (ruta.active) "En servicio" else "Fuera de servicio"
        findViewById<TextView>(R.id.lblFrecuencia).text = ruta.headway
        findViewById<TextView>(R.id.lblHorario).text = ruta.service
        activity_mapa_ruta.mostrarRecorrido(
            findViewById(R.id.mapa), findViewById(R.id.listaParadas), ruta.stops, numerado = false, clave = ruta.code
        )
        findViewById<View>(R.id.btnMapa).setOnClickListener {
            startActivity(Intent(this, activity_mapa_ruta::class.java).putExtra("ruta", ruta.code))
        }
        findViewById<View>(R.id.btnHorarios).setOnClickListener {
            startActivity(Intent(this, activity_horarios::class.java).putExtra("ruta", ruta.code))
        }
    }
}
