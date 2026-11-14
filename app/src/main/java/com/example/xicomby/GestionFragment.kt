package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged

class GestionFragment : CatalogoFragment(R.layout.fragment_gestion) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<View>(R.id.btnNuevaRuta).setOnClickListener { menu.ir(activity_nueva_ruta::class.java) }
        view.findViewById<View>(R.id.btnBuscarRutas).setOnClickListener { menu.ir(activity_buscar_ruta::class.java) }
        view.findViewById<EditText>(R.id.txtBuscar).doAfterTextChanged { actualizar() }
    }

    override fun onResume() {
        super.onResume()
        actualizar()
    }

    private fun actualizar() {
        val root = view ?: return
        val rutas = menu.db.routes()
        val query = root.findViewById<EditText>(R.id.txtBuscar).text.toString()
        val coincidencias = rutas.filter { it.coincide(query) }
        root.findViewById<TextView>(R.id.lblEstado).text =
            "${rutas.count(TransitRoute::active)} en servicio · ${rutas.size} registradas"
        root.findViewById<TextView>(R.id.lblVacio).text = if (coincidencias.isEmpty()) "No encontramos rutas." else ""
        mostrarRutas(root, coincidencias, gestion = true, actualizar = ::actualizar)
    }
}
