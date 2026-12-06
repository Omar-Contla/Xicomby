package com.example.xicomby

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritosFragment : Fragment(R.layout.fragment_favoritos) {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        menu.configurarEncabezado(view)
        view.findViewById<RecyclerView>(R.id.listaRutas).layoutManager = LinearLayoutManager(requireContext())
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
        root.findViewById<TextView>(R.id.lblVacio).apply {
            isVisible = rutas.isEmpty()
            text = "Toca el corazón de una ruta para guardarla aquí."
        }
        root.findViewById<RecyclerView>(R.id.listaRutas).adapter = menu.adaptadorPasajero(rutas, cuenta, favoritas, ::actualizar)
    }
}
