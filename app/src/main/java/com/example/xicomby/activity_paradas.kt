package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class activity_paradas : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_paradas)
        if (cuenta?.rol != Personal.ADMINISTRADOR) { finish(); return }
        findViewById<RecyclerView>(R.id.listaParadasAdmin).layoutManager = LinearLayoutManager(this)
        accion(R.id.btnNuevaParada) { ir(activity_nueva_parada::class.java, clave) }
    }

    override fun onResume() {
        super.onResume()
        if (isFinishing) return
        val ruta = rutaActual() ?: return
        mostrar(R.id.lblRuta, ruta.title)
        mostrar(R.id.lblVacio, if (ruta.stops.isEmpty()) "No hay paradas registradas." else "")
        findViewById<RecyclerView>(R.id.listaParadasAdmin).adapter = ParadasAdapter(ruta.stops) { index ->
            startActivity(Intent(this, activity_editar_parada::class.java)
                .putExtra("ruta", ruta.code).putExtra("parada", index))
        }
    }
}
