package com.example.xicomby

import android.os.Bundle
import android.util.Patterns
import android.widget.EditText

class activity_registro : PantallaXicomby() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cargarPantalla(R.layout.activity_registro)
        mostrar(R.id.lblRol, rol.label)
        accion(R.id.lblRegresarInicio) { finish() }
        accion(R.id.btnRegistrar) {
            val nombre = texto(R.id.txtNombre).trim()
            val correo = texto(R.id.txtUsuario).trim()
            val password = texto(R.id.txtContrasena)
            val codigo = texto(R.id.txtRecuperacion)
            when {
                nombre.isBlank() -> findViewById<EditText>(R.id.txtNombre).error = "Escribe tu nombre."
                !Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
                    findViewById<EditText>(R.id.txtUsuario).error = "Escribe un correo válido."
                password.length < 8 -> findViewById<EditText>(R.id.txtContrasena).error = "Usa al menos 8 caracteres."
                codigo.length < 8 || codigo == password ->
                    findViewById<EditText>(R.id.txtRecuperacion).error = "Usa al menos 8 caracteres y un código distinto."
                db.register(nombre, correo, rol, password, codigo) -> {
                    mensaje("Cuenta creada. Ya puedes iniciar sesión.")
                    finish()
                }
                else -> mensaje("Ya existe una cuenta con este correo y rol.")
            }
        }
    }
}
