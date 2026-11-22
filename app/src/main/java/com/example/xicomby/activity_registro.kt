package com.example.xicomby

import android.os.Bundle
import android.util.Patterns
import android.widget.EditText
import androidx.core.widget.doAfterTextChanged

class activity_registro : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_registro)
        mostrar(R.id.lblRol, etiquetaRol)
        val nombre = findViewById<EditText>(R.id.txtNombre)
        val apellidos = findViewById<EditText>(R.id.txtApellidos)
        val direccion = findViewById<EditText>(R.id.txtDireccion)
        val telefono = findViewById<EditText>(R.id.txtTelefono)
        val correo = findViewById<EditText>(R.id.txtUsuario)
        val confirmar = findViewById<EditText>(R.id.txtConfirmarContrasena)
        confirmar.doAfterTextChanged { confirmar.error = null }
        accion(R.id.lblRegresarInicio) { finish() }
        accion(R.id.btnRegistrar) {
            if (nombre.text.isBlank()) {
                nombre.error = getString(R.string.perfil_error_nombre)
                nombre.requestFocus()
                return@accion
            }
            val email = correo.text.toString().trim()
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                correo.error = getString(R.string.perfil_error_correo)
                correo.requestFocus()
                return@accion
            }

            val password = texto(R.id.txtContrasena)
            val codigo = texto(R.id.txtRecuperacion)
            when {
                password.length < 8 -> findViewById<EditText>(R.id.txtContrasena).error = "Usa al menos 8 caracteres."
                password != confirmar.text.toString() -> {
                    confirmar.error = getString(R.string.contrasenas_no_coinciden)
                    confirmar.requestFocus()
                }
                codigo.length < 8 || codigo == password ->
                    findViewById<EditText>(R.id.txtRecuperacion).error = "Usa al menos 8 caracteres y un código distinto."
                db.registrarPersonal(
                    nombre.text.toString(), apellidos.text.toString(), direccion.text.toString(),
                    telefono.text.toString(), email, rol, password, codigo
                ) -> {
                    mensaje("Cuenta creada. Ya puedes iniciar sesión.")
                    finish()
                }
                else -> {
                    correo.error = getString(R.string.perfil_correo_ocupado)
                    correo.requestFocus()
                }
            }
        }
    }
}
