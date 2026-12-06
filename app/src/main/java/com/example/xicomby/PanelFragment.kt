package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment

class PanelFragment : Fragment(R.layout.fragment_panel) {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        menu.configurarEncabezado(view)
        view.findViewById<View>(R.id.btnNuevaRuta).setOnClickListener {
            startActivity(Intent(requireContext(), activity_nueva_ruta::class.java))
        }
        view.findViewById<View>(R.id.cardContadorParadas).setOnClickListener { menu.selectTab(R.id.nav_paradas) }
        view.findViewById<View>(R.id.cardContadorRutas).setOnClickListener { menu.selectTab(R.id.nav_gestion) }
        view.findViewById<View>(R.id.cardContadorActivas).setOnClickListener { menu.selectTab(R.id.nav_gestion) }
    }

    override fun onResume() {
        super.onResume()
        val root = view ?: return
        if (menu.cuenta?.rol != Personal.ADMINISTRADOR) return
        val activas = menu.db.contarRutasActivas()
        val rutas = menu.db.contarRutas()
        root.findViewById<TextView>(R.id.lblEstado).text = "$activas en servicio · $rutas registradas"
        root.findViewById<TextView>(R.id.lblTotalActivas).text = activas.toString()
        root.findViewById<TextView>(R.id.lblTotalParadas).text = menu.db.contarParadas().toString()
        root.findViewById<TextView>(R.id.lblTotalRutas).text = rutas.toString()
    }
}
