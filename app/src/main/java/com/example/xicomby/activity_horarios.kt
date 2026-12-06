package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class activity_horarios : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_horarios)
        prepararVentana()
        val usuario = cuentaActual() ?: run { mostrarLogin(); return }
        MenuPrincipal.configurarNavegacionFormulario(this, R.id.nav_horarios, usuario.rol == Personal.ADMINISTRADOR)
        val rutas = DatabaseHelper(this).use { it.routes() }
        mostrarHorarios(findViewById(R.id.main), intent.getStringExtra("ruta").orEmpty(), rutas, savedInstanceState == null) {
            startActivity(Intent(this, activity_detalle_ruta::class.java).putExtra("ruta", it.code))
        }
    }
}

internal fun mostrarHorarios(
    root: View,
    clave: String,
    rutas: List<TransitRoute>,
    seleccionarRuta: Boolean,
    detalle: (TransitRoute) -> Unit
) {
    val selector = root.findViewById<Spinner>(R.id.selectorRutas)
    selector.adapter = ArrayAdapter(
        root.context, android.R.layout.simple_spinner_dropdown_item,
        rutas.map { "${it.code} · ${it.title}" }
    )
    fun texto(id: Int, valor: String) {
        root.findViewById<TextView>(id).text = valor
    }
    val detalles = root.findViewById<View>(R.id.btnDetalles)
    if (rutas.isEmpty()) {
        texto(R.id.lblRuta, "No hay rutas registradas.")
        root.findViewById<View>(R.id.lblClave).visibility = View.GONE
        detalles.isEnabled = false
        return
    }
    if (seleccionarRuta) selector.setSelection(rutas.indexOfFirst { it.code == clave }.coerceAtLeast(0))
    selector.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onNothingSelected(parent: AdapterView<*>) = Unit

        override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
            val ruta = rutas[position]
            root.findViewById<TextView>(R.id.lblClave).aplicarLetrero(ruta)
            texto(R.id.lblRuta, ruta.title)
            texto(R.id.lblEstado, if (ruta.active) "En servicio" else "Fuera de servicio")
            texto(R.id.lblPrimera, "Primera salida · ${ruta.first.ifBlank { "Por confirmar" }}")
            texto(R.id.lblUltima, "Última salida · ${ruta.last.ifBlank { "Por confirmar" }}")
            texto(R.id.lblFrecuencia, ruta.headway)
        }
    }
    detalles.setOnClickListener {
        rutas.getOrNull(selector.selectedItemPosition)?.let(detalle)
    }
}
