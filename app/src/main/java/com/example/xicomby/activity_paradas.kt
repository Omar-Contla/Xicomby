package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class activity_paradas : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_paradas)
        prepararVentana()
        if (cuentaActual()?.rol != Personal.ADMINISTRADOR) { finish(); return }
        MenuPrincipal.configurarNavegacionFormulario(this, R.id.nav_paradas, administrador = true)
        findViewById<RecyclerView>(R.id.listaParadasAdmin).layoutManager = LinearLayoutManager(this)
        findViewById<View>(R.id.btnNuevaParada).setOnClickListener {
            startActivity(Intent(this, activity_nueva_parada::class.java).putExtra("ruta", intent.getStringExtra("ruta")))
        }
    }

    override fun onResume() {
        super.onResume()
        if (isFinishing) return
        val clave = intent.getStringExtra("ruta")
        val ruta = DatabaseHelper(this).use { db -> db.routes().firstOrNull { it.code == clave } }
        if (ruta == null) {
            Toast.makeText(this, "La ruta ya no está disponible.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        findViewById<TextView>(R.id.lblRuta).text = ruta.title
        findViewById<TextView>(R.id.lblVacio).text = if (ruta.stops.isEmpty()) "No hay paradas registradas." else ""
        findViewById<RecyclerView>(R.id.listaParadasAdmin).adapter = ParadasAdapter(ruta.stops) { index ->
            startActivity(Intent(this, activity_editar_parada::class.java)
                .putExtra("ruta", ruta.code).putExtra("parada", index))
        }
    }
}
