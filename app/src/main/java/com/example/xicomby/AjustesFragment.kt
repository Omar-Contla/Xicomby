package com.example.xicomby

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class AjustesFragment : Fragment() {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(if (menu.cuenta?.rol == Personal.ADMINISTRADOR) R.layout.fragment_configuracion else R.layout.fragment_ajustes,
            container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val usuario = menu.cuenta ?: return
        val nombre = view.findViewById<EditText>(R.id.txtNombre)
        val apellidos = view.findViewById<EditText>(R.id.txtApellidos)
        val direccion = view.findViewById<EditText>(R.id.txtDireccion)
        val telefono = view.findViewById<EditText>(R.id.txtTelefono)
        val correo = view.findViewById<EditText>(R.id.txtUsuario)

        fun mostrarPerfil(personal: Personal) {
            nombre.setText(personal.nombre)
            apellidos.setText(personal.apellidos)
            direccion.setText(personal.direccion)
            telefono.setText(personal.telefono)
            correo.setText(personal.correo)
        }

        mostrarPerfil(usuario)
        view.findViewById<View>(R.id.btnGuardarPerfil).setOnClickListener {
            val cuentaActual = menu.cuenta ?: return@setOnClickListener
            if (nombre.text.isBlank()) {
                nombre.error = getString(R.string.perfil_error_nombre)
                nombre.requestFocus()
                return@setOnClickListener
            }
            val email = correo.text.toString().trim()
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                correo.error = getString(R.string.perfil_error_correo)
                correo.requestFocus()
                return@setOnClickListener
            }
            val guardado = menu.db.actualizarPerfil(
                cuentaActual.id, nombre.text.toString(), apellidos.text.toString(),
                direccion.text.toString(), telefono.text.toString(), email
            )
            if (guardado) {
                menu.db.obtenerPersonal(cuentaActual.id)?.let { mostrarPerfil(it) }
                view.requestFocus()
                WindowCompat.getInsetsController(menu.window, view).hide(WindowInsetsCompat.Type.ime())
                menu.mensaje(getString(R.string.perfil_guardado))
            } else {
                correo.error = getString(R.string.perfil_correo_ocupado)
                correo.requestFocus()
            }
        }
        view.findViewById<View>(R.id.btnCerrarSesion).setOnClickListener { menu.ir(activity_cerrar_sesion::class.java) }
        if (usuario.rol == Personal.ADMINISTRADOR) {
            val rutas = menu.db.routes()
            view.findViewById<TextView>(R.id.lblEstado).text = "${rutas.count(TransitRoute::active)} rutas en servicio"
        } else {
            view.findViewById<TextView>(R.id.lblRol).setText(R.string.rol_pasajero)
            view.findViewById<View>(R.id.btnFavoritos).setOnClickListener { menu.selectTab(R.id.nav_favoritos) }
            view.findViewById<View>(R.id.btnHorarios).setOnClickListener { menu.ir(activity_horarios::class.java) }
        }
    }
}
