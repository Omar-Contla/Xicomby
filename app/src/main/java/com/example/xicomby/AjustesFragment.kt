package com.example.xicomby

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class AjustesFragment : Fragment() {
    private val menu get() = requireActivity() as MenuPrincipal

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(if (menu.cuenta?.rol == Personal.ADMINISTRADOR) R.layout.fragment_configuracion else R.layout.fragment_ajustes,
            container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        menu.configurarEncabezado(view)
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
            view.findViewById<TextView>(R.id.inicialesPerfil)?.text = personal.iniciales
            view.findViewById<TextView>(R.id.nombrePerfil)?.text =
                listOf(personal.nombre, personal.apellidos).filter(String::isNotBlank).joinToString(" ")
            view.findViewById<TextView>(R.id.correoPerfil)?.text = personal.correo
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
                menu.actualizarPerfil()
                view.requestFocus()
                WindowCompat.getInsetsController(menu.window, view).hide(WindowInsetsCompat.Type.ime())
                Toast.makeText(requireContext(), R.string.perfil_guardado, Toast.LENGTH_SHORT).show()
            } else {
                correo.error = getString(R.string.perfil_correo_ocupado)
                correo.requestFocus()
            }
        }
        view.findViewById<View>(R.id.btnCerrarSesion).setOnClickListener { startActivity(Intent(requireContext(), activity_cerrar_sesion::class.java)) }
        if (usuario.rol == Personal.ADMINISTRADOR) {
            val rutas = menu.db.routes()
            view.findViewById<TextView>(R.id.lblEstado).text = "${rutas.count(TransitRoute::active)} rutas en servicio"
        } else {
            view.findViewById<TextView>(R.id.lblRol).setText(R.string.rol_pasajero)
            val cantidad = menu.db.contarFavoritas(usuario).toInt()
            view.findViewById<TextView>(R.id.btnFavoritos).apply {
                text = resources.getQuantityString(R.plurals.perfil_total_favoritas, cantidad, cantidad)
                setOnClickListener { menu.selectTab(R.id.nav_favoritos) }
            }
            view.findViewById<View>(R.id.btnHorarios).setOnClickListener { menu.selectTab(R.id.nav_horarios) }
        }
    }
}
