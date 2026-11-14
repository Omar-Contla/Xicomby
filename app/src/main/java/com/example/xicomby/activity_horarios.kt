package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner

class activity_horarios : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_horarios)
        if (cuenta == null) { volverAlInicio(); return }
        val rutas = db.routes()
        val selector = findViewById<Spinner>(R.id.selectorRutas)
        selector.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            rutas.map { "${it.code} · ${it.title}" })
        if (rutas.isEmpty()) {
            mostrar(R.id.lblRuta, "No hay rutas registradas.")
            findViewById<View>(R.id.btnDetalles).isEnabled = false
            return
        }
        if (savedInstanceState == null) selector.setSelection(rutas.indexOfFirst { it.code == clave }.coerceAtLeast(0))
        selector.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>) = Unit
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val ruta = rutas[position]
                mostrar(R.id.lblRuta, ruta.title)
                mostrar(R.id.lblEstado, if (ruta.active) "En servicio" else "Fuera de servicio")
                mostrar(R.id.lblPrimera, "Primera salida · ${ruta.first.ifBlank { "Por confirmar" }}")
                mostrar(R.id.lblUltima, "Última salida · ${ruta.last.ifBlank { "Por confirmar" }}")
                mostrar(R.id.lblFrecuencia, ruta.headway)
            }
        }
        accion(R.id.btnDetalles) {
            rutas.getOrNull(selector.selectedItemPosition)?.let { ir(activity_detalle_ruta::class.java, it.code) }
        }
    }
}
