package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.core.view.updateLayoutParams

class activity_mapa_ruta : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_mapa_ruta)
        val ruta = rutaActual() ?: return
        mostrar(R.id.lblClave, ruta.code)
        mostrar(R.id.lblRuta, ruta.title)
        val paradas = ruta.stops.take(12)
        findViewById<MapaView>(R.id.mapa).mostrar(paradas, numerado = true)
        findViewById<LinearLayout>(R.id.listaParadas).mostrarParadas(paradas, numeradas = true)
        val scroll = findViewById<ScrollView>(R.id.mapaScroll)
        val mapa = findViewById<View>(R.id.mapaInicial)
        val panel = findViewById<View>(R.id.paradasPanel)
        scroll.addOnLayoutChangeListener { _, _, top, _, bottom, _, oldTop, _, oldBottom ->
            if (bottom - top != oldBottom - oldTop && bottom > top) {
                mapa.updateLayoutParams<LinearLayout.LayoutParams> { height = bottom - top }
            }
        }
        accion(R.id.btnVerParadas) { scroll.smoothScrollTo(0, panel.top) }
    }
}
