package com.example.xicomby

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class AjustesFragment : Fragment() {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(if (menu.cuenta?.role == Role.Admin) R.layout.fragment_configuracion else R.layout.fragment_ajustes,
            container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val usuario = menu.cuenta ?: return
        view.findViewById<TextView>(R.id.lblNombre).text = usuario.name
        view.findViewById<TextView>(R.id.lblCorreo).text = usuario.email
        view.findViewById<View>(R.id.btnCerrarSesion).setOnClickListener { menu.ir(activity_cerrar_sesion::class.java) }
        if (usuario.role == Role.Admin) {
            val rutas = menu.db.routes()
            view.findViewById<TextView>(R.id.lblEstado).text = "${rutas.count(TransitRoute::active)} rutas en servicio"
        } else {
            view.findViewById<TextView>(R.id.lblRol).text = usuario.role.label
            view.findViewById<View>(R.id.btnFavoritos).setOnClickListener { menu.selectTab(R.id.nav_favoritos) }
            view.findViewById<View>(R.id.btnHorarios).setOnClickListener { menu.ir(activity_horarios::class.java) }
        }
    }
}
