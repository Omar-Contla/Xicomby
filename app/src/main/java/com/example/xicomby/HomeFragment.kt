package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView

class HomeFragment : CatalogoFragment(R.layout.fragment_home) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<View>(R.id.btnBuscar).setOnClickListener {
            menu.buscarRuta(view.findViewById<EditText>(R.id.txtBuscar).text.toString())
        }
        view.findViewById<View>(R.id.btnHorarios).setOnClickListener { menu.ir(activity_horarios::class.java) }
    }

    override fun onResume() {
        super.onResume()
        actualizar()
    }

    private fun actualizar() {
        val root = view ?: return
        val usuario = menu.cuenta ?: return
        val rutas = menu.db.routes()
        val activas = rutas.filter(TransitRoute::active)
        val favoritas = menu.db.favorites(usuario)
        val habituales = activas.filter { it.code in favoritas }.ifEmpty { activas.take(2) }
        root.findViewById<TextView>(R.id.lblEstado).text = "${activas.size} de ${rutas.size} rutas en servicio"
        mostrarRutas(root, habituales, actualizar = ::actualizar)
    }
}
