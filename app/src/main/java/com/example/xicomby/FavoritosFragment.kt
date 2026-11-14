package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.TextView

class FavoritosFragment : CatalogoFragment(R.layout.fragment_favoritos) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<View>(R.id.btnExplorar).setOnClickListener { menu.selectTab(R.id.nav_rutas) }
    }

    override fun onResume() {
        super.onResume()
        actualizar()
    }

    private fun actualizar() {
        val root = view ?: return
        val cuenta = menu.cuenta ?: return
        val favoritas = menu.db.favorites(cuenta)
        val rutas = menu.db.routes().filter { it.code in favoritas }
        root.findViewById<TextView>(R.id.lblVacio).text =
            if (rutas.isEmpty()) "Toca el corazón de una ruta para guardarla aquí." else ""
        mostrarRutas(root, rutas, actualizar = ::actualizar)
    }
}
