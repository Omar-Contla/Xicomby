package com.example.xicomby

import android.os.Bundle

class activity_detalle_ruta : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_detalle_ruta)
        val ruta = rutaActual() ?: return
        mostrar(R.id.lblClave, ruta.code)
        mostrar(R.id.lblRuta, ruta.title)
        mostrar(R.id.lblEstado, if (ruta.active) "En servicio" else "Fuera de servicio")
        mostrar(R.id.lblFrecuencia, ruta.headway)
        mostrar(R.id.lblHorario, ruta.service)
        activity_mapa_ruta.mostrarRecorrido(
            findViewById(R.id.mapa), findViewById(R.id.listaParadas), ruta.stops, numerado = false
        )
        accion(R.id.btnMapa) { ir(activity_mapa_ruta::class.java, ruta.code) }
        accion(R.id.btnHorarios) { ir(activity_horarios::class.java, ruta.code) }
    }
}
