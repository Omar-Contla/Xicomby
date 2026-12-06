package com.example.xicomby

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import android.util.Patterns
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged

class activity_registro : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)
        prepararVentana(R.color.x_noche)
        val rol = rolDeAcceso
        findViewById<TextView>(R.id.lblRol).setText(
            if (rol == Personal.ADMINISTRADOR) R.string.rol_administrador else R.string.rol_pasajero
        )
        val nombre = findViewById<EditText>(R.id.txtNombre)
        val apellidos = findViewById<EditText>(R.id.txtApellidos)
        val direccion = findViewById<EditText>(R.id.txtDireccion)
        val telefono = findViewById<EditText>(R.id.txtTelefono)
        val correo = findViewById<EditText>(R.id.txtUsuario)
        val confirmar = findViewById<EditText>(R.id.txtConfirmarContrasena)
        confirmar.doAfterTextChanged { confirmar.error = null }
        findViewById<View>(R.id.lblRegresarInicio).setOnClickListener { finish() }
        findViewById<View>(R.id.btnRegistrar).setOnClickListener {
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

            val password = findViewById<EditText>(R.id.txtContrasena).text.toString()
            val codigo = findViewById<EditText>(R.id.txtRecuperacion).text.toString()
            when {
                password.length < 8 -> findViewById<EditText>(R.id.txtContrasena).error = "Usa al menos 8 caracteres."
                password != confirmar.text.toString() -> {
                    confirmar.error = getString(R.string.contrasenas_no_coinciden)
                    confirmar.requestFocus()
                }
                codigo.length < 8 || codigo == password ->
                    findViewById<EditText>(R.id.txtRecuperacion).error = "Usa al menos 8 caracteres y un código distinto."
                DatabaseHelper(this).use { db ->
                    db.registrarPersonal(
                        nombre.text.toString(), apellidos.text.toString(), direccion.text.toString(),
                        telefono.text.toString(), email, rol, password, codigo
                    )
                } -> {
                    Toast.makeText(this, "Cuenta creada. Ya puedes iniciar sesión.", Toast.LENGTH_SHORT).show()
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
